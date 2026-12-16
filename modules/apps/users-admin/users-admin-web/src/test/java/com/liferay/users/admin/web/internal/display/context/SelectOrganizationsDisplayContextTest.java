/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.users.admin.web.internal.display.context;

import com.liferay.portal.kernel.model.Organization;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.portlet.LiferayPortletRequest;
import com.liferay.portal.kernel.portlet.LiferayPortletResponse;
import com.liferay.portal.kernel.portlet.PortletURLUtil;
import com.liferay.portal.kernel.search.BaseModelSearchResult;
import com.liferay.portal.kernel.search.SortFactoryUtil;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.service.OrganizationLocalServiceUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.portlet.PortletURL;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * @author Balazs Breier
 */
public class SelectOrganizationsDisplayContextTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() throws Exception {
		PortalUtil portalUtil = new PortalUtil();

		portalUtil.setPortal(Mockito.mock(Portal.class));

		_organizationLocalServiceUtilMockedStatic.when(
			() -> OrganizationLocalServiceUtil.searchOrganizations(
				Mockito.anyLong(), Mockito.anyLong(), Mockito.any(),
				Mockito.any(), Mockito.anyInt(), Mockito.anyInt(),
				Mockito.any())
		).thenReturn(
			new BaseModelSearchResult<Organization>(Collections.emptyList(), 0)
		);

		_portletURLUtilMockedStatic.when(
			() -> PortletURLUtil.getCurrent(
				Mockito.any(LiferayPortletRequest.class),
				Mockito.any(LiferayPortletResponse.class))
		).thenReturn(
			Mockito.mock(PortletURL.class)
		);
	}

	@After
	public void tearDown() {
		_organizationLocalServiceUtilMockedStatic.close();
		_portletURLUtilMockedStatic.close();
		_sortFactoryUtilMockedStatic.close();
	}

	@Test
	public void testCreate() throws Exception {
		Assert.assertNull(
			_getOrganizationParams(
				Collections.emptyList(), _getPermissionChecker(false, true)));
		Assert.assertNull(
			_getOrganizationParams(
				Collections.emptyList(), _getPermissionChecker(true, false)));

		List<Organization> organizations = Collections.singletonList(
			Mockito.mock(Organization.class));

		LinkedHashMap<String, Object> organizationParams =
			_getOrganizationParams(
				organizations, _getPermissionChecker(false, false));

		Assert.assertEquals(
			organizations, organizationParams.get("organizationsTree"));
	}

	private LinkedHashMap<String, Object> _getOrganizationParams(
			List<Organization> organizations,
			PermissionChecker permissionChecker)
		throws Exception {

		LiferayPortletRequest liferayPortletRequest = Mockito.mock(
			LiferayPortletRequest.class);

		ThemeDisplay themeDisplay = Mockito.mock(ThemeDisplay.class);

		User user = Mockito.mock(User.class);

		Mockito.when(
			liferayPortletRequest.getAttribute(WebKeys.THEME_DISPLAY)
		).thenReturn(
			themeDisplay
		);

		Mockito.when(
			themeDisplay.getPermissionChecker()
		).thenReturn(
			permissionChecker
		);

		Mockito.when(
			themeDisplay.getUser()
		).thenReturn(
			user
		);

		Mockito.when(
			user.getOrganizations(true)
		).thenReturn(
			organizations
		);

		_organizationLocalServiceUtilMockedStatic.clearInvocations();

		SelectOrganizationsDisplayContext.create(
			liferayPortletRequest, Mockito.mock(LiferayPortletResponse.class));

		ArgumentCaptor<LinkedHashMap<String, Object>> argumentCaptor =
			ArgumentCaptor.forClass(LinkedHashMap.class);

		_organizationLocalServiceUtilMockedStatic.verify(
			() -> OrganizationLocalServiceUtil.searchOrganizations(
				Mockito.anyLong(), Mockito.anyLong(), Mockito.any(),
				argumentCaptor.capture(), Mockito.anyInt(), Mockito.anyInt(),
				Mockito.any()));

		return argumentCaptor.getValue();
	}

	private PermissionChecker _getPermissionChecker(
		boolean companyAdmin, boolean organizationViewPermission) {

		PermissionChecker permissionChecker = Mockito.mock(
			PermissionChecker.class);

		Mockito.when(
			permissionChecker.hasPermission(
				null, Organization.class.getName(),
				Organization.class.getName(), ActionKeys.VIEW)
		).thenReturn(
			organizationViewPermission
		);

		Mockito.when(
			permissionChecker.isCompanyAdmin()
		).thenReturn(
			companyAdmin
		);

		return permissionChecker;
	}

	private final MockedStatic<OrganizationLocalServiceUtil>
		_organizationLocalServiceUtilMockedStatic = Mockito.mockStatic(
			OrganizationLocalServiceUtil.class);
	private final MockedStatic<PortletURLUtil> _portletURLUtilMockedStatic =
		Mockito.mockStatic(PortletURLUtil.class);
	private final MockedStatic<SortFactoryUtil> _sortFactoryUtilMockedStatic =
		Mockito.mockStatic(SortFactoryUtil.class);

}