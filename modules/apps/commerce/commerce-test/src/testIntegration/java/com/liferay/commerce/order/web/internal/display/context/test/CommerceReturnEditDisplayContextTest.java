/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.order.web.internal.display.context.test;

import com.liferay.account.constants.AccountRoleConstants;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.constants.CommerceOrderConstants;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.helper.CommerceRoleHelper;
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
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCRenderCommand;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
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
import com.liferay.portal.kernel.util.TimeZoneUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import jakarta.portlet.PortletException;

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
public class CommerceReturnEditDisplayContextTest {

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

		CommerceOrder commerceOrder = CommerceTestUtil.addB2CCommerceOrder(
			TestPropsValues.getUserId(), commerceChannel.getGroupId(),
			commerceCurrency);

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

		_commerceRoleHelper.checkCommerceReturnsRoles(
			ServiceContextTestUtil.getServiceContext());

		_user1 = UserTestUtil.addUser();

		Role role = _roleLocalService.getRole(
			TestPropsValues.getCompanyId(),
			AccountRoleConstants.ROLE_NAME_RETURNS_MANAGER);

		_roleLocalService.addUserRole(_user1.getUserId(), role.getRoleId());

		_user2 = UserTestUtil.addCompanyAdminUser(_company);
	}

	@After
	public void tearDown() throws Exception {
		_objectEntryLocalService.deleteObjectEntry(
			_commerceReturnItemObjectEntry);
		_objectEntryLocalService.deleteObjectEntry(_commerceReturnObjectEntry);
	}

	@Test
	public void testGetCommerceReturn() throws Exception {
		UserTestUtil.setUser(_user1);

		MockLiferayPortletRenderRequest mockLiferayPortletRenderRequest =
			_getMockLiferayPortletRenderRequest(
				_companyLocalService.getCompany(_user1.getCompanyId()),
				"commerceReturnId", _commerceReturnObjectEntry, _user1);

		Assert.assertEquals(
			"/edit_commerce_return.jsp",
			_editCommerceReturnMVCRenderCommand.render(
				mockLiferayPortletRenderRequest,
				new MockLiferayPortletRenderResponse()));

		CommerceReturn commerceReturn = ReflectionTestUtil.invoke(
			mockLiferayPortletRenderRequest.getAttribute(
				WebKeys.PORTLET_DISPLAY_CONTEXT),
			"getCommerceReturn", new Class<?>[0]);

		Assert.assertEquals(
			_commerceReturnObjectEntry.getObjectEntryId(),
			commerceReturn.getId());

		UserTestUtil.setUser(_user2);

		PortletException portletException = Assert.assertThrows(
			PortletException.class,
			() -> _editCommerceReturnMVCRenderCommand.render(
				_getMockLiferayPortletRenderRequest(
					_company, "commerceReturnId", _commerceReturnObjectEntry,
					_user2),
				new MockLiferayPortletRenderResponse()));

		Throwable throwable = portletException.getCause();

		Assert.assertEquals(
			IllegalArgumentException.class, throwable.getClass());
	}

	@Test
	public void testGetCommerceReturnItem() throws Exception {
		UserTestUtil.setUser(_user1);

		MockLiferayPortletRenderRequest mockLiferayPortletRenderRequest =
			_getMockLiferayPortletRenderRequest(
				_companyLocalService.getCompany(_user1.getCompanyId()),
				"commerceReturnItemId", _commerceReturnItemObjectEntry, _user1);

		Assert.assertEquals(
			"/edit_commerce_return_item.jsp",
			_editCommerceReturnItemMVCRenderCommand.render(
				mockLiferayPortletRenderRequest,
				new MockLiferayPortletRenderResponse()));

		CommerceReturnItem commerceReturnItem = ReflectionTestUtil.invoke(
			mockLiferayPortletRenderRequest.getAttribute(
				WebKeys.PORTLET_DISPLAY_CONTEXT),
			"getCommerceReturnItem", new Class<?>[0]);

		Assert.assertEquals(
			_commerceReturnItemObjectEntry.getObjectEntryId(),
			commerceReturnItem.getId());

		UserTestUtil.setUser(_user2);

		PortletException portletException = Assert.assertThrows(
			PortletException.class,
			() -> _editCommerceReturnItemMVCRenderCommand.render(
				_getMockLiferayPortletRenderRequest(
					_company, "commerceReturnItemId",
					_commerceReturnItemObjectEntry, _user2),
				new MockLiferayPortletRenderResponse()));

		Throwable throwable = portletException.getCause();

		Assert.assertEquals(
			IllegalArgumentException.class, throwable.getClass());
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

	private MockLiferayPortletRenderRequest _getMockLiferayPortletRenderRequest(
			Company company, String name, ObjectEntry objectEntry, User user)
		throws Exception {

		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		ThemeDisplay themeDisplay = new ThemeDisplay();

		themeDisplay.setCompany(company);
		themeDisplay.setLocale(LocaleUtil.getDefault());
		themeDisplay.setPermissionChecker(
			PermissionThreadLocal.getPermissionChecker());
		themeDisplay.setScopeGroupId(company.getGroupId());
		themeDisplay.setSiteGroupId(company.getGroupId());
		themeDisplay.setTimeZone(TimeZoneUtil.getDefault());
		themeDisplay.setUser(user);

		mockHttpServletRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		mockHttpServletRequest.setParameter(
			name, String.valueOf(objectEntry.getObjectEntryId()));

		return new MockLiferayPortletRenderRequest(mockHttpServletRequest);
	}

	private static Company _company;

	@Inject
	private static CompanyLocalService _companyLocalService;

	@Inject
	private CommerceOrderLocalService _commerceOrderLocalService;

	private ObjectEntry _commerceReturnItemObjectEntry;
	private ObjectEntry _commerceReturnObjectEntry;

	@Inject
	private CommerceRoleHelper _commerceRoleHelper;

	@Inject(
		filter = "mvc.command.name=/commerce_return/edit_commerce_return_item",
		type = MVCRenderCommand.class
	)
	private MVCRenderCommand _editCommerceReturnItemMVCRenderCommand;

	@Inject(
		filter = "mvc.command.name=/commerce_return/edit_commerce_return",
		type = MVCRenderCommand.class
	)
	private MVCRenderCommand _editCommerceReturnMVCRenderCommand;

	@Inject
	private ObjectDefinitionLocalService _objectDefinitionLocalService;

	@Inject
	private ObjectEntryLocalService _objectEntryLocalService;

	@Inject
	private RoleLocalService _roleLocalService;

	private User _user1;
	private User _user2;

}