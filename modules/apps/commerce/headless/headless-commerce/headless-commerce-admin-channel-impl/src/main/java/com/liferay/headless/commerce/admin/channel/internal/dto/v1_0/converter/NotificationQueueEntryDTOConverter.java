/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter;

import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.notification.model.CommerceNotificationQueueEntry;
import com.liferay.commerce.notification.model.CommerceNotificationTemplate;
import com.liferay.commerce.notification.service.CommerceNotificationQueueEntryService;
import com.liferay.commerce.notification.service.CommerceNotificationTemplateLocalService;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelLocalService;
import com.liferay.commerce.service.CommerceOrderLocalService;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.NotificationQueueEntry;
import com.liferay.headless.delivery.dto.v1_0.util.CreatorUtil;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DTOConverterContext;
import com.liferay.portal.vulcan.fields.NestedFieldsSupplier;

import java.util.Objects;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Matyas Wollner
 */
@Component(
	property = "dto.class.name=com.liferay.commerce.notification.model.CommerceNotificationQueueEntry",
	service = DTOConverter.class
)
public class NotificationQueueEntryDTOConverter
	implements DTOConverter
		<CommerceNotificationQueueEntry, NotificationQueueEntry> {

	@Override
	public String getContentType() {
		return NotificationQueueEntry.class.getSimpleName();
	}

	@Override
	public NotificationQueueEntry toDTO(DTOConverterContext dtoConverterContext)
		throws Exception {

		CommerceNotificationQueueEntry commerceNotificationQueueEntry =
			_commerceNotificationQueueEntryService.
				getCommerceNotificationQueueEntry(
					(Long)dtoConverterContext.getId());

		CommerceChannel commerceChannel =
			_commerceChannelLocalService.getCommerceChannelByGroupId(
				commerceNotificationQueueEntry.getGroupId());
		CommerceNotificationTemplate commerceNotificationTemplate =
			_commerceNotificationTemplateLocalService.
				fetchCommerceNotificationTemplate(
					commerceNotificationQueueEntry.
						getCommerceNotificationTemplateId());

		return new NotificationQueueEntry() {
			{
				setBcc(commerceNotificationQueueEntry::getBcc);
				setBody(commerceNotificationQueueEntry::getBody);
				setCc(commerceNotificationQueueEntry::getCc);
				setChannelExternalReferenceCode(
					commerceChannel::getExternalReferenceCode);
				setChannelId(commerceChannel::getCommerceChannelId);
				setClassExternalReferenceCode(
					() -> _getClassExternalReferenceCode(
						commerceNotificationQueueEntry));
				setClassName(commerceNotificationQueueEntry::getClassName);
				setCreator(
					() -> NestedFieldsSupplier.supply(
						"creator",
						fieldName -> CreatorUtil.toCreator(
							_portal,
							_userLocalService.fetchUser(
								commerceNotificationQueueEntry.getUserId()))));
				setDateCreated(commerceNotificationQueueEntry::getCreateDate);
				setDateModified(
					commerceNotificationQueueEntry::getModifiedDate);
				setExternalReferenceCode(
					commerceNotificationQueueEntry::getExternalReferenceCode);
				setFrom(commerceNotificationQueueEntry::getFrom);
				setFromName(commerceNotificationQueueEntry::getFromName);
				setId(
					commerceNotificationQueueEntry::
						getCommerceNotificationQueueEntryId);
				setNotificationTemplateExternalReferenceCode(
					() -> {
						if (commerceNotificationTemplate == null) {
							return null;
						}

						return commerceNotificationTemplate.
							getExternalReferenceCode();
					});
				setNotificationTemplateId(
					() -> {
						if (commerceNotificationTemplate == null) {
							return null;
						}

						return commerceNotificationTemplate.
							getCommerceNotificationTemplateId();
					});
				setPriority(commerceNotificationQueueEntry::getPriority);
				setSent(commerceNotificationQueueEntry::isSent);
				setSentDate(commerceNotificationQueueEntry::getSentDate);
				setSubject(commerceNotificationQueueEntry::getSubject);
				setTo(commerceNotificationQueueEntry::getTo);
				setToName(commerceNotificationQueueEntry::getToName);
			}
		};
	}

	private String _getClassExternalReferenceCode(
		CommerceNotificationQueueEntry commerceNotificationQueueEntry) {

		if (!Objects.equals(
				commerceNotificationQueueEntry.getClassName(),
				CommerceOrder.class.getName())) {

			return null;
		}

		CommerceOrder commerceOrder =
			_commerceOrderLocalService.fetchCommerceOrder(
				commerceNotificationQueueEntry.getClassPK());

		if (commerceOrder == null) {
			return null;
		}

		return commerceOrder.getExternalReferenceCode();
	}

	@Reference
	private CommerceChannelLocalService _commerceChannelLocalService;

	@Reference
	private CommerceNotificationQueueEntryService
		_commerceNotificationQueueEntryService;

	@Reference
	private CommerceNotificationTemplateLocalService
		_commerceNotificationTemplateLocalService;

	@Reference
	private CommerceOrderLocalService _commerceOrderLocalService;

	@Reference
	private Portal _portal;

	@Reference
	private UserLocalService _userLocalService;

}