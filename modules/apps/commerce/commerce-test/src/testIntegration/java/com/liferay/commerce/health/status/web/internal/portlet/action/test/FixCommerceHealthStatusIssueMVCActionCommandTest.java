/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.health.status.web.internal.portlet.action.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.constants.CommerceActionKeys;
import com.liferay.commerce.constants.CommerceConstants;
import com.liferay.commerce.constants.CommerceHealthStatusConstants;
import com.liferay.commerce.health.status.CommerceHealthStatus;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionResponse;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Locale;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.ServiceRegistration;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * @author Fabio Monaco
 */
@RunWith(Arquillian.class)
public class FixCommerceHealthStatusIssueMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		Bundle bundle = FrameworkUtil.getBundle(
			FixCommerceHealthStatusIssueMVCActionCommandTest.class);

		BundleContext bundleContext = bundle.getBundleContext();

		_serviceRegistration = bundleContext.registerService(
			CommerceHealthStatus.class, _testCommerceHealthStatus,
			HashMapDictionaryBuilder.<String, Object>put(
				"commerce.health.status.key", _testCommerceHealthStatus.getKey()
			).build());

		_role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		_user = UserTestUtil.addUser();

		_roleLocalService.addUserRole(_user.getUserId(), _role.getRoleId());
	}

	@After
	public void tearDown() {
		_serviceRegistration.unregister();
	}

	@Test
	@TestInfo("LPD-121623")
	public void testProcessAction() throws Exception {
		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				"com.liferay.commerce.health.status.web.internal.portlet." +
					"action.FixCommerceHealthStatusIssueMVCActionCommand",
				LoggerTestUtil.OFF)) {

			JSONObject jsonObject = _processAction();

			Assert.assertFalse(jsonObject.getBoolean("success"));
		}

		Assert.assertFalse(
			_testCommerceHealthStatus.isFixed(
				RandomTestUtil.randomLong(), RandomTestUtil.randomLong()));

		_resourcePermissionLocalService.setResourcePermissions(
			_role.getCompanyId(),
			CommerceConstants.RESOURCE_NAME_COMMERCE_HEALTH,
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(_role.getCompanyId()), _role.getRoleId(),
			new String[] {CommerceActionKeys.MANAGE_COMMERCE_HEALTH_STATUS});

		JSONObject jsonObject = _processAction();

		Assert.assertTrue(jsonObject.getBoolean("success"));

		Assert.assertTrue(
			_testCommerceHealthStatus.isFixed(
				RandomTestUtil.randomLong(), RandomTestUtil.randomLong()));
	}

	private MockLiferayPortletActionRequest
			_getMockLiferayPortletActionRequest()
		throws Exception {

		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		mockHttpServletRequest.setAttribute(
			WebKeys.COMPANY_ID, _user.getCompanyId());

		ThemeDisplay themeDisplay = new ThemeDisplay();

		themeDisplay.setPermissionChecker(
			PermissionThreadLocal.getPermissionChecker());

		mockHttpServletRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest(mockHttpServletRequest);

		mockLiferayPortletActionRequest.setParameter(
			"key", _testCommerceHealthStatus.getKey());

		return mockLiferayPortletActionRequest;
	}

	private JSONObject _processAction() throws Exception {
		MockLiferayPortletActionResponse mockLiferayPortletActionResponse =
			new MockLiferayPortletActionResponse();

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			_mvcActionCommand.processAction(
				_getMockLiferayPortletActionRequest(),
				mockLiferayPortletActionResponse);
		}

		MockHttpServletResponse mockHttpServletResponse =
			(MockHttpServletResponse)
				mockLiferayPortletActionResponse.getHttpServletResponse();

		return _jsonFactory.createJSONObject(
			mockHttpServletResponse.getContentAsString());
	}

	@Inject
	private JSONFactory _jsonFactory;

	@Inject(
		filter = "mvc.command.name=/commerce_health_check/fix_commerce_health_status_issue",
		type = MVCActionCommand.class
	)
	private MVCActionCommand _mvcActionCommand;

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	private Role _role;

	@Inject
	private RoleLocalService _roleLocalService;

	private ServiceRegistration<CommerceHealthStatus> _serviceRegistration;
	private final TestCommerceHealthStatus _testCommerceHealthStatus =
		new TestCommerceHealthStatus(RandomTestUtil.randomString());
	private User _user;

	private static class TestCommerceHealthStatus
		implements CommerceHealthStatus {

		@Override
		public void fixIssue(HttpServletRequest httpServletRequest) {
			_fixed = true;
		}

		@Override
		public String getDescription(Locale locale) {
			return StringPool.BLANK;
		}

		@Override
		public String getKey() {
			return _key;
		}

		@Override
		public String getName(Locale locale) {
			return StringPool.BLANK;
		}

		@Override
		public int getType() {
			return CommerceHealthStatusConstants.
				COMMERCE_HEALTH_STATUS_TYPE_VIRTUAL_INSTANCE;
		}

		@Override
		public boolean isActive() {
			return true;
		}

		@Override
		public boolean isFixed(long companyId, long commerceChannelId) {
			return _fixed;
		}

		private TestCommerceHealthStatus(String key) {
			_key = key;
		}

		private boolean _fixed;
		private final String _key;

	}

}