/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.account.validator.vies.web.internal.portlet.action;

import com.liferay.account.validator.vies.configuration.VIESAccountEntryValidatorConfiguration;
import com.liferay.portal.configuration.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.servlet.SessionMessages;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.InetAddressUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.security.configuration.URLFetchSecurityCompanyConfiguration;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.portlet.ActionRequest;
import jakarta.portlet.ActionResponse;

import java.net.InetAddress;

import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * @author Tancredi Covioli
 */
public class EditVIESAccountEntryValidatorConfigurationMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@BeforeClass
	public static void setUpClass() {
		PortalUtil portalUtil = new PortalUtil();

		portalUtil.setPortal(Mockito.mock(Portal.class));
	}

	@Before
	public void setUp() throws Exception {
		ThemeDisplay themeDisplay = Mockito.mock(ThemeDisplay.class);

		PermissionChecker permissionChecker = Mockito.mock(
			PermissionChecker.class);

		Mockito.when(
			permissionChecker.isCompanyAdmin(_COMPANY_ID)
		).thenReturn(
			true
		);

		Mockito.when(
			themeDisplay.getCompanyId()
		).thenReturn(
			_COMPANY_ID
		);

		Mockito.when(
			themeDisplay.getPermissionChecker()
		).thenReturn(
			permissionChecker
		);

		Mockito.when(
			_actionRequest.getAttribute(WebKeys.THEME_DISPLAY)
		).thenReturn(
			themeDisplay
		);

		Mockito.when(
			_configurationProvider.getCompanyConfiguration(
				URLFetchSecurityCompanyConfiguration.class, _COMPANY_ID)
		).thenReturn(
			_urlFetchSecurityCompanyConfiguration
		);

		ReflectionTestUtil.setFieldValue(
			_editVIESAccountEntryValidatorConfigurationMVCActionCommand,
			"_configurationProvider", _configurationProvider);

		_inetAddressUtilMockedStatic.when(
			() -> InetAddressUtil.getInetAddressByName(Mockito.anyString())
		).thenCallRealMethod();

		_inetAddressUtilMockedStatic.when(
			() -> InetAddressUtil.getInetAddressByName("ec.europa.eu")
		).thenReturn(
			InetAddress.getByName("203.0.113.1")
		);

		_inetAddressUtilMockedStatic.when(
			() -> InetAddressUtil.isLocalInetAddress(
				Mockito.any(InetAddress.class))
		).thenCallRealMethod();
	}

	@After
	public void tearDown() {
		_inetAddressUtilMockedStatic.close();
		_sessionErrorsMockedStatic.close();
		_sessionMessagesMockedStatic.close();
	}

	@Test
	public void testProcessAction() throws Exception {
		_processAction(
			"https://ec.europa.eu/taxation_customs/vies/rest-api" +
				"/check-vat-number");

		Mockito.verify(
			_configurationProvider
		).saveCompanyConfiguration(
			Mockito.eq(VIESAccountEntryValidatorConfiguration.class),
			Mockito.eq(_COMPANY_ID), Mockito.any()
		);

		_processAction("http://10.0.0.1/check-vat-number");
		_processAction("http://127.0.0.1:8080/check-vat-number");
		_processAction("http://169.254.169.254/latest/meta-data");
		_processAction("http://192.168.1.1/check-vat-number");
		_processAction("http://[::1]/check-vat-number");

		Mockito.verify(
			_configurationProvider, Mockito.times(1)
		).saveCompanyConfiguration(
			Mockito.any(), Mockito.anyLong(), Mockito.any()
		);

		_sessionErrorsMockedStatic.verify(
			() -> SessionErrors.add(_actionRequest, "viesEndpointURLInvalid"),
			Mockito.times(5));

		Mockito.when(
			_urlFetchSecurityCompanyConfiguration.urlLocalNetworkAccessEnabled()
		).thenReturn(
			true
		);

		_processAction("http://127.0.0.1:8080/check-vat-number");

		Mockito.verify(
			_configurationProvider, Mockito.times(2)
		).saveCompanyConfiguration(
			Mockito.any(), Mockito.anyLong(), Mockito.any()
		);

		Mockito.when(
			_urlFetchSecurityCompanyConfiguration.urlHostsAllowed()
		).thenReturn(
			new String[] {"ec.europa.eu"}
		);

		_processAction("https://203.0.113.2/check-vat-number");
		_processAction(
			"https://ec.europa.eu/taxation_customs/vies/rest-api" +
				"/check-vat-number");

		Mockito.verify(
			_configurationProvider, Mockito.times(3)
		).saveCompanyConfiguration(
			Mockito.any(), Mockito.anyLong(), Mockito.any()
		);

		_sessionErrorsMockedStatic.verify(
			() -> SessionErrors.add(_actionRequest, "viesEndpointURLInvalid"),
			Mockito.times(6));
	}

	private void _processAction(String viesEndpointURL) throws Exception {
		Mockito.when(
			_actionRequest.getParameter("viesEndpointURL")
		).thenReturn(
			viesEndpointURL
		);

		_editVIESAccountEntryValidatorConfigurationMVCActionCommand.
			doProcessAction(_actionRequest, _actionResponse);
	}

	private static final long _COMPANY_ID = RandomTestUtil.randomLong();

	private final ActionRequest _actionRequest = Mockito.mock(
		ActionRequest.class);
	private final ActionResponse _actionResponse = Mockito.mock(
		ActionResponse.class);
	private final ConfigurationProvider _configurationProvider = Mockito.mock(
		ConfigurationProvider.class);
	private final EditVIESAccountEntryValidatorConfigurationMVCActionCommand
		_editVIESAccountEntryValidatorConfigurationMVCActionCommand =
			new EditVIESAccountEntryValidatorConfigurationMVCActionCommand();
	private final MockedStatic<InetAddressUtil> _inetAddressUtilMockedStatic =
		Mockito.mockStatic(InetAddressUtil.class);
	private final MockedStatic<SessionErrors> _sessionErrorsMockedStatic =
		Mockito.mockStatic(SessionErrors.class);
	private final MockedStatic<SessionMessages> _sessionMessagesMockedStatic =
		Mockito.mockStatic(SessionMessages.class);
	private final URLFetchSecurityCompanyConfiguration
		_urlFetchSecurityCompanyConfiguration = Mockito.mock(
			URLFetchSecurityCompanyConfiguration.class);

}