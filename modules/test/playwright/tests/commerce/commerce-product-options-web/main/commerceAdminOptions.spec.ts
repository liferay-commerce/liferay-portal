/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

// @ts-ignore

import {expect, mergeTests} from '@playwright/test';

import {commercePagesTest} from '../../../../fixtures/commercePagesTest';
import {dataApiHelpersTest} from '../../../../fixtures/dataApiHelpersTest';
import {loginTest} from '../../../../fixtures/loginTest';
import {clickAndExpectToBeVisible} from '../../../../utils/clickAndExpectToBeVisible';
import getRandomString from '../../../../utils/getRandomString';
import {waitForAlert} from '../../../../utils/waitForAlert';
import {miniumSetUp} from '../../utils/commerce';

export const test = mergeTests(
	commercePagesTest,
	dataApiHelpersTest,
	loginTest()
);

test('LPD-26249 Configure options and Product options', async ({
	apiHelpers,
	commerceAdminProductDetailsPage,
	commerceAdminProductDetailsProductOptionsPage,
	commerceAdminProductPage,
	page,
}) => {
	await page.goto('/');

	const option1 = await apiHelpers.headlessCommerceAdminCatalog.postOption(
		'select',
		'color',
		'Color',
		1
	);

	const option2 = await apiHelpers.headlessCommerceAdminCatalog.postOption(
		'select',
		'size',
		'Size',
		2
	);

	const catalog = await apiHelpers.headlessCommerceAdminCatalog.postCatalog();

	const product = await apiHelpers.headlessCommerceAdminCatalog.postProduct({
		catalogId: catalog.id,
		name: {en_US: 'Simple T-Shirt'},
		productOptions: [
			{
				fieldType: 'select',
				key: 'color',
				name: {
					en_US: 'Color',
				},
				optionId: option1.id,
				priority: 1,
				productOptionValues: [
					{
						key: 'black',
						name: {
							en_US: 'Black',
						},
						priority: 1,
					},
					{
						key: 'white',
						name: {
							en_US: 'White',
						},
						priority: 2,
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
				priority: 2,
				productOptionValues: [
					{
						key: 'xs',
						name: {
							en_US: 'XS',
						},
						priority: 1,
					},
					{
						key: 'xl',
						name: {
							en_US: 'XL',
						},
						priority: 2,
					},
				],
				skuContributor: true,
			},
		],
	});

	await commerceAdminProductPage.gotoProduct(product.name['en_US']);

	await commerceAdminProductDetailsPage.goToProductOptions();

	await expect(
		(
			await commerceAdminProductDetailsProductOptionsPage.tableRow(
				0,
				option1.name['en_US'],
				true
			)
		).row
	).toBeVisible();
});

test('LPD-45740 Product options can be added from product admins', async ({
	apiHelpers,
	commerceAdminProductDetailsPage,
	commerceAdminProductDetailsProductOptionsPage,
	commerceAdminProductPage,
	page,
}) => {
	await page.goto('/');

	const catalog = await apiHelpers.headlessCommerceAdminCatalog.postCatalog();

	const product = await apiHelpers.headlessCommerceAdminCatalog.postProduct({
		catalogId: catalog.id,
		name: {en_US: 'Simple T-Shirt'},
	});

	await commerceAdminProductPage.gotoProduct(product.name['en_US']);

	await commerceAdminProductDetailsPage.goToProductOptions();

	const optionName = getRandomString();

	await commerceAdminProductDetailsProductOptionsPage.addOptionsSearch.fill(
		optionName
	);

	await commerceAdminProductDetailsProductOptionsPage.createNewOptionsButton.click();

	await waitForAlert(page, 'Success:Option Created');

	await page.reload();

	await expect(
		(
			await commerceAdminProductDetailsProductOptionsPage.tableRow(
				0,
				optionName,
				true
			)
		).row
	).toBeVisible();
});

test(
	'Product options can be deleted from product admins',
	{tag: ['@LPD-45740']},
	async ({
		apiHelpers,
		commerceAdminProductDetailsPage,
		commerceAdminProductDetailsProductOptionsPage,
		commerceAdminProductPage,
		page,
	}) => {
		await page.goto('/');

		const option = await apiHelpers.headlessCommerceAdminCatalog.postOption(
			'select',
			'color',
			'Color',
			1
		);

		const catalog =
			await apiHelpers.headlessCommerceAdminCatalog.postCatalog();

		const product =
			await apiHelpers.headlessCommerceAdminCatalog.postProduct({
				catalogId: catalog.id,
				name: {en_US: 'Simple T-Shirt'},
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
								priority: 1,
							},
							{
								key: 'white',
								name: {
									en_US: 'White',
								},
								priority: 2,
							},
						],
						skuContributor: true,
					},
				],
			});

		await commerceAdminProductPage.gotoProduct(product.name['en_US']);

		await commerceAdminProductDetailsPage.goToProductOptions();

		await expect(
			(
				await commerceAdminProductDetailsProductOptionsPage.tableRow(
					0,
					option.name['en_US'],
					true
				)
			).row
		).toBeVisible();

		await commerceAdminProductDetailsProductOptionsPage
			.optionActionsButton(option.name['en_US'])
			.click();

		await commerceAdminProductDetailsProductOptionsPage.deleteMenuItem.click();

		await waitForAlert(page);
	}
);

test(
	'Product option can be deleted after generating all its SKUs',
	{tag: ['@LPD-120181']},
	async ({
		apiHelpers,
		commerceAdminProductDetailsPage,
		commerceAdminProductDetailsProductOptionsPage,
		commerceAdminProductPage,
		page,
	}) => {
		await page.goto('/');

		// Create a Minium site and add a SKU contributor option to a product

		const {catalog} = await miniumSetUp(apiHelpers);

		const option =
			await apiHelpers.headlessCommerceAdminCatalog.postOption();

		const optionName = option.name['en_US'];

		const valueNames = [getRandomString(), getRandomString()];

		const product =
			await apiHelpers.headlessCommerceAdminCatalog.getProductByName(
				'ABS Sensor',
				{catalogId: catalog.id}
			);

		await apiHelpers.headlessCommerceAdminCatalog.patchProduct(
			product.productId,
			{
				name: product.name,
				productOptions: [
					{
						fieldType: 'select',
						key: option.key,
						name: {en_US: optionName},
						optionId: option.id,
						productOptionValues: valueNames.map((name, index) => ({
							key: name.toLowerCase(),
							name: {en_US: name},
							priority: index + 1,
						})),
						required: true,
						skuContributor: true,
					},
				],
			}
		);

		// Generate all SKU combinations

		await commerceAdminProductPage.gotoProduct('ABS Sensor');

		await commerceAdminProductPage.generateSkus();

		for (const valueName of valueNames) {
			const skuRow = commerceAdminProductPage.productsTableRow(valueName);

			await expect(skuRow).toBeVisible();
			await expect(skuRow).toContainText('Approved');
		}

		// Delete the option

		await commerceAdminProductDetailsPage.goToProductOptions();

		await clickAndExpectToBeVisible({
			autoClick: true,
			target: commerceAdminProductDetailsProductOptionsPage.deleteMenuItem,
			trigger:
				commerceAdminProductDetailsProductOptionsPage.optionActionsButton(
					optionName
				),
		});

		await waitForAlert(page);

		await expect(
			commerceAdminProductDetailsProductOptionsPage.optionLink(optionName)
		).toHaveCount(0);

		// Check that the products are still listed, sorted by name

		await commerceAdminProductPage.sortProductsByName();

		await expect(
			commerceAdminProductPage.paginationText(
				'Showing 1 to 20 of 50 entries.'
			)
		).toBeVisible();

		for (const productName of ['ABS Sensor', 'Calipers', 'Hoses']) {
			await expect(
				commerceAdminProductPage.productsTableRowLink(productName)
			).toBeVisible();
		}

		// Check that the generated SKUs are inactive

		await commerceAdminProductPage.productSkusLink.click();

		for (const valueName of valueNames) {
			await expect(async () => {
				await commerceAdminProductPage.managementToolbarSearchInput.fill(
					valueName,
					{timeout: 5000}
				);
				await commerceAdminProductPage.managementToolbarSearchInput.press(
					'Enter',
					{timeout: 5000}
				);

				await expect(
					commerceAdminProductPage.productsTableRowWithStatus(
						valueName.toUpperCase(),
						'Inactive'
					)
				).toBeVisible({timeout: 5000});
			}).toPass();
		}
	}
);
