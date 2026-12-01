/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.resource.v1_0.test;

import com.liferay.account.constants.AccountConstants;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CProduct;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.model.CommerceChannelRel;
import com.liferay.commerce.product.service.CommerceCatalogLocalService;
import com.liferay.commerce.product.service.CommerceChannelRelLocalService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.product.type.simple.constants.SimpleCPTypeConstants;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.headless.batch.engine.client.dto.v1_0.ImportTask;
import com.liferay.headless.commerce.admin.catalog.client.dto.v1_0.ProductChannel;
import com.liferay.headless.commerce.admin.catalog.client.http.HttpInvoker;
import com.liferay.headless.commerce.admin.catalog.client.pagination.Page;
import com.liferay.headless.commerce.admin.catalog.client.pagination.Pagination;
import com.liferay.headless.commerce.admin.catalog.client.resource.v1_0.ProductChannelResource;
import com.liferay.petra.function.UnsafeRunnable;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.search.BaseIndexerPostProcessor;
import com.liferay.portal.kernel.search.Document;
import com.liferay.portal.kernel.search.IndexerPostProcessor;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.util.FeatureFlagTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.test.rule.FeatureFlag;
import com.liferay.portal.test.rule.Inject;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Fabio Monaco
 */
@FeatureFlag("LPD-112683")
@RunWith(Arquillian.class)
public class ProductChannelResourceTest
	extends BaseProductChannelResourceTestCase {

	@Before
	@Override
	public void setUp() throws Exception {
		super.setUp();

		_serviceContext = ServiceContextTestUtil.getServiceContext(
			testCompany.getCompanyId(), testGroup.getGroupId(),
			TestPropsValues.getUserId());

		_commerceCatalog = _commerceCatalogLocalService.addCommerceCatalog(
			RandomTestUtil.randomString(),
			AccountConstants.ACCOUNT_ENTRY_ID_DEFAULT,
			RandomTestUtil.randomString(), "USD", "en_US", false,
			_serviceContext);

		_cpDefinition = _addCPDefinition();
	}

	@Override
	@Test
	public void testDeleteProductChannel() throws Exception {
		super.testDeleteProductChannel();

		_testDeleteProductChannelWithCommerceCatalog();
		_testDeleteProductChannelWithFeatureFlagDisabled();
		_testDeleteProductChannelWithoutUpdatePermission();
	}

	@Override
	@Test
	public void testDeleteProductChannelBatch() throws Exception {
		super.testDeleteProductChannelBatch();

		_testDeleteProductChannelBatchWithFeatureFlagDisabled();
		_testDeleteProductChannelBatchWithProduct();
	}

	@Override
	@Test
	public void testPostProductIdProductChannel() throws Exception {
		super.testPostProductIdProductChannel();

		_testPostProductIdProductChannelBatch();
		_testPostProductIdProductChannelWithExistingProductChannel();
		_testPostProductIdProductChannelWithIndexerPostProcessor();
		_testPostProductIdProductChannelWithNonexistentChannel();
	}

	@Override
	protected String[] getAdditionalAssertFieldNames() {
		return new String[] {"channelId", "externalReferenceCode", "name"};
	}

	@Override
	protected ProductChannel randomProductChannel() throws Exception {
		CommerceChannel commerceChannel = CommerceTestUtil.addCommerceChannel(
			testGroup.getGroupId(), "USD");

		return new ProductChannel() {
			{
				channelId = commerceChannel.getCommerceChannelId();
				externalReferenceCode =
					commerceChannel.getExternalReferenceCode();
				name = commerceChannel.getName();
			}
		};
	}

	@Override
	protected ProductChannel testDeleteProductChannel_addProductChannel()
		throws Exception {

		return _addProductChannel(randomProductChannel());
	}

	@Override
	protected ProductChannel
			testGetProductByExternalReferenceCodeProductChannelsPage_addProductChannel(
				String externalReferenceCode, ProductChannel productChannel)
		throws Exception {

		return _addProductChannel(productChannel);
	}

	@Override
	protected String
			testGetProductByExternalReferenceCodeProductChannelsPage_getExternalReferenceCode()
		throws Exception {

		CProduct cProduct = _cpDefinition.getCProduct();

		return cProduct.getExternalReferenceCode();
	}

	@Override
	protected ProductChannel testGetProductChannel_addProductChannel()
		throws Exception {

		return _addProductChannel(randomProductChannel());
	}

	@Override
	protected ProductChannel
			testGetProductIdProductChannelsPage_addProductChannel(
				Long id, ProductChannel productChannel)
		throws Exception {

		return _addProductChannel(productChannel);
	}

	@Override
	protected Long testGetProductIdProductChannelsPage_getId()
		throws Exception {

		return _cpDefinition.getCProductId();
	}

	@Override
	protected ProductChannel testGraphQLDeleteProductChannel_addProductChannel()
		throws Exception {

		return _addProductChannel(randomProductChannel());
	}

	@Override
	protected ProductChannel testGraphQLGetProductChannel_addProductChannel()
		throws Exception {

		return _addProductChannel(randomProductChannel());
	}

	@Override
	protected ProductChannel
			testPostProductByExternalReferenceCodeProductChannel_addProductChannel(
				ProductChannel productChannel)
		throws Exception {

		CProduct cProduct = _cpDefinition.getCProduct();

		return productChannelResource.
			postProductByExternalReferenceCodeProductChannel(
				cProduct.getExternalReferenceCode(), productChannel);
	}

	@Override
	protected ProductChannel testPostProductIdProductChannel_addProductChannel(
			ProductChannel productChannel)
		throws Exception {

		return productChannelResource.postProductIdProductChannel(
			_cpDefinition.getCProductId(), productChannel);
	}

	private CPDefinition _addCPDefinition() throws Exception {
		return CPTestUtil.addCPDefinitionFromCatalog(
			_commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);
	}

	private ProductChannel _addProductChannel(ProductChannel productChannel)
		throws Exception {

		CommerceChannelRel commerceChannelRel =
			_commerceChannelRelLocalService.addCommerceChannelRel(
				CPDefinition.class.getName(), _cpDefinition.getCPDefinitionId(),
				productChannel.getChannelId(), _serviceContext);

		return productChannelResource.getProductChannel(
			commerceChannelRel.getCommerceChannelRelId());
	}

	private void _assertImportTask(HttpInvoker.HttpResponse httpResponse)
		throws Exception {

		JSONObject jsonObject = waitForFinish(
			"COMPLETED",
			JSONFactoryUtil.createJSONObject(httpResponse.getContent()));

		ImportTask importTask = importTaskResource.getImportTask(
			jsonObject.getLong("id"));

		Assert.assertEquals(
			Arrays.toString(importTask.getFailedItems()), 0,
			importTask.getFailedItems().length);
	}

	private int _getPostProcessedDocumentsCount(
			UnsafeRunnable<Exception> unsafeRunnable)
		throws Exception {

		AtomicInteger postProcessedDocumentsCount = new AtomicInteger();

		Bundle bundle = FrameworkUtil.getBundle(
			ProductChannelResourceTest.class);

		BundleContext bundleContext = bundle.getBundleContext();

		ServiceRegistration<IndexerPostProcessor> serviceRegistration =
			bundleContext.registerService(
				IndexerPostProcessor.class,
				new BaseIndexerPostProcessor() {

					@Override
					public void postProcessDocument(
						Document document, Object object) {

						postProcessedDocumentsCount.incrementAndGet();
					}

				},
				MapUtil.singletonDictionary(
					"indexer.class.name", CPDefinition.class.getName()));

		try {
			unsafeRunnable.run();
		}
		finally {
			serviceRegistration.unregister();
		}

		return postProcessedDocumentsCount.get();
	}

	private ProductChannelResource _getProductChannelResource()
		throws Exception {

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		RoleTestUtil.addResourcePermission(
			role, CommerceCatalog.class.getName(),
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(testCompany.getCompanyId()), ActionKeys.VIEW);
		RoleTestUtil.addResourcePermission(
			role, CommerceChannel.class.getName(),
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(testCompany.getCompanyId()), ActionKeys.UPDATE);

		String password = RandomTestUtil.randomString();

		User user = UserTestUtil.addUser(testCompany, password);

		_roleLocalService.addUserRole(user.getUserId(), role);

		return ProductChannelResource.builder(
		).authentication(
			user.getEmailAddress(), password
		).endpoint(
			testCompany.getVirtualHostname(),
			PortalUtil.getPortalServerPort(false), "http"
		).locale(
			LocaleUtil.getDefault()
		).build();
	}

	private void _testDeleteProductChannelBatchWithFeatureFlagDisabled()
		throws Exception {

		ProductChannel productChannel = _addProductChannel(
			randomProductChannel());

		try (SafeCloseable safeCloseable =
				FeatureFlagTestUtil.setFeatureFlagsWithSafeCloseable(
					false, "LPD-112683")) {

			HttpInvoker.HttpResponse httpResponse =
				productChannelResource.deleteProductChannelBatchHttpResponse(
					null,
					JSONUtil.putAll(
						JSONUtil.put("id", productChannel.getId())));

			Assert.assertEquals(202, httpResponse.getStatusCode());

			_assertImportTask(httpResponse);
		}

		assertHttpResponseStatusCode(
			404,
			productChannelResource.getProductChannelHttpResponse(
				productChannel.getId()));
	}

	private void _testDeleteProductChannelBatchWithProduct() throws Exception {
		ProductChannel productChannel1 = _addProductChannel(
			randomProductChannel());
		ProductChannel productChannel2 = _addProductChannel(
			randomProductChannel());

		CPDefinition cpDefinition = _addCPDefinition();

		ProductChannel productChannel3 =
			productChannelResource.postProductIdProductChannel(
				cpDefinition.getCProductId(), productChannel2);

		ProductChannel productChannel4 = randomProductChannel();
		ProductChannel productChannel5 = _addProductChannel(
			randomProductChannel());

		CProduct cProduct = _cpDefinition.getCProduct();

		Assert.assertEquals(
			1,
			_getPostProcessedDocumentsCount(
				() -> {
					HttpInvoker.HttpResponse httpResponse =
						productChannelResource.
							deleteProductChannelBatchHttpResponse(
								null,
								JSONUtil.putAll(
									JSONUtil.put(
										"externalReferenceCode",
										productChannel1.
											getExternalReferenceCode()
									).put(
										"productExternalReferenceCode",
										cProduct.getExternalReferenceCode()
									),
									JSONUtil.put(
										"channelId",
										productChannel2.getChannelId()
									).put(
										"productId",
										_cpDefinition.getCProductId()
									),
									JSONUtil.put(
										"channelId",
										productChannel4.getChannelId()
									).put(
										"productId",
										cpDefinition.getCProductId()
									)));

					Assert.assertEquals(202, httpResponse.getStatusCode());

					_assertImportTask(httpResponse);
				}));

		assertHttpResponseStatusCode(
			404,
			productChannelResource.getProductChannelHttpResponse(
				productChannel1.getId()));
		assertHttpResponseStatusCode(
			404,
			productChannelResource.getProductChannelHttpResponse(
				productChannel2.getId()));
		assertHttpResponseStatusCode(
			200,
			productChannelResource.getProductChannelHttpResponse(
				productChannel3.getId()));
		assertHttpResponseStatusCode(
			200,
			productChannelResource.getProductChannelHttpResponse(
				productChannel5.getId()));
	}

	private void _testDeleteProductChannelWithCommerceCatalog()
		throws Exception {

		ProductChannel productChannel = randomProductChannel();

		CommerceChannelRel commerceChannelRel =
			_commerceChannelRelLocalService.addCommerceChannelRel(
				CommerceCatalog.class.getName(),
				_commerceCatalog.getCommerceCatalogId(),
				productChannel.getChannelId(), _serviceContext);

		assertHttpResponseStatusCode(
			404,
			productChannelResource.deleteProductChannelHttpResponse(
				commerceChannelRel.getCommerceChannelRelId()));
	}

	private void _testDeleteProductChannelWithFeatureFlagDisabled()
		throws Exception {

		ProductChannel productChannel = _addProductChannel(
			randomProductChannel());

		ProductChannelResource productChannelResource =
			_getProductChannelResource();

		try (SafeCloseable safeCloseable =
				FeatureFlagTestUtil.setFeatureFlagsWithSafeCloseable(
					false, "LPD-112683")) {

			assertHttpResponseStatusCode(
				204,
				productChannelResource.deleteProductChannelHttpResponse(
					productChannel.getId()));

			assertHttpResponseStatusCode(
				404,
				productChannelResource.getProductChannelHttpResponse(
					productChannel.getId()));
		}
	}

	private void _testDeleteProductChannelWithoutUpdatePermission()
		throws Exception {

		ProductChannel productChannel = _addProductChannel(
			randomProductChannel());

		ProductChannelResource productChannelResource =
			_getProductChannelResource();

		assertHttpResponseStatusCode(
			403,
			productChannelResource.deleteProductChannelHttpResponse(
				productChannel.getId()));
	}

	private void _testPostProductIdProductChannelBatch() throws Exception {
		CPDefinition cpDefinition1 = _addCPDefinition();
		CPDefinition cpDefinition2 = _addCPDefinition();

		CProduct cProduct = cpDefinition1.getCProduct();
		ProductChannel productChannel1 = randomProductChannel();
		ProductChannel productChannel2 = randomProductChannel();
		ProductChannel productChannel3 = _addProductChannel(
			randomProductChannel());

		Assert.assertEquals(
			2,
			_getPostProcessedDocumentsCount(
				() -> {
					HttpInvoker.HttpResponse httpResponse =
						productChannelResource.
							postProductIdProductChannelBatchHttpResponse(
								null,
								JSONUtil.putAll(
									JSONUtil.put(
										"channelId",
										productChannel1.getChannelId()
									).put(
										"productExternalReferenceCode",
										cProduct.getExternalReferenceCode()
									),
									JSONUtil.put(
										"externalReferenceCode",
										productChannel2.
											getExternalReferenceCode()
									).put(
										"productId",
										cpDefinition2.getCProductId()
									),
									JSONUtil.put(
										"channelId",
										productChannel3.getChannelId()
									).put(
										"productId",
										_cpDefinition.getCProductId()
									)));

					Assert.assertEquals(202, httpResponse.getStatusCode());

					_assertImportTask(httpResponse);
				}));

		Page<ProductChannel> productChannelsPage =
			productChannelResource.getProductIdProductChannelsPage(
				cpDefinition1.getCProductId(), Pagination.of(1, 10));

		assertEqualsIgnoringOrder(
			Arrays.asList(productChannel1),
			(List<ProductChannel>)productChannelsPage.getItems());

		productChannelsPage =
			productChannelResource.getProductIdProductChannelsPage(
				cpDefinition2.getCProductId(), Pagination.of(1, 10));

		assertEqualsIgnoringOrder(
			Arrays.asList(productChannel2),
			(List<ProductChannel>)productChannelsPage.getItems());
	}

	private void _testPostProductIdProductChannelWithExistingProductChannel()
		throws Exception {

		ProductChannel productChannel1 =
			productChannelResource.postProductIdProductChannel(
				_cpDefinition.getCProductId(), randomProductChannel());

		ProductChannel productChannel2 =
			productChannelResource.postProductIdProductChannel(
				_cpDefinition.getCProductId(),
				new ProductChannel() {
					{
						externalReferenceCode =
							productChannel1.getExternalReferenceCode();
					}
				});

		Assert.assertEquals(productChannel1.getId(), productChannel2.getId());
	}

	private void _testPostProductIdProductChannelWithIndexerPostProcessor()
		throws Exception {

		CPDefinition cpDefinition = _addCPDefinition();
		ProductChannel productChannel = randomProductChannel();

		Assert.assertEquals(
			1,
			_getPostProcessedDocumentsCount(
				() -> productChannelResource.postProductIdProductChannel(
					cpDefinition.getCProductId(), productChannel)));
	}

	private void _testPostProductIdProductChannelWithNonexistentChannel()
		throws Exception {

		assertHttpResponseStatusCode(
			400,
			productChannelResource.postProductIdProductChannelHttpResponse(
				_cpDefinition.getCProductId(),
				new ProductChannel() {
					{
						externalReferenceCode = RandomTestUtil.randomString();
					}
				}));
	}

	private CommerceCatalog _commerceCatalog;

	@Inject
	private CommerceCatalogLocalService _commerceCatalogLocalService;

	@Inject
	private CommerceChannelRelLocalService _commerceChannelRelLocalService;

	private CPDefinition _cpDefinition;

	@Inject
	private RoleLocalService _roleLocalService;

	private ServiceContext _serviceContext;

}