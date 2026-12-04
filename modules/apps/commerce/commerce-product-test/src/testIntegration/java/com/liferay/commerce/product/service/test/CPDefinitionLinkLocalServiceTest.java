/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.product.constants.CPDefinitionLinkTypeConstants;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CPDefinitionLink;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CPDefinitionLinkLocalService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.product.type.simple.constants.SimpleCPTypeConstants;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.CalendarFactoryUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Michele Vigilante
 */
@RunWith(Arquillian.class)
public class CPDefinitionLinkLocalServiceTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		CommerceCurrency commerceCurrency =
			CommerceCurrencyTestUtil.addCommerceCurrency(
				TestPropsValues.getCompanyId());

		CommerceCatalog commerceCatalog = CommerceTestUtil.addCommerceCatalog(
			TestPropsValues.getCompanyId(), TestPropsValues.getGroupId(),
			TestPropsValues.getUserId(), commerceCurrency.getCode());

		_cpDefinition1 = CPTestUtil.addCPDefinitionFromCatalog(
			commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, true,
			true);
		_cpDefinition2 = CPTestUtil.addCPDefinitionFromCatalog(
			commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, true,
			true);
	}

	@Test
	public void testAddCPDefinitionLinkByCProductId() throws Exception {
		Calendar displayCalendar = CalendarFactoryUtil.getCalendar();

		displayCalendar.setTime(_cpDefinition1.getDisplayDate());

		_cpDefinitionLinkLocalService.addCPDefinitionLinkByCProductId(
			_cpDefinition1.getCPDefinitionId(), _cpDefinition2.getCProductId(),
			displayCalendar.get(Calendar.MONTH),
			displayCalendar.get(Calendar.DAY_OF_MONTH),
			displayCalendar.get(Calendar.YEAR),
			displayCalendar.get(Calendar.HOUR_OF_DAY),
			displayCalendar.get(Calendar.MINUTE), RandomTestUtil.randomInt(),
			RandomTestUtil.randomInt(), RandomTestUtil.randomInt(),
			RandomTestUtil.randomInt(), RandomTestUtil.randomInt(), true,
			RandomTestUtil.randomDouble(),
			CPDefinitionLinkTypeConstants.REQUIRES_IN_BUNDLE,
			ServiceContextTestUtil.getServiceContext());

		Assert.assertEquals(
			Collections.singletonList(_cpDefinition2.getCProductId()),
			_getCProductIds(
				_cpDefinition1,
				CPDefinitionLinkTypeConstants.REQUIRES_IN_BUNDLE));
		Assert.assertEquals(
			Collections.emptyList(),
			_getCProductIds(
				_cpDefinition2,
				CPDefinitionLinkTypeConstants.REQUIRES_IN_BUNDLE));

		_cpDefinitionLinkLocalService.addCPDefinitionLinkByCProductId(
			_cpDefinition1.getCPDefinitionId(), _cpDefinition2.getCProductId(),
			displayCalendar.get(Calendar.MONTH),
			displayCalendar.get(Calendar.DAY_OF_MONTH),
			displayCalendar.get(Calendar.YEAR),
			displayCalendar.get(Calendar.HOUR_OF_DAY),
			displayCalendar.get(Calendar.MINUTE), RandomTestUtil.randomInt(),
			RandomTestUtil.randomInt(), RandomTestUtil.randomInt(),
			RandomTestUtil.randomInt(), RandomTestUtil.randomInt(), true,
			RandomTestUtil.randomDouble(),
			CPDefinitionLinkTypeConstants.INCOMPATIBLE_IN_BUNDLE,
			ServiceContextTestUtil.getServiceContext());

		Assert.assertEquals(
			Collections.singletonList(_cpDefinition2.getCProductId()),
			_getCProductIds(
				_cpDefinition1,
				CPDefinitionLinkTypeConstants.INCOMPATIBLE_IN_BUNDLE));
		Assert.assertEquals(
			Collections.singletonList(_cpDefinition1.getCProductId()),
			_getCProductIds(
				_cpDefinition2,
				CPDefinitionLinkTypeConstants.INCOMPATIBLE_IN_BUNDLE));
	}

	@Test
	public void testDeleteCPDefinitionLink() throws Exception {
		Calendar displayCalendar = CalendarFactoryUtil.getCalendar();

		displayCalendar.setTime(_cpDefinition1.getDisplayDate());

		CPDefinitionLink cpDefinitionLink =
			_cpDefinitionLinkLocalService.addCPDefinitionLinkByCProductId(
				_cpDefinition1.getCPDefinitionId(),
				_cpDefinition2.getCProductId(),
				displayCalendar.get(Calendar.MONTH),
				displayCalendar.get(Calendar.DAY_OF_MONTH),
				displayCalendar.get(Calendar.YEAR),
				displayCalendar.get(Calendar.HOUR_OF_DAY),
				displayCalendar.get(Calendar.MINUTE),
				RandomTestUtil.randomInt(), RandomTestUtil.randomInt(),
				RandomTestUtil.randomInt(), RandomTestUtil.randomInt(),
				RandomTestUtil.randomInt(), true, RandomTestUtil.randomDouble(),
				CPDefinitionLinkTypeConstants.INCOMPATIBLE_IN_BUNDLE,
				ServiceContextTestUtil.getServiceContext());

		_cpDefinitionLinkLocalService.deleteCPDefinitionLink(cpDefinitionLink);

		Assert.assertEquals(
			Collections.emptyList(),
			_getCProductIds(
				_cpDefinition1,
				CPDefinitionLinkTypeConstants.INCOMPATIBLE_IN_BUNDLE));
		Assert.assertEquals(
			Collections.emptyList(),
			_getCProductIds(
				_cpDefinition2,
				CPDefinitionLinkTypeConstants.INCOMPATIBLE_IN_BUNDLE));
	}

	private List<Long> _getCProductIds(CPDefinition cpDefinition, String type) {
		return TransformUtil.transform(
			_cpDefinitionLinkLocalService.getCPDefinitionLinks(
				cpDefinition.getCPDefinitionId(), type),
			CPDefinitionLink::getCProductId);
	}

	private CPDefinition _cpDefinition1;
	private CPDefinition _cpDefinition2;

	@Inject
	private CPDefinitionLinkLocalService _cpDefinitionLinkLocalService;

}