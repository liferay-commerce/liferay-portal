/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.currency.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.currency.constants.CommerceCurrencyActionKeys;
import com.liferay.commerce.currency.constants.CommerceCurrencyConstants;
import com.liferay.commerce.currency.exception.NoSuchCurrencyException;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.service.CommerceCurrencyLocalService;
import com.liferay.commerce.currency.service.CommerceCurrencyService;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.currency.test.util.TestExchangeRateProvider;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.search.BaseModelSearchResult;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.search.SortFactoryUtil;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.CompanyTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.BigDecimalUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.LocalizationUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.math.BigDecimal;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Crescenzo Rega
 */
@RunWith(Arquillian.class)
public class CommerceCurrencyServiceTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@BeforeClass
	public static void setUpClass() throws Exception {
		_company = CompanyTestUtil.addCompany(true);
	}

	@AfterClass
	public static void tearDownClass() throws Exception {
		_companyLocalService.deleteCompany(_company);
	}

	@Before
	public void setUp() throws Exception {
		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		RoleTestUtil.addResourcePermission(
			role, CommerceCurrencyConstants.RESOURCE_NAME,
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(TestPropsValues.getCompanyId()),
			CommerceCurrencyActionKeys.MANAGE_COMMERCE_CURRENCIES);

		_user = UserTestUtil.addUser();

		_roleLocalService.addUserRole(_user.getUserId(), role);
	}

	@Test
	public void testDeleteCommerceCurrency() throws Exception {
		CommerceCurrency commerceCurrency1 =
			CommerceCurrencyTestUtil.addCommerceCurrency(
				TestPropsValues.getCompanyId());

		_commerceCurrencyService.deleteCommerceCurrency(
			commerceCurrency1.getCommerceCurrencyId());

		Assert.assertNull(
			_commerceCurrencyLocalService.fetchCommerceCurrency(
				commerceCurrency1.getCommerceCurrencyId()));

		CommerceCurrency commerceCurrency2 = _addCommerceCurrency(_company);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertThrows(
				NoSuchCurrencyException.class,
				() -> _commerceCurrencyService.deleteCommerceCurrency(
					commerceCurrency2.getCommerceCurrencyId()));
		}
	}

	@Test
	public void testFetchCommerceCurrencyByExternalReferenceCode()
		throws Exception {

		CommerceCurrency commerceCurrency1 =
			CommerceCurrencyTestUtil.addCommerceCurrency(
				TestPropsValues.getCompanyId());

		Assert.assertEquals(
			commerceCurrency1,
			_commerceCurrencyService.
				fetchCommerceCurrencyByExternalReferenceCode(
					commerceCurrency1.getExternalReferenceCode(),
					TestPropsValues.getCompanyId()));

		CommerceCurrency commerceCurrency2 = _addCommerceCurrency(_company);

		Assert.assertEquals(
			commerceCurrency2,
			_commerceCurrencyLocalService.
				fetchCommerceCurrencyByExternalReferenceCode(
					commerceCurrency2.getExternalReferenceCode(),
					_company.getCompanyId()));

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertNull(
				_commerceCurrencyService.
					fetchCommerceCurrencyByExternalReferenceCode(
						commerceCurrency2.getExternalReferenceCode(),
						_company.getCompanyId()));
		}
	}

	@Test
	public void testFetchPrimaryCommerceCurrency() throws Exception {
		Assert.assertEquals(
			_commerceCurrencyLocalService.fetchPrimaryCommerceCurrency(
				TestPropsValues.getCompanyId()),
			_commerceCurrencyService.fetchPrimaryCommerceCurrency(
				TestPropsValues.getCompanyId()));

		CommerceCurrency commerceCurrency2 = _addCommerceCurrency(_company);

		commerceCurrency2 = _commerceCurrencyLocalService.setPrimary(
			commerceCurrency2.getCommerceCurrencyId(), true);

		Assert.assertEquals(
			commerceCurrency2,
			_commerceCurrencyLocalService.fetchPrimaryCommerceCurrency(
				_company.getCompanyId()));

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertNull(
				_commerceCurrencyService.fetchPrimaryCommerceCurrency(
					_company.getCompanyId()));
		}
	}

	@Test
	public void testGetCommerceCurrencies() throws Exception {
		CommerceCurrency commerceCurrency1 =
			_commerceCurrencyService.addCommerceCurrency(
				null, RandomTestUtil.randomString(),
				RandomTestUtil.randomLocaleStringMap(),
				RandomTestUtil.randomString(3), BigDecimal.ONE,
				LocalizationUtil.getLocalizationMap(
					CommerceCurrencyConstants.DECIMAL_FORMAT_PATTERN),
				2, 2, "HALF_EVEN", false, 0.0, true);

		Assert.assertTrue(
			ListUtil.exists(
				_commerceCurrencyService.getCommerceCurrencies(
					_user.getCompanyId(), true, QueryUtil.ALL_POS,
					QueryUtil.ALL_POS, null),
				commerceCurrency ->
					commerceCurrency.getCommerceCurrencyId() ==
						commerceCurrency1.getCommerceCurrencyId()));

		_commerceCurrencyService.setActive(
			commerceCurrency1.getCommerceCurrencyId(), false);

		Assert.assertFalse(
			ListUtil.exists(
				_commerceCurrencyService.getCommerceCurrencies(
					_user.getCompanyId(), true, QueryUtil.ALL_POS,
					QueryUtil.ALL_POS, null),
				commerceCurrency ->
					commerceCurrency.getCommerceCurrencyId() ==
						commerceCurrency1.getCommerceCurrencyId()));

		CommerceCurrency commerceCurrency2 = _addCommerceCurrency(_company);

		List<CommerceCurrency> commerceCurrencies =
			_commerceCurrencyLocalService.getCommerceCurrencies(
				_company.getCompanyId(), QueryUtil.ALL_POS, QueryUtil.ALL_POS,
				null);

		Assert.assertTrue(commerceCurrencies.contains(commerceCurrency2));

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertEquals(
				Collections.emptyList(),
				_commerceCurrencyService.getCommerceCurrencies(
					_company.getCompanyId(), true, QueryUtil.ALL_POS,
					QueryUtil.ALL_POS, null));
			Assert.assertEquals(
				Collections.emptyList(),
				_commerceCurrencyService.getCommerceCurrencies(
					_company.getCompanyId(), QueryUtil.ALL_POS,
					QueryUtil.ALL_POS, null));
		}
	}

	@Test
	public void testGetCommerceCurrenciesCount() throws Exception {
		List<CommerceCurrency> commerceCurrencies =
			_commerceCurrencyLocalService.getCommerceCurrencies(
				TestPropsValues.getCompanyId(), QueryUtil.ALL_POS,
				QueryUtil.ALL_POS, null);

		Assert.assertEquals(
			commerceCurrencies.size(),
			_commerceCurrencyService.getCommerceCurrenciesCount(
				TestPropsValues.getCompanyId()));

		List<CommerceCurrency> activeCommerceCurrencies =
			_commerceCurrencyLocalService.getCommerceCurrencies(
				TestPropsValues.getCompanyId(), true);

		Assert.assertEquals(
			activeCommerceCurrencies.size(),
			_commerceCurrencyService.getCommerceCurrenciesCount(
				TestPropsValues.getCompanyId(), true));

		CommerceCurrency commerceCurrency2 = _addCommerceCurrency(_company);

		commerceCurrencies =
			_commerceCurrencyLocalService.getCommerceCurrencies(
				_company.getCompanyId(), true);

		Assert.assertTrue(commerceCurrencies.contains(commerceCurrency2));

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertEquals(
				0,
				_commerceCurrencyService.getCommerceCurrenciesCount(
					_company.getCompanyId()));
			Assert.assertEquals(
				0,
				_commerceCurrencyService.getCommerceCurrenciesCount(
					_company.getCompanyId(), true));
		}
	}

	@Test
	public void testGetCommerceCurrency() throws Exception {
		CommerceCurrency commerceCurrency1 =
			CommerceCurrencyTestUtil.addCommerceCurrency(
				TestPropsValues.getCompanyId());

		Assert.assertEquals(
			commerceCurrency1,
			_commerceCurrencyService.getCommerceCurrency(
				commerceCurrency1.getCommerceCurrencyId()));
		Assert.assertEquals(
			commerceCurrency1,
			_commerceCurrencyService.getCommerceCurrency(
				TestPropsValues.getCompanyId(), commerceCurrency1.getCode()));

		CommerceCurrency commerceCurrency2 = _addCommerceCurrency(_company);

		Assert.assertEquals(
			commerceCurrency2,
			_commerceCurrencyLocalService.getCommerceCurrency(
				_company.getCompanyId(), commerceCurrency2.getCode()));

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertThrows(
				NoSuchCurrencyException.class,
				() -> _commerceCurrencyService.getCommerceCurrency(
					commerceCurrency2.getCommerceCurrencyId()));
			Assert.assertThrows(
				NoSuchCurrencyException.class,
				() -> _commerceCurrencyService.getCommerceCurrency(
					_company.getCompanyId(), commerceCurrency2.getCode()));
		}
	}

	@Test
	public void testSearchCommerceCurrencies() throws Exception {
		CommerceCurrency commerceCurrency1 =
			CommerceCurrencyTestUtil.addCommerceCurrency(
				TestPropsValues.getCompanyId());

		BaseModelSearchResult<CommerceCurrency> baseModelSearchResult =
			_commerceCurrencyService.searchCommerceCurrencies(
				TestPropsValues.getCompanyId(), commerceCurrency1.getCode(),
				new LinkedHashMap<>(), QueryUtil.ALL_POS, QueryUtil.ALL_POS,
				SortFactoryUtil.create(
					Field.CREATE_DATE, Sort.STRING_TYPE, false));

		List<CommerceCurrency> commerceCurrencies =
			baseModelSearchResult.getBaseModels();

		Assert.assertTrue(commerceCurrencies.contains(commerceCurrency1));

		CommerceCurrency commerceCurrency2 = _addCommerceCurrency(_company);

		baseModelSearchResult =
			_commerceCurrencyLocalService.searchCommerceCurrencies(
				_company.getCompanyId(), commerceCurrency2.getCode(),
				new LinkedHashMap<>(), QueryUtil.ALL_POS, QueryUtil.ALL_POS,
				SortFactoryUtil.create(
					Field.CREATE_DATE, Sort.STRING_TYPE, false));

		commerceCurrencies = baseModelSearchResult.getBaseModels();

		Assert.assertTrue(commerceCurrencies.contains(commerceCurrency2));

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			baseModelSearchResult =
				_commerceCurrencyService.searchCommerceCurrencies(
					_company.getCompanyId(), commerceCurrency2.getCode(),
					new LinkedHashMap<>(), QueryUtil.ALL_POS, QueryUtil.ALL_POS,
					SortFactoryUtil.create(
						Field.CREATE_DATE, Sort.STRING_TYPE, false));

			Assert.assertEquals(0, baseModelSearchResult.getLength());
		}
	}

	@Test
	public void testSetActive() throws Exception {
		CommerceCurrency commerceCurrency1 =
			CommerceCurrencyTestUtil.addCommerceCurrency(
				TestPropsValues.getCompanyId());

		_commerceCurrencyService.setActive(
			commerceCurrency1.getCommerceCurrencyId(), false);

		commerceCurrency1 = _commerceCurrencyLocalService.getCommerceCurrency(
			commerceCurrency1.getCommerceCurrencyId());

		Assert.assertFalse(commerceCurrency1.isActive());

		CommerceCurrency commerceCurrency2 = _addCommerceCurrency(_company);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertThrows(
				NoSuchCurrencyException.class,
				() -> _commerceCurrencyService.setActive(
					commerceCurrency2.getCommerceCurrencyId(), false));
		}
	}

	@Test
	public void testSetPrimary() throws Exception {
		User user = UserTestUtil.addCompanyAdminUser(_company);

		CommerceCurrency commerceCurrency2 = _addCommerceCurrency(_company);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, PermissionCheckerFactoryUtil.create(user))) {

			_commerceCurrencyService.setPrimary(
				commerceCurrency2.getCommerceCurrencyId(), true);
		}

		commerceCurrency2 = _commerceCurrencyLocalService.getCommerceCurrency(
			commerceCurrency2.getCommerceCurrencyId());

		Assert.assertTrue(commerceCurrency2.isPrimary());

		CommerceCurrency commerceCurrency1 =
			CommerceCurrencyTestUtil.addCommerceCurrency(
				TestPropsValues.getCompanyId());

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, PermissionCheckerFactoryUtil.create(user))) {

			Assert.assertThrows(
				NoSuchCurrencyException.class,
				() -> _commerceCurrencyService.setPrimary(
					commerceCurrency1.getCommerceCurrencyId(), true));
		}
	}

	@Test
	public void testUpdateCommerceCurrency() throws Exception {
		CommerceCurrency commerceCurrency1 =
			CommerceCurrencyTestUtil.addCommerceCurrency(
				TestPropsValues.getCompanyId());

		Map<Locale, String> nameMap = RandomTestUtil.randomLocaleStringMap();
		String symbol = RandomTestUtil.randomString(3);

		_commerceCurrencyService.updateCommerceCurrency(
			commerceCurrency1.getExternalReferenceCode(),
			commerceCurrency1.getCommerceCurrencyId(), nameMap, symbol,
			commerceCurrency1.getRate(),
			commerceCurrency1.getFormatPatternMap(),
			commerceCurrency1.getMaxFractionDigits(),
			commerceCurrency1.getMinFractionDigits(),
			commerceCurrency1.getRoundingMode(), commerceCurrency1.isPrimary(),
			commerceCurrency1.getPriority(), commerceCurrency1.isActive(),
			ServiceContextTestUtil.getServiceContext());

		commerceCurrency1 = _commerceCurrencyLocalService.getCommerceCurrency(
			commerceCurrency1.getCommerceCurrencyId());

		Assert.assertEquals(nameMap, commerceCurrency1.getNameMap());
		Assert.assertEquals(symbol, commerceCurrency1.getSymbol());

		CommerceCurrency commerceCurrency2 = _addCommerceCurrency(_company);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertThrows(
				NoSuchCurrencyException.class,
				() -> _commerceCurrencyService.updateCommerceCurrency(
					commerceCurrency2.getExternalReferenceCode(),
					commerceCurrency2.getCommerceCurrencyId(),
					RandomTestUtil.randomLocaleStringMap(),
					RandomTestUtil.randomString(3),
					new BigDecimal(RandomTestUtil.randomDouble()),
					commerceCurrency2.getFormatPatternMap(),
					commerceCurrency2.getMaxFractionDigits(),
					commerceCurrency2.getMinFractionDigits(),
					commerceCurrency2.getRoundingMode(), true,
					commerceCurrency2.getPriority(), false,
					ServiceContextTestUtil.getServiceContext()));
		}
	}

	@Test
	public void testUpdateExchangeRate() throws Exception {
		CommerceCurrency commerceCurrency1 =
			_commerceCurrencyService.addCommerceCurrency(
				null, RandomTestUtil.randomString(),
				RandomTestUtil.randomLocaleStringMap(),
				RandomTestUtil.randomString(3),
				BigDecimal.valueOf(RandomTestUtil.randomInt(2, 100)),
				LocalizationUtil.getLocalizationMap(
					CommerceCurrencyConstants.DECIMAL_FORMAT_PATTERN),
				2, 2, "HALF_EVEN", false, 0.0, true);

		_commerceCurrencyService.updateExchangeRate(
			commerceCurrency1.getCommerceCurrencyId(),
			TestExchangeRateProvider.NAME);

		commerceCurrency1 = _commerceCurrencyLocalService.getCommerceCurrency(
			commerceCurrency1.getCommerceCurrencyId());

		Assert.assertTrue(
			BigDecimalUtil.eq(BigDecimal.ONE, commerceCurrency1.getRate()));

		CommerceCurrency commerceCurrency2 = _addCommerceCurrency(_company);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user, PermissionCheckerFactoryUtil.create(_user))) {

			Assert.assertThrows(
				NoSuchCurrencyException.class,
				() -> _commerceCurrencyService.updateExchangeRate(
					commerceCurrency2.getCommerceCurrencyId(),
					TestExchangeRateProvider.NAME));
		}
	}

	private CommerceCurrency _addCommerceCurrency(Company company)
		throws Exception {

		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(
					company.getCompanyId())) {

			return CommerceCurrencyTestUtil.addCommerceCurrency(
				company.getCompanyId());
		}
	}

	private static Company _company;

	@Inject
	private static CompanyLocalService _companyLocalService;

	@Inject
	private CommerceCurrencyLocalService _commerceCurrencyLocalService;

	@Inject
	private CommerceCurrencyService _commerceCurrencyService;

	@Inject
	private RoleLocalService _roleLocalService;

	private User _user;

}