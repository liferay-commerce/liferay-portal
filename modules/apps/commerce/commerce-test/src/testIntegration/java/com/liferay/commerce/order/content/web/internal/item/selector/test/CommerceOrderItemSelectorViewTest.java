/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.order.content.web.internal.item.selector.test;

import com.liferay.account.model.AccountEntry;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.account.test.util.CommerceAccountTestUtil;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.service.CommerceOrderLocalService;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.item.selector.ItemSelectorView;
import com.liferay.item.selector.criteria.info.item.criterion.InfoItemItemSelectorCriterion;
import com.liferay.portal.kernel.dao.search.SearchContainer;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletURL;
import com.liferay.portal.kernel.test.portlet.MockLiferayResourceRequest;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.JavaConstants;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import jakarta.portlet.PortletURL;

import jakarta.servlet.http.HttpServletRequest;

import java.lang.reflect.Constructor;

import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Balazs Breier
 */
@RunWith(Arquillian.class)
public class CommerceOrderItemSelectorViewTest {

	@ClassRule
	@Rule
	public static final LiferayIntegrationTestRule liferayIntegrationTestRule =
		new LiferayIntegrationTestRule();

	@Test
	public void testGetSearchContainer() throws Exception {
		AccountEntry accountEntry =
			CommerceAccountTestUtil.getPersonAccountEntry(
				TestPropsValues.getUserId());

		CommerceCurrency commerceCurrency =
			CommerceCurrencyTestUtil.addCommerceCurrency(
				TestPropsValues.getCompanyId());

		CommerceChannel commerceChannel = CommerceTestUtil.addCommerceChannel(
			TestPropsValues.getGroupId(), commerceCurrency.getCode());

		CommerceOrder commerceOrder =
			_commerceOrderLocalService.addCommerceOrder(
				TestPropsValues.getUserId(), commerceChannel.getGroupId(),
				accountEntry.getAccountEntryId(), commerceCurrency.getCode(),
				0);

		List<CommerceOrder> commerceOrders = _getCommerceOrders(
			TestPropsValues.getUser());

		Assert.assertTrue(commerceOrders.contains(commerceOrder));

		User user = UserTestUtil.addUser();

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user)) {

			commerceOrders = _getCommerceOrders(user);

			Assert.assertFalse(commerceOrders.contains(commerceOrder));
		}
	}

	private List<CommerceOrder> _getCommerceOrders(User user) throws Exception {
		ThemeDisplay themeDisplay = new ThemeDisplay();

		themeDisplay.setCompany(
			_companyLocalService.getCompany(TestPropsValues.getCompanyId()));
		themeDisplay.setUser(user);

		MockLiferayResourceRequest mockLiferayResourceRequest =
			new MockLiferayResourceRequest();

		HttpServletRequest httpServletRequest =
			PortalUtil.getHttpServletRequest(mockLiferayResourceRequest);

		httpServletRequest.setAttribute(
			JavaConstants.JAKARTA_PORTLET_REQUEST, mockLiferayResourceRequest);
		httpServletRequest.setAttribute(WebKeys.THEME_DISPLAY, themeDisplay);

		Class<?> clazz = _commerceOrderItemSelectorView.getClass();

		ClassLoader classLoader = clazz.getClassLoader();

		Class<?> descriptorClass = classLoader.loadClass(
			clazz.getName() + "$CommerceOrderItemSelectorViewDescriptor");

		Constructor<?> constructor = descriptorClass.getDeclaredConstructor(
			clazz, HttpServletRequest.class,
			InfoItemItemSelectorCriterion.class, PortletURL.class);

		constructor.setAccessible(true);

		SearchContainer<CommerceOrder> searchContainer =
			ReflectionTestUtil.invoke(
				constructor.newInstance(
					_commerceOrderItemSelectorView, httpServletRequest,
					new InfoItemItemSelectorCriterion(),
					new MockLiferayPortletURL()),
				"getSearchContainer", new Class<?>[0]);

		return searchContainer.getResults();
	}

	@Inject(
		filter = "component.name=com.liferay.commerce.order.content.web.internal.item.selector.CommerceOrderItemSelectorView"
	)
	private ItemSelectorView<InfoItemItemSelectorCriterion>
		_commerceOrderItemSelectorView;

	@Inject
	private CommerceOrderLocalService _commerceOrderLocalService;

	@Inject
	private CompanyLocalService _companyLocalService;

}