/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.discount.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.discount.constants.CommerceDiscountConstants;
import com.liferay.commerce.discount.model.CommerceDiscount;
import com.liferay.commerce.discount.service.CommerceDiscountLocalService;
import com.liferay.commerce.discount.service.CommerceDiscountRelLocalService;
import com.liferay.commerce.discount.service.CommerceDiscountService;
import com.liferay.commerce.pricing.model.CommercePricingClass;
import com.liferay.commerce.pricing.service.CommercePricingClassLocalService;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.CompanyTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.UnicodeProperties;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.math.BigDecimal;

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
public class CommerceDiscountServiceTest {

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
		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext();

		_commerceDiscount = _commerceDiscountLocalService.addCommerceDiscount(
			TestPropsValues.getUserId(), RandomTestUtil.randomString(),
			CommerceDiscountConstants.TARGET_PRODUCT_GROUPS, true,
			RandomTestUtil.randomString(), false,
			new BigDecimal(RandomTestUtil.randomDouble()),
			CommerceDiscountConstants.LEVEL_L1,
			new BigDecimal(RandomTestUtil.randomDouble()),
			new BigDecimal(RandomTestUtil.randomDouble()),
			new BigDecimal(RandomTestUtil.randomDouble()),
			new BigDecimal(RandomTestUtil.randomDouble()),
			CommerceDiscountConstants.LIMITATION_TYPE_UNLIMITED, 0, false, true,
			1, 1, 2020, 1, 1, 0, 0, 0, 0, 0, true, serviceContext);
		_commercePricingClass =
			_commercePricingClassLocalService.addCommercePricingClass(
				TestPropsValues.getUserId(),
				RandomTestUtil.randomLocaleStringMap(),
				RandomTestUtil.randomLocaleStringMap(), serviceContext);

		_commerceDiscountRelLocalService.addCommerceDiscountRel(
			_commerceDiscount.getCommerceDiscountId(),
			CommercePricingClass.class.getName(),
			_commercePricingClass.getCommercePricingClassId(),
			new UnicodeProperties(), serviceContext);

		_user = UserTestUtil.addCompanyAdminUser(_company);
	}

	@Test
	public void testGetCommerceDiscounts() throws Exception {
		Assert.assertEquals(
			Collections.singletonList(_commerceDiscount),
			_commerceDiscountService.getCommerceDiscounts(
				_commerceDiscount.getCompanyId(),
				_commerceDiscount.getCouponCode()));

		List<CommerceDiscount> commerceDiscounts =
			_commerceDiscountService.getCommerceDiscounts(
				_commerceDiscount.getCompanyId(), _commerceDiscount.getLevel(),
				true, WorkflowConstants.STATUS_APPROVED);

		Assert.assertTrue(commerceDiscounts.contains(_commerceDiscount));

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertEquals(
				Collections.emptyList(),
				_commerceDiscountService.getCommerceDiscounts(
					_commerceDiscount.getCompanyId(),
					_commerceDiscount.getCouponCode()));
			Assert.assertEquals(
				Collections.emptyList(),
				_commerceDiscountService.getCommerceDiscounts(
					_commerceDiscount.getCompanyId(),
					_commerceDiscount.getLevel(), true,
					WorkflowConstants.STATUS_APPROVED));
		}
	}

	@Test
	public void testGetCommerceDiscountsCount() throws Exception {
		Assert.assertEquals(
			1,
			_commerceDiscountService.getCommerceDiscountsCount(
				_commerceDiscount.getCompanyId(),
				_commerceDiscount.getCouponCode()));

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertEquals(
				0,
				_commerceDiscountService.getCommerceDiscountsCount(
					_commerceDiscount.getCompanyId(),
					_commerceDiscount.getCouponCode()));
		}
	}

	@Test
	public void testGetCommerceDiscountsCountByPricingClassId()
		throws Exception {

		Assert.assertEquals(
			1,
			_commerceDiscountService.getCommerceDiscountsCountByPricingClassId(
				_commercePricingClass.getCommercePricingClassId(), null));

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertEquals(
				0,
				_commerceDiscountService.
					getCommerceDiscountsCountByPricingClassId(
						_commercePricingClass.getCommercePricingClassId(),
						null));
		}
	}

	@Test
	public void testSearchByCommercePricingClassId() throws Exception {
		Assert.assertEquals(
			Collections.singletonList(_commerceDiscount),
			_commerceDiscountService.searchByCommercePricingClassId(
				_commercePricingClass.getCommercePricingClassId(), null,
				QueryUtil.ALL_POS, QueryUtil.ALL_POS));

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertEquals(
				Collections.emptyList(),
				_commerceDiscountService.searchByCommercePricingClassId(
					_commercePricingClass.getCommercePricingClassId(), null,
					QueryUtil.ALL_POS, QueryUtil.ALL_POS));
		}
	}

	private static Company _company;

	@Inject
	private static CompanyLocalService _companyLocalService;

	private CommerceDiscount _commerceDiscount;

	@Inject
	private CommerceDiscountLocalService _commerceDiscountLocalService;

	@Inject
	private CommerceDiscountRelLocalService _commerceDiscountRelLocalService;

	@Inject
	private CommerceDiscountService _commerceDiscountService;

	private CommercePricingClass _commercePricingClass;

	@Inject
	private CommercePricingClassLocalService _commercePricingClassLocalService;

	private User _user;

}