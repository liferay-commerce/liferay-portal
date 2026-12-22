/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter;

import com.liferay.account.model.AccountGroup;
import com.liferay.account.service.AccountGroupLocalService;
import com.liferay.commerce.notification.model.CommerceNotificationTemplate;
import com.liferay.commerce.notification.model.CommerceNotificationTemplateCommerceAccountGroupRel;
import com.liferay.commerce.notification.service.CommerceNotificationTemplateCommerceAccountGroupRelService;
import com.liferay.commerce.notification.service.CommerceNotificationTemplateService;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelLocalService;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.NotificationTemplate;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.NotificationTemplateAccountGroup;
import com.liferay.headless.commerce.core.util.LanguageUtils;
import com.liferay.headless.delivery.dto.v1_0.util.CreatorUtil;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DTOConverterContext;
import com.liferay.portal.vulcan.fields.NestedFieldsSupplier;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Matyas Wollner
 */
@Component(
	property = "dto.class.name=com.liferay.commerce.notification.model.CommerceNotificationTemplate",
	service = DTOConverter.class
)
public class NotificationTemplateDTOConverter
	implements DTOConverter
		<CommerceNotificationTemplate, NotificationTemplate> {

	@Override
	public String getContentType() {
		return NotificationTemplate.class.getSimpleName();
	}

	@Override
	public NotificationTemplate toDTO(DTOConverterContext dtoConverterContext)
		throws Exception {

		CommerceNotificationTemplate commerceNotificationTemplate =
			_commerceNotificationTemplateService.
				getCommerceNotificationTemplate(
					(Long)dtoConverterContext.getId());

		CommerceChannel commerceChannel =
			_commerceChannelLocalService.getCommerceChannelByGroupId(
				commerceNotificationTemplate.getGroupId());

		return new NotificationTemplate() {
			{
				setBcc(commerceNotificationTemplate::getBcc);
				setBody(
					() -> LanguageUtils.getLanguageIdMap(
						commerceNotificationTemplate.getBodyMap()));
				setCc(commerceNotificationTemplate::getCc);
				setChannelExternalReferenceCode(
					commerceChannel::getExternalReferenceCode);
				setChannelId(commerceChannel::getCommerceChannelId);
				setCreator(
					() -> NestedFieldsSupplier.supply(
						"creator",
						fieldName -> CreatorUtil.toCreator(
							_portal,
							_userLocalService.fetchUser(
								commerceNotificationTemplate.getUserId()))));
				setDateCreated(commerceNotificationTemplate::getCreateDate);
				setDateModified(commerceNotificationTemplate::getModifiedDate);
				setDescription(commerceNotificationTemplate::getDescription);
				setEnabled(commerceNotificationTemplate::isEnabled);
				setExternalReferenceCode(
					commerceNotificationTemplate::getExternalReferenceCode);
				setFrom(commerceNotificationTemplate::getFrom);
				setFromName(
					() -> LanguageUtils.getLanguageIdMap(
						commerceNotificationTemplate.getFromNameMap()));
				setId(
					commerceNotificationTemplate::
						getCommerceNotificationTemplateId);
				setName(commerceNotificationTemplate::getName);
				setNotificationTemplateAccountGroups(
					() -> TransformUtil.transformToArray(
						_commerceNotificationTemplateCommerceAccountGroupRelService.
							getCommerceNotificationTemplateCommerceAccountGroupRels(
								commerceNotificationTemplate.
									getCommerceNotificationTemplateId(),
								QueryUtil.ALL_POS, QueryUtil.ALL_POS, null),
						commerceNotificationTemplateCommerceAccountGroupRel ->
							_toNotificationTemplateAccountGroup(
								commerceNotificationTemplateCommerceAccountGroupRel),
						NotificationTemplateAccountGroup.class));
				setSubject(
					() -> LanguageUtils.getLanguageIdMap(
						commerceNotificationTemplate.getSubjectMap()));
				setTo(commerceNotificationTemplate::getTo);
				setType(commerceNotificationTemplate::getType);
			}
		};
	}

	private NotificationTemplateAccountGroup
		_toNotificationTemplateAccountGroup(
			CommerceNotificationTemplateCommerceAccountGroupRel
				commerceNotificationTemplateCommerceAccountGroupRel) {

		AccountGroup accountGroup = _accountGroupLocalService.fetchAccountGroup(
			commerceNotificationTemplateCommerceAccountGroupRel.
				getCommerceAccountGroupId());

		return new NotificationTemplateAccountGroup() {
			{
				setAccountGroupExternalReferenceCode(
					accountGroup::getExternalReferenceCode);
				setAccountGroupId(accountGroup::getAccountGroupId);
				setId(
					commerceNotificationTemplateCommerceAccountGroupRel::
						getCommerceNotificationTemplateCommerceAccountGroupRelId);
			}
		};
	}

	@Reference
	private AccountGroupLocalService _accountGroupLocalService;

	@Reference
	private CommerceChannelLocalService _commerceChannelLocalService;

	@Reference
	private CommerceNotificationTemplateCommerceAccountGroupRelService
		_commerceNotificationTemplateCommerceAccountGroupRelService;

	@Reference
	private CommerceNotificationTemplateService
		_commerceNotificationTemplateService;

	@Reference
	private Portal _portal;

	@Reference
	private UserLocalService _userLocalService;

}