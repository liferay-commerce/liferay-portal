/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.asset.categories.web.internal.portlet.action.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.asset.kernel.model.AssetCategory;
import com.liferay.asset.kernel.model.AssetVocabulary;
import com.liferay.asset.kernel.service.AssetCategoryLocalService;
import com.liferay.asset.kernel.service.AssetVocabularyLocalService;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.model.CPDisplayLayout;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CPDisplayLayoutLocalService;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.layout.test.util.LayoutTestUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.NoSuchLayoutException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.settings.FallbackKeysSettingsUtil;
import com.liferay.portal.kernel.settings.GroupServiceSettingsLocator;
import com.liferay.portal.kernel.settings.Settings;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionResponse;
import com.liferay.portal.kernel.test.portlet.MockPortletSession;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.Constants;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Stefano Motta
 */
@RunWith(Arquillian.class)
public class EditAssetCategoryCPDisplayLayoutMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Test
	@TestInfo({"LPD-120069", "LPD-121325"})
	public void testProcessAction() throws Exception {
		Group group1 = GroupTestUtil.addGroup();

		CommerceCurrency commerceCurrency =
			CommerceCurrencyTestUtil.addCommerceCurrency(group1.getCompanyId());

		CommerceChannel commerceChannel = CommerceTestUtil.addCommerceChannel(
			group1.getGroupId(), commerceCurrency.getCode());

		Layout layout1 = LayoutTestUtil.addTypePortletLayout(group1);

		_mvcActionCommand.processAction(
			_getMockLiferayPortletActionRequest(
				commerceChannel, layout1.getUuid()),
			new MockLiferayPortletActionResponse());

		_assertSettings(commerceChannel, layout1.getUuid());

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			_getMockLiferayPortletActionRequest(
				commerceChannel, RandomTestUtil.randomString());

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				UserTestUtil.addUser())) {

			_mvcActionCommand.processAction(
				mockLiferayPortletActionRequest,
				new MockLiferayPortletActionResponse());
		}

		Assert.assertTrue(
			SessionErrors.contains(
				mockLiferayPortletActionRequest,
				PrincipalException.MustHavePermission.class));

		_assertSettings(commerceChannel, layout1.getUuid());

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		_resourcePermissionLocalService.setResourcePermissions(
			role.getCompanyId(), CommerceChannel.class.getName(),
			ResourceConstants.SCOPE_INDIVIDUAL,
			String.valueOf(commerceChannel.getCommerceChannelId()),
			role.getRoleId(), new String[] {ActionKeys.VIEW});

		User user = UserTestUtil.addUser();

		_roleLocalService.addUserRole(user.getUserId(), role.getRoleId());

		mockLiferayPortletActionRequest = _getMockLiferayPortletActionRequest(
			commerceChannel, RandomTestUtil.randomString());

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user)) {

			_mvcActionCommand.processAction(
				mockLiferayPortletActionRequest,
				new MockLiferayPortletActionResponse());
		}

		Assert.assertTrue(
			SessionErrors.contains(
				mockLiferayPortletActionRequest,
				PrincipalException.MustHavePermission.class));

		_assertSettings(commerceChannel, layout1.getUuid());

		_resourcePermissionLocalService.setResourcePermissions(
			role.getCompanyId(), CommerceChannel.class.getName(),
			ResourceConstants.SCOPE_INDIVIDUAL,
			String.valueOf(commerceChannel.getCommerceChannelId()),
			role.getRoleId(),
			new String[] {ActionKeys.UPDATE, ActionKeys.VIEW});

		Layout layout2 = LayoutTestUtil.addTypePortletLayout(group1);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user)) {

			_mvcActionCommand.processAction(
				_getMockLiferayPortletActionRequest(
					commerceChannel, layout2.getUuid()),
				new MockLiferayPortletActionResponse());
		}

		_assertSettings(commerceChannel, layout2.getUuid());

		Group group2 = GroupTestUtil.addGroup();

		Layout layout3 = LayoutTestUtil.addTypePortletLayout(group2);

		mockLiferayPortletActionRequest = _getMockLiferayPortletActionRequest(
			commerceChannel, layout3.getUuid());

		_mvcActionCommand.processAction(
			mockLiferayPortletActionRequest,
			new MockLiferayPortletActionResponse());

		Assert.assertTrue(
			SessionErrors.contains(
				mockLiferayPortletActionRequest, NoSuchLayoutException.class));

		_assertSettings(commerceChannel, layout2.getUuid());

		Layout layout4 = LayoutTestUtil.addTypePortletLayout(group1, true);

		_mvcActionCommand.processAction(
			_getMockLiferayPortletActionRequest(
				commerceChannel, layout4.getUuid()),
			new MockLiferayPortletActionResponse());

		_assertSettings(commerceChannel, layout4.getUuid());

		_mvcActionCommand.processAction(
			_getMockLiferayPortletActionRequest(
				commerceChannel, StringPool.BLANK),
			new MockLiferayPortletActionResponse());

		_assertSettings(commerceChannel, null);

		_testProcessActionWithDisplayLayout(commerceChannel, layout2, layout3);
	}

	private void _assertSettings(
			CommerceChannel commerceChannel, String layoutUuid)
		throws Exception {

		Settings settings = FallbackKeysSettingsUtil.getSettings(
			new GroupServiceSettingsLocator(
				commerceChannel.getGroupId(),
				CPConstants.RESOURCE_NAME_CP_DISPLAY_LAYOUT));

		Assert.assertEquals(
			layoutUuid, settings.getValue("assetCategoryLayoutUuid", null));
	}

	private MockLiferayPortletActionRequest _getMockLiferayPortletActionRequest(
		CommerceChannel commerceChannel, String layoutUuid) {

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest();

		mockLiferayPortletActionRequest.setParameter(
			Constants.CMD, "setDefaultLayout");
		mockLiferayPortletActionRequest.setParameter(
			"commerceChannelId",
			String.valueOf(commerceChannel.getCommerceChannelId()));
		mockLiferayPortletActionRequest.setParameter("layoutUuid", layoutUuid);
		mockLiferayPortletActionRequest.setPortletSession(
			new MockPortletSession());

		return mockLiferayPortletActionRequest;
	}

	private MockLiferayPortletActionRequest _getMockLiferayPortletActionRequest(
		long classPK, CommerceChannel commerceChannel, String layoutUuid) {

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			_getMockLiferayPortletActionRequest(commerceChannel, layoutUuid);

		mockLiferayPortletActionRequest.setParameter(
			Constants.CMD, Constants.ADD);
		mockLiferayPortletActionRequest.setParameter(
			"classPK", String.valueOf(classPK));

		return mockLiferayPortletActionRequest;
	}

	private void _testProcessActionWithDisplayLayout(
			CommerceChannel commerceChannel, Layout layout1, Layout layout2)
		throws Exception {

		AssetVocabulary assetVocabulary =
			_assetVocabularyLocalService.addDefaultVocabulary(
				commerceChannel.getSiteGroupId());

		AssetCategory assetCategory = _assetCategoryLocalService.addCategory(
			TestPropsValues.getUserId(), commerceChannel.getSiteGroupId(),
			RandomTestUtil.randomString(), assetVocabulary.getVocabularyId(),
			ServiceContextTestUtil.getServiceContext(
				commerceChannel.getSiteGroupId()));

		_mvcActionCommand.processAction(
			_getMockLiferayPortletActionRequest(
				assetCategory.getCategoryId(), commerceChannel,
				layout1.getUuid()),
			new MockLiferayPortletActionResponse());

		CPDisplayLayout cpDisplayLayout =
			_cpDisplayLayoutLocalService.fetchCPDisplayLayout(
				commerceChannel.getSiteGroupId(), AssetCategory.class,
				assetCategory.getCategoryId());

		Assert.assertEquals(layout1.getUuid(), cpDisplayLayout.getLayoutUuid());

		_cpDisplayLayoutLocalService.deleteCPDisplayLayout(cpDisplayLayout);

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			_getMockLiferayPortletActionRequest(
				assetCategory.getCategoryId(), commerceChannel,
				layout2.getUuid());

		_mvcActionCommand.processAction(
			mockLiferayPortletActionRequest,
			new MockLiferayPortletActionResponse());

		Assert.assertTrue(
			SessionErrors.contains(
				mockLiferayPortletActionRequest, NoSuchLayoutException.class));

		Assert.assertNull(
			_cpDisplayLayoutLocalService.fetchCPDisplayLayout(
				commerceChannel.getSiteGroupId(), AssetCategory.class,
				assetCategory.getCategoryId()));
	}

	@Inject
	private AssetCategoryLocalService _assetCategoryLocalService;

	@Inject
	private AssetVocabularyLocalService _assetVocabularyLocalService;

	@Inject
	private CPDisplayLayoutLocalService _cpDisplayLayoutLocalService;

	@Inject(
		filter = "mvc.command.name=/commerce_channels/edit_asset_category_cp_display_layout",
		type = MVCActionCommand.class
	)
	private MVCActionCommand _mvcActionCommand;

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	@Inject
	private RoleLocalService _roleLocalService;

}