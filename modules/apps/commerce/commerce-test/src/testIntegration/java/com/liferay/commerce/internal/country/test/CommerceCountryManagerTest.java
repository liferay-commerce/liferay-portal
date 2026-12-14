/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.country.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.country.CommerceCountryManager;
import com.liferay.commerce.inventory.service.CommerceInventoryWarehouseLocalService;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Country;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.CountryLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.CompanyTestUtil;
import com.liferay.portal.kernel.test.util.CountryTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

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
public class CommerceCountryManagerTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@BeforeClass
	public static void setUpClass() throws Exception {
		_company = CompanyTestUtil.addCompany();

		User user = _company.getGuestUser();

		_serviceContext = ServiceContextTestUtil.getServiceContext(
			_company.getCompanyId(), _company.getGroupId(), user.getUserId());
	}

	@AfterClass
	public static void tearDownClass() throws Exception {
		_companyLocalService.deleteCompany(_company);
	}

	@Before
	public void setUp() throws Exception {
		_country1 = CountryTestUtil.addCountry(
			null, ServiceContextTestUtil.getServiceContext());

		_country2 = _countryLocalService.addCountry(
			null, _country1.getA2(),
			CountryTestUtil.randomA3(_company.getCompanyId()), true, true,
			String.valueOf(RandomTestUtil.randomInt(100, 999)),
			RandomTestUtil.randomString(),
			String.valueOf(RandomTestUtil.nextInt()),
			RandomTestUtil.randomDouble(), true, true, true, _serviceContext);
	}

	@Test
	public void testGetBillingCountries() throws Exception {
		List<Country> countries = _commerceCountryManager.getBillingCountries(
			TestPropsValues.getCompanyId(), true, true);

		Assert.assertTrue(countries.contains(_country1));

		Assert.assertEquals(
			Collections.emptyList(),
			_commerceCountryManager.getBillingCountries(
				_company.getCompanyId(), true, true));
	}

	@Test
	public void testGetShippingCountries() throws Exception {
		List<Country> countries = _commerceCountryManager.getShippingCountries(
			TestPropsValues.getCompanyId(), true, true);

		Assert.assertTrue(countries.contains(_country1));

		Assert.assertEquals(
			Collections.emptyList(),
			_commerceCountryManager.getShippingCountries(
				_company.getCompanyId(), true, true));
	}

	@Test
	public void testGetWarehouseCountries() throws Exception {
		_addCommerceInventoryWarehouse(
			_country1.getA2(), ServiceContextTestUtil.getServiceContext());

		List<Country> countries = _commerceCountryManager.getWarehouseCountries(
			TestPropsValues.getCompanyId(), false);

		Assert.assertTrue(countries.contains(_country1));
		Assert.assertFalse(countries.contains(_country2));

		_addCommerceInventoryWarehouse(_country2.getA2(), _serviceContext);

		Assert.assertEquals(
			Collections.emptyList(),
			_commerceCountryManager.getWarehouseCountries(
				_company.getCompanyId(), false));
	}

	private void _addCommerceInventoryWarehouse(
			String commerceCountryCode, ServiceContext serviceContext)
		throws Exception {

		_commerceInventoryWarehouseLocalService.addCommerceInventoryWarehouse(
			null, RandomTestUtil.randomLocaleStringMap(),
			RandomTestUtil.randomLocaleStringMap(), true,
			RandomTestUtil.randomString(), RandomTestUtil.randomString(),
			RandomTestUtil.randomString(), RandomTestUtil.randomString(),
			RandomTestUtil.randomString(), RandomTestUtil.randomString(),
			commerceCountryCode, RandomTestUtil.nextDouble(),
			RandomTestUtil.nextDouble(), serviceContext);
	}

	private static Company _company;

	@Inject
	private static CompanyLocalService _companyLocalService;

	private static ServiceContext _serviceContext;

	@Inject
	private CommerceCountryManager _commerceCountryManager;

	@Inject
	private CommerceInventoryWarehouseLocalService
		_commerceInventoryWarehouseLocalService;

	private Country _country1;
	private Country _country2;

	@Inject
	private CountryLocalService _countryLocalService;

}