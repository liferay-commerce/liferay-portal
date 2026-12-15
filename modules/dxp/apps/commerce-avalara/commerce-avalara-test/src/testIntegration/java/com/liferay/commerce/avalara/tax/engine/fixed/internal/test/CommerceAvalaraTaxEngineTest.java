/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.avalara.tax.engine.fixed.internal.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.avalara.connector.constants.CommerceAvalaraConstants;
import com.liferay.commerce.product.model.CPTaxCategory;
import com.liferay.commerce.product.service.CPTaxCategoryLocalService;
import com.liferay.commerce.tax.CommerceTaxCalculateRequest;
import com.liferay.commerce.tax.CommerceTaxEngine;
import com.liferay.commerce.tax.CommerceTaxValue;
import com.liferay.commerce.tax.engine.fixed.model.CommerceTaxFixedRateAddressRel;
import com.liferay.commerce.tax.engine.fixed.service.CommerceTaxFixedRateAddressRelLocalService;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.CompanyTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.math.BigDecimal;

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
public class CommerceAvalaraTaxEngineTest {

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
	public void testGetCommerceTaxValue() throws Exception {
		CommerceTaxFixedRateAddressRel commerceTaxFixedRateAddressRel1 =
			_addCommerceTaxFixedRateAddressRel(
				_companyLocalService.getCompany(
					TestPropsValues.getCompanyId()));
		CommerceTaxFixedRateAddressRel commerceTaxFixedRateAddressRel2 =
			_addCommerceTaxFixedRateAddressRel(_company);

		_assertCommerceTaxValue(commerceTaxFixedRateAddressRel1);
		_assertCommerceTaxValue(commerceTaxFixedRateAddressRel2);
	}

	private CommerceTaxFixedRateAddressRel _addCommerceTaxFixedRateAddressRel(
			Company company)
		throws Exception {

		User user = company.getGuestUser();

		CPTaxCategory cpTaxCategory =
			_cpTaxCategoryLocalService.addCPTaxCategory(
				CommerceAvalaraConstants.
					CP_TAX_CATEGORY_ERC_TANGIBLE_PERSONAL_PROPERTY,
				RandomTestUtil.randomLocaleStringMap(),
				RandomTestUtil.randomLocaleStringMap(),
				ServiceContextTestUtil.getServiceContext(
					company.getCompanyId(), company.getGroupId(),
					user.getUserId()));

		return _commerceTaxFixedRateAddressRelLocalService.
			addCommerceTaxFixedRateAddressRel(
				user.getUserId(), company.getGroupId(),
				RandomTestUtil.randomLong(), cpTaxCategory.getCPTaxCategoryId(),
				0, 0, StringPool.BLANK, RandomTestUtil.randomDouble());
	}

	private void _assertCommerceTaxValue(
			CommerceTaxFixedRateAddressRel commerceTaxFixedRateAddressRel)
		throws Exception {

		CommerceTaxCalculateRequest commerceTaxCalculateRequest =
			new CommerceTaxCalculateRequest();

		commerceTaxCalculateRequest.setCommerceChannelGroupId(
			commerceTaxFixedRateAddressRel.getGroupId());
		commerceTaxCalculateRequest.setCommerceTaxMethodId(
			commerceTaxFixedRateAddressRel.getCommerceTaxMethodId());

		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(
					commerceTaxFixedRateAddressRel.getCompanyId())) {

			CommerceTaxValue commerceTaxValue =
				_commerceTaxEngine.getCommerceTaxValue(
					commerceTaxCalculateRequest);

			Assert.assertEquals(
				BigDecimal.valueOf(commerceTaxFixedRateAddressRel.getRate()),
				commerceTaxValue.getAmount());
		}
	}

	private static Company _company;

	@Inject
	private static CompanyLocalService _companyLocalService;

	@Inject(filter = "commerce.tax.engine.key=avalara")
	private CommerceTaxEngine _commerceTaxEngine;

	@Inject
	private CommerceTaxFixedRateAddressRelLocalService
		_commerceTaxFixedRateAddressRelLocalService;

	@Inject
	private CPTaxCategoryLocalService _cpTaxCategoryLocalService;

}