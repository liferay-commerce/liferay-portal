/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.payment.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.constants.CommercePaymentEntryConstants;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.payment.model.CommercePaymentEntry;
import com.liferay.commerce.payment.model.CommercePaymentEntryAudit;
import com.liferay.commerce.payment.service.CommercePaymentEntryAuditLocalService;
import com.liferay.commerce.payment.service.CommercePaymentEntryAuditService;
import com.liferay.commerce.payment.service.CommercePaymentEntryLocalService;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.service.ClassNameLocalService;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.CompanyTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.math.BigDecimal;

import java.util.Collections;

import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Danny Situ
 */
@RunWith(Arquillian.class)
public class CommercePaymentEntryAuditServiceTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@BeforeClass
	public static void setUpClass() throws Exception {
		_company = CompanyTestUtil.addCompany();
	}

	@AfterClass
	public static void tearDownClass() throws Exception {
		_companyLocalService.deleteCompany(_company);
	}

	@Test
	public void testGetCommercePaymentEntries() throws Exception {
		User user = UserTestUtil.addUser();

		CommercePaymentEntryAudit commercePaymentEntryAudit1 =
			_addCommercePaymentEntryAudit(
				_companyLocalService.getCompany(user.getCompanyId()));

		CommercePaymentEntryAudit commercePaymentEntryAudit2 =
			_addCommercePaymentEntryAudit(_company);

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		RoleTestUtil.addResourcePermission(
			role, CommercePaymentEntry.class.getName(),
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(user.getCompanyId()), ActionKeys.VIEW);
		RoleTestUtil.addResourcePermission(
			role, CommercePaymentEntryAudit.class.getName(),
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(user.getCompanyId()), ActionKeys.VIEW);

		_roleLocalService.addUserRole(user.getUserId(), role);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, PermissionCheckerFactoryUtil.create(user))) {

			Assert.assertEquals(
				Collections.singletonList(commercePaymentEntryAudit1),
				_commercePaymentEntryAuditService.getCommercePaymentEntries(
					user.getCompanyId(),
					commercePaymentEntryAudit1.getCommercePaymentEntryId(),
					QueryUtil.ALL_POS, QueryUtil.ALL_POS, null));
			Assert.assertThrows(
				IllegalArgumentException.class,
				() ->
					_commercePaymentEntryAuditService.getCommercePaymentEntries(
						user.getCompanyId(),
						commercePaymentEntryAudit2.getCommercePaymentEntryId(),
						QueryUtil.ALL_POS, QueryUtil.ALL_POS, null));
		}
	}

	private CommercePaymentEntryAudit _addCommercePaymentEntryAudit(
			Company company)
		throws Exception {

		User user = company.getGuestUser();

		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext(
				company.getCompanyId(), company.getGroupId(), user.getUserId());

		CommercePaymentEntry commercePaymentEntry =
			_commercePaymentEntryLocalService.addCommercePaymentEntry(
				user.getUserId(),
				_classNameLocalService.getClassNameId(CommerceOrder.class),
				RandomTestUtil.randomLong(), 0,
				new BigDecimal(RandomTestUtil.randomDouble()), null, null,
				RandomTestUtil.randomString(3), user.getLanguageId(), null,
				null, null, 0, null, RandomTestUtil.randomString(),
				CommercePaymentEntryConstants.TYPE_PAYMENT, serviceContext);

		return _commercePaymentEntryAuditLocalService.
			addCommercePaymentEntryAudit(
				user.getUserId(),
				commercePaymentEntry.getCommercePaymentEntryId(),
				commercePaymentEntry.getAmount(),
				commercePaymentEntry.getCurrencyCode(),
				RandomTestUtil.randomString(), null, serviceContext);
	}

	private static Company _company;

	@Inject
	private static CompanyLocalService _companyLocalService;

	@Inject
	private ClassNameLocalService _classNameLocalService;

	@Inject
	private CommercePaymentEntryAuditLocalService
		_commercePaymentEntryAuditLocalService;

	@Inject
	private CommercePaymentEntryAuditService _commercePaymentEntryAuditService;

	@Inject
	private CommercePaymentEntryLocalService _commercePaymentEntryLocalService;

	@Inject
	private RoleLocalService _roleLocalService;

}