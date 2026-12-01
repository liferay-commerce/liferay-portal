/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.resource.v1_0.test;

import com.liferay.account.constants.AccountConstants;
import com.liferay.account.model.AccountEntry;
import com.liferay.account.service.AccountEntryLocalService;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.product.configuration.CProductVersionConfiguration;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CPDefinitionVisibilityRel;
import com.liferay.commerce.product.model.CProduct;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CPDefinitionLocalService;
import com.liferay.commerce.product.service.CPDefinitionVisibilityRelLocalService;
import com.liferay.commerce.product.service.CommerceCatalogLocalService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.product.type.simple.constants.SimpleCPTypeConstants;
import com.liferay.headless.batch.engine.client.dto.v1_0.FailedItem;
import com.liferay.headless.batch.engine.client.dto.v1_0.ImportTask;
import com.liferay.headless.commerce.admin.catalog.client.dto.v1_0.ProductRole;
import com.liferay.headless.commerce.admin.catalog.client.http.HttpInvoker;
import com.liferay.headless.commerce.admin.catalog.client.pagination.Page;
import com.liferay.headless.commerce.admin.catalog.client.pagination.Pagination;
import com.liferay.headless.commerce.admin.catalog.client.resource.v1_0.ProductRoleResource;
import com.liferay.petra.function.UnsafeRunnable;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.configuration.test.util.CompanyConfigurationTemporarySwapper;
import com.liferay.portal.kernel.json.JSONArray;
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
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.ServiceContextThreadLocal;
import com.liferay.portal.kernel.test.util.FeatureFlagTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.FeatureFlag;
import com.liferay.portal.test.rule.Inject;

import java.util.Arrays;
import java.util.HashMap;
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
public class ProductRoleResourceTest extends BaseProductRoleResourceTestCase {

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

		_cpDefinition = CPTestUtil.addCPDefinitionFromCatalog(
			_commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);
	}

	@Override
	@Test
	public void testDeleteProductRole() throws Exception {
		super.testDeleteProductRole();

		_testDeleteProductRoleWithoutUpdatePermission();
		_testDeleteProductRoleWithProductAccount();
	}

	@Override
	@Test
	public void testDeleteProductRoleBatch() throws Exception {
		super.testDeleteProductRoleBatch();

		_testDeleteProductRoleBatchWithProduct();
	}

	@Override
	@Test
	public void testGetProductIdProductRolesPage() throws Exception {
		super.testGetProductIdProductRolesPage();

		_testGetProductIdProductRolesPageWithNonexistentProduct();
	}

	@Override
	@Test
	public void testPostProductByExternalReferenceCodeProductRole()
		throws Exception {

		super.testPostProductByExternalReferenceCodeProductRole();

		_testPostProductByExternalReferenceCodeProductRoleWithNonexistentProduct();
		_testPostProductByExternalReferenceCodeProductRoleWithProductVersioning();
	}

	@Override
	@Test
	public void testPostProductIdProductRole() throws Exception {
		super.testPostProductIdProductRole();

		_testPostProductIdProductRoleBatch();
		_testPostProductIdProductRoleBatchWith500ProductRoles();
		_testPostProductIdProductRoleBatchWithFeatureFlagDisabled();
		_testPostProductIdProductRoleBatchWithoutUpdatePermission();
		_testPostProductIdProductRoleWithExistingProductRole();
		_testPostProductIdProductRoleWithNonexistentProduct();
		_testPostProductIdProductRoleWithNonexistentRole();
		_testPostProductIdProductRoleWithProductVersioning();
		_testPostProductIdProductRoleWithoutUpdatePermission();
	}

	@Override
	protected String[] getAdditionalAssertFieldNames() {
		return new String[] {
			"externalReferenceCode", "name", "roleId", "roleType"
		};
	}

	@Override
	protected ProductRole randomProductRole() throws Exception {
		Role role = _roleLocalService.addRole(
			RandomTestUtil.randomString(), TestPropsValues.getUserId(), null, 0,
			RandomTestUtil.randomString(), null, null,
			RoleConstants.TYPE_REGULAR, null, _serviceContext);

		return new ProductRole() {
			{
				externalReferenceCode = role.getExternalReferenceCode();
				name = role.getName();
				roleId = role.getRoleId();
				roleType = ProductRole.RoleType.REGULAR;
			}
		};
	}

	@Override
	protected ProductRole testDeleteProductRole_addProductRole()
		throws Exception {

		return _addProductRole(randomProductRole());
	}

	@Override
	protected ProductRole
			testGetProductByExternalReferenceCodeProductRolesPage_addProductRole(
				String externalReferenceCode, ProductRole productRole)
		throws Exception {

		return _addProductRole(productRole);
	}

	@Override
	protected String
			testGetProductByExternalReferenceCodeProductRolesPage_getExternalReferenceCode()
		throws Exception {

		CProduct cProduct = _cpDefinition.getCProduct();

		return cProduct.getExternalReferenceCode();
	}

	@Override
	protected ProductRole testGetProductIdProductRolesPage_addProductRole(
			Long id, ProductRole productRole)
		throws Exception {

		return _addProductRole(productRole);
	}

	@Override
	protected Long testGetProductIdProductRolesPage_getId() throws Exception {
		return _cpDefinition.getCProductId();
	}

	@Override
	protected ProductRole testGetProductRole_addProductRole() throws Exception {
		return _addProductRole(randomProductRole());
	}

	@Override
	protected ProductRole testGraphQLDeleteProductRole_addProductRole()
		throws Exception {

		return _addProductRole(randomProductRole());
	}

	@Override
	protected ProductRole testGraphQLGetProductRole_addProductRole()
		throws Exception {

		return _addProductRole(randomProductRole());
	}

	@Override
	protected ProductRole
			testPostProductByExternalReferenceCodeProductRole_addProductRole(
				ProductRole productRole)
		throws Exception {

		CProduct cProduct = _cpDefinition.getCProduct();

		return productRoleResource.
			postProductByExternalReferenceCodeProductRole(
				cProduct.getExternalReferenceCode(), productRole);
	}

	@Override
	protected ProductRole testPostProductIdProductRole_addProductRole(
			ProductRole productRole)
		throws Exception {

		return productRoleResource.postProductIdProductRole(
			_cpDefinition.getCProductId(), productRole);
	}

	private CPDefinition _addCPDefinition() throws Exception {
		return CPTestUtil.addCPDefinitionFromCatalog(
			_commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);
	}

	private CPDefinitionVisibilityRel _addCPDefinitionVisibilityRel()
		throws Exception {

		AccountEntry accountEntry = _accountEntryLocalService.addAccountEntry(
			StringPool.BLANK, TestPropsValues.getUserId(), 0,
			RandomTestUtil.randomString(), RandomTestUtil.randomString(), null,
			RandomTestUtil.randomString() + "@liferay.com", null, null,
			AccountConstants.ACCOUNT_ENTRY_TYPE_BUSINESS,
			WorkflowConstants.STATUS_APPROVED, _serviceContext);

		return _cpDefinitionVisibilityRelLocalService.
			addCPDefinitionVisibilityRel(
				null, TestPropsValues.getUserId(),
				_cpDefinition.getCPDefinitionId(), AccountEntry.class.getName(),
				accountEntry.getAccountEntryId());
	}

	private ProductRole _addProductRole(ProductRole productRole)
		throws Exception {

		CPDefinitionVisibilityRel cpDefinitionVisibilityRel =
			_cpDefinitionVisibilityRelLocalService.addCPDefinitionVisibilityRel(
				null, TestPropsValues.getUserId(),
				_cpDefinition.getCPDefinitionId(), Role.class.getName(),
				productRole.getRoleId());

		return productRoleResource.getProductRole(
			cpDefinitionVisibilityRel.getCPDefinitionVisibilityRelId());
	}

	private CPDefinition _copyCPDefinition(CPDefinition cpDefinition)
		throws Exception {

		ServiceContextThreadLocal.pushServiceContext(_serviceContext);

		try {
			return _cpDefinitionLocalService.copyCPDefinition(
				cpDefinition.getCPDefinitionId(), cpDefinition.getGroupId(),
				WorkflowConstants.STATUS_DRAFT);
		}
		finally {
			ServiceContextThreadLocal.popServiceContext();
		}
	}

	private int _getPostProcessedDocumentsCount(
			UnsafeRunnable<Exception> unsafeRunnable)
		throws Exception {

		AtomicInteger postProcessedDocumentsCount = new AtomicInteger();

		Bundle bundle = FrameworkUtil.getBundle(ProductRoleResourceTest.class);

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

	private ProductRoleResource _getProductRoleResource(
			long... commerceCatalogIds)
		throws Exception {

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		RoleTestUtil.addResourcePermission(
			role, CommerceCatalog.class.getName(),
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(testCompany.getCompanyId()), ActionKeys.VIEW);

		for (long commerceCatalogId : commerceCatalogIds) {
			_resourcePermissionLocalService.setResourcePermissions(
				testCompany.getCompanyId(), CommerceCatalog.class.getName(),
				ResourceConstants.SCOPE_INDIVIDUAL,
				String.valueOf(commerceCatalogId), role.getRoleId(),
				new String[] {ActionKeys.UPDATE});
		}

		RoleTestUtil.addResourcePermission(
			role, Role.class.getName(), ResourceConstants.SCOPE_COMPANY,
			String.valueOf(testCompany.getCompanyId()), ActionKeys.VIEW);

		String password = RandomTestUtil.randomString();

		User user = UserTestUtil.addUser(testCompany, password);

		_roleLocalService.addUserRole(user.getUserId(), role);

		return ProductRoleResource.builder(
		).authentication(
			user.getEmailAddress(), password
		).endpoint(
			testCompany.getVirtualHostname(),
			PortalUtil.getPortalServerPort(false), "http"
		).locale(
			LocaleUtil.getDefault()
		).build();
	}

	private ImportTask _postProductIdProductRoleBatch(JSONArray jsonArray)
		throws Exception {

		HttpInvoker.HttpResponse httpResponse =
			productRoleResource.postProductIdProductRoleBatchHttpResponse(
				null, jsonArray);

		Assert.assertEquals(202, httpResponse.getStatusCode());

		JSONObject jsonObject = waitForFinish(
			"COMPLETED",
			JSONFactoryUtil.createJSONObject(httpResponse.getContent()));

		return importTaskResource.getImportTask(jsonObject.getLong("id"));
	}

	private void _testDeleteProductRoleBatchWithProduct() throws Exception {
		ProductRole productRole1 = _addProductRole(randomProductRole());
		ProductRole productRole2 = _addProductRole(randomProductRole());

		CPDefinition cpDefinition = _addCPDefinition();

		ProductRole productRole3 = productRoleResource.postProductIdProductRole(
			cpDefinition.getCProductId(), productRole2);

		ProductRole productRole4 = randomProductRole();
		ProductRole productRole5 = _addProductRole(randomProductRole());

		CProduct cProduct = _cpDefinition.getCProduct();

		Assert.assertEquals(
			1,
			_getPostProcessedDocumentsCount(
				() -> {
					HttpInvoker.HttpResponse httpResponse =
						productRoleResource.deleteProductRoleBatchHttpResponse(
							null,
							JSONUtil.putAll(
								JSONUtil.put(
									"externalReferenceCode",
									productRole1.getExternalReferenceCode()
								).put(
									"productExternalReferenceCode",
									cProduct.getExternalReferenceCode()
								),
								JSONUtil.put(
									"productId", _cpDefinition.getCProductId()
								).put(
									"roleId", productRole2.getRoleId()
								),
								JSONUtil.put(
									"productId", cpDefinition.getCProductId()
								).put(
									"roleId", productRole4.getRoleId()
								)));

					Assert.assertEquals(202, httpResponse.getStatusCode());

					JSONObject jsonObject = waitForFinish(
						"COMPLETED",
						JSONFactoryUtil.createJSONObject(
							httpResponse.getContent()));

					ImportTask importTask = importTaskResource.getImportTask(
						jsonObject.getLong("id"));

					Assert.assertEquals(
						Arrays.toString(importTask.getFailedItems()), 0,
						importTask.getFailedItems().length);
				}));

		assertHttpResponseStatusCode(
			404,
			productRoleResource.getProductRoleHttpResponse(
				productRole1.getId()));
		assertHttpResponseStatusCode(
			404,
			productRoleResource.getProductRoleHttpResponse(
				productRole2.getId()));
		assertHttpResponseStatusCode(
			200,
			productRoleResource.getProductRoleHttpResponse(
				productRole3.getId()));
		assertHttpResponseStatusCode(
			200,
			productRoleResource.getProductRoleHttpResponse(
				productRole5.getId()));
	}

	private void _testDeleteProductRoleWithProductAccount() throws Exception {
		CPDefinitionVisibilityRel cpDefinitionVisibilityRel =
			_addCPDefinitionVisibilityRel();

		assertHttpResponseStatusCode(
			404,
			productRoleResource.deleteProductRoleHttpResponse(
				cpDefinitionVisibilityRel.getCPDefinitionVisibilityRelId()));
	}

	private void _testDeleteProductRoleWithoutUpdatePermission()
		throws Exception {

		ProductRole productRole = _addProductRole(randomProductRole());

		ProductRoleResource productRoleResource = _getProductRoleResource();

		assertHttpResponseStatusCode(
			403,
			productRoleResource.deleteProductRoleHttpResponse(
				productRole.getId()));
	}

	private void _testGetProductIdProductRolesPageWithNonexistentProduct()
		throws Exception {

		Page<ProductRole> productRolesPage =
			productRoleResource.getProductIdProductRolesPage(
				RandomTestUtil.randomLong(), Pagination.of(1, 10));

		Assert.assertEquals(0, productRolesPage.getTotalCount());
	}

	private void _testPostProductByExternalReferenceCodeProductRoleWithNonexistentProduct()
		throws Exception {

		assertHttpResponseStatusCode(
			404,
			productRoleResource.
				postProductByExternalReferenceCodeProductRoleHttpResponse(
					RandomTestUtil.randomString(), randomProductRole()));
	}

	private void _testPostProductByExternalReferenceCodeProductRoleWithProductVersioning()
		throws Exception {

		try (CompanyConfigurationTemporarySwapper
				companyConfigurationTemporarySwapper =
					new CompanyConfigurationTemporarySwapper(
						testCompany.getCompanyId(),
						CProductVersionConfiguration.class.getName(),
						HashMapDictionaryBuilder.<String, Object>put(
							"enabled", true
						).build())) {

			CPDefinition cpDefinition1 = CPTestUtil.addCPDefinitionFromCatalog(
				_commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, null,
				null, false, false, WorkflowConstants.STATUS_APPROVED,
				_serviceContext);

			CPDefinition cpDefinition2 = _copyCPDefinition(cpDefinition1);

			CProduct cProduct = cpDefinition1.getCProduct();

			ProductRole productRole =
				productRoleResource.
					postProductByExternalReferenceCodeProductRole(
						cProduct.getExternalReferenceCode(),
						randomProductRole());

			_cpDefinitionLocalService.updateStatus(
				TestPropsValues.getUserId(), cpDefinition2.getCPDefinitionId(),
				WorkflowConstants.STATUS_APPROVED, _serviceContext,
				new HashMap<>());

			Page<ProductRole> productRolesPage =
				productRoleResource.
					getProductByExternalReferenceCodeProductRolesPage(
						cProduct.getExternalReferenceCode(),
						Pagination.of(1, 10));

			assertEqualsIgnoringOrder(
				Arrays.asList(productRole),
				(List<ProductRole>)productRolesPage.getItems());
			Assert.assertEquals(1, productRolesPage.getTotalCount());
		}
	}

	private void _testPostProductIdProductRoleBatch() throws Exception {
		CPDefinition cpDefinition1 = _addCPDefinition();
		CPDefinition cpDefinition2 = _addCPDefinition();

		CProduct cProduct = cpDefinition1.getCProduct();
		ProductRole productRole1 = randomProductRole();
		ProductRole productRole2 = randomProductRole();
		ProductRole productRole3 = randomProductRole();
		ProductRole productRole4 = _addProductRole(randomProductRole());

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				_CLASS_NAME_BATCH_ENGINE_IMPORT_TASK_EXECUTOR_IMPL,
				LoggerTestUtil.ERROR)) {

			Assert.assertEquals(
				2,
				_getPostProcessedDocumentsCount(
					() -> {
						ImportTask importTask = _postProductIdProductRoleBatch(
							JSONUtil.putAll(
								JSONUtil.put(
									"productExternalReferenceCode",
									cProduct.getExternalReferenceCode()
								).put(
									"roleId", productRole1.getRoleId()
								),
								JSONUtil.put(
									"productId", cpDefinition2.getCProductId()
								).put(
									"roleId", RandomTestUtil.randomLong()
								),
								JSONUtil.put(
									"externalReferenceCode",
									productRole2.getExternalReferenceCode()),
								JSONUtil.put(
									"productId", cpDefinition2.getCProductId()
								).put(
									"roleId", productRole2.getRoleId()
								),
								JSONUtil.put(
									"productExternalReferenceCode",
									cProduct.getExternalReferenceCode()
								).put(
									"productId", cpDefinition2.getCProductId()
								).put(
									"roleId", productRole3.getRoleId()
								),
								JSONUtil.put(
									"productId", _cpDefinition.getCProductId()
								).put(
									"roleId", productRole4.getRoleId()
								)));

						FailedItem[] failedItems = importTask.getFailedItems();

						Assert.assertEquals(
							Arrays.toString(failedItems), 2,
							failedItems.length);
						Assert.assertEquals(
							Integer.valueOf(2), failedItems[0].getItemIndex());
						Assert.assertEquals(
							Integer.valueOf(3), failedItems[1].getItemIndex());
					}));
		}

		Page<ProductRole> productRolesPage =
			productRoleResource.getProductIdProductRolesPage(
				cpDefinition1.getCProductId(), Pagination.of(1, 10));

		assertEqualsIgnoringOrder(
			Arrays.asList(productRole1, productRole3),
			(List<ProductRole>)productRolesPage.getItems());

		productRolesPage = productRoleResource.getProductIdProductRolesPage(
			cpDefinition2.getCProductId(), Pagination.of(1, 10));

		assertEqualsIgnoringOrder(
			Arrays.asList(productRole2),
			(List<ProductRole>)productRolesPage.getItems());
	}

	private void _testPostProductIdProductRoleBatchWith500ProductRoles()
		throws Exception {

		CPDefinition cpDefinition = _addCPDefinition();

		JSONArray jsonArray = JSONFactoryUtil.createJSONArray();

		for (int i = 0; i < 500; i++) {
			ProductRole productRole = randomProductRole();

			jsonArray.put(
				JSONUtil.put(
					"productId", cpDefinition.getCProductId()
				).put(
					"roleId", productRole.getRoleId()
				));
		}

		Assert.assertEquals(
			1,
			_getPostProcessedDocumentsCount(
				() -> {
					ImportTask importTask = _postProductIdProductRoleBatch(
						jsonArray);

					Assert.assertEquals(
						Integer.valueOf(500),
						importTask.getProcessedItemsCount());
				}));

		Page<ProductRole> productRolesPage =
			productRoleResource.getProductIdProductRolesPage(
				cpDefinition.getCProductId(), Pagination.of(1, 1));

		Assert.assertEquals(500, productRolesPage.getTotalCount());
	}

	private void _testPostProductIdProductRoleBatchWithFeatureFlagDisabled()
		throws Exception {

		CPDefinition cpDefinition = _addCPDefinition();
		ProductRole productRole = randomProductRole();

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				_CLASS_NAME_BATCH_ENGINE_IMPORT_TASK_EXECUTOR_IMPL,
				LoggerTestUtil.ERROR);
			SafeCloseable safeCloseable =
				FeatureFlagTestUtil.setFeatureFlagsWithSafeCloseable(
					false, "LPD-112683")) {

			ImportTask importTask = importTaskResource.postImportTask(
				"com.liferay.headless.commerce.admin.catalog.dto.v1_0." +
					"ProductRole",
				null, null, null, null, null, null, null, null,
				JSONUtil.putAll(
					JSONUtil.put(
						"productId", cpDefinition.getCProductId()
					).put(
						"roleId", productRole.getRoleId()
					)));

			waitForFinish("FAILED", JSONUtil.put("id", importTask.getId()));
		}
	}

	private void _testPostProductIdProductRoleBatchWithoutUpdatePermission()
		throws Exception {

		CommerceCatalog commerceCatalog =
			_commerceCatalogLocalService.addCommerceCatalog(
				RandomTestUtil.randomString(),
				AccountConstants.ACCOUNT_ENTRY_ID_DEFAULT,
				RandomTestUtil.randomString(), "USD", "en_US", false,
				_serviceContext);

		CPDefinition cpDefinition = CPTestUtil.addCPDefinitionFromCatalog(
			commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);

		ProductRoleResource productRoleResource = _getProductRoleResource(
			commerceCatalog.getCommerceCatalogId());

		ProductRole productRole = randomProductRole();

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				_CLASS_NAME_BATCH_ENGINE_IMPORT_TASK_EXECUTOR_IMPL,
				LoggerTestUtil.ERROR)) {

			HttpInvoker.HttpResponse httpResponse =
				productRoleResource.postProductIdProductRoleBatchHttpResponse(
					null,
					JSONUtil.putAll(
						JSONUtil.put(
							"productId", cpDefinition.getCProductId()
						).put(
							"roleId", productRole.getRoleId()
						),
						JSONUtil.put(
							"productId", _cpDefinition.getCProductId()
						).put(
							"roleId", productRole.getRoleId()
						)));

			Assert.assertEquals(202, httpResponse.getStatusCode());

			JSONObject jsonObject = waitForFinish(
				"COMPLETED",
				JSONFactoryUtil.createJSONObject(httpResponse.getContent()));

			ImportTask importTask = importTaskResource.getImportTask(
				jsonObject.getLong("id"));

			FailedItem[] failedItems = importTask.getFailedItems();

			Assert.assertEquals(
				Arrays.toString(failedItems), 1, failedItems.length);
			Assert.assertEquals(
				Integer.valueOf(2), failedItems[0].getItemIndex());
		}

		Page<ProductRole> productRolesPage =
			productRoleResource.getProductIdProductRolesPage(
				cpDefinition.getCProductId(), Pagination.of(1, 10));

		assertEqualsIgnoringOrder(
			Arrays.asList(productRole),
			(List<ProductRole>)productRolesPage.getItems());
	}

	private void _testPostProductIdProductRoleWithExistingProductRole()
		throws Exception {

		ProductRole productRole1 = productRoleResource.postProductIdProductRole(
			_cpDefinition.getCProductId(), randomProductRole());

		ProductRole productRole2 = productRoleResource.postProductIdProductRole(
			_cpDefinition.getCProductId(),
			new ProductRole() {
				{
					externalReferenceCode =
						productRole1.getExternalReferenceCode();
				}
			});

		Assert.assertEquals(productRole1.getId(), productRole2.getId());
	}

	private void _testPostProductIdProductRoleWithNonexistentProduct()
		throws Exception {

		assertHttpResponseStatusCode(
			404,
			productRoleResource.postProductIdProductRoleHttpResponse(
				RandomTestUtil.randomLong(), randomProductRole()));
	}

	private void _testPostProductIdProductRoleWithNonexistentRole()
		throws Exception {

		assertHttpResponseStatusCode(
			400,
			productRoleResource.postProductIdProductRoleHttpResponse(
				_cpDefinition.getCProductId(),
				new ProductRole() {
					{
						externalReferenceCode = RandomTestUtil.randomString();
					}
				}));
	}

	private void _testPostProductIdProductRoleWithProductVersioning()
		throws Exception {

		try (CompanyConfigurationTemporarySwapper
				companyConfigurationTemporarySwapper =
					new CompanyConfigurationTemporarySwapper(
						testCompany.getCompanyId(),
						CProductVersionConfiguration.class.getName(),
						HashMapDictionaryBuilder.<String, Object>put(
							"enabled", true
						).build())) {

			CPDefinition cpDefinition1 = CPTestUtil.addCPDefinitionFromCatalog(
				_commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, null,
				null, false, false, WorkflowConstants.STATUS_APPROVED,
				_serviceContext);

			CPDefinition cpDefinition2 = _copyCPDefinition(cpDefinition1);

			ProductRole productRole =
				productRoleResource.postProductIdProductRole(
					cpDefinition1.getCProductId(), randomProductRole());

			_cpDefinitionLocalService.updateStatus(
				TestPropsValues.getUserId(), cpDefinition2.getCPDefinitionId(),
				WorkflowConstants.STATUS_APPROVED, _serviceContext,
				new HashMap<>());

			Page<ProductRole> productRolesPage =
				productRoleResource.getProductIdProductRolesPage(
					cpDefinition1.getCProductId(), Pagination.of(1, 10));

			assertEqualsIgnoringOrder(
				Arrays.asList(productRole),
				(List<ProductRole>)productRolesPage.getItems());
			Assert.assertEquals(1, productRolesPage.getTotalCount());
		}
	}

	private void _testPostProductIdProductRoleWithoutUpdatePermission()
		throws Exception {

		ProductRoleResource productRoleResource = _getProductRoleResource();

		assertHttpResponseStatusCode(
			403,
			productRoleResource.postProductIdProductRoleHttpResponse(
				_cpDefinition.getCProductId(), randomProductRole()));
	}

	private static final String
		_CLASS_NAME_BATCH_ENGINE_IMPORT_TASK_EXECUTOR_IMPL =
			"com.liferay.batch.engine.internal." +
				"BatchEngineImportTaskExecutorImpl";

	@Inject
	private AccountEntryLocalService _accountEntryLocalService;

	private CommerceCatalog _commerceCatalog;

	@Inject
	private CommerceCatalogLocalService _commerceCatalogLocalService;

	private CPDefinition _cpDefinition;

	@Inject
	private CPDefinitionLocalService _cpDefinitionLocalService;

	@Inject
	private CPDefinitionVisibilityRelLocalService
		_cpDefinitionVisibilityRelLocalService;

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	@Inject
	private RoleLocalService _roleLocalService;

	private ServiceContext _serviceContext;

}