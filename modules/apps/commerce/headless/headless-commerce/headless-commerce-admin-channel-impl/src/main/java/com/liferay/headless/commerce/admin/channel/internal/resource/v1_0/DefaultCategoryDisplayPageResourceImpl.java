/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.internal.resource.v1_0;

import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.exception.NoSuchCPDisplayLayoutException;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelLocalService;
import com.liferay.commerce.product.service.CommerceChannelService;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.DefaultCategoryDisplayPage;
import com.liferay.headless.commerce.admin.channel.resource.v1_0.DefaultCategoryDisplayPageResource;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.NoSuchLayoutException;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.kernel.service.LayoutLocalService;
import com.liferay.portal.kernel.settings.FallbackKeysSettingsUtil;
import com.liferay.portal.kernel.settings.GroupServiceSettingsLocator;
import com.liferay.portal.kernel.settings.ModifiableSettings;
import com.liferay.portal.kernel.settings.Settings;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DTOConverterRegistry;
import com.liferay.portal.vulcan.dto.converter.DefaultDTOConverterContext;

import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ServiceScope;

/**
 * @author Andrea Sbarra
 */
@Component(
	properties = "OSGI-INF/liferay/rest/v1_0/default-category-display-page.properties",
	scope = ServiceScope.PROTOTYPE,
	service = DefaultCategoryDisplayPageResource.class
)
public class DefaultCategoryDisplayPageResourceImpl
	extends BaseDefaultCategoryDisplayPageResourceImpl {

	@Override
	public void deleteChannelByExternalReferenceCodeDefaultCategoryDisplayPage(
			String externalReferenceCode)
		throws Exception {

		CommerceChannel commerceChannel =
			_commerceChannelLocalService.
				getCommerceChannelByExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId());

		deleteChannelIdDefaultCategoryDisplayPage(
			commerceChannel.getCommerceChannelId());
	}

	@Override
	public void deleteChannelIdDefaultCategoryDisplayPage(Long id)
		throws Exception {

		CommerceChannel commerceChannel =
			_commerceChannelService.getCommerceChannel(id);

		_commerceChannelModelResourcePermission.check(
			PermissionThreadLocal.getPermissionChecker(), commerceChannel,
			ActionKeys.UPDATE);

		Settings settings = FallbackKeysSettingsUtil.getSettings(
			new GroupServiceSettingsLocator(
				commerceChannel.getGroupId(),
				CPConstants.RESOURCE_NAME_CP_DISPLAY_LAYOUT));

		ModifiableSettings modifiableSettings =
			settings.getModifiableSettings();

		modifiableSettings.reset("assetCategoryLayoutUuid");

		modifiableSettings.store();
	}

	@Override
	public DefaultCategoryDisplayPage
			getChannelByExternalReferenceCodeDefaultCategoryDisplayPage(
				String externalReferenceCode)
		throws Exception {

		CommerceChannel commerceChannel =
			_commerceChannelLocalService.
				getCommerceChannelByExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId());

		return getChannelIdDefaultCategoryDisplayPage(
			commerceChannel.getCommerceChannelId());
	}

	@Override
	public DefaultCategoryDisplayPage getChannelIdDefaultCategoryDisplayPage(
			Long id)
		throws Exception {

		CommerceChannel commerceChannel =
			_commerceChannelService.getCommerceChannel(id);

		Settings settings = FallbackKeysSettingsUtil.getSettings(
			new GroupServiceSettingsLocator(
				commerceChannel.getGroupId(),
				CPConstants.RESOURCE_NAME_CP_DISPLAY_LAYOUT));

		ModifiableSettings modifiableSettings =
			settings.getModifiableSettings();

		String assetCategoryLayoutUuid = modifiableSettings.getValue(
			"assetCategoryLayoutUuid", StringPool.BLANK);

		if (Validator.isBlank(assetCategoryLayoutUuid)) {
			throw new NoSuchCPDisplayLayoutException();
		}

		return _toDefaultCategoryDisplayPage(commerceChannel);
	}

	@Override
	public DefaultCategoryDisplayPage
			postChannelByExternalReferenceCodeDefaultCategoryDisplayPage(
				String externalReferenceCode,
				DefaultCategoryDisplayPage defaultCategoryDisplayPage)
		throws Exception {

		CommerceChannel commerceChannel =
			_commerceChannelLocalService.
				getCommerceChannelByExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId());

		return postChannelIdDefaultCategoryDisplayPage(
			commerceChannel.getCommerceChannelId(), defaultCategoryDisplayPage);
	}

	@Override
	public DefaultCategoryDisplayPage postChannelIdDefaultCategoryDisplayPage(
			Long id, DefaultCategoryDisplayPage defaultCategoryDisplayPage)
		throws Exception {

		CommerceChannel commerceChannel =
			_commerceChannelService.getCommerceChannel(id);

		_commerceChannelModelResourcePermission.check(
			PermissionThreadLocal.getPermissionChecker(), commerceChannel,
			ActionKeys.UPDATE);

		_validateLayoutUuid(
			commerceChannel.getSiteGroupId(),
			defaultCategoryDisplayPage.getPageUuid());

		Settings settings = FallbackKeysSettingsUtil.getSettings(
			new GroupServiceSettingsLocator(
				commerceChannel.getGroupId(),
				CPConstants.RESOURCE_NAME_CP_DISPLAY_LAYOUT));

		ModifiableSettings modifiableSettings =
			settings.getModifiableSettings();

		modifiableSettings.setValue(
			"assetCategoryLayoutUuid",
			defaultCategoryDisplayPage.getPageUuid());

		modifiableSettings.store();

		return _toDefaultCategoryDisplayPage(commerceChannel);
	}

	private Map<String, Map<String, String>> _getActions(
		CommerceChannel commerceChannel) {

		return HashMapBuilder.<String, Map<String, String>>put(
			"delete",
			addAction(
				ActionKeys.UPDATE, commerceChannel.getCommerceChannelId(),
				"deleteChannelIdDefaultCategoryDisplayPage",
				_commerceChannelModelResourcePermission)
		).put(
			"get",
			addAction(
				ActionKeys.VIEW, commerceChannel.getCommerceChannelId(),
				"getChannelIdDefaultCategoryDisplayPage",
				_commerceChannelModelResourcePermission)
		).put(
			"post",
			addAction(
				ActionKeys.UPDATE, commerceChannel.getCommerceChannelId(),
				"postChannelIdDefaultCategoryDisplayPage",
				_commerceChannelModelResourcePermission)
		).build();
	}

	private DefaultCategoryDisplayPage _toDefaultCategoryDisplayPage(
			CommerceChannel commerceChannel)
		throws Exception {

		return _defaultCategoryDisplayPageDTOConvertor.toDTO(
			new DefaultDTOConverterContext(
				contextAcceptLanguage.isAcceptAllLanguages(),
				_getActions(commerceChannel), _dtoConverterRegistry,
				commerceChannel.getCommerceChannelId(),
				contextAcceptLanguage.getPreferredLocale(), contextUriInfo,
				contextUser));
	}

	private void _validateLayoutUuid(long groupId, String uuid)
		throws Exception {

		Layout layout = _layoutLocalService.fetchLayoutByUuidAndGroupId(
			uuid, groupId, false);

		if (layout == null) {
			layout = _layoutLocalService.fetchLayoutByUuidAndGroupId(
				uuid, groupId, true);
		}

		if (layout == null) {
			throw new NoSuchLayoutException();
		}
	}

	@Reference
	private CommerceChannelLocalService _commerceChannelLocalService;

	@Reference(
		target = "(model.class.name=com.liferay.commerce.product.model.CommerceChannel)"
	)
	private ModelResourcePermission<CommerceChannel>
		_commerceChannelModelResourcePermission;

	@Reference
	private CommerceChannelService _commerceChannelService;

	@Reference(
		target = "(component.name=com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter.DefaultCategoryDisplayPageDTOConverter)"
	)
	private DTOConverter<ModifiableSettings, DefaultCategoryDisplayPage>
		_defaultCategoryDisplayPageDTOConvertor;

	@Reference
	private DTOConverterRegistry _dtoConverterRegistry;

	@Reference
	private LayoutLocalService _layoutLocalService;

}