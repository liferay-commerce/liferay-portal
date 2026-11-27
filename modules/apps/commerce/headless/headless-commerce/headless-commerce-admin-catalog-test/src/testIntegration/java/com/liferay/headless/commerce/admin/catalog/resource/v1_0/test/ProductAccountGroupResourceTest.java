/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.resource.v1_0.test;

import com.liferay.account.constants.AccountConstants;
import com.liferay.account.model.AccountEntry;
import com.liferay.account.model.AccountGroup;
import com.liferay.account.model.AccountGroupRel;
import com.liferay.account.service.AccountGroupRelLocalService;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.account.test.util.CommerceAccountTestUtil;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CProduct;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CommerceCatalogLocalService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.product.type.simple.constants.SimpleCPTypeConstants;
import com.liferay.headless.batch.engine.client.dto.v1_0.ImportTask;
import com.liferay.headless.commerce.admin.catalog.client.dto.v1_0.ProductAccountGroup;
import com.liferay.headless.commerce.admin.catalog.client.http.HttpInvoker;
import com.liferay.headless.commerce.admin.catalog.client.pagination.Page;
import com.liferay.headless.commerce.admin.catalog.client.pagination.Pagination;
import com.liferay.headless.commerce.admin.catalog.client.resource.v1_0.ProductAccountGroupResource;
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
public class ProductAccountGroupResourceTest
	extends BaseProductAccountGroupResourceTestCase {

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
	public void testDeleteProductAccountGroup() throws Exception {
		super.testDeleteProductAccountGroup();

		_testDeleteProductAccountGroupWithAccountEntry();
		_testDeleteProductAccountGroupWithFeatureFlagDisabled();
		_testDeleteProductAccountGroupWithoutUpdatePermission();
	}

	@Override
	@Test
	public void testDeleteProductAccountGroupBatch() throws Exception {
		super.testDeleteProductAccountGroupBatch();

		_testDeleteProductAccountGroupBatchWithFeatureFlagDisabled();
		_testDeleteProductAccountGroupBatchWithProduct();
	}

	@Override
	@Test
	public void testPostProductIdProductAccountGroup() throws Exception {
		super.testPostProductIdProductAccountGroup();

		_testPostProductIdProductAccountGroupBatch();
		_testPostProductIdProductAccountGroupWithExistingProductAccountGroup();
		_testPostProductIdProductAccountGroupWithIndexerPostProcessor();
		_testPostProductIdProductAccountGroupWithNonexistentAccountGroup();
	}

	@Override
	protected String[] getAdditionalAssertFieldNames() {
		return new String[] {"accountGroupId", "externalReferenceCode", "name"};
	}

	@Override
	protected ProductAccountGroup randomProductAccountGroup() throws Exception {
		AccountGroup accountGroup = CommerceAccountTestUtil.addAccountGroup(
			RandomTestUtil.randomString(),
			AccountConstants.ACCOUNT_GROUP_TYPE_STATIC,
			RandomTestUtil.randomString(), _serviceContext);

		return new ProductAccountGroup() {
			{
				accountGroupId = accountGroup.getAccountGroupId();
				externalReferenceCode = accountGroup.getExternalReferenceCode();
				name = accountGroup.getName();
			}
		};
	}

	@Override
	protected ProductAccountGroup
			testDeleteProductAccountGroup_addProductAccountGroup()
		throws Exception {

		return _addProductAccountGroup(randomProductAccountGroup());
	}

	@Override
	protected ProductAccountGroup
			testGetProductAccountGroup_addProductAccountGroup()
		throws Exception {

		return _addProductAccountGroup(randomProductAccountGroup());
	}

	@Override
	protected ProductAccountGroup
			testGetProductByExternalReferenceCodeProductAccountGroupsPage_addProductAccountGroup(
				String externalReferenceCode,
				ProductAccountGroup productAccountGroup)
		throws Exception {

		return _addProductAccountGroup(productAccountGroup);
	}

	@Override
	protected String
			testGetProductByExternalReferenceCodeProductAccountGroupsPage_getExternalReferenceCode()
		throws Exception {

		CProduct cProduct = _cpDefinition.getCProduct();

		return cProduct.getExternalReferenceCode();
	}

	@Override
	protected ProductAccountGroup
			testGetProductIdProductAccountGroupsPage_addProductAccountGroup(
				Long id, ProductAccountGroup productAccountGroup)
		throws Exception {

		return _addProductAccountGroup(productAccountGroup);
	}

	@Override
	protected Long testGetProductIdProductAccountGroupsPage_getId()
		throws Exception {

		return _cpDefinition.getCProductId();
	}

	@Override
	protected ProductAccountGroup
			testGraphQLDeleteProductAccountGroup_addProductAccountGroup()
		throws Exception {

		return _addProductAccountGroup(randomProductAccountGroup());
	}

	@Override
	protected ProductAccountGroup
			testGraphQLGetProductAccountGroup_addProductAccountGroup()
		throws Exception {

		return _addProductAccountGroup(randomProductAccountGroup());
	}

	@Override
	protected ProductAccountGroup
			testPostProductByExternalReferenceCodeProductAccountGroup_addProductAccountGroup(
				ProductAccountGroup productAccountGroup)
		throws Exception {

		CProduct cProduct = _cpDefinition.getCProduct();

		return productAccountGroupResource.
			postProductByExternalReferenceCodeProductAccountGroup(
				cProduct.getExternalReferenceCode(), productAccountGroup);
	}

	@Override
	protected ProductAccountGroup
			testPostProductIdProductAccountGroup_addProductAccountGroup(
				ProductAccountGroup productAccountGroup)
		throws Exception {

		return productAccountGroupResource.postProductIdProductAccountGroup(
			_cpDefinition.getCProductId(), productAccountGroup);
	}

	private CPDefinition _addCPDefinition() throws Exception {
		return CPTestUtil.addCPDefinitionFromCatalog(
			_commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);
	}

	private ProductAccountGroup _addProductAccountGroup(
			ProductAccountGroup productAccountGroup)
		throws Exception {

		AccountGroupRel accountGroupRel =
			_accountGroupRelLocalService.addAccountGroupRel(
				productAccountGroup.getAccountGroupId(),
				CPDefinition.class.getName(),
				_cpDefinition.getCPDefinitionId());

		return productAccountGroupResource.getProductAccountGroup(
			accountGroupRel.getAccountGroupRelId());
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
			ProductAccountGroupResourceTest.class);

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

	private ProductAccountGroupResource _getProductAccountGroupResource()
		throws Exception {

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		RoleTestUtil.addResourcePermission(
			role, CommerceCatalog.class.getName(),
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(testCompany.getCompanyId()), ActionKeys.VIEW);

		String password = RandomTestUtil.randomString();

		User user = UserTestUtil.addUser(testCompany, password);

		_roleLocalService.addUserRole(user.getUserId(), role);

		return ProductAccountGroupResource.builder(
		).authentication(
			user.getEmailAddress(), password
		).endpoint(
			testCompany.getVirtualHostname(),
			PortalUtil.getPortalServerPort(false), "http"
		).locale(
			LocaleUtil.getDefault()
		).build();
	}

	private void _testDeleteProductAccountGroupBatchWithFeatureFlagDisabled()
		throws Exception {

		ProductAccountGroup productAccountGroup = _addProductAccountGroup(
			randomProductAccountGroup());

		try (SafeCloseable safeCloseable =
				FeatureFlagTestUtil.setFeatureFlagsWithSafeCloseable(
					false, "LPD-112683")) {

			HttpInvoker.HttpResponse httpResponse =
				productAccountGroupResource.
					deleteProductAccountGroupBatchHttpResponse(
						null,
						JSONUtil.putAll(
							JSONUtil.put("id", productAccountGroup.getId())));

			Assert.assertEquals(202, httpResponse.getStatusCode());

			_assertImportTask(httpResponse);
		}

		assertHttpResponseStatusCode(
			404,
			productAccountGroupResource.getProductAccountGroupHttpResponse(
				productAccountGroup.getId()));
	}

	private void _testDeleteProductAccountGroupBatchWithProduct()
		throws Exception {

		ProductAccountGroup productAccountGroup1 = _addProductAccountGroup(
			randomProductAccountGroup());
		ProductAccountGroup productAccountGroup2 = _addProductAccountGroup(
			randomProductAccountGroup());

		CPDefinition cpDefinition = _addCPDefinition();

		ProductAccountGroup productAccountGroup3 =
			productAccountGroupResource.postProductIdProductAccountGroup(
				cpDefinition.getCProductId(), productAccountGroup2);

		ProductAccountGroup productAccountGroup4 = randomProductAccountGroup();
		ProductAccountGroup productAccountGroup5 = _addProductAccountGroup(
			randomProductAccountGroup());

		CProduct cProduct = _cpDefinition.getCProduct();

		Assert.assertEquals(
			1,
			_getPostProcessedDocumentsCount(
				() -> {
					HttpInvoker.HttpResponse httpResponse =
						productAccountGroupResource.
							deleteProductAccountGroupBatchHttpResponse(
								null,
								JSONUtil.putAll(
									JSONUtil.put(
										"externalReferenceCode",
										productAccountGroup1.
											getExternalReferenceCode()
									).put(
										"productExternalReferenceCode",
										cProduct.getExternalReferenceCode()
									),
									JSONUtil.put(
										"accountGroupId",
										productAccountGroup2.getAccountGroupId()
									).put(
										"productId",
										_cpDefinition.getCProductId()
									),
									JSONUtil.put(
										"accountGroupId",
										productAccountGroup4.getAccountGroupId()
									).put(
										"productId",
										cpDefinition.getCProductId()
									)));

					Assert.assertEquals(202, httpResponse.getStatusCode());

					_assertImportTask(httpResponse);
				}));

		assertHttpResponseStatusCode(
			404,
			productAccountGroupResource.getProductAccountGroupHttpResponse(
				productAccountGroup1.getId()));
		assertHttpResponseStatusCode(
			404,
			productAccountGroupResource.getProductAccountGroupHttpResponse(
				productAccountGroup2.getId()));
		assertHttpResponseStatusCode(
			200,
			productAccountGroupResource.getProductAccountGroupHttpResponse(
				productAccountGroup3.getId()));
		assertHttpResponseStatusCode(
			200,
			productAccountGroupResource.getProductAccountGroupHttpResponse(
				productAccountGroup5.getId()));
	}

	private void _testDeleteProductAccountGroupWithAccountEntry()
		throws Exception {

		AccountEntry accountEntry =
			CommerceAccountTestUtil.addBusinessAccountEntry(
				TestPropsValues.getUserId(), RandomTestUtil.randomString(),
				RandomTestUtil.randomString() + "@liferay.com",
				_serviceContext);
		ProductAccountGroup productAccountGroup = randomProductAccountGroup();

		AccountGroupRel accountGroupRel =
			_accountGroupRelLocalService.addAccountGroupRel(
				productAccountGroup.getAccountGroupId(),
				AccountEntry.class.getName(), accountEntry.getAccountEntryId());

		assertHttpResponseStatusCode(
			404,
			productAccountGroupResource.deleteProductAccountGroupHttpResponse(
				accountGroupRel.getAccountGroupRelId()));
	}

	private void _testDeleteProductAccountGroupWithFeatureFlagDisabled()
		throws Exception {

		try (SafeCloseable safeCloseable =
				FeatureFlagTestUtil.setFeatureFlagsWithSafeCloseable(
					false, "LPD-112683")) {

			ProductAccountGroup productAccountGroup = _addProductAccountGroup(
				randomProductAccountGroup());

			assertHttpResponseStatusCode(
				204,
				productAccountGroupResource.
					deleteProductAccountGroupHttpResponse(
						productAccountGroup.getId()));

			assertHttpResponseStatusCode(
				404,
				productAccountGroupResource.getProductAccountGroupHttpResponse(
					productAccountGroup.getId()));

			assertHttpResponseStatusCode(
				204,
				productAccountGroupResource.
					deleteProductAccountGroupHttpResponse(
						RandomTestUtil.randomLong()));
		}
	}

	private void _testDeleteProductAccountGroupWithoutUpdatePermission()
		throws Exception {

		ProductAccountGroup productAccountGroup = _addProductAccountGroup(
			randomProductAccountGroup());

		ProductAccountGroupResource productAccountGroupResource =
			_getProductAccountGroupResource();

		assertHttpResponseStatusCode(
			403,
			productAccountGroupResource.deleteProductAccountGroupHttpResponse(
				productAccountGroup.getId()));
	}

	private void _testPostProductIdProductAccountGroupBatch() throws Exception {
		CPDefinition cpDefinition1 = _addCPDefinition();
		CPDefinition cpDefinition2 = _addCPDefinition();

		CProduct cProduct = cpDefinition1.getCProduct();
		ProductAccountGroup productAccountGroup1 = randomProductAccountGroup();
		ProductAccountGroup productAccountGroup2 = randomProductAccountGroup();
		ProductAccountGroup productAccountGroup3 = _addProductAccountGroup(
			randomProductAccountGroup());

		Assert.assertEquals(
			2,
			_getPostProcessedDocumentsCount(
				() -> {
					HttpInvoker.HttpResponse httpResponse =
						productAccountGroupResource.
							postProductIdProductAccountGroupBatchHttpResponse(
								null,
								JSONUtil.putAll(
									JSONUtil.put(
										"accountGroupId",
										productAccountGroup1.getAccountGroupId()
									).put(
										"productExternalReferenceCode",
										cProduct.getExternalReferenceCode()
									),
									JSONUtil.put(
										"externalReferenceCode",
										productAccountGroup2.
											getExternalReferenceCode()
									).put(
										"productId",
										cpDefinition2.getCProductId()
									),
									JSONUtil.put(
										"accountGroupId",
										productAccountGroup3.getAccountGroupId()
									).put(
										"productId",
										_cpDefinition.getCProductId()
									)));

					Assert.assertEquals(202, httpResponse.getStatusCode());

					_assertImportTask(httpResponse);
				}));

		Page<ProductAccountGroup> productAccountGroupsPage =
			productAccountGroupResource.getProductIdProductAccountGroupsPage(
				cpDefinition1.getCProductId(), Pagination.of(1, 10));

		assertEqualsIgnoringOrder(
			Arrays.asList(productAccountGroup1),
			(List<ProductAccountGroup>)productAccountGroupsPage.getItems());

		productAccountGroupsPage =
			productAccountGroupResource.getProductIdProductAccountGroupsPage(
				cpDefinition2.getCProductId(), Pagination.of(1, 10));

		assertEqualsIgnoringOrder(
			Arrays.asList(productAccountGroup2),
			(List<ProductAccountGroup>)productAccountGroupsPage.getItems());
	}

	private void _testPostProductIdProductAccountGroupWithExistingProductAccountGroup()
		throws Exception {

		ProductAccountGroup productAccountGroup1 =
			productAccountGroupResource.postProductIdProductAccountGroup(
				_cpDefinition.getCProductId(), randomProductAccountGroup());

		ProductAccountGroup productAccountGroup2 =
			productAccountGroupResource.postProductIdProductAccountGroup(
				_cpDefinition.getCProductId(),
				new ProductAccountGroup() {
					{
						externalReferenceCode =
							productAccountGroup1.getExternalReferenceCode();
					}
				});

		Assert.assertEquals(
			productAccountGroup1.getId(), productAccountGroup2.getId());
	}

	private void _testPostProductIdProductAccountGroupWithIndexerPostProcessor()
		throws Exception {

		CPDefinition cpDefinition = _addCPDefinition();
		ProductAccountGroup productAccountGroup = randomProductAccountGroup();

		Assert.assertEquals(
			1,
			_getPostProcessedDocumentsCount(
				() ->
					productAccountGroupResource.
						postProductIdProductAccountGroup(
							cpDefinition.getCProductId(),
							productAccountGroup)));
	}

	private void _testPostProductIdProductAccountGroupWithNonexistentAccountGroup()
		throws Exception {

		assertHttpResponseStatusCode(
			400,
			productAccountGroupResource.
				postProductIdProductAccountGroupHttpResponse(
					_cpDefinition.getCProductId(),
					new ProductAccountGroup() {
						{
							externalReferenceCode =
								RandomTestUtil.randomString();
						}
					}));
	}

	@Inject
	private AccountGroupRelLocalService _accountGroupRelLocalService;

	private CommerceCatalog _commerceCatalog;

	@Inject
	private CommerceCatalogLocalService _commerceCatalogLocalService;

	private CPDefinition _cpDefinition;

	@Inject
	private RoleLocalService _roleLocalService;

	private ServiceContext _serviceContext;

}