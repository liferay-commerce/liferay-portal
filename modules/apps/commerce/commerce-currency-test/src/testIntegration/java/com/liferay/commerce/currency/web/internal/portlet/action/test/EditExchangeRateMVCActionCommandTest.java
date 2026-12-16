/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.currency.web.internal.portlet.action.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.currency.constants.CommerceCurrencyActionKeys;
import com.liferay.commerce.currency.constants.CommerceCurrencyConstants;
import com.liferay.commerce.currency.constants.CommerceCurrencyExchangeRateConstants;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.settings.CompanyServiceSettingsLocator;
import com.liferay.portal.kernel.settings.FallbackKeysSettingsUtil;
import com.liferay.portal.kernel.settings.ModifiableSettings;
import com.liferay.portal.kernel.settings.Settings;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionResponse;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Constants;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.util.Map;

import org.junit.After;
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
public class EditExchangeRateMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_defaultExchangeRateProviderKey = _getDefaultExchangeRateProviderKey();

		_user = UserTestUtil.addUser();
	}

	@After
	public void tearDown() throws Exception {
		Settings settings = _getSettings();

		ModifiableSettings modifiableSettings =
			settings.getModifiableSettings();

		modifiableSettings.setValue(
			"defaultExchangeRateProviderKey", _defaultExchangeRateProviderKey);

		modifiableSettings.store();
	}

	@Test
	@TestInfo("LPD-121688")
	public void testProcessAction() throws Exception {
		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
				_getMockLiferayPortletActionRequest(
					RandomTestUtil.randomString());

			_mvcActionCommand.processAction(
				mockLiferayPortletActionRequest,
				new MockLiferayPortletActionResponse());

			Assert.assertTrue(
				SessionErrors.contains(
					mockLiferayPortletActionRequest,
					PrincipalException.MustHavePermission.class));
		}

		Assert.assertEquals(
			_defaultExchangeRateProviderKey,
			_getDefaultExchangeRateProviderKey());

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		RoleTestUtil.addResourcePermission(
			role, CommerceCurrencyConstants.RESOURCE_NAME,
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(TestPropsValues.getCompanyId()),
			CommerceCurrencyActionKeys.MANAGE_COMMERCE_CURRENCIES);

		_roleLocalService.addUserRole(_user.getUserId(), role.getRoleId());

		String defaultExchangeRateProviderKey = RandomTestUtil.randomString();

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			_mvcActionCommand.processAction(
				_getMockLiferayPortletActionRequest(
					defaultExchangeRateProviderKey),
				new MockLiferayPortletActionResponse());
		}

		Assert.assertEquals(
			defaultExchangeRateProviderKey,
			_getDefaultExchangeRateProviderKey());
	}

	private String _getDefaultExchangeRateProviderKey() throws Exception {
		Settings settings = _getSettings();

		return settings.getValue(
			"defaultExchangeRateProviderKey", StringPool.BLANK);
	}

	private MockLiferayPortletActionRequest _getMockLiferayPortletActionRequest(
			String defaultExchangeRateProviderKey)
		throws Exception {

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest() {

				@Override
				public String[] getParameterValues(String name) {
					Map<String, String[]> parameterMap = getParameterMap();

					return parameterMap.get(name);
				}

			};

		ThemeDisplay themeDisplay = new ThemeDisplay();

		themeDisplay.setCompany(
			_companyLocalService.getCompany(TestPropsValues.getCompanyId()));
		themeDisplay.setPermissionChecker(
			PermissionThreadLocal.getPermissionChecker());
		themeDisplay.setUser(_user);

		mockLiferayPortletActionRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		mockLiferayPortletActionRequest.setParameter(
			Constants.CMD, Constants.UPDATE);
		mockLiferayPortletActionRequest.setParameter(
			"exchangeRateConfiguration--defaultExchangeRateProviderKey--",
			defaultExchangeRateProviderKey);

		return mockLiferayPortletActionRequest;
	}

	private Settings _getSettings() throws Exception {
		return FallbackKeysSettingsUtil.getSettings(
			new CompanyServiceSettingsLocator(
				TestPropsValues.getCompanyId(),
				CommerceCurrencyExchangeRateConstants.SERVICE_NAME));
	}

	@Inject
	private CompanyLocalService _companyLocalService;

	private String _defaultExchangeRateProviderKey;

	@Inject(
		filter = "mvc.command.name=/commerce_currency/edit_exchange_rate",
		type = MVCActionCommand.class
	)
	private MVCActionCommand _mvcActionCommand;

	@Inject
	private RoleLocalService _roleLocalService;

	private User _user;

}