/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.term.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.payment.service.CommercePaymentMethodGroupRelQualifierLocalService;
import com.liferay.commerce.term.constants.CommerceTermEntryConstants;
import com.liferay.commerce.term.model.CommerceTermEntry;
import com.liferay.commerce.term.service.CommerceTermEntryLocalService;
import com.liferay.commerce.term.service.CommerceTermEntryService;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.CompanyTestUtil;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.CalendarFactoryUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Danny Situ
 */
@RunWith(Arquillian.class)
public class CommerceTermEntryServiceTest {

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

	@Before
	public void setUp() throws Exception {
		_group = GroupTestUtil.addGroup();

		_commerceTermEntry = _addCommerceTermEntry(
			_companyLocalService.getCompany(_group.getCompanyId()));

		_user = UserTestUtil.addGroupAdminUser(_group);
	}

	@Test
	public void testGetCommerceTermEntries() throws Exception {
		_addCommerceTermEntry(_company);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			List<CommerceTermEntry> commerceTermEntries =
				_commerceTermEntryService.getCommerceTermEntries(
					_group.getGroupId(), _group.getCompanyId(),
					CommerceTermEntryConstants.TYPE_PAYMENT_TERMS);

			Assert.assertTrue(commerceTermEntries.contains(_commerceTermEntry));

			Assert.assertEquals(
				Collections.emptyList(),
				_commerceTermEntryService.getCommerceTermEntries(
					_group.getGroupId(), _company.getCompanyId(),
					CommerceTermEntryConstants.TYPE_PAYMENT_TERMS));
		}
	}

	@Test
	public void testGetPaymentCommerceTermEntries() throws Exception {
		long commercePaymentMethodGroupRelId = RandomTestUtil.randomLong();

		_addCommercePaymentMethodGroupRelQualifier(
			commercePaymentMethodGroupRelId, _addCommerceTermEntry(_company));
		_addCommercePaymentMethodGroupRelQualifier(
			commercePaymentMethodGroupRelId, _commerceTermEntry);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertEquals(
				Collections.singletonList(_commerceTermEntry),
				_commerceTermEntryService.getPaymentCommerceTermEntries(
					_group.getGroupId(), _group.getCompanyId(), 0,
					commercePaymentMethodGroupRelId));
			Assert.assertEquals(
				Collections.emptyList(),
				_commerceTermEntryService.getPaymentCommerceTermEntries(
					_group.getGroupId(), _company.getCompanyId(), 0,
					commercePaymentMethodGroupRelId));
		}
	}

	private void _addCommercePaymentMethodGroupRelQualifier(
			long commercePaymentMethodGroupRelId,
			CommerceTermEntry commerceTermEntry)
		throws Exception {

		_commercePaymentMethodGroupRelQualifierLocalService.
			addCommercePaymentMethodGroupRelQualifier(
				commerceTermEntry.getUserId(),
				CommerceTermEntry.class.getName(),
				commerceTermEntry.getCommerceTermEntryId(),
				commercePaymentMethodGroupRelId);
	}

	private CommerceTermEntry _addCommerceTermEntry(Company company)
		throws Exception {

		User user = company.getGuestUser();

		Calendar calendar = CalendarFactoryUtil.getCalendar(user.getTimeZone());

		return _commerceTermEntryLocalService.addCommerceTermEntry(
			null, user.getUserId(), true,
			RandomTestUtil.randomLocaleStringMap(),
			calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH),
			calendar.get(Calendar.YEAR), calendar.get(Calendar.HOUR_OF_DAY),
			calendar.get(Calendar.MINUTE), calendar.get(Calendar.MONTH),
			calendar.get(Calendar.DAY_OF_MONTH), calendar.get(Calendar.YEAR),
			calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE),
			true, RandomTestUtil.randomLocaleStringMap(),
			RandomTestUtil.randomString(), RandomTestUtil.randomDouble(),
			CommerceTermEntryConstants.TYPE_PAYMENT_TERMS, null,
			ServiceContextTestUtil.getServiceContext(
				company.getCompanyId(), company.getGroupId(),
				user.getUserId()));
	}

	private static Company _company;

	@Inject
	private static CompanyLocalService _companyLocalService;

	@Inject
	private CommercePaymentMethodGroupRelQualifierLocalService
		_commercePaymentMethodGroupRelQualifierLocalService;

	private CommerceTermEntry _commerceTermEntry;

	@Inject
	private CommerceTermEntryLocalService _commerceTermEntryLocalService;

	@Inject
	private CommerceTermEntryService _commerceTermEntryService;

	private Group _group;
	private User _user;

}