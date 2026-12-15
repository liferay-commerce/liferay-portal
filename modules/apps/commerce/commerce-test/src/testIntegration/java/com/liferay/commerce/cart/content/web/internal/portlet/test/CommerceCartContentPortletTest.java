/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.cart.content.web.internal.portlet.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.constants.CommercePortletKeys;
import com.liferay.commerce.constants.CommerceWebKeys;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.inventory.model.CommerceInventoryWarehouse;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.product.model.CPInstance;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.test.util.CommerceInventoryTestUtil;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.commerce.test.util.context.TestCommerceContext;
import com.liferay.layout.test.util.ContentLayoutTestUtil;
import com.liferay.layout.test.util.LayoutTestUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.portlet.PortletIdCodec;
import com.liferay.portal.kernel.portlet.constants.PortletPreferencesFactoryConstants;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.servlet.HttpMethods;
import com.liferay.portal.kernel.servlet.ServletContextPool;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;
import com.liferay.taglib.portletext.RuntimeTag;

import java.math.BigDecimal;

import org.frutilla.FrutillaRule;

import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * @author Federico Toldo
 */
@RunWith(Arquillian.class)
public class CommerceCartContentPortletTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_group = GroupTestUtil.addGroup();

		_user = TestPropsValues.getUser();

		_commerceCurrency = CommerceCurrencyTestUtil.addCommerceCurrency(
			_group.getCompanyId());

		_commerceChannel = CommerceTestUtil.addCommerceChannel(
			_group.getGroupId(), _commerceCurrency.getCode());

		_cpInstance = CPTestUtil.addCPInstance(_group.getGroupId());

		CommerceInventoryWarehouse commerceInventoryWarehouse =
			CommerceInventoryTestUtil.addCommerceInventoryWarehouse(
				ServiceContextTestUtil.getServiceContext(
					_group.getGroupId(), _user.getUserId()));

		CommerceTestUtil.addWarehouseCommerceChannelRel(
			commerceInventoryWarehouse.getCommerceInventoryWarehouseId(),
			_commerceChannel.getCommerceChannelId());

		CommerceInventoryTestUtil.addCommerceInventoryWarehouseItem(
			_user.getUserId(), commerceInventoryWarehouse, BigDecimal.TEN,
			_cpInstance.getSku(), StringPool.BLANK);

		_commerceOrder = CommerceTestUtil.addB2CCommerceOrder(
			_user.getUserId(), _commerceChannel.getGroupId(),
			_commerceCurrency.getCommerceCurrencyId());

		_commerceContext = new TestCommerceContext(
			_commerceOrder.getAccountEntry(), _commerceCurrency,
			_commerceChannel, _user, _group, _commerceOrder);

		CommerceTestUtil.addCommerceOrderItem(
			_commerceOrder.getCommerceOrderId(), _cpInstance.getCPInstanceId(),
			BigDecimal.ONE, _commerceContext);

		_layout = LayoutTestUtil.addTypeContentLayout(_group);
	}

	@Test
	public void testRenderWithCDNImage() throws Exception {
		frutillaRule.scenario(
			"Render the cart and the mini cart of an order"
		).given(
			"An order with an item whose first image is a CDN image with a " +
				"URL that contains a double quote"
		).when(
			"The cart and the mini cart are rendered"
		).then(
			"The URL is escaped in the src attribute of the image in both"
		);

		String cdnURL = CPTestUtil.getCDNURLWithDoubleQuote();

		CPTestUtil.addCDNCPAttachmentFileEntry(
			cdnURL, _cpInstance.getCPDefinitionId(), _cpInstance.getGroupId(),
			_user.getUserId());

		CPTestUtil.assertImageSourceEscaped(
			_render(CommercePortletKeys.COMMERCE_CART_CONTENT), cdnURL);

		CPTestUtil.assertImageSourceEscaped(
			_render(CommercePortletKeys.COMMERCE_CART_CONTENT_MINI), cdnURL);
	}

	@Rule
	public final FrutillaRule frutillaRule = new FrutillaRule();

	private String _render(String portletId) throws Exception {
		MockHttpServletRequest mockHttpServletRequest =
			ContentLayoutTestUtil.getMockHttpServletRequest(
				_companyLocalService.getCompany(_group.getCompanyId()), _group,
				_layout);

		mockHttpServletRequest.setAttribute(
			CommerceWebKeys.COMMERCE_CONTEXT, _commerceContext);
		mockHttpServletRequest.setAttribute(
			WebKeys.CTX,
			ServletContextPool.get(_portal.getServletContextName()));
		mockHttpServletRequest.setAttribute(
			WebKeys.CURRENT_URL, StringPool.SLASH);
		mockHttpServletRequest.setAttribute(
			"ORIGINAL_HTTP_SERVLET_REQUEST", mockHttpServletRequest);
		mockHttpServletRequest.setMethod(HttpMethods.GET);

		MockHttpServletResponse mockHttpServletResponse =
			new MockHttpServletResponse();

		ThemeDisplay themeDisplay =
			(ThemeDisplay)mockHttpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		themeDisplay.setRequest(mockHttpServletRequest);
		themeDisplay.setResponse(mockHttpServletResponse);

		RuntimeTag.doTag(
			portletId, PortletIdCodec.generateInstanceId(), StringPool.BLANK,
			PortletPreferencesFactoryConstants.SETTINGS_SCOPE_PORTLET_INSTANCE,
			StringPool.BLANK, false, null, mockHttpServletRequest,
			mockHttpServletResponse);

		return mockHttpServletResponse.getContentAsString();
	}

	private CommerceChannel _commerceChannel;
	private TestCommerceContext _commerceContext;
	private CommerceCurrency _commerceCurrency;
	private CommerceOrder _commerceOrder;

	@Inject
	private CompanyLocalService _companyLocalService;

	private CPInstance _cpInstance;
	private Group _group;
	private Layout _layout;

	@Inject
	private Portal _portal;

	private User _user;

}