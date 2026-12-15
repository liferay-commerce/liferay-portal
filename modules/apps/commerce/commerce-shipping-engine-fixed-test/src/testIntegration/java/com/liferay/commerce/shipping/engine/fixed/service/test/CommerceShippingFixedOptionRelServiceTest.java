/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.shipping.engine.fixed.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.exception.NoSuchShippingMethodException;
import com.liferay.commerce.model.CommerceShippingMethod;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.shipping.engine.fixed.exception.NoSuchShippingFixedOptionException;
import com.liferay.commerce.shipping.engine.fixed.model.CommerceShippingFixedOption;
import com.liferay.commerce.shipping.engine.fixed.service.CommerceShippingFixedOptionRelService;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.math.BigDecimal;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Fabio Monaco
 */
@RunWith(Arquillian.class)
public class CommerceShippingFixedOptionRelServiceTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		Group group = GroupTestUtil.addGroup();

		CommerceCurrency commerceCurrency =
			CommerceCurrencyTestUtil.addCommerceCurrency(group.getCompanyId());

		_commerceChannel1 = CommerceTestUtil.addCommerceChannel(
			group.getGroupId(), commerceCurrency.getCode());

		_commerceShippingMethod1 = CommerceTestUtil.addCommerceShippingMethod(
			TestPropsValues.getUserId(), _commerceChannel1.getGroupId());

		_commerceShippingFixedOption1 =
			CommerceTestUtil.addCommerceShippingFixedOption(
				_commerceShippingMethod1);

		CommerceChannel commerceChannel2 = CommerceTestUtil.addCommerceChannel(
			group.getGroupId(), commerceCurrency.getCode());

		_commerceShippingMethod2 = CommerceTestUtil.addCommerceShippingMethod(
			TestPropsValues.getUserId(), commerceChannel2.getGroupId());

		_commerceShippingFixedOption2 =
			CommerceTestUtil.addCommerceShippingFixedOption(
				_commerceShippingMethod2);

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		_resourcePermissionLocalService.setResourcePermissions(
			role.getCompanyId(), CommerceChannel.class.getName(),
			ResourceConstants.SCOPE_INDIVIDUAL,
			String.valueOf(_commerceChannel1.getCommerceChannelId()),
			role.getRoleId(), new String[] {ActionKeys.UPDATE});

		_user = UserTestUtil.addUser();

		_userLocalService.addRoleUser(role.getRoleId(), _user.getUserId());
	}

	@Test
	@TestInfo("LPD-121039")
	public void testAddCommerceShippingFixedOptionRel() throws Exception {
		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			Assert.assertNotNull(
				_commerceShippingFixedOptionRelService.
					addCommerceShippingFixedOptionRel(
						_commerceChannel1.getGroupId(),
						RandomTestUtil.randomLong(),
						_commerceShippingFixedOption1.
							getCommerceShippingFixedOptionId(),
						_commerceShippingMethod1.getCommerceShippingMethodId(),
						RandomTestUtil.randomLong(),
						RandomTestUtil.randomLong(),
						BigDecimal.valueOf(RandomTestUtil.randomDouble()),
						RandomTestUtil.randomDouble(),
						BigDecimal.valueOf(RandomTestUtil.randomDouble()),
						RandomTestUtil.randomDouble(),
						RandomTestUtil.randomDouble(),
						RandomTestUtil.randomString()));

			Assert.assertThrows(
				NoSuchShippingFixedOptionException.class,
				() ->
					_commerceShippingFixedOptionRelService.
						addCommerceShippingFixedOptionRel(
							_commerceChannel1.getGroupId(),
							RandomTestUtil.randomLong(),
							_commerceShippingFixedOption2.
								getCommerceShippingFixedOptionId(),
							_commerceShippingMethod1.
								getCommerceShippingMethodId(),
							RandomTestUtil.randomLong(),
							RandomTestUtil.randomLong(),
							BigDecimal.valueOf(RandomTestUtil.randomDouble()),
							RandomTestUtil.randomDouble(),
							BigDecimal.valueOf(RandomTestUtil.randomDouble()),
							RandomTestUtil.randomDouble(),
							RandomTestUtil.randomDouble(),
							RandomTestUtil.randomString()));
			Assert.assertThrows(
				NoSuchShippingFixedOptionException.class,
				() ->
					_commerceShippingFixedOptionRelService.
						addCommerceShippingFixedOptionRel(
							_commerceChannel1.getGroupId(),
							RandomTestUtil.randomLong(),
							RandomTestUtil.randomLong(),
							_commerceShippingMethod1.
								getCommerceShippingMethodId(),
							RandomTestUtil.randomLong(),
							RandomTestUtil.randomLong(),
							BigDecimal.valueOf(RandomTestUtil.randomDouble()),
							RandomTestUtil.randomDouble(),
							BigDecimal.valueOf(RandomTestUtil.randomDouble()),
							RandomTestUtil.randomDouble(),
							RandomTestUtil.randomDouble(),
							RandomTestUtil.randomString()));
			Assert.assertThrows(
				NoSuchShippingMethodException.class,
				() ->
					_commerceShippingFixedOptionRelService.
						addCommerceShippingFixedOptionRel(
							_commerceChannel1.getGroupId(),
							RandomTestUtil.randomLong(),
							_commerceShippingFixedOption1.
								getCommerceShippingFixedOptionId(),
							_commerceShippingMethod2.
								getCommerceShippingMethodId(),
							RandomTestUtil.randomLong(),
							RandomTestUtil.randomLong(),
							BigDecimal.valueOf(RandomTestUtil.randomDouble()),
							RandomTestUtil.randomDouble(),
							BigDecimal.valueOf(RandomTestUtil.randomDouble()),
							RandomTestUtil.randomDouble(),
							RandomTestUtil.randomDouble(),
							RandomTestUtil.randomString()));
			Assert.assertThrows(
				NoSuchShippingMethodException.class,
				() ->
					_commerceShippingFixedOptionRelService.
						addCommerceShippingFixedOptionRel(
							_commerceChannel1.getGroupId(),
							RandomTestUtil.randomLong(),
							_commerceShippingFixedOption1.
								getCommerceShippingFixedOptionId(),
							RandomTestUtil.randomLong(),
							RandomTestUtil.randomLong(),
							RandomTestUtil.randomLong(),
							BigDecimal.valueOf(RandomTestUtil.randomDouble()),
							RandomTestUtil.randomDouble(),
							BigDecimal.valueOf(RandomTestUtil.randomDouble()),
							RandomTestUtil.randomDouble(),
							RandomTestUtil.randomDouble(),
							RandomTestUtil.randomString()));
		}

		Assert.assertEquals(
			0,
			_commerceShippingFixedOptionRelService.
				getCommerceShippingFixedOptionRelsCount(
					_commerceShippingFixedOption1.
						getCommerceShippingFixedOptionId(),
					_commerceShippingMethod2.getCommerceShippingMethodId()));
		Assert.assertEquals(
			0,
			_commerceShippingFixedOptionRelService.
				getCommerceShippingFixedOptionRelsCount(
					_commerceShippingFixedOption2.
						getCommerceShippingFixedOptionId(),
					_commerceShippingMethod1.getCommerceShippingMethodId()));
	}

	private CommerceChannel _commerceChannel1;
	private CommerceShippingFixedOption _commerceShippingFixedOption1;
	private CommerceShippingFixedOption _commerceShippingFixedOption2;

	@Inject
	private CommerceShippingFixedOptionRelService
		_commerceShippingFixedOptionRelService;

	private CommerceShippingMethod _commerceShippingMethod1;
	private CommerceShippingMethod _commerceShippingMethod2;

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	private User _user;

	@Inject
	private UserLocalService _userLocalService;

}