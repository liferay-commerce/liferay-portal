/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {expect, mergeTests} from '@playwright/test';
import {createReadStream, readFileSync} from 'fs';
import path from 'node:path';

import {accountsPagesTest} from '../../../../fixtures/accountsPagesTest';
import {commercePagesTest} from '../../../../fixtures/commercePagesTest';
import {dataApiHelpersTest} from '../../../../fixtures/dataApiHelpersTest';
import {displayPageTemplatesPagesTest} from '../../../../fixtures/displayPageTemplatesPagesTest';
import {featureFlagsTest} from '../../../../fixtures/featureFlagsTest';
import {globalMenuPagesTest} from '../../../../fixtures/globalMenuPagesTest';
import {isolatedSiteTest} from '../../../../fixtures/isolatedSiteTest';
import {loginTest} from '../../../../fixtures/loginTest';
import {pageEditorPagesTest} from '../../../../fixtures/pageEditorPagesTest';
import {pageViewModePagesTest} from '../../../../fixtures/pageViewModePagesTest';
import {DataApiHelpers} from '../../../../helpers/ApiHelpers';
import {getRandomInt} from '../../../../utils/getRandomInt';
import getRandomString from '../../../../utils/getRandomString';
import performLogin, {
	performLoginViaApi,
	performLogout,
	performUserSwitch,
	performUserSwitchViaApi,
	userData,
} from '../../../../utils/performLogin';
import {getTempDir} from '../../../../utils/temp';
import {waitForAlert} from '../../../../utils/waitForAlert';
import getPageDefinition from '../../../layout-content-page-editor-web/main/utils/getPageDefinition';
import getWidgetDefinition from '../../../layout-content-page-editor-web/main/utils/getWidgetDefinition';
import {templatesPageTest} from '../../../template-web/main/fixtures/templatesPageTest';
import {
	buildProductOptions,
	configureBuyerUserForSite,
	createAccountWithBuyerUser,
	createChannelAccountManagerUser,
	createGroupedProduct,
	deployProductFragmentsOnDefaultDPT,
	miniCartCheckoutSetUp,
	miniumSetUp,
} from '../../utils/commerce';

export const test = mergeTests(
	accountsPagesTest,
	commercePagesTest,
	dataApiHelpersTest,
	displayPageTemplatesPagesTest,
	featureFlagsTest({
		'LPS-178052': {enabled: true},
	}),
	globalMenuPagesTest,
	isolatedSiteTest,
	loginTest(),
	pageEditorPagesTest,
	pageViewModePagesTest,
	templatesPageTest
);

async function postProductWithOptionImages(
	apiHelpers: DataApiHelpers,
	blackImageGalleryEnabled: boolean
) {
	const catalog = await apiHelpers.headlessCommerceAdminCatalog.postCatalog();

	const productOptions = await buildProductOptions(apiHelpers, [
		{
			fieldType: 'select',
			name: 'Package Quantity',
			skuContributor: true,
			values: [
				{key: 'six', name: '6'},
				{key: 'twelve', name: '12'},
				{key: 'twentyfour', name: '24'},
			],
		},
	]);

	const optionKey = productOptions[0].key;

	const imageAttachment = readFileSync(
		path.join(__dirname, 'dependencies', 'liferay.png')
	).toString('base64');

	const productName = getRandomString();

	await apiHelpers.headlessCommerceAdminCatalog.postProduct({
		catalogId: catalog.id,
		images: [
			{
				galleryEnabled: blackImageGalleryEnabled,
				title: 'Black',
				value: 'six',
			},
			{galleryEnabled: true, title: 'White', value: 'twelve'},
			{galleryEnabled: true, title: 'Blue', value: 'twentyfour'},
		].map(({galleryEnabled, title, value}) => ({
			attachment: imageAttachment,
			galleryEnabled,
			options: {[optionKey]: value},
			title: {en_US: title},
		})),
		name: {en_US: productName},
		productOptions,
		skus: ['six', 'twelve', 'twentyfour'].map((value) => ({
			cost: 0,
			price: 10,
			published: true,
			purchasable: true,
			sku: `SKU-${value}-${getRandomInt()}`,
			skuOptions: [{key: optionKey, value}],
		})),
	});

	return productName;
}

test('LPD-31658 Users cannot view and download owner limited product attachments', async ({
	apiHelpers,
	page,
	productDetailsPage,
	site,
	widgetPagePage,
}) => {
	const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
		groupId: site.id,
		title: getRandomString(),
	});

	const userAccount = await apiHelpers.headlessAdminUser.postUserAccount();

	userData[userAccount.alternateName] = {
		name: userAccount.givenName,
		password: 'test',
		surname: userAccount.familyName,
	};

	const role =
		await apiHelpers.headlessAdminUser.getRoleByName('Site Member');

	await apiHelpers.headlessAdminUser.assignUserToSite(
		role.id,
		site.id,
		userAccount.id
	);

	await apiHelpers.headlessCommerceAdminChannel.postChannel({
		siteGroupId: site.id,
	});

	const catalog = await apiHelpers.headlessCommerceAdminCatalog.postCatalog({
		name: getRandomString(),
	});

	const product = await apiHelpers.headlessCommerceAdminCatalog.postProduct({
		catalogId: catalog.id,
		name: {en_US: getRandomString()},
	});

	const document1 = await apiHelpers.headlessDelivery.postDocument(
		site.id,
		createReadStream(path.join(__dirname, '/dependencies/attachment.txt')),
		{
			description: getRandomString(),
			externalReferenceCode: getRandomString(),
			fileName: getRandomString(),
			title: getRandomString(),
			viewableBy: 'Owner',
		}
	);

	apiHelpers.data.push({id: document1.id, type: 'document'});

	const attachment1 =
		await apiHelpers.headlessCommerceAdminCatalog.postAttachment(
			product.productId,
			document1.id,
			document1.title
		);

	apiHelpers.data.push({id: attachment1.id, type: 'attachment'});

	await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

	await widgetPagePage.addPortlet('Product Details');

	await page.goto(`/web/${site.name}/p/` + product.name['en_US']);

	await expect(
		await productDetailsPage.nameField(product.name['en_US'])
	).toBeVisible();

	await expect(await productDetailsPage.attachments).toBeVisible();

	await expect(
		await productDetailsPage.attachmentItem(attachment1.title['en_US'])
	).toBeVisible();

	await expect(await productDetailsPage.attachmentItems).toHaveCount(1);

	try {
		await performLogout(page);
		await performLogin(page, userAccount.alternateName);

		const document2 = await apiHelpers.headlessDelivery.postDocument(
			site.id,
			createReadStream(
				path.join(__dirname, '/dependencies/attachment.txt')
			),
			{
				description: getRandomString(),
				externalReferenceCode: getRandomString(),
				fileName: getRandomString(),
				title: getRandomString(),
				viewableBy: 'Owner',
			}
		);

		apiHelpers.data.push({id: document2.id, type: 'document'});

		await performLogout(page);
		await performLogin(page, 'test');

		const attachment2 =
			await apiHelpers.headlessCommerceAdminCatalog.postAttachment(
				product.productId,
				document2.id,
				document2.title
			);

		apiHelpers.data.push({id: attachment2.id, type: 'attachment'});

		await page.goto(`/web/${site.name}/p/` + product.name['en_US']);

		await expect(await productDetailsPage.attachments).toBeVisible();

		await expect(
			await productDetailsPage.attachmentItem(attachment2.title['en_US'])
		).toBeVisible();

		await expect(await productDetailsPage.attachmentItems).toHaveCount(2);

		await performLogout(page);
		await performLogin(page, userAccount.alternateName);

		await page.goto(`/web/${site.name}/p/` + product.name['en_US']);

		await expect(
			await productDetailsPage.nameField(product.name['en_US'])
		).toBeVisible();

		await expect(await productDetailsPage.attachments).toBeVisible();

		await expect(
			await productDetailsPage.attachmentItem(attachment2.title['en_US'])
		).toBeVisible();

		await expect(await productDetailsPage.attachmentItems).toHaveCount(1);
	}
	finally {
		await performLogout(page);
		await performLogin(page, 'test');
	}
});

test(
	'COMMERCE-9677 As a buyer, I want to be able to view a virtual product Detail page',
	{tag: ['@COMMERCE-11379', '@LPD-108799']},
	async ({apiHelpers, page, productDetailsPage, site, widgetPagePage}) => {
		const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
			groupId: site.id,
			title: getRandomString(),
		});

		await apiHelpers.headlessCommerceAdminChannel.postChannel({
			siteGroupId: site.id,
		});

		const catalog =
			await apiHelpers.headlessCommerceAdminCatalog.postCatalog({
				name: 'View product details',
			});

		const virtualProduct =
			await apiHelpers.headlessCommerceAdminCatalog.postProduct({
				catalogId: catalog.id,
				description: {en_US: 'Full description'},
				name: {en_US: getRandomString()},
				productType: 'virtual',
				productVirtualSettings: {
					activationStatus: 1,
					duration: 4,
					maxUsages: 4,
					sampleURL: 'http://www.google.com',
					useSample: true,
				},
				shortDescription: {en_US: 'Short description'},
				skus: [
					{
						cost: 0,
						gtin: 'GTIN1',
						manufacturerPartNumber: 'mpn',
						price: 0,
						published: true,
						purchasable: true,
						sku: 'SkuVirtual',
					},
				],
			});

		const basePriceListId =
			await apiHelpers.headlessCommerceAdminPricing.getBasePriceListId(
				catalog.id
			);

		await apiHelpers.headlessCommerceAdminPricing.postPriceEntry({
			price: 100,
			priceListId: basePriceListId.items[0].id,
			skuId: virtualProduct.skus[0].id,
		});

		const basePromoPriceListId =
			await apiHelpers.headlessCommerceAdminPricing.getBasePromoPriceListId(
				catalog.id
			);

		await apiHelpers.headlessCommerceAdminPricing.postPriceEntry({
			price: 50,
			priceListId: basePromoPriceListId.items[0].id,
			skuId: virtualProduct.skus[0].id,
		});

		await apiHelpers.headlessCommerceAdminPricing.postDiscount();

		await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

		await widgetPagePage.addPortlet('Product Details');

		await page.goto(`/web/${site.name}/p/${virtualProduct.name['en_US']}`);

		await expect(
			await productDetailsPage.skuField('SkuVirtual')
		).toBeVisible();
		await expect(await productDetailsPage.mpnField('mpn')).toBeVisible();
		await expect(await productDetailsPage.gtinField('GTIN1')).toBeVisible();
		await expect(
			await productDetailsPage.shortDescriptionField('Short description')
		).toBeVisible();
		await expect(
			await productDetailsPage.priceField('$ 100.00')
		).toBeVisible();
		await expect(
			await productDetailsPage.priceField('$ 100.00')
		).toHaveClass(/price-value-inactive/);
		await expect(
			await productDetailsPage.promoPriceField('$ 50.00')
		).toBeVisible();
		await expect(
			await productDetailsPage.promoPriceField('$ 50.00')
		).toHaveClass(/price-value-promo/);
		await expect(
			await productDetailsPage.fullDescriptionField('Full description')
		).toBeVisible();
		const downloadSampleField =
			await productDetailsPage.downloadSampleField(
				'Download Sample File'
			);

		await expect(downloadSampleField).toHaveAttribute(
			'href',
			'http://www.google.com'
		);

		await apiHelpers.headlessCommerceAdminCatalog.patchSku(
			String(virtualProduct.skus[0].id),
			{
				sku: 'SkuVirtual',
				skuVirtualSettings: {
					override: true,
					sampleURL: 'http://www.liferay.com',
					useSample: true,
				},
			}
		);

		await page.reload();

		await expect(downloadSampleField).toHaveAttribute(
			'href',
			'http://www.liferay.com'
		);
	}
);

test(
	'User can see SKU updated on the product details page when values are selected from multiple options',
	{tag: ['@COMMERCE-12167', '@LPD-106723']},
	async ({
		apiHelpers,
		commerceAdminProductPage,
		globalMenuPage,
		page,
		productDetailsPage,
		site,
		widgetPagePage,
	}) => {
		const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
			groupId: site.id,
			title: getRandomString(),
		});

		await apiHelpers.headlessCommerceAdminChannel.postChannel({
			siteGroupId: site.id,
		});

		const catalog =
			await apiHelpers.headlessCommerceAdminCatalog.postCatalog({
				name: 'View product details',
			});
		const option1 =
			await apiHelpers.headlessCommerceAdminCatalog.postOption(
				'select',
				'color',
				'Color',
				1
			);
		const option2 =
			await apiHelpers.headlessCommerceAdminCatalog.postOption(
				'select',
				'size',
				'Size',
				2
			);
		const product1 =
			await apiHelpers.headlessCommerceAdminCatalog.postProduct({
				catalogId: catalog.id,
				name: {en_US: getRandomString()},
			});
		const product2 =
			await apiHelpers.headlessCommerceAdminCatalog.postProduct({
				catalogId: catalog.id,
				name: {en_US: getRandomString()},
			});
		await apiHelpers.headlessCommerceAdminCatalog.postProduct({
			catalogId: catalog.id,
			name: {en_US: 'ProductBundle'},
			productOptions: [
				{
					fieldType: 'select',
					key: 'color',
					name: {
						en_US: 'Color',
					},
					optionId: option1.id,
					priceType: 'static',
					priority: 1,
					productOptionValues: [
						{
							deltaPrice: 10.0,
							key: 'black',
							name: {
								en_US: 'Black',
							},
							priority: 1,
							quantity: 1,
							skuId: product1.skus[0].id,
						},
						{
							deltaPrice: 20.0,
							key: 'white',
							name: {
								en_US: 'White',
							},
							priority: 2,
							quantity: 1,
						},
					],
					skuContributor: true,
				},
				{
					fieldType: 'select',
					key: 'size',
					name: {
						en_US: 'Size',
					},
					optionId: option2.id,
					priceType: 'static',
					priority: 2,
					productOptionValues: [
						{
							deltaPrice: 30.0,
							key: 'xs',
							name: {
								en_US: 'XS',
							},
							priority: 1,
							quantity: 1,
						},
						{
							deltaPrice: 40.0,
							key: 'xl',
							name: {
								en_US: 'XL',
							},
							priority: 2,
							quantity: 1,
							skuId: product2.skus[0].id,
						},
					],
					skuContributor: true,
				},
			],
		});

		await globalMenuPage.goToCommerce('Products');

		await commerceAdminProductPage.managementToolbarSearchInput.fill(
			'ProductBundle'
		);
		await commerceAdminProductPage.managementToolbarSearchInput.press(
			'Enter'
		);

		await commerceAdminProductPage
			.productsTableRowLink('ProductBundle')
			.click();
		await commerceAdminProductPage.generateSkus();

		const bundleSkus = await apiHelpers.headlessCommerceAdminCatalog
			.getProductByName('ProductBundle', {
				catalogId: catalog.id,
				nestedFields: 'skus',
			})
			.then((product) => product.skus);

		const bundleSku = (color: string, size: string) =>
			bundleSkus.find(
				(bundleSku: {
					skuOptions: Array<{key: string; value: string}>;
				}) =>
					bundleSku.skuOptions.some(
						({key, value}) => key === 'color' && value === color
					) &&
					bundleSku.skuOptions.some(
						({key, value}) => key === 'size' && value === size
					)
			).sku;

		await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

		await widgetPagePage.addPortlet('Product Details');

		await page.goto(`/web/${site.name}/p/productbundle`);

		await expect(productDetailsPage.optionSelector('Color')).toBeVisible();
		await expect(productDetailsPage.optionSelector('Size')).toBeVisible();
		await productDetailsPage
			.optionSelector('Color')
			.selectOption({label: 'Choose an Option'});

		await expect(page.getByText('This field is required.')).toBeVisible();

		await expect(productDetailsPage.addToCartButton).toBeDisabled();

		await productDetailsPage
			.optionSelector('Color')
			.selectOption({label: 'Black'});
		await productDetailsPage
			.optionSelector('Size')
			.selectOption({label: 'XL + $ 10.00'});

		await expect(
			await productDetailsPage.priceField('$ 50.00')
		).toBeVisible();
		await expect(
			await productDetailsPage.skuField(bundleSku('black', 'xl'))
		).toBeVisible();

		await test.step('Changing a value resolves the combination to a different SKU', async () => {
			await productDetailsPage
				.optionSelector('Color')
				.selectOption({label: 'White'});

			await expect(
				await productDetailsPage.skuField(bundleSku('white', 'xl'))
			).toBeVisible();
			await expect(
				await productDetailsPage.skuField(bundleSku('black', 'xl'))
			).toHaveCount(0);
			await expect(
				await productDetailsPage.priceField('$ 60.00')
			).toBeVisible();
			await expect(
				await productDetailsPage.priceField('$ 50.00')
			).toHaveCount(0);
		});
	}
);

test(
	'Unit of measure table is rendered for the resolved combination SKU on the product details page',
	{tag: '@COMMERCE-12167'},
	async ({
		apiHelpers,
		commerceAdminProductPage,
		globalMenuPage,
		page,
		productDetailsPage,
		site,
		widgetPagePage,
	}) => {
		const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
			groupId: site.id,
			title: getRandomString(),
		});

		await apiHelpers.headlessCommerceAdminChannel.postChannel({
			siteGroupId: site.id,
		});

		const catalog =
			await apiHelpers.headlessCommerceAdminCatalog.postCatalog({
				name: 'UoM combo SKU',
			});

		const option1 =
			await apiHelpers.headlessCommerceAdminCatalog.postOption(
				'select',
				'color',
				'Color',
				1
			);

		const productBundle =
			await apiHelpers.headlessCommerceAdminCatalog.postProduct({
				catalogId: catalog.id,
				name: {en_US: 'UoMBundle'},
				productOptions: [
					{
						fieldType: 'select',
						key: 'color',
						name: {en_US: 'Color'},
						optionId: option1.id,
						priceType: 'static',
						priority: 1,
						productOptionValues: [
							{
								key: 'black',
								name: {en_US: 'Black'},
								priority: 1,
								quantity: 1,
							},
							{
								key: 'white',
								name: {en_US: 'White'},
								priority: 2,
								quantity: 1,
							},
						],
						skuContributor: true,
					},
				],
			});

		await globalMenuPage.goToCommerce('Products');

		await commerceAdminProductPage.managementToolbarSearchInput.fill(
			'UoMBundle'
		);
		await commerceAdminProductPage.managementToolbarSearchInput.press(
			'Enter'
		);

		await commerceAdminProductPage
			.productsTableRowLink('UoMBundle')
			.click();
		await commerceAdminProductPage.generateSkus();

		const skus = await apiHelpers.headlessCommerceAdminCatalog
			.getProduct(productBundle.productId)
			.then((product) => product.skus);

		const sku1 = skus.find((sku) => sku.sku === 'BLACK');

		await apiHelpers.headlessCommerceAdminCatalog.postSkuUnitOfMeasure(
			sku1.id,
			{
				basePrice: 150,
				incrementalOrderQuantity: 3,
				name: {en_US: 'Box'},
				primary: true,
				priority: 1,
				rate: 1,
			}
		);
		await apiHelpers.headlessCommerceAdminCatalog.postSkuUnitOfMeasure(
			sku1.id,
			{
				basePrice: 50,
				incrementalOrderQuantity: 2,
				name: {en_US: 'Package'},
				priority: 2,
				rate: 0.5,
			}
		);

		await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

		await widgetPagePage.addPortlet('Product Details');

		await page.goto(`/web/${site.name}/p/uombundle`);

		await productDetailsPage
			.optionSelector('Color')
			.selectOption({label: 'Black'});

		await expect(
			await productDetailsPage.uomTable('Package')
		).toBeVisible();
		await expect(
			await productDetailsPage.priceField('$ 50.00 / Box')
		).toBeVisible();
	}
);

test('LPD-18710 Price is correctly calculated for bundle product with options not marked as sku contributor', async ({
	apiHelpers,
	page,
	productDetailsPage,
	site,
	widgetPagePage,
}) => {
	const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
		groupId: site.id,
		title: getRandomString(),
	});

	await apiHelpers.headlessCommerceAdminChannel.postChannel({
		siteGroupId: site.id,
	});

	const option = await apiHelpers.headlessCommerceAdminCatalog.postOption(
		'select',
		getRandomString(),
		'Color',
		1
	);

	const catalog = await apiHelpers.headlessCommerceAdminCatalog.postCatalog();

	const product1 = await apiHelpers.headlessCommerceAdminCatalog.postProduct({
		catalogId: catalog.id,
		name: {en_US: getRandomString()},
		skus: [
			{
				cost: 0,
				price: 10,
				published: true,
				purchasable: true,
				sku: 'Sku' + getRandomInt(),
			},
		],
	});

	const product2 = await apiHelpers.headlessCommerceAdminCatalog.postProduct({
		catalogId: catalog.id,
		name: {en_US: getRandomString()},
		skus: [
			{
				cost: 0,
				price: 20,
				published: true,
				purchasable: true,
				sku: 'Sku' + getRandomInt(),
			},
		],
	});

	const productBundleName = getRandomString();

	await apiHelpers.headlessCommerceAdminCatalog.postProduct({
		catalogId: catalog.id,
		name: {en_US: productBundleName},
		productOptions: [
			{
				fieldType: 'select',
				key: option.key,
				name: option.name,
				optionId: option.id,
				priceType: 'dynamic',
				priority: 1,
				productOptionValues: [
					{
						key: 'black',
						name: {
							en_US: 'Black',
						},
						priority: 1,
						quantity: 1,
						skuId: product1.skus[0].id,
					},
					{
						key: 'white',
						name: {
							en_US: 'White',
						},
						priority: 2,
						quantity: 1,
						skuId: product2.skus[0].id,
					},
				],
			},
		],
	});

	await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

	await widgetPagePage.addPortlet('Product Details');

	await page.goto(`/web/${site.name}/p/${productBundleName}`);

	await expect(
		await productDetailsPage.optionSelector('Color')
	).toBeVisible();
	await expect(await productDetailsPage.priceField('$ 0.00')).toBeVisible();

	await productDetailsPage.selectOption('Black', 'Color');

	await expect(await productDetailsPage.priceField('$ 10.00')).toBeVisible();

	await productDetailsPage.selectOption('White', 'Color');

	await expect(await productDetailsPage.priceField('$ 20.00')).toBeVisible();

	await productDetailsPage.selectOption('Choose an Option', 'Color');

	await expect(await productDetailsPage.priceField('$ 0.00')).toBeVisible();
});

test(`LPD-29993 Users can view and download a product's attachments`, async ({
	apiHelpers,
	commerceAdminChannelsPage,
	page,
	productDetailsPage,
	site,
	widgetPagePage,
}) => {
	const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
		groupId: site.id,
		title: getRandomString(),
	});

	const account = await apiHelpers.headlessAdminUser.postAccount({
		name: getRandomString(),
		type: 'business',
	});

	const user =
		await apiHelpers.headlessAdminUser.getUserAccountByEmailAddress(
			'demo.unprivileged@liferay.com'
		);
	const rolesResponse = await apiHelpers.headlessAdminUser.getAccountRoles(
		account.id
	);
	const accountRoleBuyer = rolesResponse?.items?.filter((role) => {
		return role.name === 'Buyer';
	});

	await apiHelpers.headlessAdminUser.assignAccountRoles(
		account.externalReferenceCode,
		accountRoleBuyer[0].id,
		user.emailAddress
	);
	const siteRole =
		await apiHelpers.headlessAdminUser.getRoleByName('Site Member');
	await apiHelpers.headlessAdminUser.assignUserToSite(
		siteRole.id,
		site.id,
		user.id
	);

	await apiHelpers.headlessAdminUser.assignUserToAccountByEmailAddress(
		account.id,
		[user.emailAddress]
	);

	const channel = await apiHelpers.headlessCommerceAdminChannel.postChannel({
		siteGroupId: site.id,
	});
	const catalog = await apiHelpers.headlessCommerceAdminCatalog.postCatalog({
		name: getRandomString(),
	});
	const product = await apiHelpers.headlessCommerceAdminCatalog.postProduct({
		catalogId: catalog.id,
		name: {en_US: getRandomString()},
	});

	const document1 = await apiHelpers.headlessDelivery.postDocument(
		site.id,
		createReadStream(path.join(__dirname, '/dependencies/attachment.txt')),
		{
			fileName: 'attachment.txt',
			title: 'attachmentFile',
		}
	);

	apiHelpers.data.push({id: document1.id, type: 'document'});

	const attachment1 =
		await apiHelpers.headlessCommerceAdminCatalog.postAttachment(
			product.productId,
			document1.id,
			document1.title
		);

	apiHelpers.data.push({id: attachment1.id, type: 'attachment'});

	await commerceAdminChannelsPage.changeCommerceChannelSiteType(
		channel.name,
		'B2B'
	);

	await waitForAlert(page);

	await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

	await widgetPagePage.addPortlet('Product Details');

	await performLogout(page);

	await performLogin(page, 'demo.unprivileged');

	await page.goto(`/web/${site.name}/p/` + product.name['en_US']);

	await expect(
		await productDetailsPage.nameField(product.name['en_US'])
	).toBeVisible();
	await expect(productDetailsPage.attachments).toBeVisible();
	await expect(
		await productDetailsPage.attachmentItem(attachment1.title['en_US'])
	).toBeVisible();
	await expect(productDetailsPage.attachmentItems).toHaveCount(1);

	const downloadPromise = page.waitForEvent('download');

	await productDetailsPage.downloadAttachmentLink.click();

	const download = await downloadPromise;

	const filePath = getTempDir() + download.suggestedFilename();

	await download.saveAs(filePath);

	expect(filePath).toBeTruthy();
});

test('LPD-39598 Can view SKU UOM discount is applied on product details page', async ({
	apiHelpers,
	commerceAdminChannelsPage,
	page,
	productDetailsPage,
	site,
	widgetPagePage,
}) => {
	const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
		groupId: site.id,
		title: getRandomString(),
	});

	const channel = await apiHelpers.headlessCommerceAdminChannel.postChannel({
		siteGroupId: site.id,
	});

	await commerceAdminChannelsPage.changeCommerceChannelSiteType(
		channel.name,
		'B2B'
	);

	const account = await apiHelpers.headlessAdminUser.postAccount({
		name: getRandomString(),
		type: 'business',
	});

	const user =
		await apiHelpers.headlessAdminUser.getUserAccountByEmailAddress(
			'demo.unprivileged@liferay.com'
		);
	const rolesResponse = await apiHelpers.headlessAdminUser.getAccountRoles(
		account.id
	);
	const accountRoleBuyer = rolesResponse?.items?.filter((role) => {
		return role.name === 'Buyer';
	});

	await apiHelpers.headlessAdminUser.assignAccountRoles(
		account.externalReferenceCode,
		accountRoleBuyer[0].id,
		user.emailAddress
	);

	const catalog = await apiHelpers.headlessCommerceAdminCatalog.postCatalog({
		name: getRandomString(),
	});

	const product = await apiHelpers.headlessCommerceAdminCatalog.postProduct({
		catalogId: catalog.id,
		name: {en_US: getRandomString()},
	});

	const discount = await apiHelpers.headlessCommerceAdminPricing.postDiscount(
		{
			discountProducts: [
				{
					productId: product.productId,
				},
			],
			percentageLevel1: 50,
			target: 'skus',
			usePercentage: true,
		}
	);

	const productSkus = await apiHelpers.headlessCommerceAdminCatalog
		.getProduct(product.productId)
		.then((product) => {
			return product.skus;
		});

	const sku = productSkus[0];

	const uom1 =
		await apiHelpers.headlessCommerceAdminCatalog.postSkuUnitOfMeasure(
			sku.id,
			{
				basePrice: 10,
				incrementalOrderQuantity: 1,
				name: {en_US: getRandomString()},
				primary: true,
				priority: 1,
			}
		);

	await apiHelpers.headlessCommerceAdminPricing.postDiscountSku(discount.id, {
		skuId: sku.id,
		unitOfMeasureKey: uom1.key,
	});

	const uom2 =
		await apiHelpers.headlessCommerceAdminCatalog.postSkuUnitOfMeasure(
			sku.id,
			{
				basePrice: 20,
				incrementalOrderQuantity: 1,
				name: {en_US: getRandomString()},
				priority: 2,
			}
		);

	const discount2 =
		await apiHelpers.headlessCommerceAdminPricing.postDiscountSku(
			discount.id,
			{
				skuId: sku.id,
				unitOfMeasureKey: uom2.key,
			}
		);

	await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

	await widgetPagePage.addPortlet('Product Details');

	await performLogout(page);

	await performLogin(page, user.alternateName);

	await page.goto(`/web/${site.name}/p/` + product.name['en_US']);

	await productDetailsPage.uomCombobox.selectOption(uom1.key);

	await expect(
		await productDetailsPage.priceField(
			`$ 10.00 / ${uom1.name['en_US']}`,
			productDetailsPage.priceContainer
		)
	).toBeVisible();

	await expect(
		await productDetailsPage.priceField(
			'–50%',
			productDetailsPage.priceContainer
		)
	).toBeVisible();

	await expect(
		await productDetailsPage.priceField(
			'$ 5.00',
			productDetailsPage.priceContainer
		)
	).toBeVisible();

	await productDetailsPage.uomCombobox.selectOption(uom2.key);

	await expect(
		await productDetailsPage.priceField(
			`$ 20.00 / ${uom2.name['en_US']}`,
			productDetailsPage.priceContainer
		)
	).toBeVisible();

	await expect(
		await productDetailsPage.priceField(
			'–50%',
			productDetailsPage.priceContainer
		)
	).toBeVisible();

	await expect(
		await productDetailsPage.priceField(
			'$ 10.00',
			productDetailsPage.priceContainer
		)
	).toBeVisible();

	await performLogout(page);

	await performLoginViaApi({page, screenName: 'test'});

	await apiHelpers.headlessCommerceAdminPricing.deleteDiscountSku(
		discount2.discountSkuId
	);

	await performLogout(page);

	await performLogin(page, user.alternateName);

	await page.goto(`/web/${site.name}/p/` + product.name['en_US']);

	await productDetailsPage.uomCombobox.selectOption(uom1.key);

	await expect(
		await productDetailsPage.priceField(
			`$ 10.00 / ${uom1.name['en_US']}`,
			productDetailsPage.priceContainer
		)
	).toBeVisible();

	await expect(
		await productDetailsPage.priceField(
			'–50%',
			productDetailsPage.priceContainer
		)
	).toBeVisible();

	await expect(
		await productDetailsPage.priceField(
			'$ 5.00',
			productDetailsPage.priceContainer
		)
	).toBeVisible();

	await productDetailsPage.uomCombobox.selectOption(uom2.key);

	await expect(
		await productDetailsPage.priceField(
			`$ 20.00 / ${uom2.name['en_US']}`,
			productDetailsPage.priceContainer
		)
	).toBeVisible();

	await expect(
		await productDetailsPage.priceField(
			'–50%',
			productDetailsPage.priceContainer
		)
	).not.toBeVisible();

	await expect(
		await productDetailsPage.priceField(
			'$ 10.00',
			productDetailsPage.priceContainer
		)
	).not.toBeVisible();
});

test('COMMERCE-6364. As a buyer, I want the first selectable quantity of a product in Product Details to be the minimum multiple quantity if Minimum Order Quantity is higher than Multiple Order Quantity', async ({
	apiHelpers,
	commerceThemeMiniumCatalogPage,
	page,
}) => {
	const {site} = await miniumSetUp(apiHelpers);

	const account = await apiHelpers.headlessAdminUser.postAccount({
		name: getRandomString(),
		type: 'business',
	});

	const user =
		await apiHelpers.headlessAdminUser.getUserAccountByEmailAddress(
			'demo.unprivileged@liferay.com'
		);
	await apiHelpers.headlessAdminUser.assignUserToAccountByEmailAddress(
		account.id,
		['demo.unprivileged@liferay.com']
	);

	const companyId = await page.evaluate(() => {
		return Liferay.ThemeDisplay.getCompanyId();
	});

	const role = await apiHelpers.headlessAdminUser.postRole({
		name: 'Buyer ' + getRandomString(),
		rolePermissions: [
			{
				actionIds: ['MANAGE_ADDRESSES', 'VIEW_ADDRESSES'],
				primaryKey: '0',
				resourceName: 'com.liferay.account.model.AccountEntry',
				scope: 3,
			},
			{
				actionIds: ['VIEW'],
				primaryKey: companyId,
				resourceName: 'com.liferay.commerce.model.CommerceOrderType',
				scope: 1,
			},
			{
				actionIds: [
					'ADD_COMMERCE_ORDER',
					'CHECKOUT_OPEN_COMMERCE_ORDERS',
					'MANAGE_COMMERCE_ORDER_DELIVERY_TERMS',
					'MANAGE_COMMERCE_ORDER_PAYMENT_METHODS',
					'MANAGE_COMMERCE_ORDER_PAYMENT_TERMS',
					'MANAGE_COMMERCE_ORDER_SHIPPING_OPTIONS',
					'VIEW_BILLING_ADDRESS',
					'VIEW_COMMERCE_ORDERS',
					'VIEW_OPEN_COMMERCE_ORDERS',
				],
				primaryKey: '0',
				resourceName: 'com.liferay.commerce.order',
				scope: 3,
			},
		],
	});

	await apiHelpers.headlessAdminUser.postRoleUserAccountAssociation(
		role.id,
		user.id
	);

	apiHelpers.data.push({
		id: `${role.id}_${user.id}`,
		type: 'roleUserAccountAssociation',
	});

	await apiHelpers.jsonWebServicesUser.addGroupUsers(site.id, [user.id]);

	const product = (
		await apiHelpers.headlessCommerceAdminCatalog.getProducts(
			new URLSearchParams({
				filter: `name eq 'U-Joint'`,
			})
		)
	).items[0];

	const productName = product.name['en_US'];

	await apiHelpers.headlessCommerceAdminCatalog.patchProduct(
		product.productId,
		{
			name: {en_US: productName},
			productConfiguration: {
				minOrderQuantity: 6,
				multipleOrderQuantity: 5,
			},
		}
	);

	const patchedProduct = (
		await apiHelpers.headlessCommerceAdminCatalog.getProducts(
			new URLSearchParams({
				filter: `name eq 'U-Joint'`,
				nestedFields: `skus,productConfiguration`,
			})
		)
	).items[0];

	const multipleQuantity = commerceThemeMiniumCatalogPage.getMultipleQuantity(
		0,
		patchedProduct.productConfiguration.multipleOrderQuantity
	);
	const minQuantity = commerceThemeMiniumCatalogPage.getProductMinQuantity(
		patchedProduct.productConfiguration.minOrderQuantity,
		multipleQuantity
	);
	const maxQuantity = commerceThemeMiniumCatalogPage.getProductMaxQuantity(
		patchedProduct.productConfiguration.maxOrderQuantity,
		multipleQuantity
	);

	await performLogout(page);
	await performLogin(page, user.alternateName);

	await page.goto(`/web/${site.name}`);

	await commerceThemeMiniumCatalogPage
		.productCard(productName)
		.getByRole('link')
		.first()
		.click();

	await expect(
		commerceThemeMiniumCatalogPage.quantitySelector(
			page.locator('.product-detail')
		)
	).toHaveValue(`${minQuantity}`);

	await commerceThemeMiniumCatalogPage
		.quantitySelector(page.locator('.product-detail'))
		.focus();

	let minQuantityNotSatisfied;
	let multipleQuantityNotSatisfied;
	let maxQuantityNotSatisfied;

	for (const quantitySelectorActualQuantity of [5, 20]) {
		await commerceThemeMiniumCatalogPage
			.quantitySelector(page.locator('.product-detail'))
			.fill(`${quantitySelectorActualQuantity}`);

		maxQuantityNotSatisfied = quantitySelectorActualQuantity > maxQuantity;
		minQuantityNotSatisfied = quantitySelectorActualQuantity < minQuantity;
		multipleQuantityNotSatisfied = !Number.isInteger(
			quantitySelectorActualQuantity / multipleQuantity
		);

		await commerceThemeMiniumCatalogPage.checkQuantitiesInPopOverMessages(
			maxQuantity,
			minQuantity,
			multipleQuantity,
			maxQuantityNotSatisfied,
			minQuantityNotSatisfied,
			multipleQuantityNotSatisfied
		);
	}
});

test(
	'Price is updated on initial load for single select options in product details',
	{tag: '@LPD-56974'},
	async ({
		apiHelpers,
		globalMenuPage,
		page,
		productDetailsPage,
		site,
		widgetPagePage,
	}) => {
		const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
			groupId: site.id,
			title: getRandomString(),
		});

		await apiHelpers.headlessCommerceAdminChannel.postChannel({
			siteGroupId: site.id,
		});

		const catalog =
			await apiHelpers.headlessCommerceAdminCatalog.postCatalog({
				name: 'View product details',
			});
		const option = await apiHelpers.headlessCommerceAdminCatalog.postOption(
			'radio',
			'color',
			'Color',
			1
		);

		const product =
			await apiHelpers.headlessCommerceAdminCatalog.postProduct({
				catalogId: catalog.id,
				name: {en_US: getRandomString()},
			});

		await apiHelpers.headlessCommerceAdminCatalog.postProduct({
			catalogId: catalog.id,
			name: {en_US: 'ProductBundle'},
			productOptions: [
				{
					fieldType: 'radio',
					key: 'color',
					name: {
						en_US: 'Color',
					},
					optionId: option.id,
					priceType: 'static',
					priority: 1,
					productOptionValues: [
						{
							deltaPrice: 5.0,
							key: 'black',
							name: {
								en_US: 'Black',
							},
							priority: 1,
							quantity: 10,
							skuId: product.skus[0].id,
						},
					],
				},
			],
		});

		await globalMenuPage.goToCommerce('Products');

		await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

		await widgetPagePage.addPortlet('Product Details');

		await page.goto(`/web/${site.name}/p/productbundle`);

		await expect(
			await productDetailsPage.priceField('$ 50.00')
		).toBeVisible();
	}
);

test(
	'The Request Quote action in the Product Details page automatically creates a new cart and requests the quote',
	{tag: ['@COMMERCE-11507', '@LPD-70003']},
	async ({
		apiHelpers,
		commerceAdminChannelDetailsPage,
		commerceAdminChannelsPage,
		page,
		productDetailsPage,
		site,
	}) => {
		let account;
		let buyerUser;
		let product;

		await test.step('Create an account, channel and catalog', async () => {
			account = await apiHelpers.headlessAdminUser.postAccount({
				name: getRandomString(),
				type: 'business',
			});

			buyerUser = await configureBuyerUserForSite(
				account,
				apiHelpers,
				site,
				'demo.unprivileged@liferay.com'
			);

			const channel =
				await apiHelpers.headlessCommerceAdminChannel.postChannel({
					siteGroupId: site.id,
				});

			await commerceAdminChannelsPage.changeCommerceChannelSiteType(
				channel.name,
				'B2B'
			);

			await commerceAdminChannelDetailsPage.allowRequestAQuote.click();

			await commerceAdminChannelDetailsPage.saveButton.click();

			const catalog =
				await apiHelpers.headlessCommerceAdminCatalog.postCatalog({
					name: 'Catalog_' + getRandomString(),
				});

			product = await apiHelpers.headlessCommerceAdminCatalog.postProduct(
				{
					catalogId: catalog.id,
					name: {en_US: 'Product1'},
				}
			);

			const basePriceListId =
				await apiHelpers.headlessCommerceAdminPricing.getBasePriceListId(
					catalog.id
				);

			await apiHelpers.headlessCommerceAdminPricing.postPriceEntry({
				price: 15,
				priceListId: basePriceListId.items[0].id,
				priceOnApplication: true,
				skuId: product.skus[0].id,
			});
		});

		await test.step('Setup Product and Order Details pages', async () => {
			await apiHelpers.headlessDelivery.createSitePage({
				pageDefinition: getPageDefinition([
					getWidgetDefinition({
						id: getRandomString(),
						widgetName:
							'com_liferay_commerce_product_content_web_internal_portlet_CPContentPortlet',
					}),
				]),
				siteId: site.id,
				title: getRandomString(),
			});

			await apiHelpers.headlessDelivery.createSitePage({
				pageDefinition: getPageDefinition([
					getWidgetDefinition({
						id: getRandomString(),
						widgetName:
							'com_liferay_commerce_checkout_web_internal_portlet_CommerceCheckoutPortlet',
					}),
				]),
				siteId: site.id,
				title: getRandomString(),
			});

			await apiHelpers.headlessDelivery.createSitePage({
				pageDefinition: getPageDefinition([
					getWidgetDefinition({
						id: getRandomString(),
						widgetName:
							'com_liferay_commerce_order_content_web_internal_portlet_CommerceOrderContentPortlet',
					}),
				]),
				siteId: site.id,
				title: getRandomString(),
			});
		});

		try {
			await test.step('As a Buyer, request a quote from Product Details page', async () => {
				await performLogout(page);
				await performLoginViaApi({
					page,
					screenName: buyerUser.alternateName,
				});

				await page.goto(
					`/web/${site.name}/p/${product.name['en_US']}`,
					{
						waitUntil: 'networkidle',
					}
				);

				await productDetailsPage.requestAQuoteButton.click();
				await productDetailsPage.requestAQuoteModal.isVisible();

				await expect(
					page.getByPlaceholder('Email Address')
				).toHaveValue(buyerUser.emailAddress);

				await productDetailsPage.requestAQuoteModalSubmit.click();

				await expect(
					page.getByText('Quote Requested', {exact: true})
				).toBeVisible();
			});
		}
		finally {
			await performLogout(page);
			await performLoginViaApi({page, screenName: 'test'});

			const orders =
				await apiHelpers.headlessCommerceAdminOrder.getOrdersPage();

			if (orders && orders.items) {
				for (const order of orders.items) {
					apiHelpers.data.push({
						id: order.id,
						type: 'order',
					});
				}
			}
		}
	}
);

test(
	'User cannot see expired SKUs',
	{tag: '@LPD-85260'},
	async ({
		apiHelpers,
		commerceAdminProductDetailsSkusPage,
		commerceAdminProductPage,
		page,
		productDetailsPage,
		site,
		widgetPagePage,
	}) => {
		const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
			groupId: site.id,
			title: getRandomString(),
		});

		await apiHelpers.headlessCommerceAdminChannel.postChannel({
			siteGroupId: site.id,
		});

		const catalog =
			await apiHelpers.headlessCommerceAdminCatalog.postCatalog({
				name: 'Catalog',
			});
		const option = await apiHelpers.headlessCommerceAdminCatalog.postOption(
			'select',
			'color',
			'Color',
			1
		);
		const product =
			await apiHelpers.headlessCommerceAdminCatalog.postProduct({
				catalogId: catalog.id,
				name: {en_US: getRandomString()},
				productOptions: [
					{
						fieldType: 'select',
						key: 'color',
						name: {
							en_US: 'Color',
						},
						optionId: option.id,
						priority: 1,
						productOptionValues: [
							{
								key: 'black',
								name: {
									en_US: 'Black',
								},
								priority: 0,
							},
							{
								key: 'white',
								name: {
									en_US: 'White',
								},
								priority: 1,
							},
						],
						skuContributor: true,
					},
				],
			});

		await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

		await widgetPagePage.addPortlet('Product Details');

		await page.goto(`/web/${site.name}/p/${product.name['en_US']}`, {
			waitUntil: 'networkidle',
		});

		await expect(
			await productDetailsPage.optionSelector('Color')
		).toBeVisible();

		await expect(
			productDetailsPage.optionSelectorValues('Color')
		).toHaveText(['Choose an Option']);

		await commerceAdminProductPage.gotoProduct(product.name['en_US']);

		await commerceAdminProductPage.generateSkus();

		await expect(
			page.getByText('Showing 1 to 3 of 3 entries.')
		).toBeVisible();

		await page.goto(`/web/${site.name}/p/${product.name['en_US']}`, {
			waitUntil: 'networkidle',
		});

		await expect(
			productDetailsPage.optionSelectorValues('Color')
		).toHaveText(['Choose an Option', 'Black', 'White']);

		await commerceAdminProductPage.gotoProduct(product.name['en_US']);

		await commerceAdminProductPage.productSkusLink.click();

		await commerceAdminProductDetailsSkusPage
			.skusTableRowLink('BLACK')
			.click();

		await commerceAdminProductDetailsSkusPage.neverExpireCheckbox.uncheck();
		await commerceAdminProductDetailsSkusPage.sidePanelSaveAsDraftButton.click();

		await waitForAlert(commerceAdminProductDetailsSkusPage.sidePanelFrame);

		await page.goto(`/web/${site.name}/p/${product.name['en_US']}`, {
			waitUntil: 'networkidle',
		});

		await expect(
			await productDetailsPage.optionSelector('Color')
		).toBeVisible();

		await expect(
			productDetailsPage.optionSelectorValues('Color')
		).toHaveText(['Choose an Option', 'White']);
	}
);

test(
	'Sales Agent can view product details when the selected account belongs to an authorized account group',
	{tag: ['@COMMERCE-12657', '@LPD-87650']},
	async ({
		accountsPage,
		apiHelpers,
		commerceThemeMiniumCatalogPage,
		editAccountChannelDefaultsPage,
		editAccountPage,
		page,
		productDetailsPage,
	}) => {
		const {channel, site} = await miniumSetUp(apiHelpers);

		const companyId = await page.evaluate(() =>
			Liferay.ThemeDisplay.getCompanyId()
		);

		const uJoint = (
			await apiHelpers.headlessCommerceAdminCatalog.getProducts(
				new URLSearchParams({filter: `name eq 'U-Joint'`})
			)
		).items[0];
		const uJointName = uJoint.name['en_US'];

		let account1;
		let account2;
		let accountGroup;
		let salesAgent;

		await test.step('Create accounts, sales agent and account group', async () => {
			let camResult;

			[account1, account2, camResult, accountGroup] = await Promise.all([
				apiHelpers.headlessAdminUser.postAccount({
					name: `Account ${getRandomString()}`,
					type: 'business',
				}),
				apiHelpers.headlessAdminUser.postAccount({
					name: `Account ${getRandomString()}`,
					type: 'business',
				}),
				createChannelAccountManagerUser(apiHelpers, {
					accountEntryActionIds: [
						'MANAGE_AVAILABLE_ACCOUNTS_VIA_USER_CHANNEL_REL',
					],
					companyId,
					siteId: site.id,
				}),
				apiHelpers.headlessAdminUser.postAccountGroup({
					name: `Account Group ${getRandomString()}`,
				}),
			]);

			salesAgent = camResult.user;

			apiHelpers.data.push({
				id: accountGroup.id,
				type: 'accountGroup',
			});
		});

		await test.step('Restrict U-Joint to the account group', async () => {
			await apiHelpers.headlessAdminUser.assignAccountToAccountGroup(
				account2.externalReferenceCode,
				accountGroup.externalReferenceCode
			);

			await apiHelpers.headlessCommerceAdminCatalog.patchProduct(
				uJoint.productId,
				{
					name: uJoint.name,
					productAccountGroupFilter: true,
					productAccountGroups: [
						{accountGroupId: accountGroup.id, id: 0},
					],
				}
			);
		});

		await test.step('Assign the sales agent as Channel Account Manager for both accounts', async () => {
			for (const account of [account1, account2]) {
				await accountsPage.goto();
				await accountsPage.accountNameLink(account.name).click();
				await editAccountPage.channelDefaultsLink.click();
				await editAccountChannelDefaultsPage.addChannelAccountManager({
					channelName: channel.name,
					userScreenName: salesAgent.alternateName,
				});
			}
		});

		await test.step('Switch user, select account2, and verify product details', async () => {
			await performUserSwitchViaApi(page, salesAgent.alternateName);

			await page.goto(`/web/${site.name}`);

			await commerceThemeMiniumCatalogPage.openAccountSelectorDropdown();

			await commerceThemeMiniumCatalogPage
				.accountSelectorAccount(account2.name)
				.click();

			const productLink =
				commerceThemeMiniumCatalogPage.productLink(uJointName);

			await expect(productLink).toBeVisible();

			await productLink.click();

			await expect(
				await productDetailsPage.nameField(uJointName)
			).toBeVisible();
			await expect(
				await productDetailsPage.skuField('MIN55861')
			).toBeVisible();
			await expect(
				await productDetailsPage.priceField('$ 24.00')
			).toBeVisible();
		});
	}
);

test(
	'Verify the storefront product page reflects the calculated stock quantity',
	{
		tag: [
			'@COMMERCE-6353',
			'@COMMERCE-6362',
			'@COMMERCE-10066',
			'@COMMERCE-11873',
			'@LPD-106599',
			'@LPD-108799',
		],
	},
	async ({
		apiHelpers,
		commerceAdminChannelsPage,
		page,
		productDetailsPage,
		site,
		widgetPagePage,
	}) => {
		const catalog =
			await apiHelpers.headlessCommerceAdminCatalog.postCatalog();

		const channel =
			await apiHelpers.headlessCommerceAdminChannel.postChannel({
				siteGroupId: site.id,
			});

		await commerceAdminChannelsPage.changeCommerceChannelSiteType(
			channel.name,
			'B2B'
		);

		const productConfiguration = {
			allowBackOrder: false,
			displayAvailability: true,
			displayStockQuantity: true,
			maxOrderQuantity: 10000,
			minOrderQuantity: 1,
			minStockQuantity: 0,
			multipleOrderQuantity: 1,
		};

		const product =
			await apiHelpers.headlessCommerceAdminCatalog.postProduct({
				catalogId: catalog.id,
				name: {en_US: 'Product' + getRandomInt()},
				productConfiguration,
				skus: [
					{
						cost: 0,
						price: 10,
						published: true,
						purchasable: true,
						sku: 'Sku' + getRandomInt(),
					},
				],
			});

		const productSkus = await apiHelpers.headlessCommerceAdminCatalog
			.getProduct(product.productId)
			.then((product) => {
				return product.skus;
			});

		const sku = productSkus[0];

		const warehouse =
			await apiHelpers.headlessCommerceAdminInventoryApiHelper.postWarehouses(
				{
					active: true,
					latitude: getRandomInt(),
					longitude: getRandomInt(),
					warehouseItems: [{quantity: 3, sku: sku.sku}],
				}
			);

		await apiHelpers.headlessCommerceAdminInventoryApiHelper.postWarehousesChannels(
			warehouse.id,
			channel.id
		);

		const account = await apiHelpers.headlessAdminUser.postAccount({
			name: getRandomString(),
			type: 'business',
		});

		await apiHelpers.headlessAdminUser.assignUserToAccountByEmailAddress(
			account.id,
			['test@liferay.com']
		);

		const address =
			await apiHelpers.headlessCommerceAdminAccount.postAddress(
				account.id,
				{
					city: 'Test City',
					countryISOCode: 'US',
					defaultBilling: true,
					defaultShipping: true,
					name: 'Test Address',
					regionISOCode: 'CA',
					street1: 'Test Street',
					zip: '12345',
				}
			);

		const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
			groupId: site.id,
			title: getRandomString(),
		});

		await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

		await widgetPagePage.addPortlet('Product Details');

		await test.step('Verify the product page shows the calculated stock', async () => {
			await page.goto(`/web/${site.name}/p/${product.name['en_US']}`);

			await expect(page.getByText('3 in Stock')).toBeVisible();
			await expect(
				productDetailsPage.minimumQuantityPerOrderLabel(1)
			).toBeHidden();
		});

		await test.step('Verify ordering above the available stock is rejected', async () => {
			await productDetailsPage.quantitySelector.fill('4');

			await productDetailsPage.addToCartButton.click();

			await waitForAlert(page, 'The specified quantity is unavailable.', {
				autoClose: false,
				type: 'danger',
			});
		});

		await test.step('Place an order that consumes the available stock', async () => {
			const cart = await apiHelpers.headlessCommerceDeliveryCart.postCart(
				{
					accountId: account.id,
					billingAddressId: address.id,
					cartItems: [{quantity: 3, skuId: Number(sku.id)}],
					shippingAddressId: address.id,
				},
				channel.id
			);

			await apiHelpers.headlessCommerceDeliveryCart.checkoutCart(cart.id);
		});

		await test.step('Verify the product page shows no stock and disables ordering', async () => {
			await page.goto(`/web/${site.name}/p/${product.name['en_US']}`);

			await expect(page.getByText('0 in Stock')).toBeVisible();

			await expect(productDetailsPage.addToCartButton).toBeDisabled();
		});

		const productId = String(product.productId);

		await test.step('Verify allowing back orders enables ordering the product without stock', async () => {
			await apiHelpers.headlessCommerceAdminCatalog.patchProduct(
				productId,
				{
					name: product.name,
					productConfiguration: {
						...productConfiguration,
						allowBackOrder: true,
					},
				}
			);

			await page.goto(`/web/${site.name}/p/${product.name['en_US']}`);

			await expect(productDetailsPage.addToCartButton).toBeEnabled();
		});

		await test.step('Verify a sku that is not purchasable cannot be added to the cart', async () => {
			await apiHelpers.headlessCommerceAdminCatalog.patchSku(sku.id, {
				purchasable: false,
				sku: sku.sku,
			});

			await page.goto(`/web/${site.name}/p/${product.name['en_US']}`);

			await expect(productDetailsPage.addToCartButton).toBeDisabled();

			await apiHelpers.headlessCommerceAdminCatalog.patchSku(sku.id, {
				purchasable: true,
				sku: sku.sku,
			});
		});

		await test.step('Verify only the allowed order quantities are selectable', async () => {
			await apiHelpers.headlessCommerceAdminCatalog.patchProduct(
				productId,
				{
					name: product.name,
					productConfiguration: {
						...productConfiguration,
						allowBackOrder: true,
						allowedOrderQuantities: [1, 4, 5, 7, 11],
					},
				}
			);

			await page.goto(`/web/${site.name}/p/${product.name['en_US']}`);

			await expect(
				productDetailsPage.allowedQuantitiesSelect.locator('option')
			).toHaveText(['1', '4', '5', '7', '11']);
		});

		await test.step('Verify the allowed order quantities outside the minimum, maximum and multiple order quantities are not selectable', async () => {
			await apiHelpers.headlessCommerceAdminCatalog.patchProduct(
				productId,
				{
					name: product.name,
					productConfiguration: {
						...productConfiguration,
						allowBackOrder: true,
						allowedOrderQuantities: [3, 4, 6, 9, 12],
						maxOrderQuantity: 9,
						minOrderQuantity: 4,
						multipleOrderQuantity: 3,
					},
				}
			);

			await page.goto(`/web/${site.name}/p/${product.name['en_US']}`);

			await expect(
				productDetailsPage.allowedQuantitiesSelect.locator('option')
			).toHaveText(['6', '9']);
		});

		await test.step('Verify the selectable quantities start from the minimum order quantity', async () => {
			await apiHelpers.headlessCommerceAdminCatalog.patchProduct(
				productId,
				{
					name: product.name,
					productConfiguration: {
						...productConfiguration,
						allowBackOrder: true,
						allowedOrderQuantities: [],
						minOrderQuantity: 3,
					},
				}
			);

			await page.goto(`/web/${site.name}/p/${product.name['en_US']}`);

			await expect(
				productDetailsPage.minimumQuantityPerOrderLabel(3)
			).toBeVisible();
			await expect(productDetailsPage.quantitySelector).toHaveValue('3');

			await productDetailsPage.quantitySelector.fill('');

			await expect(productDetailsPage.addToCartButton).toBeDisabled();

			await productDetailsPage.quantitySelector.fill('2');

			await expect(
				productDetailsPage.quantitySelectorErrorContainer
			).toBeVisible();
			await expect(
				productDetailsPage.quantitySelectorPopoverMessage(
					'Min quantity per order is 3'
				)
			).toHaveClass(/text-danger/);

			await productDetailsPage.quantitySelector.fill('3');

			await expect(
				productDetailsPage.quantitySelectorErrorContainer
			).toBeHidden();
			await expect(productDetailsPage.addToCartButton).toBeEnabled();
		});

		await test.step('Verify the selectable quantities stop at the maximum order quantity', async () => {
			await apiHelpers.headlessCommerceAdminCatalog.patchProduct(
				productId,
				{
					name: product.name,
					productConfiguration: {
						...productConfiguration,
						allowBackOrder: true,
						allowedOrderQuantities: [],
						maxOrderQuantity: 4,
					},
				}
			);

			await page.goto(`/web/${site.name}/p/${product.name['en_US']}`);

			await productDetailsPage.quantitySelector.fill('4');

			await expect(
				productDetailsPage.quantitySelectorErrorContainer
			).toBeHidden();

			await productDetailsPage.quantitySelector.fill('5');

			await expect(
				productDetailsPage.quantitySelectorErrorContainer
			).toBeVisible();
			await expect(
				productDetailsPage.quantitySelectorPopoverMessage(
					'Maximum quantity per order is 4.'
				)
			).toHaveClass(/text-danger/);
		});
	}
);

test(
	'The Request Quote fragment on a product display page template follows the SKU price on application flag',
	{tag: ['@COMMERCE-11324', '@LPD-106723']},
	async ({
		apiHelpers,
		displayPageTemplatesPage,
		page,
		pageEditorPage,
		productDetailsPage,
	}) => {
		test.setTimeout(300000);

		const {catalog, site} = await miniumSetUp(apiHelpers);

		const {buyerUser} = await createAccountWithBuyerUser(
			apiHelpers,
			site.id,
			{accountName: `Commerce Account ${site.name}`}
		);

		await deployProductFragmentsOnDefaultDPT(apiHelpers, {
			displayPageTemplatesPage,
			fragmentNames: ['Request Quote', 'Price'],
			pageEditorPage,
			site,
		});

		const basePriceListId = (
			await apiHelpers.headlessCommerceAdminPricing.getBasePriceListId(
				catalog.id
			)
		).items[0].id;

		const priceEntries =
			await apiHelpers.headlessCommerceAdminPricing.getPriceListEntries(
				basePriceListId
			);

		const uJoint =
			await apiHelpers.headlessCommerceAdminCatalog.getProductByName(
				'U-Joint',
				{catalogId: catalog.id, nestedFields: 'skus'}
			);

		await apiHelpers.headlessCommerceAdminPricing.patchPriceEntry(
			priceEntries.items.find(
				(entry: {skuId: number}) => entry.skuId === uJoint.skus[0].id
			).priceEntryId,
			{priceOnApplication: true}
		);

		const coolerLine =
			await apiHelpers.headlessCommerceAdminCatalog.getProductByName(
				'Transmission Cooler Line Assembly',
				{catalogId: catalog.id, nestedFields: 'skus'}
			);

		const coolerLinePrice = priceEntries.items.find(
			(entry: {skuId: number}) => entry.skuId === coolerLine.skus[0].id
		).price;

		await performUserSwitch(page, buyerUser.alternateName);

		await test.step('A SKU priced on application offers the quote instead of a price', async () => {
			await page.goto(
				`/web${site.friendlyUrlPath}/p/${uJoint.urls['en_US']}`,
				{waitUntil: 'networkidle'}
			);

			await expect(
				productDetailsPage.requestQuoteFragmentButton
			).toBeVisible();
			await expect(
				productDetailsPage.priceFragmentPriceOnApplicationLabel
			).toBeVisible();
		});

		await test.step('A fully priced SKU shows its list price and no quote button', async () => {
			await page.goto(
				`/web${site.friendlyUrlPath}/p/${coolerLine.urls['en_US']}`
			);

			await expect(productDetailsPage.priceFragmentListPrice).toHaveText(
				`$ ${coolerLinePrice.toFixed(2)}`
			);
			await expect(productDetailsPage.requestQuoteFragment).toHaveCount(
				0
			);
		});
	}
);

test(
	'The Product Details widget shows a grouped product with its entries, prices, stock and subscription',
	{
		tag: [
			'@COMMERCE-5312',
			'@COMMERCE-9676',
			'@COMMERCE-9678',
			'@LPD-108799',
		],
	},
	async ({
		apiHelpers,
		commerceAdminChannelsPage,
		page,
		productDetailsPage,
		site,
	}) => {
		const channel = await miniCartCheckoutSetUp(
			apiHelpers,
			commerceAdminChannelsPage,
			page,
			site
		);

		const {
			catalog,
			description,
			entryProducts,
			groupedProduct,
			materialSpecification,
			shortDescription,
			sku,
			warrantySpecification,
		} =
			await test.step('Create a grouped product with three entries, images, specifications and subscriptions', async () => {
				const catalog =
					await apiHelpers.headlessCommerceAdminCatalog.postCatalog({
						name: getRandomString(),
					});

				const materialSpecification =
					await apiHelpers.headlessCommerceAdminCatalog.postSpecification(
						true,
						0,
						`Material${getRandomInt()}`
					);
				const warrantySpecification =
					await apiHelpers.headlessCommerceAdminCatalog.postSpecification(
						true,
						0,
						`Warranty${getRandomInt()}`
					);

				const description = getRandomString();
				const shortDescription = getRandomString();
				const sku = `SKU-${getRandomInt()}`;

				const imageBuffer = readFileSync(
					path.join(__dirname, 'dependencies', 'liferay.png')
				);

				const {entryProducts, groupedProduct} =
					await createGroupedProduct(apiHelpers, {
						catalogId: catalog.id,
						description: {en_US: description},
						images: ['Black', 'Blue'].map((title) => ({
							attachment: imageBuffer.toString('base64'),
							title: {en_US: title},
						})),
						productConfiguration: {
							allowBackOrder: true,
							displayAvailability: true,
							displayStockQuantity: true,
							minOrderQuantity: 4,
						},
						productSpecifications: [
							{
								specificationKey: materialSpecification.key,
								value: {en_US: 'Iron'},
							},
							{
								specificationKey: warrantySpecification.key,
								value: {en_US: '6 Months'},
							},
						],
						shortDescription: {en_US: shortDescription},
						skus: [
							{
								cost: 0,
								gtin: 'GTIN1',
								manufacturerPartNumber: 'MPN1',
								price: 0,
								published: true,
								purchasable: true,
								sku,
							},
						],
						subscriptionConfiguration: {
							deliverySubscriptionEnable: true,
							deliverySubscriptionLength: 10,
							deliverySubscriptionType: 'monthly',
							deliverySubscriptionTypeSettings: {
								deliveryMonthDay: 15,
								deliveryMonthlyMode: 1,
							},
							enable: true,
							length: 10,
							subscriptionType: 'monthly',
							subscriptionTypeSettings: {
								monthDay: 15,
								monthlyMode: 1,
							},
						},
					});

				return {
					catalog,
					description,
					entryProducts,
					groupedProduct,
					materialSpecification,
					shortDescription,
					sku,
					warrantySpecification,
				};
			});

		await test.step('Add prices, a discount and stock to the grouped product', async () => {
			const basePriceList =
				await apiHelpers.headlessCommerceAdminPricing.getBasePriceListId(
					catalog.id
				);

			await apiHelpers.headlessCommerceAdminPricing.postPriceEntry({
				price: 55,
				priceListId: basePriceList.items[0].id,
				skuId: groupedProduct.skus[0].id,
			});

			const basePromoPriceList =
				await apiHelpers.headlessCommerceAdminPricing.getBasePromoPriceListId(
					catalog.id
				);

			await apiHelpers.headlessCommerceAdminPricing.postPriceEntry({
				price: 50,
				priceListId: basePromoPriceList.items[0].id,
				skuId: groupedProduct.skus[0].id,
			});

			await apiHelpers.headlessCommerceAdminPricing.postDiscount({
				discountProducts: [{productId: groupedProduct.productId}],
				percentageLevel1: 20,
				usePercentage: true,
			});

			const warehouse =
				await apiHelpers.headlessCommerceAdminInventoryApiHelper.postWarehouses(
					{active: true, latitude: 40, longitude: -74}
				);

			await apiHelpers.headlessCommerceAdminInventoryApiHelper.postWarehousesChannels(
				warehouse.id,
				channel.id
			);
			await apiHelpers.headlessCommerceAdminInventoryApiHelper.postWarehousesWarehouseItems(
				warehouse.id,
				{quantity: 60, sku}
			);
		});

		await test.step('Open the grouped product as a buyer', async () => {
			const {buyerUser} = await createAccountWithBuyerUser(
				apiHelpers,
				site.id
			);

			await performUserSwitch(page, buyerUser.alternateName);

			await page.goto(`/web/${site.name}/p/${groupedProduct.name.en_US}`);
		});

		await test.step('Check the product information', async () => {
			await expect(
				page.getByRole('heading', {name: groupedProduct.name.en_US})
			).toBeVisible();
			await expect(await productDetailsPage.skuField(sku)).toBeVisible();
			await expect(
				await productDetailsPage.mpnField('MPN1')
			).toBeVisible();
			await expect(
				await productDetailsPage.gtinField('GTIN1')
			).toBeVisible();
			await expect(
				await productDetailsPage.shortDescriptionField(shortDescription)
			).toBeVisible();
			await expect(
				await productDetailsPage.fullDescriptionField(description)
			).toBeVisible();
		});

		await test.step('Check the grouped entries', async () => {
			for (const entryProduct of entryProducts) {
				await expect(
					productDetailsPage.groupedProductsContainer.getByText(
						entryProduct.name.en_US,
						{
							exact: true,
						}
					)
				).toBeVisible();
				await expect(
					productDetailsPage.groupedProductsContainer.getByText(
						`${entryProduct.name.en_US} Short Description`,
						{exact: true}
					)
				).toBeVisible();
			}

			await expect(
				productDetailsPage.groupedProductsContainer.getByRole('img')
			).toHaveCount(entryProducts.length);
		});

		await test.step('Check the availability, the prices and the subscriptions', async () => {
			await expect(productDetailsPage.availabilityLabel).toHaveText(
				'Available'
			);
			await expect(productDetailsPage.inStockQuantity).toContainText(
				'60 in Stock'
			);
			await expect(
				page.getByText('Payment Subscription (Every 10 Months)')
			).toBeVisible();
			await expect(
				page.getByText('Delivery Subscription (Every 10 Months)')
			).toBeVisible();
			await expect(
				await productDetailsPage.priceField('$ 55.00')
			).toHaveClass(/price-value-inactive/);
			await expect(
				await productDetailsPage.promoPriceField('$ 50.00')
			).toHaveClass(/price-value-promo price-value-inactive/);
			await expect(
				await productDetailsPage.priceField(
					'–20%',
					productDetailsPage.priceContainer
				)
			).toBeVisible();
			await expect(
				await productDetailsPage.priceField(
					'$ 40.00',
					productDetailsPage.priceContainer
				)
			).toBeVisible();
			await expect(
				productDetailsPage.minimumQuantityPerOrderLabel(4)
			).toBeVisible();
		});

		await test.step('Check the images and the specifications', async () => {
			for (const imageTitle of ['Black', 'Blue']) {
				await expect(
					page
						.getByRole('img', {exact: true, name: imageTitle})
						.first()
				).toBeVisible();
			}

			await page.getByRole('tab', {name: 'Specifications'}).click();

			const tabPanel = page.getByRole('tabpanel');

			await expect(tabPanel).toContainText(
				materialSpecification.title.en_US
			);
			await expect(tabPanel).toContainText('Iron');
			await expect(tabPanel).toContainText(
				warrantySpecification.title.en_US
			);
			await expect(tabPanel).toContainText('6 Months');
		});

		await test.step('Check that a grouped entry without description, specifications and attachments shows none of their tabs', async () => {
			await page.goto(
				`/web/${site.name}/p/${entryProducts[0].name.en_US}`
			);

			await expect(
				page.getByRole('heading', {name: entryProducts[0].name.en_US})
			).toBeVisible();
			await expect(page.getByRole('tablist')).toBeAttached();

			for (const tabName of [
				'Full Description',
				'Specifications',
				'Attachments',
			]) {
				await expect(
					page.getByRole('tab', {name: tabName})
				).toHaveCount(0);
			}
		});
	}
);

test(
	'The Product Details widget shows only the enabled payment subscription of the selected SKU',
	{tag: ['@COMMERCE-9743', '@LPD-108799']},
	async ({apiHelpers, page, site, widgetPagePage}) => {
		await apiHelpers.headlessCommerceAdminChannel.postChannel({
			siteGroupId: site.id,
		});

		const catalog =
			await apiHelpers.headlessCommerceAdminCatalog.postCatalog();

		const productOptions = await buildProductOptions(apiHelpers, [
			{
				fieldType: 'select',
				name: 'Package Quantity',
				skuContributor: true,
				values: [
					{key: 'six', name: '6'},
					{key: 'twelve', name: '12'},
				],
			},
		]);

		const productName = getRandomString();

		await apiHelpers.headlessCommerceAdminCatalog.postProduct({
			catalogId: catalog.id,
			name: {en_US: productName},
			productOptions,
			skus: ['six', 'twelve'].map((value) => ({
				cost: 0,
				price: 10,
				published: true,
				purchasable: true,
				sku: `SKU-${value}-${getRandomInt()}`,
				skuOptions: [{key: productOptions[0].key, value}],
			})),
			subscriptionConfiguration: {
				deliverySubscriptionEnable: false,
				enable: true,
				length: 1,
				subscriptionType: 'daily',
			},
		});

		const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
			groupId: site.id,
			title: getRandomString(),
		});

		await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

		await widgetPagePage.addPortlet('Product Details');

		await page.goto(`/web/${site.name}/p/${productName}`);

		await page.getByLabel('Package Quantity').selectOption('12');

		await expect(
			page.getByText('Payment Subscription (Every 1 Day)')
		).toBeVisible();
		await expect(page.getByText('Delivery Subscription')).toBeHidden();
	}
);

test(
	'The Product Details widget shows the nearest incoming quantity of the selected SKU',
	{tag: ['@COMMERCE-9673', '@COMMERCE-9674', '@LPD-108799']},
	async ({apiHelpers, page, productDetailsPage, site, widgetPagePage}) => {
		const {product1, product2, sku1} =
			await test.step('Create a single SKU product and a multiple SKUs product with an option', async () => {
				await apiHelpers.headlessCommerceAdminChannel.postChannel({
					siteGroupId: site.id,
				});

				const catalog =
					await apiHelpers.headlessCommerceAdminCatalog.postCatalog();

				const product1 =
					await apiHelpers.headlessCommerceAdminCatalog.postProduct({
						catalogId: catalog.id,
						name: {en_US: getRandomString()},
						skus: [
							{
								cost: 0,
								price: 10,
								published: true,
								purchasable: true,
								sku: `SKU-${getRandomInt()}`,
							},
						],
					});

				const productOptions = await buildProductOptions(apiHelpers, [
					{
						fieldType: 'select',
						name: 'Size',
						skuContributor: true,
						values: [
							{key: 'value1', name: 'Value 1'},
							{key: 'value2', name: 'Value 2'},
						],
					},
				]);

				const sku1 = `SKU-${getRandomInt()}`;

				const product2 =
					await apiHelpers.headlessCommerceAdminCatalog.postProduct({
						catalogId: catalog.id,
						name: {en_US: getRandomString()},
						productOptions,
						skus: [
							{
								cost: 0,
								price: 10,
								published: true,
								purchasable: true,
								sku: sku1,
								skuOptions: [
									{
										key: productOptions[0].key,
										value: 'value1',
									},
								],
							},
							{
								cost: 0,
								price: 10,
								published: true,
								purchasable: true,
								sku: `SKU-${getRandomInt()}`,
								skuOptions: [
									{
										key: productOptions[0].key,
										value: 'value2',
									},
								],
							},
						],
					});

				return {product1, product2, sku1};
			});

		const incomingDate1Label =
			await test.step('Add incoming quantities on a near date and on a far date', async () => {
				const warehouse =
					await apiHelpers.headlessCommerceAdminInventoryApiHelper.postWarehouses(
						{
							active: true,
							latitude: 40,
							longitude: -74,
							warehouseItems: [
								{quantity: 0, sku: product1.skus[0].sku},
								{quantity: 0, sku: sku1},
							],
						}
					);

				const incomingDate1 = new Date();

				incomingDate1.setDate(incomingDate1.getDate() + 10);

				const incomingDate2 = new Date(incomingDate1);

				incomingDate2.setDate(incomingDate2.getDate() + 10);

				await apiHelpers.headlessCommerceAdminInventoryApiHelper.postReplenishmentItem(
					warehouse.id,
					product1.skus[0].sku,
					{availabilityDate: incomingDate1.toISOString(), quantity: 1}
				);
				await apiHelpers.headlessCommerceAdminInventoryApiHelper.postReplenishmentItem(
					warehouse.id,
					sku1,
					{availabilityDate: incomingDate2.toISOString(), quantity: 2}
				);
				await apiHelpers.headlessCommerceAdminInventoryApiHelper.postReplenishmentItem(
					warehouse.id,
					sku1,
					{availabilityDate: incomingDate1.toISOString(), quantity: 4}
				);

				return new Intl.DateTimeFormat('en-US', {
					dateStyle: 'short',
					timeZone: 'UTC',
				}).format(incomingDate1);
			});

		await test.step('Add the Product Details widget to a page', async () => {
			const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
				groupId: site.id,
				title: getRandomString(),
			});

			await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

			await widgetPagePage.addPortlet('Product Details');
		});

		await test.step('The single SKU product shows its incoming quantity', async () => {
			await page.goto(`/web/${site.name}/p/${product1.name.en_US}`);

			await expect(productDetailsPage.incomingQuantityLabel).toHaveText(
				`Incoming Date/Quantity: ${incomingDate1Label} - 1 Items`
			);
		});

		await test.step('The multiple SKUs product shows the nearest incoming quantity of the selected SKU', async () => {
			await page.goto(`/web/${site.name}/p/${product2.name.en_US}`);

			const optionSelector = productDetailsPage.optionSelector('Size');

			await optionSelector.selectOption('Value 1');

			await expect(productDetailsPage.incomingQuantityLabel).toHaveText(
				`Incoming Date/Quantity: ${incomingDate1Label} - 4 Items`
			);

			await optionSelector.selectOption('Value 2');

			await expect(productDetailsPage.incomingQuantityLabel).toHaveText(
				''
			);
		});
	}
);

test(
	'The Product Details gallery serves adaptive media images, follows the selected option and hides the images excluded from the gallery',
	{
		tag: [
			'@COMMERCE-12118',
			'@COMMERCE-12627',
			'@COMMERCE-12773',
			'@LPD-108799',
		],
	},
	async ({apiHelpers, page, productDetailsPage, site, widgetPagePage}) => {
		await apiHelpers.headlessCommerceAdminChannel.postChannel({
			siteGroupId: site.id,
		});

		const productWithExcludedImageName = await postProductWithOptionImages(
			apiHelpers,
			false
		);
		const productName = await postProductWithOptionImages(apiHelpers, true);

		const layout = await apiHelpers.jsonWebServicesLayout.addLayout({
			groupId: site.id,
			title: getRandomString(),
		});

		await page.goto(`/web${site.friendlyUrlPath}${layout.friendlyURL}`);

		await widgetPagePage.addPortlet('Product Details');

		const assertMainImageFollowsOption = async (
			expectedImages: [string, string][]
		) => {
			const optionSelector =
				productDetailsPage.optionSelector('Package Quantity');

			for (const [optionValue, imageTitle] of expectedImages) {
				await optionSelector.selectOption(optionValue);

				await expect(
					productDetailsPage.galleryMainImage.getByRole('img')
				).toHaveAccessibleName(imageTitle);
			}
		};

		await test.step('The gallery serves adaptive media images and leaves out the image excluded from the gallery', async () => {
			await page.goto(
				`/web/${site.name}/p/${productWithExcludedImageName}`
			);

			await expect(
				productDetailsPage.galleryMainImage.locator('source').first()
			).toHaveAttribute('srcset', /^\/o\/adaptive-media\/image\//);

			const thumbnailImages =
				productDetailsPage.galleryThumbnails.getByRole('img');

			await expect(thumbnailImages).toHaveCount(2);
			await expect(
				thumbnailImages.and(page.getByRole('img', {name: 'White'}))
			).toBeVisible();
			await expect(
				thumbnailImages.and(page.getByRole('img', {name: 'Blue'}))
			).toBeVisible();
		});

		await test.step('The main image of an option value without a gallery image falls back to the first gallery image', async () => {
			await assertMainImageFollowsOption([
				['12', 'White'],
				['24', 'Blue'],
				['6', 'White'],
			]);
		});

		await test.step('The main image follows the selected option when every image is in the gallery', async () => {
			await page.goto(`/web/${site.name}/p/${productName}`);

			await expect(
				productDetailsPage.galleryThumbnails.getByRole('img')
			).toHaveCount(3);

			await assertMainImageFollowsOption([
				['12', 'White'],
				['24', 'Blue'],
				['6', 'Black'],
			]);
		});
	}
);

test(
	'The Image Gallery fragment follows the option selected in the Option Selector fragment',
	{tag: ['@COMMERCE-12118', '@LPD-108799']},
	async ({
		apiHelpers,
		displayPageTemplatesPage,
		page,
		pageEditorPage,
		productDetailsPage,
		site,
	}) => {
		await apiHelpers.headlessCommerceAdminChannel.postChannel({
			siteGroupId: site.id,
		});

		const productName = await postProductWithOptionImages(apiHelpers, true);

		await deployProductFragmentsOnDefaultDPT(apiHelpers, {
			displayPageTemplatesPage,
			fragmentNames: ['Image Gallery', 'Option Selector'],
			pageEditorPage,
			site,
		});

		await page.goto(`/web/${site.name}/p/${productName}`);

		const optionSelector =
			productDetailsPage.optionSelector('Package Quantity');

		for (const [optionValue, imageTitle] of [
			['12', 'White'],
			['24', 'Blue'],
			['6', 'Black'],
		]) {
			await optionSelector.selectOption(optionValue);

			await expect(
				productDetailsPage.galleryMainImage.getByRole('img')
			).toHaveAccessibleName(imageTitle);
		}
	}
);

test(
	'The Product Details widget renders the product with the selected widget template',
	{tag: ['@COMMERCE-6659', '@LPD-108799']},
	async ({apiHelpers, page, site, templatesPage}) => {
		await apiHelpers.headlessCommerceAdminChannel.postChannel({
			siteGroupId: site.id,
		});

		const catalog =
			await apiHelpers.headlessCommerceAdminCatalog.postCatalog();

		const product =
			await apiHelpers.headlessCommerceAdminCatalog.postProduct({
				catalogId: catalog.id,
				name: {en_US: getRandomString()},
			});

		await templatesPage.gotoWidgetTemplates(site.friendlyUrlPath);

		const productDetailsWidgetTemplateName = getRandomString();

		await templatesPage.createWidgetTemplate(
			productDetailsWidgetTemplateName,
			'Product Details Template'
		);
		await templatesPage.editTemplate(productDetailsWidgetTemplateName);
		await templatesPage.importInformationTemplate(
			__dirname,
			'product_details_template.ftl'
		);

		const productDetailsWidgetTemplateKey =
			await templatesPage.getTemplateKey();

		await templatesPage.saveTemplate(productDetailsWidgetTemplateName);

		await apiHelpers.headlessDelivery.createSitePage({
			pageDefinition: getPageDefinition([
				getWidgetDefinition({
					id: getRandomString(),
					widgetConfig: {
						displayStyle: `ddmTemplate_${productDetailsWidgetTemplateKey}`,
						displayStyleGroupId: String(site.id),
						selectionStyle: 'adt',
					},
					widgetName:
						'com_liferay_commerce_product_content_web_internal_portlet_CPContentPortlet',
				}),
			]),
			siteId: site.id,
			title: getRandomString(),
		});

		await page.goto(`/web/${site.name}/p/${product.name.en_US}`);

		await expect(
			page.getByText(`Product Details ${product.name.en_US}`)
		).toBeVisible();
		await expect(
			page.getByRole('heading', {name: product.name.en_US})
		).toBeHidden();
	}
);

test(
	'The Availability fragment of a multiple SKUs product does not inherit the label of the product rendered before it',
	{tag: ['@COMMERCE-11553', '@LPD-108799']},
	async ({
		apiHelpers,
		displayPageTemplatesPage,
		page,
		pageEditorPage,
		productDetailsPage,
		site,
	}) => {
		const {product1, product2} =
			await test.step('Create a product without stock and a multiple SKUs product without a SKU for the default option value', async () => {
				await apiHelpers.headlessCommerceAdminChannel.postChannel({
					siteGroupId: site.id,
				});

				const catalog =
					await apiHelpers.headlessCommerceAdminCatalog.postCatalog();

				const productConfiguration = {
					allowBackOrder: false,
					displayAvailability: true,
				};

				const product1 =
					await apiHelpers.headlessCommerceAdminCatalog.postProduct({
						catalogId: catalog.id,
						name: {en_US: getRandomString()},
						productConfiguration,
					});

				const productOptions = await buildProductOptions(apiHelpers, [
					{
						fieldType: 'select',
						name: 'Size',
						skuContributor: true,
						values: [
							{key: 'value1', name: 'Value 1'},
							{key: 'value2', name: 'Value 2'},
						],
					},
				]);

				const product2 =
					await apiHelpers.headlessCommerceAdminCatalog.postProduct({
						catalogId: catalog.id,
						name: {en_US: getRandomString()},
						productConfiguration,
						productOptions,
						skus: [
							{
								cost: 0,
								price: 10,
								published: true,
								purchasable: true,
								sku: `SKU-${getRandomInt()}`,
								skuOptions: [
									{
										key: productOptions[0].key,
										value: 'value2',
									},
								],
							},
						],
					});

				return {product1, product2};
			});

		await test.step('Relate the multiple SKUs product to the product without stock', async () => {
			await apiHelpers.headlessCommerceAdminCatalog.postProductRelatedProduct(
				product1.productId,
				{productId: product2.productId}
			);
		});

		await test.step('Add the Availability fragment and a collection of related products with the Availability fragment to the default product display page template', async () => {
			await deployProductFragmentsOnDefaultDPT(apiHelpers, {
				displayPageTemplatesPage,
				fragmentNames: ['Availability'],
				onFragmentsAdded: async () => {
					await pageEditorPage.addFragment(
						'Content Display',
						'Collection Display'
					);

					await pageEditorPage.selectFragment(
						await pageEditorPage.getFragmentId('Collection Display')
					);

					await pageEditorPage.chooseCollectionDisplayCollection(
						'Related Items Collection Providers',
						'Cross-Sell'
					);

					await pageEditorPage.waitForChangesSaved();

					await pageEditorPage.addFragment(
						'Product',
						'Availability',
						page
							.locator('.page-editor__collection-item.empty')
							.first()
					);
				},
				pageEditorPage,
				site,
			});
		});

		await test.step('The related multiple SKUs product does not show the availability label of the product without stock', async () => {
			await page.goto(`/web/${site.name}/p/${product1.name.en_US}`);

			await expect(
				productDetailsPage.availabilityLabel.first()
			).toHaveText('Unavailable');

			const relatedProductAvailabilityLabel = page
				.locator('.lfr-layout-structure-item-collection')
				.locator(productDetailsPage.availabilityLabel);

			await expect(relatedProductAvailabilityLabel).toHaveText('');
			await expect(relatedProductAvailabilityLabel).toBeHidden();
		});
	}
);
