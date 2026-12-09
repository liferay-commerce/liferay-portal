/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.product.configuration.CProductVersionConfiguration;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CProduct;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CPDefinitionService;
import com.liferay.commerce.product.service.CommerceCatalogLocalService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.product.type.simple.constants.SimpleCPTypeConstants;
import com.liferay.portal.configuration.test.util.CompanyConfigurationTemporarySwapper;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.search.BaseModelSearchResult;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.ServiceContextThreadLocal;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import java.util.Date;
import java.util.List;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Andrea Sbarra
 */
@RunWith(Arquillian.class)
public class CPDefinitionServiceTest {

	@ClassRule
	@Rule
	public static final LiferayIntegrationTestRule liferayIntegrationTestRule =
		new LiferayIntegrationTestRule();

	@Before
	public void setUp() throws Exception {
		_role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);
		_user = UserTestUtil.addUser();

		_userLocalService.addRoleUser(_role.getRoleId(), _user);

		ServiceContextThreadLocal.pushServiceContext(
			ServiceContextTestUtil.getServiceContext(
				TestPropsValues.getGroupId(), _user.getUserId()));
	}

	@After
	public void tearDown() throws Exception {
		ServiceContextThreadLocal.popServiceContext();
	}

	@Test
	public void testCloneCPDefinition() throws Exception {
		CommerceCatalog commerceCatalog1 = _addCommerceCatalog();

		_resourcePermissionLocalService.setResourcePermissions(
			commerceCatalog1.getCompanyId(), CommerceCatalog.class.getName(),
			ResourceConstants.SCOPE_INDIVIDUAL,
			String.valueOf(commerceCatalog1.getCommerceCatalogId()),
			_role.getRoleId(),
			new String[] {ActionKeys.UPDATE, ActionKeys.VIEW});

		CPDefinition cpDefinition1 = CPTestUtil.addCPDefinitionFromCatalog(
			commerceCatalog1.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);

		CommerceCatalog commerceCatalog2 = _addCommerceCatalog();

		CPDefinition cpDefinition2 = CPTestUtil.addCPDefinitionFromCatalog(
			commerceCatalog2.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			ServiceContext serviceContext =
				ServiceContextTestUtil.getServiceContext(
					commerceCatalog1.getGroupId(), _user.getUserId());

			PrincipalException.MustHavePermission principalException =
				Assert.assertThrows(
					PrincipalException.MustHavePermission.class,
					() -> _cpDefinitionService.cloneCPDefinition(
						cpDefinition2.getCPDefinitionId(),
						commerceCatalog1.getGroupId(), serviceContext));

			Assert.assertEquals(
				commerceCatalog2.getCommerceCatalogId(),
				principalException.resourceId);

			CPDefinition cpDefinition3 = _cpDefinitionService.cloneCPDefinition(
				cpDefinition1.getCPDefinitionId(),
				commerceCatalog1.getGroupId(), serviceContext);

			Assert.assertNotEquals(
				cpDefinition1.getCProductId(), cpDefinition3.getCProductId());
			Assert.assertEquals(
				commerceCatalog1.getGroupId(), cpDefinition3.getGroupId());
		}
	}

	@Test
	public void testCopyCPDefinition() throws Exception {
		CommerceCatalog commerceCatalog1 = _addCommerceCatalog();

		_resourcePermissionLocalService.setResourcePermissions(
			commerceCatalog1.getCompanyId(), CommerceCatalog.class.getName(),
			ResourceConstants.SCOPE_INDIVIDUAL,
			String.valueOf(commerceCatalog1.getCommerceCatalogId()),
			_role.getRoleId(),
			new String[] {ActionKeys.UPDATE, ActionKeys.VIEW});

		CPDefinition cpDefinition1 = CPTestUtil.addCPDefinitionFromCatalog(
			commerceCatalog1.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);

		CommerceCatalog commerceCatalog2 = _addCommerceCatalog();

		CPDefinition cpDefinition2 = CPTestUtil.addCPDefinitionFromCatalog(
			commerceCatalog2.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);

		try (CompanyConfigurationTemporarySwapper
				companyConfigurationTemporarySwapper =
					new CompanyConfigurationTemporarySwapper(
						TestPropsValues.getCompanyId(),
						CProductVersionConfiguration.class.getName(),
						HashMapDictionaryBuilder.<String, Object>put(
							"enabled", true
						).put(
							"versionThreshold", 2
						).build());
			ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			PrincipalException.MustHavePermission principalException =
				Assert.assertThrows(
					PrincipalException.MustHavePermission.class,
					() -> _cpDefinitionService.copyCPDefinition(
						cpDefinition2.getCPDefinitionId(),
						commerceCatalog1.getGroupId(),
						WorkflowConstants.STATUS_DRAFT));

			Assert.assertEquals(
				commerceCatalog2.getCommerceCatalogId(),
				principalException.resourceId);

			CProduct cProduct = cpDefinition2.getCProduct();

			Assert.assertEquals(1, cProduct.getLatestVersion());
			Assert.assertEquals(
				cpDefinition2.getCPDefinitionId(),
				cProduct.getPublishedCPDefinitionId());

			CPDefinition cpDefinition3 = _cpDefinitionService.copyCPDefinition(
				cpDefinition1.getCPDefinitionId(),
				commerceCatalog1.getGroupId(), WorkflowConstants.STATUS_DRAFT);

			Assert.assertNotEquals(
				cpDefinition1.getCPDefinitionId(),
				cpDefinition3.getCPDefinitionId());
			Assert.assertEquals(
				cpDefinition1.getCProductId(), cpDefinition3.getCProductId());
			Assert.assertEquals(
				commerceCatalog1.getGroupId(), cpDefinition3.getGroupId());
		}
	}

	@Test
	public void testSearchCPDefinitions() throws Exception {
		CommerceCatalog commerceCatalog1 = _addCommerceCatalog();

		_resourcePermissionLocalService.setResourcePermissions(
			commerceCatalog1.getCompanyId(), CommerceCatalog.class.getName(),
			ResourceConstants.SCOPE_INDIVIDUAL,
			String.valueOf(commerceCatalog1.getCommerceCatalogId()),
			_role.getRoleId(), new String[] {ActionKeys.VIEW});

		CPDefinition cpDefinition1 = CPTestUtil.addCPDefinitionFromCatalog(
			commerceCatalog1.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);
		CPDefinition cpDefinition2 = _addDraftCPDefinition(
			commerceCatalog1.getGroupId());

		CommerceCatalog commerceCatalog2 = _addCommerceCatalog();

		CPDefinition cpDefinition3 = CPTestUtil.addCPDefinitionFromCatalog(
			commerceCatalog2.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);
		CPDefinition cpDefinition4 = _addDraftCPDefinition(
			commerceCatalog2.getGroupId());

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				TestPropsValues.getUser())) {

			BaseModelSearchResult<CPDefinition> baseModelSearchResult =
				_cpDefinitionService.searchCPDefinitions(
					TestPropsValues.getCompanyId(), null,
					WorkflowConstants.STATUS_ANY, true, QueryUtil.ALL_POS,
					QueryUtil.ALL_POS, null);

			List<CPDefinition> cpDefinitions =
				baseModelSearchResult.getBaseModels();

			Assert.assertTrue(cpDefinitions.contains(cpDefinition1));
			Assert.assertTrue(cpDefinitions.contains(cpDefinition2));
			Assert.assertTrue(cpDefinitions.contains(cpDefinition3));
			Assert.assertTrue(cpDefinitions.contains(cpDefinition4));
		}

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			BaseModelSearchResult<CPDefinition> baseModelSearchResult =
				_cpDefinitionService.searchCPDefinitions(
					TestPropsValues.getCompanyId(), null,
					WorkflowConstants.STATUS_ANY, true, QueryUtil.ALL_POS,
					QueryUtil.ALL_POS, null);

			List<CPDefinition> cpDefinitions =
				baseModelSearchResult.getBaseModels();

			Assert.assertTrue(cpDefinitions.contains(cpDefinition1));
			Assert.assertTrue(cpDefinitions.contains(cpDefinition2));
			Assert.assertFalse(cpDefinitions.contains(cpDefinition3));
			Assert.assertFalse(cpDefinitions.contains(cpDefinition4));
		}

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				UserTestUtil.addUser())) {

			BaseModelSearchResult<CPDefinition> baseModelSearchResult =
				_cpDefinitionService.searchCPDefinitions(
					TestPropsValues.getCompanyId(), null,
					WorkflowConstants.STATUS_ANY, true, QueryUtil.ALL_POS,
					QueryUtil.ALL_POS, null);

			List<CPDefinition> cpDefinitions =
				baseModelSearchResult.getBaseModels();

			Assert.assertTrue(cpDefinitions.contains(cpDefinition1));
			Assert.assertFalse(cpDefinitions.contains(cpDefinition2));
			Assert.assertTrue(cpDefinitions.contains(cpDefinition3));
			Assert.assertFalse(cpDefinitions.contains(cpDefinition4));

			baseModelSearchResult = _cpDefinitionService.searchCPDefinitions(
				TestPropsValues.getCompanyId(), null, null, null,
				QueryUtil.ALL_POS, QueryUtil.ALL_POS, null);

			Assert.assertEquals(0, baseModelSearchResult.getLength());
		}
	}

	private CommerceCatalog _addCommerceCatalog() throws Exception {
		return _commerceCatalogLocalService.addCommerceCatalog(
			null, RandomTestUtil.randomString(), RandomTestUtil.randomString(),
			LocaleUtil.US.getDisplayLanguage(),
			ServiceContextTestUtil.getServiceContext(
				TestPropsValues.getGroupId()));
	}

	private CPDefinition _addDraftCPDefinition(long groupId) throws Exception {
		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext(groupId);

		serviceContext.setWorkflowAction(WorkflowConstants.ACTION_SAVE_DRAFT);

		return CPTestUtil.addCPDefinitionFromCatalog(
			groupId, SimpleCPTypeConstants.NAME, new Date(), null, false, false,
			WorkflowConstants.STATUS_DRAFT, serviceContext);
	}

	@Inject
	private CommerceCatalogLocalService _commerceCatalogLocalService;

	@Inject
	private CPDefinitionService _cpDefinitionService;

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	private Role _role;
	private User _user;

	@Inject
	private UserLocalService _userLocalService;

}