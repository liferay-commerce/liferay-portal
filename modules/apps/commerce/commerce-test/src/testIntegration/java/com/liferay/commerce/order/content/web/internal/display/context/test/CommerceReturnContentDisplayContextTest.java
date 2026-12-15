/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.order.content.web.internal.display.context.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.constants.CommerceOrderConstants;
import com.liferay.commerce.constants.CommercePortletKeys;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.model.CommerceOrderItem;
import com.liferay.commerce.model.CommerceReturn;
import com.liferay.commerce.model.CommerceReturnItem;
import com.liferay.commerce.product.model.CPInstance;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.service.CommerceOrderLocalService;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.object.constants.ObjectEntryFolderConstants;
import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.model.ObjectEntry;
import com.liferay.object.service.ObjectDefinitionLocalService;
import com.liferay.object.service.ObjectEntryLocalService;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.portlet.bridges.mvc.constants.MVCRenderConstants;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletRenderRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletRenderResponse;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.CompanyTestUtil;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;
import com.liferay.portlet.test.MockLiferayPortletContext;

import jakarta.portlet.Portlet;

import java.io.Serializable;

import java.math.BigDecimal;

import java.util.Map;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Danny Situ
 */
@RunWith(Arquillian.class)
public class CommerceReturnContentDisplayContextTest {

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
		Group group = GroupTestUtil.addGroup();

		CommerceCurrency commerceCurrency =
			CommerceCurrencyTestUtil.addCommerceCurrency(group.getCompanyId());

		CommerceCatalog commerceCatalog = CommerceTestUtil.addCommerceCatalog(
			group.getCompanyId(), group.getGroupId(),
			TestPropsValues.getUserId(), commerceCurrency.getCode());

		CPInstance cpInstance =
			CPTestUtil.addCPInstanceWithRandomSkuFromCatalog(
				commerceCatalog.getGroupId());

		CommerceTestUtil.updateBackOrderCPDefinitionInventory(
			cpInstance.getCPDefinition());

		CommerceChannel commerceChannel = CommerceTestUtil.addCommerceChannel(
			group.getGroupId(), commerceCurrency.getCode());

		_user1 = UserTestUtil.addUser();

		CommerceOrder commerceOrder = CommerceTestUtil.addB2CCommerceOrder(
			_user1.getUserId(), commerceChannel.getGroupId(), commerceCurrency);

		CommerceOrderItem commerceOrderItem =
			CommerceTestUtil.addCommerceOrderItem(
				commerceOrder.getCommerceOrderId(),
				cpInstance.getCPInstanceId(),
				BigDecimal.valueOf(RandomTestUtil.randomInt(1, 10)));

		commerceOrder = _commerceOrderLocalService.getCommerceOrder(
			commerceOrder.getCommerceOrderId());

		commerceOrder.setOrderStatus(
			CommerceOrderConstants.ORDER_STATUS_COMPLETED);

		commerceOrder = _commerceOrderLocalService.updateCommerceOrder(
			commerceOrder);

		_commerceReturnObjectEntry = _addObjectEntry(
			"CommerceReturn",
			HashMapBuilder.<String, Serializable>put(
				"channelGroupId", commerceChannel.getSiteGroupId()
			).put(
				"channelId", commerceChannel.getCommerceChannelId()
			).put(
				"r_accountToCommerceReturns_accountEntryId",
				commerceOrder.getCommerceAccountId()
			).put(
				"r_commerceOrderToCommerceReturns_commerceOrderId",
				commerceOrder.getCommerceOrderId()
			).build());

		_commerceReturnItemObjectEntry = _addObjectEntry(
			"CommerceReturnItem",
			HashMapBuilder.<String, Serializable>put(
				"quantity", commerceOrderItem.getQuantity()
			).put(
				"r_accountToCommerceReturnItems_accountEntryId",
				commerceOrder.getCommerceAccountId()
			).put(
				"r_commerceOrderItemToCommerceReturnItems_commerceOrderItemId",
				commerceOrderItem.getCommerceOrderItemId()
			).put(
				"r_commerceReturnToCommerceReturnItems_l_commerceReturnId",
				_commerceReturnObjectEntry.getObjectEntryId()
			).build());

		_user2 = UserTestUtil.addUser();
		_user3 = UserTestUtil.addCompanyAdminUser(_company);
	}

	@After
	public void tearDown() throws Exception {
		_objectEntryLocalService.deleteObjectEntry(
			_commerceReturnItemObjectEntry);
		_objectEntryLocalService.deleteObjectEntry(_commerceReturnObjectEntry);
	}

	@Test
	public void testGetCommerceReturn() throws Exception {
		CommerceReturn commerceReturn = _invoke(
			"getCommerceReturn", "commerceReturnId", _commerceReturnObjectEntry,
			_user1);

		Assert.assertEquals(
			_commerceReturnObjectEntry.getObjectEntryId(),
			commerceReturn.getId());

		Assert.assertThrows(
			PrincipalException.MustHavePermission.class,
			() -> _invoke(
				"getCommerceReturn", "commerceReturnId",
				_commerceReturnObjectEntry, _user2));
		Assert.assertThrows(
			IllegalArgumentException.class,
			() -> _invoke(
				"getCommerceReturn", "commerceReturnId",
				_commerceReturnObjectEntry, _user3));
	}

	@Test
	public void testGetCommerceReturnItem() throws Exception {
		CommerceReturnItem commerceReturnItem = _invoke(
			"getCommerceReturnItem", "commerceReturnItemId",
			_commerceReturnItemObjectEntry, _user1);

		Assert.assertEquals(
			_commerceReturnItemObjectEntry.getObjectEntryId(),
			commerceReturnItem.getId());

		Assert.assertThrows(
			PrincipalException.MustHavePermission.class,
			() -> _invoke(
				"getCommerceReturnItem", "commerceReturnItemId",
				_commerceReturnItemObjectEntry, _user2));
		Assert.assertThrows(
			IllegalArgumentException.class,
			() -> _invoke(
				"getCommerceReturnItem", "commerceReturnItemId",
				_commerceReturnItemObjectEntry, _user3));
	}

	private ObjectEntry _addObjectEntry(
			String name, Map<String, Serializable> values)
		throws Exception {

		ObjectDefinition objectDefinition =
			_objectDefinitionLocalService.fetchSystemObjectDefinition(
				TestPropsValues.getCompanyId(), name);

		return _objectEntryLocalService.addObjectEntry(
			0, TestPropsValues.getUserId(),
			objectDefinition.getObjectDefinitionId(),
			ObjectEntryFolderConstants.PARENT_OBJECT_ENTRY_FOLDER_ID_DEFAULT,
			null, values, ServiceContextTestUtil.getServiceContext());
	}

	private <T> T _invoke(
			String methodName, String name, ObjectEntry objectEntry, User user)
		throws Exception {

		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		mockHttpServletRequest.setAttribute(
			MVCRenderConstants.
				PORTLET_CONTEXT_OVERRIDE_REQUEST_ATTIBUTE_NAME_PREFIX +
					"/returns/view.jsp",
			new MockLiferayPortletContext("/returns/view.jsp"));

		Company company = _companyLocalService.getCompany(user.getCompanyId());
		PermissionChecker permissionChecker =
			PermissionCheckerFactoryUtil.create(user);

		ThemeDisplay themeDisplay = new ThemeDisplay();

		themeDisplay.setCompany(company);
		themeDisplay.setLocale(LocaleUtil.getDefault());
		themeDisplay.setPermissionChecker(permissionChecker);
		themeDisplay.setScopeGroupId(company.getGroupId());
		themeDisplay.setSiteGroupId(company.getGroupId());
		themeDisplay.setUser(user);

		mockHttpServletRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		mockHttpServletRequest.setParameter(
			name, String.valueOf(objectEntry.getObjectEntryId()));

		MockLiferayPortletRenderRequest mockLiferayPortletRenderRequest =
			new MockLiferayPortletRenderRequest(mockHttpServletRequest);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, permissionChecker)) {

			_portlet.render(
				mockLiferayPortletRenderRequest,
				new MockLiferayPortletRenderResponse());

			return ReflectionTestUtil.invoke(
				mockLiferayPortletRenderRequest.getAttribute(
					WebKeys.PORTLET_DISPLAY_CONTEXT),
				methodName, new Class<?>[0]);
		}
	}

	private static Company _company;

	@Inject
	private static CompanyLocalService _companyLocalService;

	@Inject
	private CommerceOrderLocalService _commerceOrderLocalService;

	private ObjectEntry _commerceReturnItemObjectEntry;
	private ObjectEntry _commerceReturnObjectEntry;

	@Inject
	private ObjectDefinitionLocalService _objectDefinitionLocalService;

	@Inject
	private ObjectEntryLocalService _objectEntryLocalService;

	@Inject(
		filter = "jakarta.portlet.name=" + CommercePortletKeys.COMMERCE_RETURN_CONTENT
	)
	private Portlet _portlet;

	private User _user1;
	private User _user2;
	private User _user3;

}