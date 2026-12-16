/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.resource.v1_0.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelLocalService;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.DefaultProductDisplayPage;
import com.liferay.headless.commerce.admin.channel.client.resource.v1_0.DefaultProductDisplayPageResource;
import com.liferay.layout.test.util.LayoutTestUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.settings.FallbackKeysSettingsUtil;
import com.liferay.portal.kernel.settings.GroupServiceSettingsLocator;
import com.liferay.portal.kernel.settings.ModifiableSettings;
import com.liferay.portal.kernel.settings.Settings;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.test.rule.Inject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Danny Situ
 */
@RunWith(Arquillian.class)
public class DefaultProductDisplayPageResourceTest
	extends BaseDefaultProductDisplayPageResourceTestCase {

	@Before
	@Override
	public void setUp() throws Exception {
		super.setUp();

		_user = UserTestUtil.addOmniadminUser();

		_commerceCurrency = CommerceCurrencyTestUtil.addCommerceCurrency(
			testGroup.getCompanyId());

		_commerceChannel = CommerceTestUtil.addCommerceChannel(
			testGroup.getGroupId(), _commerceCurrency.getCode());

		_commerceChannel =
			_commerceChannelLocalService.
				updateCommerceChannelExternalReferenceCode(
					RandomTestUtil.randomString(),
					_commerceChannel.getCommerceChannelId());
	}

	@Override
	@Test
	@TestInfo("LPD-121265")
	public void testDeleteChannelByExternalReferenceCodeDefaultProductDisplayPage()
		throws Exception {

		_addDefaultProductDisplayPage(randomDefaultProductDisplayPage());

		DefaultProductDisplayPageResource
			userDefaultProductDisplayPageResource =
				_getDefaultProductDisplayPageResource();

		assertHttpResponseStatusCode(
			404,
			userDefaultProductDisplayPageResource.
				deleteChannelByExternalReferenceCodeDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode()));

		assertHttpResponseStatusCode(
			204,
			defaultProductDisplayPageResource.
				deleteChannelByExternalReferenceCodeDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode()));

		assertHttpResponseStatusCode(
			404,
			defaultProductDisplayPageResource.
				getChannelByExternalReferenceCodeDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode()));

		assertHttpResponseStatusCode(
			404,
			defaultProductDisplayPageResource.
				getChannelByExternalReferenceCodeDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode()));
	}

	@Override
	@Test
	@TestInfo("LPD-121265")
	public void testDeleteChannelIdDefaultProductDisplayPage()
		throws Exception {

		_addDefaultProductDisplayPage(randomDefaultProductDisplayPage());

		assertHttpResponseStatusCode(
			204,
			defaultProductDisplayPageResource.
				deleteChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		assertHttpResponseStatusCode(
			404,
			defaultProductDisplayPageResource.
				getChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		assertHttpResponseStatusCode(
			404,
			defaultProductDisplayPageResource.
				getChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		_testDeleteChannelIdDefaultProductDisplayPageWithPermission();
	}

	@Override
	@Test
	@TestInfo("LPD-121265")
	public void testGetChannelByExternalReferenceCodeDefaultProductDisplayPage()
		throws Exception {

		DefaultProductDisplayPage postDefaultProductDisplayPage =
			_addDefaultProductDisplayPage(randomDefaultProductDisplayPage());

		DefaultProductDisplayPage getDefaultProductDisplayPage =
			defaultProductDisplayPageResource.
				getChannelByExternalReferenceCodeDefaultProductDisplayPage(
					_commerceChannel.getExternalReferenceCode());

		assertEquals(
			postDefaultProductDisplayPage, getDefaultProductDisplayPage);
		assertValid(getDefaultProductDisplayPage);

		DefaultProductDisplayPageResource
			userDefaultProductDisplayPageResource =
				_getDefaultProductDisplayPageResource();

		assertHttpResponseStatusCode(
			404,
			userDefaultProductDisplayPageResource.
				getChannelByExternalReferenceCodeDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode()));
	}

	@Override
	@Test
	@TestInfo("LPD-121265")
	public void testGetChannelIdDefaultProductDisplayPage() throws Exception {
		DefaultProductDisplayPage postDefaultProductDisplayPage =
			_addDefaultProductDisplayPage(randomDefaultProductDisplayPage());

		DefaultProductDisplayPage getDefaultProductDisplayPage =
			defaultProductDisplayPageResource.
				getChannelIdDefaultProductDisplayPage(
					_commerceChannel.getCommerceChannelId());

		assertEquals(
			postDefaultProductDisplayPage, getDefaultProductDisplayPage);
		assertValid(getDefaultProductDisplayPage);

		_testGetChannelIdDefaultProductDisplayPageWithPermission();
	}

	@Ignore
	@Override
	@Test
	public void testGraphQLDeleteChannelByExternalReferenceCodeDefaultProductDisplayPage()
		throws Exception {

		super.
			testGraphQLDeleteChannelByExternalReferenceCodeDefaultProductDisplayPage();
	}

	@Ignore
	@Override
	@Test
	public void testGraphQLDeleteChannelIdDefaultProductDisplayPage()
		throws Exception {

		super.testGraphQLDeleteChannelIdDefaultProductDisplayPage();
	}

	@Ignore
	@Override
	@Test
	public void testGraphQLGetChannelByExternalReferenceCodeDefaultProductDisplayPage()
		throws Exception {

		super.
			testGraphQLGetChannelByExternalReferenceCodeDefaultProductDisplayPage();
	}

	@Ignore
	@Override
	@Test
	public void testGraphQLGetChannelIdDefaultProductDisplayPage()
		throws Exception {

		super.testGraphQLGetChannelIdDefaultProductDisplayPage();
	}

	@Override
	@Test
	@TestInfo("LPD-121265")
	public void testPostChannelByExternalReferenceCodeDefaultProductDisplayPage()
		throws Exception {

		super.testPostChannelByExternalReferenceCodeDefaultProductDisplayPage();

		DefaultProductDisplayPage randomDefaultProductDisplayPage =
			randomDefaultProductDisplayPage();
		DefaultProductDisplayPageResource
			userDefaultProductDisplayPageResource =
				_getDefaultProductDisplayPageResource();

		assertHttpResponseStatusCode(
			404,
			userDefaultProductDisplayPageResource.
				postChannelByExternalReferenceCodeDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode(),
					randomDefaultProductDisplayPage));

		assertHttpResponseStatusCode(
			200,
			defaultProductDisplayPageResource.
				postChannelByExternalReferenceCodeDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode(),
					randomDefaultProductDisplayPage));
	}

	@Override
	@Test
	@TestInfo("LPD-121265")
	public void testPostChannelIdDefaultProductDisplayPage() throws Exception {
		super.testPostChannelIdDefaultProductDisplayPage();

		_testPostChannelIdDefaultProductDisplayPageWithPermission();
	}

	@Override
	protected DefaultProductDisplayPage randomDefaultProductDisplayPage()
		throws Exception {

		Layout layout = LayoutTestUtil.addTypePortletLayout(
			testGroup.getGroupId());

		_layouts.add(layout);

		return new DefaultProductDisplayPage() {
			{
				pageUuid = layout.getUuid();
			}
		};
	}

	@Override
	protected DefaultProductDisplayPage
			testPostChannelByExternalReferenceCodeDefaultProductDisplayPage_addDefaultProductDisplayPage(
				DefaultProductDisplayPage defaultProductDisplayPage)
		throws Exception {

		return _addDefaultProductDisplayPage(defaultProductDisplayPage);
	}

	@Override
	protected DefaultProductDisplayPage
			testPostChannelIdDefaultProductDisplayPage_addDefaultProductDisplayPage(
				DefaultProductDisplayPage defaultProductDisplayPage)
		throws Exception {

		return _addDefaultProductDisplayPage(defaultProductDisplayPage);
	}

	private DefaultProductDisplayPage _addDefaultProductDisplayPage(
			DefaultProductDisplayPage defaultProductDisplayPage)
		throws Exception {

		Settings settings = FallbackKeysSettingsUtil.getSettings(
			new GroupServiceSettingsLocator(
				_commerceChannel.getGroupId(),
				CPConstants.RESOURCE_NAME_CP_DISPLAY_LAYOUT));

		ModifiableSettings modifiableSettings =
			settings.getModifiableSettings();

		modifiableSettings.setValue(
			"productLayoutUuid", defaultProductDisplayPage.getPageUuid());

		modifiableSettings.store();

		return new DefaultProductDisplayPage() {
			{
				setPageUuid(
					() -> modifiableSettings.getValue(
						"productLayoutUuid", StringPool.BLANK));
			}
		};
	}

	private DefaultProductDisplayPageResource
			_getDefaultProductDisplayPageResource(String... actionIds)
		throws Exception {

		String password = RandomTestUtil.randomString();

		User user = UserTestUtil.addUser(testCompany, password);

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		_resourcePermissionLocalService.setResourcePermissions(
			testCompany.getCompanyId(), CommerceChannel.class.getName(),
			ResourceConstants.SCOPE_INDIVIDUAL,
			String.valueOf(_commerceChannel.getCommerceChannelId()),
			role.getRoleId(), actionIds);

		_roleLocalService.addUserRole(user.getUserId(), role.getRoleId());

		return DefaultProductDisplayPageResource.builder(
		).authentication(
			user.getEmailAddress(), password
		).endpoint(
			testCompany.getVirtualHostname(),
			PortalUtil.getPortalServerPort(false), "http"
		).locale(
			LocaleUtil.getDefault()
		).build();
	}

	private void _testDeleteChannelIdDefaultProductDisplayPageWithPermission()
		throws Exception {

		_addDefaultProductDisplayPage(randomDefaultProductDisplayPage());

		DefaultProductDisplayPageResource defaultProductDisplayPageResource =
			_getDefaultProductDisplayPageResource();

		assertHttpResponseStatusCode(
			404,
			defaultProductDisplayPageResource.
				deleteChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		defaultProductDisplayPageResource =
			_getDefaultProductDisplayPageResource(ActionKeys.UPDATE);

		assertHttpResponseStatusCode(
			404,
			defaultProductDisplayPageResource.
				deleteChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		defaultProductDisplayPageResource =
			_getDefaultProductDisplayPageResource(ActionKeys.VIEW);

		assertHttpResponseStatusCode(
			403,
			defaultProductDisplayPageResource.
				deleteChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		assertHttpResponseStatusCode(
			200,
			defaultProductDisplayPageResource.
				getChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		defaultProductDisplayPageResource =
			_getDefaultProductDisplayPageResource(
				ActionKeys.UPDATE, ActionKeys.VIEW);

		assertHttpResponseStatusCode(
			204,
			defaultProductDisplayPageResource.
				deleteChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));
	}

	private void _testGetChannelIdDefaultProductDisplayPageWithPermission()
		throws Exception {

		_addDefaultProductDisplayPage(randomDefaultProductDisplayPage());

		DefaultProductDisplayPageResource defaultProductDisplayPageResource =
			_getDefaultProductDisplayPageResource();

		assertHttpResponseStatusCode(
			404,
			defaultProductDisplayPageResource.
				getChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		defaultProductDisplayPageResource =
			_getDefaultProductDisplayPageResource(ActionKeys.VIEW);

		DefaultProductDisplayPage defaultProductDisplayPage =
			defaultProductDisplayPageResource.
				getChannelIdDefaultProductDisplayPage(
					_commerceChannel.getCommerceChannelId());

		Map<String, Map<String, String>> actions =
			defaultProductDisplayPage.getActions();

		Assert.assertFalse(actions.containsKey("delete"));
		Assert.assertTrue(actions.containsKey("get"));
		Assert.assertFalse(actions.containsKey("post"));

		defaultProductDisplayPageResource =
			_getDefaultProductDisplayPageResource(
				ActionKeys.UPDATE, ActionKeys.VIEW);

		defaultProductDisplayPage =
			defaultProductDisplayPageResource.
				getChannelIdDefaultProductDisplayPage(
					_commerceChannel.getCommerceChannelId());

		actions = defaultProductDisplayPage.getActions();

		Assert.assertTrue(actions.containsKey("delete"));
		Assert.assertTrue(actions.containsKey("get"));
		Assert.assertTrue(actions.containsKey("post"));
	}

	private void _testPostChannelIdDefaultProductDisplayPageWithPermission()
		throws Exception {

		DefaultProductDisplayPage defaultProductDisplayPage =
			_addDefaultProductDisplayPage(randomDefaultProductDisplayPage());

		DefaultProductDisplayPageResource defaultProductDisplayPageResource =
			_getDefaultProductDisplayPageResource();
		DefaultProductDisplayPage randomDefaultProductDisplayPage =
			randomDefaultProductDisplayPage();

		assertHttpResponseStatusCode(
			404,
			defaultProductDisplayPageResource.
				postChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId(),
					randomDefaultProductDisplayPage));

		defaultProductDisplayPageResource =
			_getDefaultProductDisplayPageResource(ActionKeys.UPDATE);

		assertHttpResponseStatusCode(
			404,
			defaultProductDisplayPageResource.
				postChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId(),
					randomDefaultProductDisplayPage));

		defaultProductDisplayPageResource =
			_getDefaultProductDisplayPageResource(ActionKeys.VIEW);

		assertHttpResponseStatusCode(
			403,
			defaultProductDisplayPageResource.
				postChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId(),
					randomDefaultProductDisplayPage));

		DefaultProductDisplayPage getDefaultProductDisplayPage =
			defaultProductDisplayPageResource.
				getChannelIdDefaultProductDisplayPage(
					_commerceChannel.getCommerceChannelId());

		Assert.assertEquals(
			defaultProductDisplayPage.getPageUuid(),
			getDefaultProductDisplayPage.getPageUuid());

		defaultProductDisplayPageResource =
			_getDefaultProductDisplayPageResource(
				ActionKeys.UPDATE, ActionKeys.VIEW);

		assertHttpResponseStatusCode(
			200,
			defaultProductDisplayPageResource.
				postChannelIdDefaultProductDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId(),
					randomDefaultProductDisplayPage));
	}

	@DeleteAfterTestRun
	private CommerceChannel _commerceChannel;

	@Inject
	private CommerceChannelLocalService _commerceChannelLocalService;

	@DeleteAfterTestRun
	private CommerceCurrency _commerceCurrency;

	@DeleteAfterTestRun
	private List<Layout> _layouts = new ArrayList<>();

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	@Inject
	private RoleLocalService _roleLocalService;

	@DeleteAfterTestRun
	private User _user;

}