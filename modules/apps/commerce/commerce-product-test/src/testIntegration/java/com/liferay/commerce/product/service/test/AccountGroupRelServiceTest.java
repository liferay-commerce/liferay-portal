/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.service.test;

import com.liferay.account.model.AccountGroup;
import com.liferay.account.model.AccountGroupRel;
import com.liferay.account.service.AccountGroupLocalService;
import com.liferay.account.service.AccountGroupRelLocalService;
import com.liferay.account.service.AccountGroupRelService;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CommerceCatalogLocalService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.product.type.simple.constants.SimpleCPTypeConstants;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Fabio Monaco
 */
@RunWith(Arquillian.class)
public class AccountGroupRelServiceTest {

	@ClassRule
	@Rule
	public static final LiferayIntegrationTestRule liferayIntegrationTestRule =
		new LiferayIntegrationTestRule();

	@Before
	public void setUp() throws Exception {
		_accountGroup = _accountGroupLocalService.addAccountGroup(
			StringPool.BLANK, TestPropsValues.getUserId(), null,
			RandomTestUtil.randomString(),
			ServiceContextTestUtil.getServiceContext());

		_commerceCatalog = _commerceCatalogLocalService.addCommerceCatalog(
			null, RandomTestUtil.randomString(), RandomTestUtil.randomString(),
			LocaleUtil.US.getDisplayLanguage(),
			ServiceContextTestUtil.getServiceContext(
				TestPropsValues.getGroupId()));

		_cpDefinition = CPTestUtil.addCPDefinitionFromCatalog(
			_commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);

		_role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		_setResourcePermissions(_commerceCatalog, ActionKeys.VIEW);

		_user = UserTestUtil.addUser();

		_userLocalService.addRoleUser(_role.getRoleId(), _user);
	}

	@Test
	public void testAddAccountGroupRel() throws Exception {
		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			PrincipalException.MustHavePermission principalException =
				Assert.assertThrows(
					PrincipalException.MustHavePermission.class,
					() -> _accountGroupRelService.addAccountGroupRel(
						_accountGroup.getAccountGroupId(),
						CPDefinition.class.getName(),
						_cpDefinition.getCPDefinitionId()));

			Assert.assertEquals(
				_commerceCatalog.getCommerceCatalogId(),
				principalException.resourceId);
		}

		_setResourcePermissions(_commerceCatalog, ActionKeys.UPDATE);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			_accountGroupRelService.addAccountGroupRel(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				_cpDefinition.getCPDefinitionId());
		}

		Assert.assertNotNull(
			_accountGroupRelLocalService.fetchAccountGroupRel(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				_cpDefinition.getCPDefinitionId()));
	}

	@Test
	public void testAddAccountGroupRels() throws Exception {
		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			PrincipalException.MustHavePermission principalException =
				Assert.assertThrows(
					PrincipalException.MustHavePermission.class,
					() -> _accountGroupRelService.addAccountGroupRels(
						_accountGroup.getAccountGroupId(),
						CPDefinition.class.getName(),
						new long[] {_cpDefinition.getCPDefinitionId()}));

			Assert.assertEquals(
				_commerceCatalog.getCommerceCatalogId(),
				principalException.resourceId);
		}

		_setResourcePermissions(_commerceCatalog, ActionKeys.UPDATE);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			_accountGroupRelService.addAccountGroupRels(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				new long[] {_cpDefinition.getCPDefinitionId()});
		}

		Assert.assertNotNull(
			_accountGroupRelLocalService.fetchAccountGroupRel(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				_cpDefinition.getCPDefinitionId()));
	}

	@Test
	public void testAddAccountGroupRelsWithMixedPermissions() throws Exception {
		_setResourcePermissions(_commerceCatalog, ActionKeys.UPDATE);

		CommerceCatalog commerceCatalog =
			_commerceCatalogLocalService.addCommerceCatalog(
				null, RandomTestUtil.randomString(),
				RandomTestUtil.randomString(),
				LocaleUtil.US.getDisplayLanguage(),
				ServiceContextTestUtil.getServiceContext(
					TestPropsValues.getGroupId()));

		CPDefinition cpDefinition1 = CPTestUtil.addCPDefinitionFromCatalog(
			commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);

		CPDefinition cpDefinition2 = CPTestUtil.addCPDefinitionFromCatalog(
			_commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);

		long[] cpDefinitionIds = {
			_cpDefinition.getCPDefinitionId(),
			cpDefinition1.getCPDefinitionId(), cpDefinition2.getCPDefinitionId()
		};

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			PrincipalException.MustHavePermission principalException =
				Assert.assertThrows(
					PrincipalException.MustHavePermission.class,
					() -> _accountGroupRelService.addAccountGroupRels(
						_accountGroup.getAccountGroupId(),
						CPDefinition.class.getName(), cpDefinitionIds));

			Assert.assertEquals(
				commerceCatalog.getCommerceCatalogId(),
				principalException.resourceId);
		}

		_setResourcePermissions(commerceCatalog, ActionKeys.UPDATE);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			_accountGroupRelService.addAccountGroupRels(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				cpDefinitionIds);
		}

		Assert.assertNotNull(
			_accountGroupRelLocalService.fetchAccountGroupRel(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				_cpDefinition.getCPDefinitionId()));
		Assert.assertNotNull(
			_accountGroupRelLocalService.fetchAccountGroupRel(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				cpDefinition1.getCPDefinitionId()));
		Assert.assertNotNull(
			_accountGroupRelLocalService.fetchAccountGroupRel(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				cpDefinition2.getCPDefinitionId()));
	}

	@Test
	public void testDeleteAccountGroupRel() throws Exception {
		AccountGroupRel accountGroupRel =
			_accountGroupRelLocalService.addAccountGroupRel(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				_cpDefinition.getCPDefinitionId());

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			PrincipalException.MustHavePermission principalException =
				Assert.assertThrows(
					PrincipalException.MustHavePermission.class,
					() -> _accountGroupRelService.deleteAccountGroupRel(
						accountGroupRel.getAccountGroupRelId()));

			Assert.assertEquals(
				_commerceCatalog.getCommerceCatalogId(),
				principalException.resourceId);
		}

		_setResourcePermissions(_commerceCatalog, ActionKeys.UPDATE);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			_accountGroupRelService.deleteAccountGroupRel(
				accountGroupRel.getAccountGroupRelId());
		}

		Assert.assertNull(
			_accountGroupRelLocalService.fetchAccountGroupRel(
				accountGroupRel.getAccountGroupRelId()));
	}

	@Test
	public void testDeleteAccountGroupRels() throws Exception {
		_accountGroupRelLocalService.addAccountGroupRel(
			_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
			_cpDefinition.getCPDefinitionId());

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			PrincipalException.MustHavePermission principalException =
				Assert.assertThrows(
					PrincipalException.MustHavePermission.class,
					() -> _accountGroupRelService.deleteAccountGroupRels(
						_accountGroup.getAccountGroupId(),
						CPDefinition.class.getName(),
						new long[] {_cpDefinition.getCPDefinitionId()}));

			Assert.assertEquals(
				_commerceCatalog.getCommerceCatalogId(),
				principalException.resourceId);
		}

		_setResourcePermissions(_commerceCatalog, ActionKeys.UPDATE);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			_accountGroupRelService.deleteAccountGroupRels(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				new long[] {_cpDefinition.getCPDefinitionId()});
		}

		Assert.assertNull(
			_accountGroupRelLocalService.fetchAccountGroupRel(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				_cpDefinition.getCPDefinitionId()));
	}

	@Test
	public void testDeleteAccountGroupRelsWithMixedPermissions()
		throws Exception {

		_setResourcePermissions(_commerceCatalog, ActionKeys.UPDATE);

		CommerceCatalog commerceCatalog =
			_commerceCatalogLocalService.addCommerceCatalog(
				null, RandomTestUtil.randomString(),
				RandomTestUtil.randomString(),
				LocaleUtil.US.getDisplayLanguage(),
				ServiceContextTestUtil.getServiceContext(
					TestPropsValues.getGroupId()));

		CPDefinition cpDefinition1 = CPTestUtil.addCPDefinitionFromCatalog(
			commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);

		CPDefinition cpDefinition2 = CPTestUtil.addCPDefinitionFromCatalog(
			_commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, false,
			false);

		long[] cpDefinitionIds = {
			_cpDefinition.getCPDefinitionId(),
			cpDefinition1.getCPDefinitionId(), cpDefinition2.getCPDefinitionId()
		};

		_accountGroupRelLocalService.addAccountGroupRels(
			_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
			cpDefinitionIds);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			PrincipalException.MustHavePermission principalException =
				Assert.assertThrows(
					PrincipalException.MustHavePermission.class,
					() -> _accountGroupRelService.deleteAccountGroupRels(
						_accountGroup.getAccountGroupId(),
						CPDefinition.class.getName(), cpDefinitionIds));

			Assert.assertEquals(
				commerceCatalog.getCommerceCatalogId(),
				principalException.resourceId);
		}

		_setResourcePermissions(commerceCatalog, ActionKeys.UPDATE);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			_accountGroupRelService.deleteAccountGroupRels(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				cpDefinitionIds);
		}

		Assert.assertNull(
			_accountGroupRelLocalService.fetchAccountGroupRel(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				_cpDefinition.getCPDefinitionId()));
		Assert.assertNull(
			_accountGroupRelLocalService.fetchAccountGroupRel(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				cpDefinition1.getCPDefinitionId()));
		Assert.assertNull(
			_accountGroupRelLocalService.fetchAccountGroupRel(
				_accountGroup.getAccountGroupId(), CPDefinition.class.getName(),
				cpDefinition2.getCPDefinitionId()));
	}

	private void _setResourcePermissions(
			CommerceCatalog commerceCatalog, String... actionIds)
		throws Exception {

		_resourcePermissionLocalService.setResourcePermissions(
			commerceCatalog.getCompanyId(), CommerceCatalog.class.getName(),
			ResourceConstants.SCOPE_INDIVIDUAL,
			String.valueOf(commerceCatalog.getCommerceCatalogId()),
			_role.getRoleId(), actionIds);
	}

	private AccountGroup _accountGroup;

	@Inject
	private AccountGroupLocalService _accountGroupLocalService;

	@Inject
	private AccountGroupRelLocalService _accountGroupRelLocalService;

	@Inject
	private AccountGroupRelService _accountGroupRelService;

	private CommerceCatalog _commerceCatalog;

	@Inject
	private CommerceCatalogLocalService _commerceCatalogLocalService;

	private CPDefinition _cpDefinition;

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	private Role _role;
	private User _user;

	@Inject
	private UserLocalService _userLocalService;

}