/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.checkout.web.internal.portlet.action.test;

import com.liferay.account.constants.AccountRoleConstants;
import com.liferay.account.model.AccountEntry;
import com.liferay.account.model.AccountRole;
import com.liferay.account.service.AccountRoleLocalService;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.account.test.util.CommerceAccountTestUtil;
import com.liferay.commerce.constants.CommerceCheckoutWebKeys;
import com.liferay.commerce.constants.CommerceOrderActionKeys;
import com.liferay.commerce.constants.CommerceOrderConstants;
import com.liferay.commerce.constants.CommercePortletKeys;
import com.liferay.commerce.constants.CommerceWebKeys;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.payment.model.CommercePaymentMethodGroupRel;
import com.liferay.commerce.payment.service.CommercePaymentMethodGroupRelQualifierLocalService;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.service.CommerceOrderLocalService;
import com.liferay.commerce.term.constants.CommerceTermEntryConstants;
import com.liferay.commerce.term.model.CommerceTermEntry;
import com.liferay.commerce.term.service.CommerceTermEntryLocalService;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.commerce.test.util.context.TestCommerceContext;
import com.liferay.layout.test.util.ContentLayoutTestUtil;
import com.liferay.layout.test.util.LayoutTestUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.UserGroupRoleLocalService;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionResponse;
import com.liferay.portal.kernel.test.portlet.MockPortletSession;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.Sync;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import jakarta.portlet.PortletException;

import java.util.Collections;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Tancredi Covioli
 */
@RunWith(Arquillian.class)
@Sync
public class SaveStepMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_group = GroupTestUtil.addGroup();

		_buyerUser = UserTestUtil.addUser(_group.getGroupId());
		_viewerUser = UserTestUtil.addUser(_group.getGroupId());

		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext(_group.getGroupId());

		_accountEntry = CommerceAccountTestUtil.addBusinessAccountEntry(
			TestPropsValues.getUserId(), RandomTestUtil.randomString(),
			RandomTestUtil.randomString() + "@liferay.com",
			RandomTestUtil.randomString(),
			new long[] {_buyerUser.getUserId(), _viewerUser.getUserId()}, null,
			serviceContext);

		Role buyerRole = _roleLocalService.getRole(
			_group.getCompanyId(),
			AccountRoleConstants.ROLE_NAME_ACCOUNT_BUYER);

		_userGroupRoleLocalService.addUserGroupRole(
			_buyerUser.getUserId(), _accountEntry.getAccountEntryGroupId(),
			buyerRole.getRoleId());

		AccountRole viewerAccountRole = _accountRoleLocalService.addAccountRole(
			RandomTestUtil.randomString(), TestPropsValues.getUserId(),
			_accountEntry.getAccountEntryId(), RandomTestUtil.randomString(),
			RandomTestUtil.randomLocaleStringMap(),
			RandomTestUtil.randomLocaleStringMap());

		RoleTestUtil.addResourcePermission(
			viewerAccountRole.getRole(), CommerceOrderConstants.RESOURCE_NAME,
			ResourceConstants.SCOPE_GROUP_TEMPLATE, "0",
			CommerceOrderActionKeys.VIEW_OPEN_COMMERCE_ORDERS);

		_accountRoleLocalService.associateUser(
			_accountEntry.getAccountEntryId(),
			viewerAccountRole.getAccountRoleId(), _viewerUser.getUserId());

		_commerceCurrency = CommerceCurrencyTestUtil.addCommerceCurrency(
			_group.getCompanyId());

		_commerceChannel = CommerceTestUtil.addCommerceChannel(
			_group.getGroupId(), _commerceCurrency.getCode());

		CommercePaymentMethodGroupRel commercePaymentMethodGroupRel =
			CommerceTestUtil.addCommercePaymentMethodGroupRel(
				TestPropsValues.getUserId(), _commerceChannel.getGroupId());

		_paymentCommerceTermEntry1 = _addPaymentCommerceTermEntry(
			commercePaymentMethodGroupRel, serviceContext);
		_paymentCommerceTermEntry2 = _addPaymentCommerceTermEntry(
			commercePaymentMethodGroupRel, serviceContext);

		_commerceOrder = _commerceOrderLocalService.addCommerceOrder(
			_buyerUser.getUserId(), _commerceChannel.getGroupId(),
			_accountEntry.getAccountEntryId(), _commerceCurrency.getCode(), 0);

		_commerceOrder.setCommercePaymentMethodKey(
			commercePaymentMethodGroupRel.getPaymentIntegrationKey());

		_commerceOrder = _commerceOrderLocalService.updateCommerceOrder(
			_commerceOrder);

		_commerceOrder = _commerceOrderLocalService.updateTermsAndConditions(
			_commerceOrder.getCommerceOrderId(), 0,
			_paymentCommerceTermEntry1.getCommerceTermEntryId(),
			LocaleUtil.toLanguageId(LocaleUtil.getSiteDefault()));
	}

	@Test
	public void testProcessAction() throws Exception {
		try {
			_processAction(_viewerUser);

			Assert.fail();
		}
		catch (PortletException portletException) {
			Assert.assertTrue(
				portletException.getCause() instanceof PrincipalException);
		}

		CommerceOrder commerceOrder =
			_commerceOrderLocalService.getCommerceOrder(
				_commerceOrder.getCommerceOrderId());

		Assert.assertEquals(
			_paymentCommerceTermEntry1.getCommerceTermEntryId(),
			commerceOrder.getPaymentCommerceTermEntryId());

		_processAction(_buyerUser);

		commerceOrder = _commerceOrderLocalService.getCommerceOrder(
			_commerceOrder.getCommerceOrderId());

		Assert.assertEquals(
			_paymentCommerceTermEntry2.getCommerceTermEntryId(),
			commerceOrder.getPaymentCommerceTermEntryId());
	}

	private CommerceTermEntry _addPaymentCommerceTermEntry(
			CommercePaymentMethodGroupRel commercePaymentMethodGroupRel,
			ServiceContext serviceContext)
		throws Exception {

		CommerceTermEntry commerceTermEntry =
			_commerceTermEntryLocalService.addCommerceTermEntry(
				RandomTestUtil.randomString(), TestPropsValues.getUserId(),
				true,
				Collections.singletonMap(
					LocaleUtil.getSiteDefault(), RandomTestUtil.randomString()),
				1, 1, 2022, 12, 0, 0, 0, 0, 0, 0, true,
				Collections.singletonMap(
					LocaleUtil.getSiteDefault(), RandomTestUtil.randomString()),
				RandomTestUtil.randomString(), RandomTestUtil.randomDouble(),
				CommerceTermEntryConstants.TYPE_PAYMENT_TERMS, null,
				serviceContext);

		_commercePaymentMethodGroupRelQualifierLocalService.
			addCommercePaymentMethodGroupRelQualifier(
				TestPropsValues.getUserId(), CommerceTermEntry.class.getName(),
				commerceTermEntry.getCommerceTermEntryId(),
				commercePaymentMethodGroupRel.
					getCommercePaymentMethodGroupRelId());

		return commerceTermEntry;
	}

	private void _processAction(User user) throws Exception {
		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, PermissionCheckerFactoryUtil.create(user))) {

			MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
				new MockLiferayPortletActionRequest();

			mockLiferayPortletActionRequest.setAttribute(
				CommerceCheckoutWebKeys.COMMERCE_ORDER,
				_commerceOrderLocalService.getCommerceOrder(
					_commerceOrder.getCommerceOrderId()));
			mockLiferayPortletActionRequest.setAttribute(
				CommerceWebKeys.COMMERCE_CONTEXT,
				new TestCommerceContext(
					_accountEntry, _commerceCurrency, _commerceChannel, user,
					_group, _commerceOrder));
			mockLiferayPortletActionRequest.setAttribute(
				WebKeys.PORTLET_ID, CommercePortletKeys.COMMERCE_CHECKOUT);
			mockLiferayPortletActionRequest.setAttribute(
				WebKeys.REDIRECT, RandomTestUtil.randomString());

			ThemeDisplay themeDisplay = ContentLayoutTestUtil.getThemeDisplay(
				_companyLocalService.getCompany(_group.getCompanyId()), _group,
				LayoutTestUtil.addTypePortletLayout(_group));

			themeDisplay.setPermissionChecker(
				PermissionThreadLocal.getPermissionChecker());
			themeDisplay.setUser(user);

			mockLiferayPortletActionRequest.setAttribute(
				WebKeys.LAYOUT, themeDisplay.getLayout());
			mockLiferayPortletActionRequest.setAttribute(
				WebKeys.THEME_DISPLAY, themeDisplay);

			mockLiferayPortletActionRequest.setParameter(
				"checkoutStepName", "payment-terms");
			mockLiferayPortletActionRequest.setParameter(
				"paymentCommerceTermEntryId",
				String.valueOf(
					_paymentCommerceTermEntry2.getCommerceTermEntryId()));
			mockLiferayPortletActionRequest.setPortletSession(
				new MockPortletSession());

			_mvcActionCommand.processAction(
				mockLiferayPortletActionRequest,
				new MockLiferayPortletActionResponse());
		}
	}

	private AccountEntry _accountEntry;

	@Inject
	private AccountRoleLocalService _accountRoleLocalService;

	private User _buyerUser;
	private CommerceChannel _commerceChannel;
	private CommerceCurrency _commerceCurrency;
	private CommerceOrder _commerceOrder;

	@Inject
	private CommerceOrderLocalService _commerceOrderLocalService;

	@Inject
	private CommercePaymentMethodGroupRelQualifierLocalService
		_commercePaymentMethodGroupRelQualifierLocalService;

	@Inject
	private CommerceTermEntryLocalService _commerceTermEntryLocalService;

	@Inject
	private CompanyLocalService _companyLocalService;

	private Group _group;

	@Inject(
		filter = "mvc.command.name=/commerce_checkout/save_step",
		type = MVCActionCommand.class
	)
	private MVCActionCommand _mvcActionCommand;

	private CommerceTermEntry _paymentCommerceTermEntry1;
	private CommerceTermEntry _paymentCommerceTermEntry2;

	@Inject
	private RoleLocalService _roleLocalService;

	@Inject
	private UserGroupRoleLocalService _userGroupRoleLocalService;

	private User _viewerUser;

}