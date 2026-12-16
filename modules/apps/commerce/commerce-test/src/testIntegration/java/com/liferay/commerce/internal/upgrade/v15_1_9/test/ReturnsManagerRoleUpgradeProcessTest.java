/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.upgrade.v15_1_9.test;

import com.liferay.account.constants.AccountRoleConstants;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.currency.constants.CommerceCurrencyActionKeys;
import com.liferay.commerce.helper.CommerceRoleHelper;
import com.liferay.commerce.payment.constants.CommercePaymentEntryActionKeys;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.portal.kernel.cache.MultiVMPool;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.DataGuard;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.upgrade.UpgradeProcess;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;
import com.liferay.portal.upgrade.registry.UpgradeStepRegistrator;
import com.liferay.portal.upgrade.test.util.UpgradeTestUtil;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Fabio Monaco
 */
@DataGuard(scope = DataGuard.Scope.NONE)
@RunWith(Arquillian.class)
public class ReturnsManagerRoleUpgradeProcessTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_commerceRoleHelper.checkCommerceAccountRoles(
			ServiceContextTestUtil.getServiceContext(
				TestPropsValues.getGroupId(), TestPropsValues.getUserId()));

		_role = _roleLocalService.getRole(
			TestPropsValues.getCompanyId(),
			AccountRoleConstants.ROLE_NAME_RETURNS_MANAGER);
	}

	@Test
	@TestInfo("LPD-121041")
	public void testUpgrade() throws Exception {
		_addResourcePermission(
			"com.liferay.commerce.currency",
			CommerceCurrencyActionKeys.MANAGE_COMMERCE_CURRENCIES);
		_addResourcePermission(
			"com.liferay.commerce.payment",
			CommercePaymentEntryActionKeys.ADD_REFUND);
		_addResourcePermission(
			CommerceChannel.class.getName(), ActionKeys.UPDATE);
		_addResourcePermission(
			CommerceChannel.class.getName(), ActionKeys.VIEW);

		UpgradeProcess upgradeProcess = UpgradeTestUtil.getUpgradeStep(
			_upgradeStepRegistrator, _CLASS_NAME);

		upgradeProcess.upgrade();

		_multiVMPool.clear();

		Assert.assertFalse(
			_hasResourcePermission(
				"com.liferay.commerce.currency",
				CommerceCurrencyActionKeys.MANAGE_COMMERCE_CURRENCIES));
		Assert.assertTrue(
			_hasResourcePermission(
				"com.liferay.commerce.payment",
				CommercePaymentEntryActionKeys.ADD_REFUND));
		Assert.assertFalse(
			_hasResourcePermission(
				CommerceChannel.class.getName(), ActionKeys.UPDATE));
		Assert.assertTrue(
			_hasResourcePermission(
				CommerceChannel.class.getName(), ActionKeys.VIEW));
	}

	private void _addResourcePermission(String name, String actionId)
		throws Exception {

		_resourcePermissionLocalService.addResourcePermission(
			TestPropsValues.getCompanyId(), name,
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(TestPropsValues.getCompanyId()), _role.getRoleId(),
			actionId);
	}

	private boolean _hasResourcePermission(String name, String actionId)
		throws Exception {

		return _resourcePermissionLocalService.hasResourcePermission(
			TestPropsValues.getCompanyId(), name,
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(TestPropsValues.getCompanyId()), _role.getRoleId(),
			actionId);
	}

	private static final String _CLASS_NAME =
		"com.liferay.commerce.internal.upgrade.v15_1_9." +
			"ReturnsManagerRoleUpgradeProcess";

	@Inject(
		filter = "component.name=com.liferay.commerce.internal.helper.CommerceRoleHelperImpl"
	)
	private CommerceRoleHelper _commerceRoleHelper;

	@Inject
	private MultiVMPool _multiVMPool;

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	private Role _role;

	@Inject
	private RoleLocalService _roleLocalService;

	@Inject(
		filter = "(&(component.name=com.liferay.commerce.internal.upgrade.registry.CommerceServiceUpgradeStepRegistrator))"
	)
	private UpgradeStepRegistrator _upgradeStepRegistrator;

}