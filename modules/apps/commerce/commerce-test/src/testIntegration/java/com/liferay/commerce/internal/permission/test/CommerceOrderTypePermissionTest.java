/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.permission.test;

import com.liferay.account.constants.AccountConstants;
import com.liferay.account.constants.AccountRoleConstants;
import com.liferay.account.manager.CurrentAccountEntryManager;
import com.liferay.account.model.AccountEntry;
import com.liferay.account.service.AccountEntryLocalService;
import com.liferay.account.service.AccountEntryUserRelLocalService;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.commerce.permission.CommerceOrderTypePermission;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.service.CommerceOrderTypeLocalService;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.commerce.util.CommerceGroupThreadLocal;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupConstants;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.UserGroupRoleLocalService;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.DataGuard;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Fabio Monaco
 */
@DataGuard(scope = DataGuard.Scope.METHOD)
@RunWith(Arquillian.class)
public class CommerceOrderTypePermissionTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_group = GroupTestUtil.addGroup();

		CommerceCurrency commerceCurrency =
			CommerceCurrencyTestUtil.addCommerceCurrency(_group.getCompanyId());

		_commerceChannel = CommerceTestUtil.addCommerceChannel(
			_group.getGroupId(), commerceCurrency.getCode());

		_commerceOrderType =
			_commerceOrderTypeLocalService.addCommerceOrderType(
				RandomTestUtil.randomString(), TestPropsValues.getUserId(),
				RandomTestUtil.randomLocaleStringMap(),
				RandomTestUtil.randomLocaleStringMap(), true, 1, 1, 2020, 0, 0,
				0, 0, 0, 0, 0, 0, true,
				ServiceContextTestUtil.getServiceContext(_group.getGroupId()));
	}

	@Test
	public void testContains() throws Exception {
		_testContainsWithAccountBuyer();
		_testContainsWithCompanyScopeResourcePermission();
		_testContainsWithGroupScopeResourcePermission();
		_testContainsWithGroupTemplateScopeResourcePermission();
		_testContainsWithGuestUser();
		_testContainsWithIndividualScopeResourcePermission();
		_testContainsWithSiteAdministrator();
		_testContainsWithSiteAdministratorAndAccountBuyer();
		_testContainsWithSiteMember();
		_testContainsWithSiteOwner();
	}

	private void _addAccountBuyer(User user) throws Exception {
		AccountEntry accountEntry = _accountEntryLocalService.addAccountEntry(
			null, TestPropsValues.getUserId(),
			AccountConstants.PARENT_ACCOUNT_ENTRY_ID_DEFAULT,
			RandomTestUtil.randomString(), null, null,
			RandomTestUtil.randomString() + "@liferay.com", null, null,
			AccountConstants.ACCOUNT_ENTRY_TYPE_BUSINESS,
			WorkflowConstants.STATUS_APPROVED,
			ServiceContextTestUtil.getServiceContext(_group.getGroupId()));

		_accountEntryUserRelLocalService.addAccountEntryUserRel(
			accountEntry.getAccountEntryId(), user.getUserId());

		Role role = _roleLocalService.getRole(
			_group.getCompanyId(),
			AccountRoleConstants.ROLE_NAME_ACCOUNT_BUYER);

		_userGroupRoleLocalService.addUserGroupRole(
			user.getUserId(), accountEntry.getAccountEntryGroupId(),
			role.getRoleId());

		_currentAccountEntryManager.setCurrentAccountEntry(
			accountEntry.getAccountEntryId(), _commerceChannel.getGroupId(),
			user.getUserId());
		_currentAccountEntryManager.setCurrentAccountEntry(
			accountEntry.getAccountEntryId(), _group.getGroupId(),
			user.getUserId());
	}

	private boolean _hasPermission(String actionId, long groupId, User user)
		throws Exception {

		try (SafeCloseable safeCloseable =
				CommerceGroupThreadLocal.setCommerceGroupWithSafeCloseable(
					groupId)) {

			return _commerceOrderTypePermission.contains(
				PermissionCheckerFactoryUtil.create(user), _commerceOrderType,
				actionId);
		}
	}

	private void _testContainsWithAccountBuyer() throws Exception {
		User user = UserTestUtil.addUser();

		_addAccountBuyer(user);

		Assert.assertFalse(
			_hasPermission(
				ActionKeys.UPDATE, _commerceChannel.getGroupId(), user));
		Assert.assertTrue(
			_hasPermission(
				ActionKeys.VIEW, _commerceChannel.getGroupId(), user));
		Assert.assertFalse(
			_hasPermission(ActionKeys.UPDATE, _group.getGroupId(), user));
		Assert.assertTrue(
			_hasPermission(ActionKeys.VIEW, _group.getGroupId(), user));
	}

	private void _testContainsWithCompanyScopeResourcePermission()
		throws Exception {

		User user = UserTestUtil.addGroupAdminUser(_group);

		_roleLocalService.addUserRole(
			user.getUserId(),
			RoleTestUtil.addRole(
				RandomTestUtil.randomString(), RoleConstants.TYPE_REGULAR,
				CommerceOrderType.class.getName(),
				ResourceConstants.SCOPE_COMPANY,
				String.valueOf(_group.getCompanyId()), ActionKeys.VIEW));

		Assert.assertFalse(_hasPermission(ActionKeys.UPDATE, 0, user));
		Assert.assertTrue(_hasPermission(ActionKeys.VIEW, 0, user));
		Assert.assertFalse(
			_hasPermission(ActionKeys.UPDATE, _group.getGroupId(), user));
		Assert.assertTrue(
			_hasPermission(ActionKeys.VIEW, _group.getGroupId(), user));
	}

	private void _testContainsWithGroupScopeResourcePermission()
		throws Exception {

		User user = UserTestUtil.addGroupAdminUser(_group);

		_roleLocalService.addUserRole(
			user.getUserId(),
			RoleTestUtil.addRole(
				RandomTestUtil.randomString(), RoleConstants.TYPE_REGULAR,
				CommerceOrderType.class.getName(),
				ResourceConstants.SCOPE_GROUP,
				String.valueOf(_group.getGroupId()), ActionKeys.VIEW));

		Assert.assertFalse(
			_hasPermission(ActionKeys.UPDATE, _group.getGroupId(), user));
		Assert.assertTrue(
			_hasPermission(ActionKeys.VIEW, _group.getGroupId(), user));
	}

	private void _testContainsWithGroupTemplateScopeResourcePermission()
		throws Exception {

		Role role = RoleTestUtil.addRole(
			RandomTestUtil.randomString(), RoleConstants.TYPE_SITE,
			CommerceOrderType.class.getName(),
			ResourceConstants.SCOPE_GROUP_TEMPLATE,
			String.valueOf(GroupConstants.DEFAULT_PARENT_GROUP_ID),
			ActionKeys.VIEW);

		User user = UserTestUtil.addGroupAdminUser(_group);

		_userGroupRoleLocalService.addUserGroupRole(
			user.getUserId(), _group.getGroupId(), role.getRoleId());

		Assert.assertFalse(
			_hasPermission(ActionKeys.UPDATE, _group.getGroupId(), user));
		Assert.assertTrue(
			_hasPermission(ActionKeys.VIEW, _group.getGroupId(), user));
	}

	private void _testContainsWithGuestUser() throws Exception {
		User user = _userLocalService.getGuestUser(_group.getCompanyId());

		Assert.assertFalse(
			_hasPermission(
				ActionKeys.VIEW, _commerceChannel.getGroupId(), user));
		Assert.assertFalse(
			_hasPermission(ActionKeys.VIEW, _group.getGroupId(), user));
	}

	private void _testContainsWithIndividualScopeResourcePermission()
		throws Exception {

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		_resourcePermissionLocalService.setResourcePermissions(
			_group.getCompanyId(), CommerceOrderType.class.getName(),
			ResourceConstants.SCOPE_INDIVIDUAL,
			String.valueOf(_commerceOrderType.getCommerceOrderTypeId()),
			role.getRoleId(), new String[] {ActionKeys.VIEW});

		User user = UserTestUtil.addGroupAdminUser(_group);

		_roleLocalService.addUserRole(user.getUserId(), role.getRoleId());

		Assert.assertFalse(
			_hasPermission(ActionKeys.UPDATE, _group.getGroupId(), user));
		Assert.assertTrue(
			_hasPermission(ActionKeys.VIEW, _group.getGroupId(), user));
	}

	private void _testContainsWithSiteAdministrator() throws Exception {
		User user = UserTestUtil.addGroupAdminUser(_group);

		Assert.assertFalse(_hasPermission(ActionKeys.VIEW, 0, user));
		Assert.assertFalse(
			_hasPermission(
				ActionKeys.VIEW, _commerceChannel.getGroupId(), user));
		Assert.assertFalse(
			_hasPermission(ActionKeys.DELETE, _group.getGroupId(), user));
		Assert.assertFalse(
			_hasPermission(ActionKeys.UPDATE, _group.getGroupId(), user));
		Assert.assertFalse(
			_hasPermission(ActionKeys.VIEW, _group.getGroupId(), user));
	}

	private void _testContainsWithSiteAdministratorAndAccountBuyer()
		throws Exception {

		User user = UserTestUtil.addGroupAdminUser(_group);

		_addAccountBuyer(user);

		Assert.assertFalse(
			_hasPermission(ActionKeys.UPDATE, _group.getGroupId(), user));
		Assert.assertTrue(
			_hasPermission(ActionKeys.VIEW, _group.getGroupId(), user));
	}

	private void _testContainsWithSiteMember() throws Exception {
		User user = UserTestUtil.addUser(_group.getGroupId());

		Assert.assertFalse(_hasPermission(ActionKeys.VIEW, 0, user));
		Assert.assertFalse(
			_hasPermission(ActionKeys.VIEW, _group.getGroupId(), user));
	}

	private void _testContainsWithSiteOwner() throws Exception {
		User user = UserTestUtil.addGroupOwnerUser(_group);

		Assert.assertFalse(
			_hasPermission(ActionKeys.DELETE, _group.getGroupId(), user));
		Assert.assertFalse(
			_hasPermission(ActionKeys.UPDATE, _group.getGroupId(), user));
		Assert.assertFalse(
			_hasPermission(ActionKeys.VIEW, _group.getGroupId(), user));
	}

	@Inject
	private AccountEntryLocalService _accountEntryLocalService;

	@Inject
	private AccountEntryUserRelLocalService _accountEntryUserRelLocalService;

	private CommerceChannel _commerceChannel;
	private CommerceOrderType _commerceOrderType;

	@Inject
	private CommerceOrderTypeLocalService _commerceOrderTypeLocalService;

	@Inject
	private CommerceOrderTypePermission _commerceOrderTypePermission;

	@Inject
	private CurrentAccountEntryManager _currentAccountEntryManager;

	private Group _group;

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	@Inject
	private RoleLocalService _roleLocalService;

	@Inject
	private UserGroupRoleLocalService _userGroupRoleLocalService;

	@Inject
	private UserLocalService _userLocalService;

}