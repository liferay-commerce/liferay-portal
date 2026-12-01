/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.resource.v1_0.test;

import com.liferay.account.constants.AccountConstants;
import com.liferay.account.model.AccountEntry;
import com.liferay.account.service.AccountEntryLocalService;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CPDefinitionVisibilityRel;
import com.liferay.commerce.product.model.CProduct;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CPDefinitionVisibilityRelLocalService;
import com.liferay.commerce.product.service.CommerceCatalogLocalService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.product.type.simple.constants.SimpleCPTypeConstants;
import com.liferay.headless.batch.engine.client.dto.v1_0.ImportTask;
import com.liferay.headless.commerce.admin.catalog.client.dto.v1_0.ProductAccount;
import com.liferay.headless.commerce.admin.catalog.client.http.HttpInvoker;
import com.liferay.headless.commerce.admin.catalog.client.pagination.Page;
import com.liferay.headless.commerce.admin.catalog.client.pagination.Pagination;
import com.liferay.headless.commerce.admin.catalog.client.resource.v1_0.ProductAccountResource;
import com.liferay.petra.function.UnsafeRunnable;
import com.liferay.petra.string.StringPool;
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
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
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
public class ProductAccountResourceTest
	extends BaseProductAccountResourceTestCase {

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
	public void testDeleteProductAccount() throws Exception {
		super.testDeleteProductAccount();

		_testDeleteProductAccountWithoutUpdatePermission();
		_testDeleteProductAccountWithProductRole();
	}

	@Override
	@Test
	public void testDeleteProductAccountBatch() throws Exception {
		super.testDeleteProductAccountBatch();

		_testDeleteProductAccountBatchWithProduct();
	}

	@Override
	@Test
	public void testGetProductIdProductAccountsPage() throws Exception {
		super.testGetProductIdProductAccountsPage();

		_testGetProductIdProductAccountsPageWithNonexistentProduct();
	}

	@Override
	@Test
	public void testPostProductIdProductAccount() throws Exception {
		super.testPostProductIdProductAccount();

		_testPostProductIdProductAccountBatch();
		_testPostProductIdProductAccountWithExistingProductAccount();
		_testPostProductIdProductAccountWithNonexistentAccount();
	}

	@Override
	protected String[] getAdditionalAssertFieldNames() {
		return new String[] {"accountId", "externalReferenceCode", "name"};
	}

	@Override
	protected ProductAccount randomProductAccount() throws Exception {
		AccountEntry accountEntry = _accountEntryLocalService.addAccountEntry(
			StringPool.BLANK, TestPropsValues.getUserId(), 0,
			RandomTestUtil.randomString(), RandomTestUtil.randomString(), null,
			RandomTestUtil.randomString() + "@liferay.com", null, null,
			AccountConstants.ACCOUNT_ENTRY_TYPE_BUSINESS,
			WorkflowConstants.STATUS_APPROVED, _serviceContext);

		return new ProductAccount() {
			{
				accountId = accountEntry.getAccountEntryId();
				externalReferenceCode = accountEntry.getExternalReferenceCode();
				name = accountEntry.getName();
			}
		};
	}

	@Override
	protected ProductAccount testDeleteProductAccount_addProductAccount()
		throws Exception {

		return _addProductAccount(randomProductAccount());
	}

	@Override
	protected ProductAccount testDeleteProductAccountBatch_addProductAccount()
		throws Exception {

		return _addProductAccount(randomProductAccount());
	}

	@Override
	protected ProductAccount testGetProductAccount_addProductAccount()
		throws Exception {

		return _addProductAccount(randomProductAccount());
	}

	@Override
	protected ProductAccount
			testGetProductByExternalReferenceCodeProductAccountsPage_addProductAccount(
				String externalReferenceCode, ProductAccount productAccount)
		throws Exception {

		return _addProductAccount(productAccount);
	}

	@Override
	protected String
			testGetProductByExternalReferenceCodeProductAccountsPage_getExternalReferenceCode()
		throws Exception {

		CProduct cProduct = _cpDefinition.getCProduct();

		return cProduct.getExternalReferenceCode();
	}

	@Override
	protected ProductAccount
			testGetProductIdProductAccountsPage_addProductAccount(
				Long id, ProductAccount productAccount)
		throws Exception {

		return _addProductAccount(productAccount);
	}

	@Override
	protected Long testGetProductIdProductAccountsPage_getId()
		throws Exception {

		return _cpDefinition.getCProductId();
	}

	@Override
	protected ProductAccount testGraphQLDeleteProductAccount_addProductAccount()
		throws Exception {

		return _addProductAccount(randomProductAccount());
	}

	@Override
	protected ProductAccount testGraphQLGetProductAccount_addProductAccount()
		throws Exception {

		return _addProductAccount(randomProductAccount());
	}

	@Override
	protected ProductAccount
			testPostProductByExternalReferenceCodeProductAccount_addProductAccount(
				ProductAccount productAccount)
		throws Exception {

		CProduct cProduct = _cpDefinition.getCProduct();

		return productAccountResource.
			postProductByExternalReferenceCodeProductAccount(
				cProduct.getExternalReferenceCode(), productAccount);
	}

	@Override
	protected ProductAccount testPostProductIdProductAccount_addProductAccount(
			ProductAccount productAccount)
		throws Exception {

		return productAccountResource.postProductIdProductAccount(
			_cpDefinition.getCProductId(), productAccount);
	}

	private CPDefinition _addCPDefinition() throws Exception {
		return CPTestUtil.addCPDefinitionFromCatalog(
			_commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);
	}

	private CPDefinitionVisibilityRel _addCPDefinitionVisibilityRel()
		throws Exception {

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		return _cpDefinitionVisibilityRelLocalService.
			addCPDefinitionVisibilityRel(
				null, TestPropsValues.getUserId(),
				_cpDefinition.getCPDefinitionId(), Role.class.getName(),
				role.getRoleId());
	}

	private ProductAccount _addProductAccount(ProductAccount productAccount)
		throws Exception {

		CPDefinitionVisibilityRel cpDefinitionVisibilityRel =
			_cpDefinitionVisibilityRelLocalService.addCPDefinitionVisibilityRel(
				null, TestPropsValues.getUserId(),
				_cpDefinition.getCPDefinitionId(), AccountEntry.class.getName(),
				productAccount.getAccountId());

		return productAccountResource.getProductAccount(
			cpDefinitionVisibilityRel.getCPDefinitionVisibilityRelId());
	}

	private int _getPostProcessedDocumentsCount(
			UnsafeRunnable<Exception> unsafeRunnable)
		throws Exception {

		AtomicInteger postProcessedDocumentsCount = new AtomicInteger();

		Bundle bundle = FrameworkUtil.getBundle(
			ProductAccountResourceTest.class);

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

	private ProductAccountResource _getProductAccountResource()
		throws Exception {

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		RoleTestUtil.addResourcePermission(
			role, CommerceCatalog.class.getName(),
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(testCompany.getCompanyId()), ActionKeys.VIEW);

		String password = RandomTestUtil.randomString();

		User user = UserTestUtil.addUser(testCompany, password);

		_roleLocalService.addUserRole(user.getUserId(), role);

		return ProductAccountResource.builder(
		).authentication(
			user.getEmailAddress(), password
		).endpoint(
			testCompany.getVirtualHostname(),
			PortalUtil.getPortalServerPort(false), "http"
		).locale(
			LocaleUtil.getDefault()
		).build();
	}

	private ImportTask _postProductIdProductAccountBatch(JSONArray jsonArray)
		throws Exception {

		HttpInvoker.HttpResponse httpResponse =
			productAccountResource.postProductIdProductAccountBatchHttpResponse(
				null, jsonArray);

		Assert.assertEquals(202, httpResponse.getStatusCode());

		JSONObject jsonObject = waitForFinish(
			"COMPLETED",
			JSONFactoryUtil.createJSONObject(httpResponse.getContent()));

		return importTaskResource.getImportTask(jsonObject.getLong("id"));
	}

	private void _testDeleteProductAccountBatchWithProduct() throws Exception {
		ProductAccount productAccount1 = _addProductAccount(
			randomProductAccount());
		ProductAccount productAccount2 = _addProductAccount(
			randomProductAccount());

		CPDefinition cpDefinition = _addCPDefinition();

		ProductAccount productAccount3 =
			productAccountResource.postProductIdProductAccount(
				cpDefinition.getCProductId(), productAccount2);

		ProductAccount productAccount4 = randomProductAccount();
		ProductAccount productAccount5 = _addProductAccount(
			randomProductAccount());

		CProduct cProduct = _cpDefinition.getCProduct();

		Assert.assertEquals(
			1,
			_getPostProcessedDocumentsCount(
				() -> {
					HttpInvoker.HttpResponse httpResponse =
						productAccountResource.
							deleteProductAccountBatchHttpResponse(
								null,
								JSONUtil.putAll(
									JSONUtil.put(
										"externalReferenceCode",
										productAccount1.
											getExternalReferenceCode()
									).put(
										"productExternalReferenceCode",
										cProduct.getExternalReferenceCode()
									),
									JSONUtil.put(
										"accountId",
										productAccount2.getAccountId()
									).put(
										"productId",
										_cpDefinition.getCProductId()
									),
									JSONUtil.put(
										"accountId",
										productAccount4.getAccountId()
									).put(
										"productId",
										cpDefinition.getCProductId()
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
			productAccountResource.getProductAccountHttpResponse(
				productAccount1.getId()));
		assertHttpResponseStatusCode(
			404,
			productAccountResource.getProductAccountHttpResponse(
				productAccount2.getId()));
		assertHttpResponseStatusCode(
			200,
			productAccountResource.getProductAccountHttpResponse(
				productAccount3.getId()));
		assertHttpResponseStatusCode(
			200,
			productAccountResource.getProductAccountHttpResponse(
				productAccount5.getId()));
	}

	private void _testDeleteProductAccountWithProductRole() throws Exception {
		CPDefinitionVisibilityRel cpDefinitionVisibilityRel =
			_addCPDefinitionVisibilityRel();

		assertHttpResponseStatusCode(
			404,
			productAccountResource.deleteProductAccountHttpResponse(
				cpDefinitionVisibilityRel.getCPDefinitionVisibilityRelId()));
	}

	private void _testDeleteProductAccountWithoutUpdatePermission()
		throws Exception {

		ProductAccount productAccount = _addProductAccount(
			randomProductAccount());

		ProductAccountResource productAccountResource =
			_getProductAccountResource();

		assertHttpResponseStatusCode(
			403,
			productAccountResource.deleteProductAccountHttpResponse(
				productAccount.getId()));
	}

	private void _testGetProductIdProductAccountsPageWithNonexistentProduct()
		throws Exception {

		Page<ProductAccount> productAccountsPage =
			productAccountResource.getProductIdProductAccountsPage(
				RandomTestUtil.randomLong(), Pagination.of(1, 10));

		Assert.assertEquals(0, productAccountsPage.getTotalCount());
	}

	private void _testPostProductIdProductAccountBatch() throws Exception {
		CPDefinition cpDefinition1 = _addCPDefinition();
		CPDefinition cpDefinition2 = _addCPDefinition();

		CProduct cProduct = cpDefinition1.getCProduct();
		ProductAccount productAccount1 = randomProductAccount();
		ProductAccount productAccount2 = randomProductAccount();
		ProductAccount productAccount3 = _addProductAccount(
			randomProductAccount());

		Assert.assertEquals(
			2,
			_getPostProcessedDocumentsCount(
				() -> {
					ImportTask importTask = _postProductIdProductAccountBatch(
						JSONUtil.putAll(
							JSONUtil.put(
								"accountId", productAccount1.getAccountId()
							).put(
								"productExternalReferenceCode",
								cProduct.getExternalReferenceCode()
							),
							JSONUtil.put(
								"externalReferenceCode",
								productAccount2.getExternalReferenceCode()
							).put(
								"productId", cpDefinition2.getCProductId()
							),
							JSONUtil.put(
								"accountId", productAccount3.getAccountId()
							).put(
								"productId", _cpDefinition.getCProductId()
							)));

					Assert.assertEquals(
						Arrays.toString(importTask.getFailedItems()), 0,
						importTask.getFailedItems().length);
				}));

		Page<ProductAccount> productAccountsPage =
			productAccountResource.getProductIdProductAccountsPage(
				cpDefinition1.getCProductId(), Pagination.of(1, 10));

		assertEqualsIgnoringOrder(
			Arrays.asList(productAccount1),
			(List<ProductAccount>)productAccountsPage.getItems());

		productAccountsPage =
			productAccountResource.getProductIdProductAccountsPage(
				cpDefinition2.getCProductId(), Pagination.of(1, 10));

		assertEqualsIgnoringOrder(
			Arrays.asList(productAccount2),
			(List<ProductAccount>)productAccountsPage.getItems());
	}

	private void _testPostProductIdProductAccountWithExistingProductAccount()
		throws Exception {

		ProductAccount productAccount1 =
			productAccountResource.postProductIdProductAccount(
				_cpDefinition.getCProductId(), randomProductAccount());

		ProductAccount productAccount2 =
			productAccountResource.postProductIdProductAccount(
				_cpDefinition.getCProductId(),
				new ProductAccount() {
					{
						externalReferenceCode =
							productAccount1.getExternalReferenceCode();
					}
				});

		Assert.assertEquals(productAccount1.getId(), productAccount2.getId());
	}

	private void _testPostProductIdProductAccountWithNonexistentAccount()
		throws Exception {

		assertHttpResponseStatusCode(
			400,
			productAccountResource.postProductIdProductAccountHttpResponse(
				_cpDefinition.getCProductId(),
				new ProductAccount() {
					{
						externalReferenceCode = RandomTestUtil.randomString();
					}
				}));
	}

	@Inject
	private AccountEntryLocalService _accountEntryLocalService;

	private CommerceCatalog _commerceCatalog;

	@Inject
	private CommerceCatalogLocalService _commerceCatalogLocalService;

	private CPDefinition _cpDefinition;

	@Inject
	private CPDefinitionVisibilityRelLocalService
		_cpDefinitionVisibilityRelLocalService;

	@Inject
	private RoleLocalService _roleLocalService;

	private ServiceContext _serviceContext;

}