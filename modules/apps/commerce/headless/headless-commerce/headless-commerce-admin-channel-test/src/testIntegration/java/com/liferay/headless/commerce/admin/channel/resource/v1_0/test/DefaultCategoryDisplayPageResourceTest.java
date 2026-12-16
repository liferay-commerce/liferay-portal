/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.resource.v1_0.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.asset.kernel.model.AssetVocabulary;
import com.liferay.asset.test.util.AssetTestUtil;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelLocalService;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.DefaultCategoryDisplayPage;
import com.liferay.headless.commerce.admin.channel.client.resource.v1_0.DefaultCategoryDisplayPageResource;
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
public class DefaultCategoryDisplayPageResourceTest
	extends BaseDefaultCategoryDisplayPageResourceTestCase {

	@Before
	@Override
	public void setUp() throws Exception {
		super.setUp();

		_user = UserTestUtil.addUser(testCompany);

		_assetVocabulary = AssetTestUtil.addVocabulary(_user.getGroupId());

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
	public void testDeleteChannelByExternalReferenceCodeDefaultCategoryDisplayPage()
		throws Exception {

		_addDefaultCategoryPage(randomDefaultCategoryDisplayPage());

		DefaultCategoryDisplayPageResource
			userDefaultCategoryDisplayPageResource =
				_getDefaultCategoryDisplayPageResource();

		assertHttpResponseStatusCode(
			404,
			userDefaultCategoryDisplayPageResource.
				deleteChannelByExternalReferenceCodeDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode()));

		assertHttpResponseStatusCode(
			204,
			defaultCategoryDisplayPageResource.
				deleteChannelByExternalReferenceCodeDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode()));

		assertHttpResponseStatusCode(
			404,
			defaultCategoryDisplayPageResource.
				getChannelByExternalReferenceCodeDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode()));

		assertHttpResponseStatusCode(
			404,
			defaultCategoryDisplayPageResource.
				getChannelByExternalReferenceCodeDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode()));
	}

	@Override
	@Test
	@TestInfo("LPD-121265")
	public void testDeleteChannelIdDefaultCategoryDisplayPage()
		throws Exception {

		_addDefaultCategoryPage(randomDefaultCategoryDisplayPage());

		assertHttpResponseStatusCode(
			204,
			defaultCategoryDisplayPageResource.
				deleteChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		assertHttpResponseStatusCode(
			404,
			defaultCategoryDisplayPageResource.
				getChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		assertHttpResponseStatusCode(
			404,
			defaultCategoryDisplayPageResource.
				getChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		_testDeleteChannelIdDefaultCategoryDisplayPageWithPermission();
	}

	@Override
	@Test
	@TestInfo("LPD-121265")
	public void testGetChannelByExternalReferenceCodeDefaultCategoryDisplayPage()
		throws Exception {

		DefaultCategoryDisplayPage postDefaultCategoryDisplayPage =
			_addDefaultCategoryPage(randomDefaultCategoryDisplayPage());

		DefaultCategoryDisplayPage getDefaultCategoryDisplayPage =
			defaultCategoryDisplayPageResource.
				getChannelByExternalReferenceCodeDefaultCategoryDisplayPage(
					_commerceChannel.getExternalReferenceCode());

		assertEquals(
			postDefaultCategoryDisplayPage, getDefaultCategoryDisplayPage);
		assertValid(getDefaultCategoryDisplayPage);

		DefaultCategoryDisplayPageResource
			userDefaultCategoryDisplayPageResource =
				_getDefaultCategoryDisplayPageResource();

		assertHttpResponseStatusCode(
			404,
			userDefaultCategoryDisplayPageResource.
				getChannelByExternalReferenceCodeDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode()));
	}

	@Override
	@Test
	@TestInfo("LPD-121265")
	public void testGetChannelIdDefaultCategoryDisplayPage() throws Exception {
		DefaultCategoryDisplayPage postDefaultCategoryDisplayPage =
			_addDefaultCategoryPage(randomDefaultCategoryDisplayPage());

		DefaultCategoryDisplayPage getDefaultCategoryDisplayPage =
			defaultCategoryDisplayPageResource.
				getChannelIdDefaultCategoryDisplayPage(
					_commerceChannel.getCommerceChannelId());

		assertEquals(
			postDefaultCategoryDisplayPage, getDefaultCategoryDisplayPage);
		assertValid(getDefaultCategoryDisplayPage);

		_testGetChannelIdDefaultCategoryDisplayPageWithPermission();
	}

	@Ignore
	@Override
	@Test
	public void testGraphQLDeleteChannelByExternalReferenceCodeDefaultCategoryDisplayPage()
		throws Exception {

		super.
			testGraphQLDeleteChannelByExternalReferenceCodeDefaultCategoryDisplayPage();
	}

	@Ignore
	@Override
	@Test
	public void testGraphQLDeleteChannelIdDefaultCategoryDisplayPage()
		throws Exception {

		super.testGraphQLDeleteChannelIdDefaultCategoryDisplayPage();
	}

	@Ignore
	@Override
	@Test
	public void testGraphQLGetChannelByExternalReferenceCodeDefaultCategoryDisplayPage()
		throws Exception {

		super.
			testGraphQLGetChannelByExternalReferenceCodeDefaultCategoryDisplayPage();
	}

	@Ignore
	@Override
	@Test
	public void testGraphQLGetChannelIdDefaultCategoryDisplayPage()
		throws Exception {

		super.testGraphQLGetChannelIdDefaultCategoryDisplayPage();
	}

	@Override
	@Test
	@TestInfo("LPD-121265")
	public void testPostChannelByExternalReferenceCodeDefaultCategoryDisplayPage()
		throws Exception {

		super.
			testPostChannelByExternalReferenceCodeDefaultCategoryDisplayPage();

		DefaultCategoryDisplayPage randomDefaultCategoryDisplayPage =
			randomDefaultCategoryDisplayPage();
		DefaultCategoryDisplayPageResource
			userDefaultCategoryDisplayPageResource =
				_getDefaultCategoryDisplayPageResource();

		assertHttpResponseStatusCode(
			404,
			userDefaultCategoryDisplayPageResource.
				postChannelByExternalReferenceCodeDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode(),
					randomDefaultCategoryDisplayPage));

		assertHttpResponseStatusCode(
			200,
			defaultCategoryDisplayPageResource.
				postChannelByExternalReferenceCodeDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getExternalReferenceCode(),
					randomDefaultCategoryDisplayPage));
	}

	@Override
	@Test
	@TestInfo("LPD-121265")
	public void testPostChannelIdDefaultCategoryDisplayPage() throws Exception {
		super.testPostChannelIdDefaultCategoryDisplayPage();

		_testPostChannelIdDefaultCategoryDisplayPageWithPermission();
	}

	@Override
	protected DefaultCategoryDisplayPage randomDefaultCategoryDisplayPage()
		throws Exception {

		Layout layout = LayoutTestUtil.addTypePortletLayout(
			testGroup.getGroupId());

		_layouts.add(layout);

		return new DefaultCategoryDisplayPage() {
			{
				pageUuid = layout.getUuid();
			}
		};
	}

	@Override
	protected DefaultCategoryDisplayPage
			testPostChannelByExternalReferenceCodeDefaultCategoryDisplayPage_addDefaultCategoryDisplayPage(
				DefaultCategoryDisplayPage defaultCategoryDisplayPage)
		throws Exception {

		return _addDefaultCategoryPage(defaultCategoryDisplayPage);
	}

	@Override
	protected DefaultCategoryDisplayPage
			testPostChannelIdDefaultCategoryDisplayPage_addDefaultCategoryDisplayPage(
				DefaultCategoryDisplayPage defaultCategoryDisplayPage)
		throws Exception {

		return _addDefaultCategoryPage(defaultCategoryDisplayPage);
	}

	private DefaultCategoryDisplayPage _addDefaultCategoryPage(
			DefaultCategoryDisplayPage defaultCategoryDisplayPage)
		throws Exception {

		Settings settings = FallbackKeysSettingsUtil.getSettings(
			new GroupServiceSettingsLocator(
				_commerceChannel.getGroupId(),
				CPConstants.RESOURCE_NAME_CP_DISPLAY_LAYOUT));

		ModifiableSettings modifiableSettings =
			settings.getModifiableSettings();

		modifiableSettings.setValue(
			"assetCategoryLayoutUuid",
			defaultCategoryDisplayPage.getPageUuid());

		modifiableSettings.store();

		return new DefaultCategoryDisplayPage() {
			{
				setPageUuid(
					() -> modifiableSettings.getValue(
						"assetCategoryLayoutUuid", StringPool.BLANK));
			}
		};
	}

	private DefaultCategoryDisplayPageResource
			_getDefaultCategoryDisplayPageResource(String... actionIds)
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

		return DefaultCategoryDisplayPageResource.builder(
		).authentication(
			user.getEmailAddress(), password
		).endpoint(
			testCompany.getVirtualHostname(),
			PortalUtil.getPortalServerPort(false), "http"
		).locale(
			LocaleUtil.getDefault()
		).build();
	}

	private void _testDeleteChannelIdDefaultCategoryDisplayPageWithPermission()
		throws Exception {

		_addDefaultCategoryPage(randomDefaultCategoryDisplayPage());

		DefaultCategoryDisplayPageResource defaultCategoryDisplayPageResource =
			_getDefaultCategoryDisplayPageResource();

		assertHttpResponseStatusCode(
			404,
			defaultCategoryDisplayPageResource.
				deleteChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		defaultCategoryDisplayPageResource =
			_getDefaultCategoryDisplayPageResource(ActionKeys.UPDATE);

		assertHttpResponseStatusCode(
			404,
			defaultCategoryDisplayPageResource.
				deleteChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		defaultCategoryDisplayPageResource =
			_getDefaultCategoryDisplayPageResource(ActionKeys.VIEW);

		assertHttpResponseStatusCode(
			403,
			defaultCategoryDisplayPageResource.
				deleteChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		assertHttpResponseStatusCode(
			200,
			defaultCategoryDisplayPageResource.
				getChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		defaultCategoryDisplayPageResource =
			_getDefaultCategoryDisplayPageResource(
				ActionKeys.UPDATE, ActionKeys.VIEW);

		assertHttpResponseStatusCode(
			204,
			defaultCategoryDisplayPageResource.
				deleteChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));
	}

	private void _testGetChannelIdDefaultCategoryDisplayPageWithPermission()
		throws Exception {

		_addDefaultCategoryPage(randomDefaultCategoryDisplayPage());

		DefaultCategoryDisplayPageResource defaultCategoryDisplayPageResource =
			_getDefaultCategoryDisplayPageResource();

		assertHttpResponseStatusCode(
			404,
			defaultCategoryDisplayPageResource.
				getChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId()));

		defaultCategoryDisplayPageResource =
			_getDefaultCategoryDisplayPageResource(ActionKeys.VIEW);

		DefaultCategoryDisplayPage defaultCategoryDisplayPage =
			defaultCategoryDisplayPageResource.
				getChannelIdDefaultCategoryDisplayPage(
					_commerceChannel.getCommerceChannelId());

		Map<String, Map<String, String>> actions =
			defaultCategoryDisplayPage.getActions();

		Assert.assertFalse(actions.containsKey("delete"));
		Assert.assertTrue(actions.containsKey("get"));
		Assert.assertFalse(actions.containsKey("post"));

		defaultCategoryDisplayPageResource =
			_getDefaultCategoryDisplayPageResource(
				ActionKeys.UPDATE, ActionKeys.VIEW);

		defaultCategoryDisplayPage =
			defaultCategoryDisplayPageResource.
				getChannelIdDefaultCategoryDisplayPage(
					_commerceChannel.getCommerceChannelId());

		actions = defaultCategoryDisplayPage.getActions();

		Assert.assertTrue(actions.containsKey("delete"));
		Assert.assertTrue(actions.containsKey("get"));
		Assert.assertTrue(actions.containsKey("post"));
	}

	private void _testPostChannelIdDefaultCategoryDisplayPageWithPermission()
		throws Exception {

		DefaultCategoryDisplayPage defaultCategoryDisplayPage =
			_addDefaultCategoryPage(randomDefaultCategoryDisplayPage());

		DefaultCategoryDisplayPageResource defaultCategoryDisplayPageResource =
			_getDefaultCategoryDisplayPageResource();
		DefaultCategoryDisplayPage randomDefaultCategoryDisplayPage =
			randomDefaultCategoryDisplayPage();

		assertHttpResponseStatusCode(
			404,
			defaultCategoryDisplayPageResource.
				postChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId(),
					randomDefaultCategoryDisplayPage));

		defaultCategoryDisplayPageResource =
			_getDefaultCategoryDisplayPageResource(ActionKeys.UPDATE);

		assertHttpResponseStatusCode(
			404,
			defaultCategoryDisplayPageResource.
				postChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId(),
					randomDefaultCategoryDisplayPage));

		defaultCategoryDisplayPageResource =
			_getDefaultCategoryDisplayPageResource(ActionKeys.VIEW);

		assertHttpResponseStatusCode(
			403,
			defaultCategoryDisplayPageResource.
				postChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId(),
					randomDefaultCategoryDisplayPage));

		DefaultCategoryDisplayPage getDefaultCategoryDisplayPage =
			defaultCategoryDisplayPageResource.
				getChannelIdDefaultCategoryDisplayPage(
					_commerceChannel.getCommerceChannelId());

		Assert.assertEquals(
			defaultCategoryDisplayPage.getPageUuid(),
			getDefaultCategoryDisplayPage.getPageUuid());

		defaultCategoryDisplayPageResource =
			_getDefaultCategoryDisplayPageResource(
				ActionKeys.UPDATE, ActionKeys.VIEW);

		assertHttpResponseStatusCode(
			200,
			defaultCategoryDisplayPageResource.
				postChannelIdDefaultCategoryDisplayPageHttpResponse(
					_commerceChannel.getCommerceChannelId(),
					randomDefaultCategoryDisplayPage));
	}

	@DeleteAfterTestRun
	private AssetVocabulary _assetVocabulary;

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