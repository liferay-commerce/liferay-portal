/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.digital.sales.room.web.internal.fragment.renderer.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.fragment.renderer.FragmentRenderer;
import com.liferay.portal.kernel.service.ServiceContextThreadLocal;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Brian I. Kim
 */
@RunWith(Arquillian.class)
public class RoomSettingsComponentSectionFragmentRendererTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Test
	public void testGetProps() throws Exception {
		String pathFriendlyURLPublic = "/" + RandomTestUtil.randomString();
		String redirect = "/" + RandomTestUtil.randomString();

		Map<String, Object> props = _getProps(pathFriendlyURLPublic, redirect);

		Assert.assertEquals(redirect, props.get("backURL"));

		props = _getProps(
			pathFriendlyURLPublic, "javascript:alert(document.cookie)");

		String homeURL = pathFriendlyURLPublic + "/dsr/home";

		Assert.assertEquals(homeURL, props.get("backURL"));

		props = _getProps(
			pathFriendlyURLPublic,
			"https://" + RandomTestUtil.randomString() + ".com");

		Assert.assertEquals(homeURL, props.get("backURL"));
	}

	private Map<String, Object> _getProps(
			String pathFriendlyURLPublic, String redirect)
		throws Exception {

		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		ThemeDisplay themeDisplay = new ThemeDisplay();

		themeDisplay.setPathFriendlyURLPublic(pathFriendlyURLPublic);

		mockHttpServletRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		mockHttpServletRequest.setParameter("redirect", redirect);

		ServiceContextThreadLocal.pushServiceContext(
			ServiceContextTestUtil.getServiceContext());

		try {
			return ReflectionTestUtil.invoke(
				_fragmentRenderer, "_getProps",
				new Class<?>[] {HttpServletRequest.class},
				mockHttpServletRequest);
		}
		finally {
			ServiceContextThreadLocal.popServiceContext();
		}
	}

	@Inject(
		filter = "component.name=com.liferay.digital.sales.room.web.internal.fragment.renderer.RoomSettingsComponentSectionFragmentRenderer"
	)
	private FragmentRenderer _fragmentRenderer;

}