/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.product.model.CPSpecificationOption;
import com.liferay.commerce.product.service.CPSpecificationOptionLocalService;
import com.liferay.commerce.product.service.CPSpecificationOptionService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.search.BaseModelSearchResult;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.CompanyTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.util.List;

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
public class CPSpecificationOptionServiceTest {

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
	public void testSearchCPSpecificationOptions() throws Exception {
		CPSpecificationOption cpSpecificationOption1 =
			CPTestUtil.addCPSpecificationOption(
				TestPropsValues.getGroupId(), false);

		BaseModelSearchResult<CPSpecificationOption> baseModelSearchResult =
			_cpSpecificationOptionService.searchCPSpecificationOptions(
				TestPropsValues.getCompanyId(), null, null,
				cpSpecificationOption1.getKey(), QueryUtil.ALL_POS,
				QueryUtil.ALL_POS, null);

		List<CPSpecificationOption> cpSpecificationOptions =
			baseModelSearchResult.getBaseModels();

		Assert.assertTrue(
			cpSpecificationOptions.contains(cpSpecificationOption1));

		CPSpecificationOption cpSpecificationOption2 =
			_addCPSpecificationOption(_company);

		baseModelSearchResult =
			_cpSpecificationOptionLocalService.searchCPSpecificationOptions(
				_company.getCompanyId(), null, null,
				cpSpecificationOption2.getKey(), QueryUtil.ALL_POS,
				QueryUtil.ALL_POS, null);

		cpSpecificationOptions = baseModelSearchResult.getBaseModels();

		Assert.assertTrue(
			cpSpecificationOptions.contains(cpSpecificationOption2));

		User user = UserTestUtil.addUser();

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, PermissionCheckerFactoryUtil.create(user))) {

			baseModelSearchResult =
				_cpSpecificationOptionService.searchCPSpecificationOptions(
					_company.getCompanyId(), null, null,
					cpSpecificationOption2.getKey(), QueryUtil.ALL_POS,
					QueryUtil.ALL_POS, null);

			Assert.assertEquals(0, baseModelSearchResult.getLength());
		}
	}

	private CPSpecificationOption _addCPSpecificationOption(Company company)
		throws Exception {

		User user = company.getGuestUser();

		return _cpSpecificationOptionLocalService.addCPSpecificationOption(
			RandomTestUtil.randomString(), user.getUserId(), 0, null,
			RandomTestUtil.randomLocaleStringMap(),
			RandomTestUtil.randomLocaleStringMap(), false,
			RandomTestUtil.randomString(), RandomTestUtil.randomDouble(), true,
			ServiceContextTestUtil.getServiceContext(
				company.getCompanyId(), company.getGroupId(),
				user.getUserId()));
	}

	private static Company _company;

	@Inject
	private static CompanyLocalService _companyLocalService;

	@Inject
	private CPSpecificationOptionLocalService
		_cpSpecificationOptionLocalService;

	@Inject
	private CPSpecificationOptionService _cpSpecificationOptionService;

}