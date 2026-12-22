/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.internal.resource.v1_0;

import com.liferay.commerce.exception.NoSuchOrderException;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.notification.constants.CommerceNotificationActionKeys;
import com.liferay.commerce.notification.exception.NoSuchNotificationQueueEntryException;
import com.liferay.commerce.notification.exception.NoSuchNotificationTemplateException;
import com.liferay.commerce.notification.model.CommerceNotificationQueueEntry;
import com.liferay.commerce.notification.model.CommerceNotificationTemplate;
import com.liferay.commerce.notification.service.CommerceNotificationQueueEntryService;
import com.liferay.commerce.notification.service.CommerceNotificationTemplateService;
import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.constants.CPPortletKeys;
import com.liferay.commerce.product.exception.NoSuchChannelException;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelLocalService;
import com.liferay.commerce.product.service.CommerceChannelService;
import com.liferay.commerce.service.CommerceOrderService;
import com.liferay.exportimport.constants.ExportImportConstants;
import com.liferay.exportimport.vulcan.batch.engine.ExportImportVulcanBatchEngineTaskItemDelegate;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.NotificationQueueEntry;
import com.liferay.headless.commerce.admin.channel.internal.odata.entity.v1_0.NotificationQueueEntryEntityModel;
import com.liferay.headless.commerce.admin.channel.resource.v1_0.NotificationQueueEntryResource;
import com.liferay.portal.kernel.search.BooleanClauseOccur;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.search.filter.BooleanFilter;
import com.liferay.portal.kernel.search.filter.Filter;
import com.liferay.portal.kernel.search.filter.TermsFilter;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.security.permission.resource.PortletResourcePermission;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.odata.entity.EntityModel;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DefaultDTOConverterContext;
import com.liferay.portal.vulcan.pagination.Page;
import com.liferay.portal.vulcan.pagination.Pagination;
import com.liferay.portal.vulcan.util.SearchUtil;

import jakarta.ws.rs.core.MultivaluedMap;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ServiceScope;

/**
 * @author Matyas Wollner
 */
@Component(
	properties = "OSGI-INF/liferay/rest/v1_0/notification-queue-entry.properties",
	property = "export.import.vulcan.batch.engine.task.item.delegate=true",
	scope = ServiceScope.PROTOTYPE,
	service = NotificationQueueEntryResource.class
)
public class NotificationQueueEntryResourceImpl
	extends BaseNotificationQueueEntryResourceImpl
	implements ExportImportVulcanBatchEngineTaskItemDelegate
		<NotificationQueueEntry> {

	@Override
	public void deleteNotificationQueueEntry(Long id) throws Exception {
		_commerceNotificationQueueEntryService.
			deleteCommerceNotificationQueueEntry(id);
	}

	@Override
	public void deleteNotificationQueueEntryByExternalReferenceCode(
			String externalReferenceCode)
		throws Exception {

		CommerceNotificationQueueEntry commerceNotificationQueueEntry =
			_getCommerceNotificationQueueEntry(externalReferenceCode);

		_commerceNotificationQueueEntryService.
			deleteCommerceNotificationQueueEntry(
				commerceNotificationQueueEntry.
					getCommerceNotificationQueueEntryId());
	}

	@Override
	public EntityModel getEntityModel(MultivaluedMap multivaluedMap) {
		return _entityModel;
	}

	@Override
	public ExportImportDescriptor<CommerceNotificationQueueEntry>
		getExportImportDescriptor() {

		return new ExportImportDescriptor<>() {

			@Override
			public Function<CommerceNotificationQueueEntry, Boolean>
				getApplicableModelFunction() {

				return commerceNotificationQueueEntry ->
					commerceNotificationQueueEntry.isSent() &&
					(Validator.isNull(
						commerceNotificationQueueEntry.getClassName()) ||
					 Objects.equals(
						 commerceNotificationQueueEntry.getClassName(),
						 CommerceOrder.class.getName()));
			}

			@Override
			public String getKey() {
				return NotificationQueueEntryResourceImpl.class.getName();
			}

			@Override
			public String getLabelLanguageKey() {
				return "notification-queue-entries";
			}

			@Override
			public Class<CommerceNotificationQueueEntry> getModelClass() {
				return CommerceNotificationQueueEntry.class;
			}

			@Override
			public List<String> getNestedFields() {
				return List.of("creator");
			}

			@Override
			public String getPortletId() {
				return CPPortletKeys.COMMERCE_CHANNELS;
			}

			@Override
			public Scope getScope() {
				return Scope.COMPANY;
			}

			@Override
			public String getSectionKey() {
				return ExportImportConstants.SECTION_KEY_STORE_MANAGEMENT;
			}

		};
	}

	@Override
	public Page<NotificationQueueEntry> getNotificationQueueEntriesPage(
			String search, Filter filter, Pagination pagination, Sort[] sorts)
		throws Exception {

		return SearchUtil.search(
			Collections.emptyMap(),
			booleanQuery -> {
				PermissionChecker permissionChecker =
					PermissionThreadLocal.getPermissionChecker();

				if (permissionChecker.isCompanyAdmin(
						contextCompany.getCompanyId())) {

					return;
				}

				TermsFilter termsFilter = new TermsFilter(Field.GROUP_ID);

				termsFilter.addValue(String.valueOf(0));

				for (CommerceChannel commerceChannel :
						_commerceChannelLocalService.getCommerceChannels(
							contextCompany.getCompanyId())) {

					if (!_portletResourcePermission.contains(
							permissionChecker, commerceChannel.getGroupId(),
							CommerceNotificationActionKeys.
								VIEW_COMMERCE_NOTIFICATION_QUEUE_ENTRIES)) {

						continue;
					}

					termsFilter.addValue(
						String.valueOf(commerceChannel.getGroupId()));
				}

				BooleanFilter booleanFilter =
					booleanQuery.getPreBooleanFilter();

				booleanFilter.add(termsFilter, BooleanClauseOccur.MUST);
			},
			filter, CommerceNotificationQueueEntry.class.getName(), search,
			pagination,
			queryConfig -> queryConfig.setSelectedFieldNames(
				Field.ENTRY_CLASS_PK),
			searchContext -> searchContext.setCompanyId(
				contextCompany.getCompanyId()),
			sorts,
			document -> _toNotificationQueueEntry(
				GetterUtil.getLong(document.get(Field.ENTRY_CLASS_PK))));
	}

	@Override
	public NotificationQueueEntry getNotificationQueueEntry(Long id)
		throws Exception {

		return _toNotificationQueueEntry(GetterUtil.getLong(id));
	}

	@Override
	public NotificationQueueEntry
			getNotificationQueueEntryByExternalReferenceCode(
				String externalReferenceCode)
		throws Exception {

		CommerceNotificationQueueEntry commerceNotificationQueueEntry =
			_getCommerceNotificationQueueEntry(externalReferenceCode);

		return _toNotificationQueueEntry(
			commerceNotificationQueueEntry.
				getCommerceNotificationQueueEntryId());
	}

	@Override
	public NotificationQueueEntry postNotificationQueueEntry(
			NotificationQueueEntry notificationQueueEntry)
		throws Exception {

		CommerceNotificationQueueEntry commerceNotificationQueueEntry =
			_addOrUpdateCommerceNotificationQueueEntry(
				notificationQueueEntry.getExternalReferenceCode(),
				notificationQueueEntry);

		return _toNotificationQueueEntry(
			commerceNotificationQueueEntry.
				getCommerceNotificationQueueEntryId());
	}

	@Override
	public NotificationQueueEntry
			putNotificationQueueEntryByExternalReferenceCode(
				String externalReferenceCode,
				NotificationQueueEntry notificationQueueEntry)
		throws Exception {

		CommerceNotificationQueueEntry commerceNotificationQueueEntry =
			_addOrUpdateCommerceNotificationQueueEntry(
				externalReferenceCode, notificationQueueEntry);

		return _toNotificationQueueEntry(
			commerceNotificationQueueEntry.
				getCommerceNotificationQueueEntryId());
	}

	private CommerceNotificationQueueEntry
			_addOrUpdateCommerceNotificationQueueEntry(
				String externalReferenceCode,
				NotificationQueueEntry notificationQueueEntry)
		throws Exception {

		CommerceNotificationQueueEntry commerceNotificationQueueEntry = null;

		if (Validator.isNotNull(externalReferenceCode)) {
			commerceNotificationQueueEntry =
				_commerceNotificationQueueEntryService.
					fetchCommerceNotificationQueueEntryByExternalReferenceCode(
						externalReferenceCode, contextCompany.getCompanyId());
		}

		long commerceNotificationTemplateId =
			_getCommerceNotificationTemplateId(
				commerceNotificationQueueEntry, notificationQueueEntry);

		if (commerceNotificationQueueEntry == null) {
			String className = GetterUtil.getString(
				notificationQueueEntry.getClassName());

			CommerceChannel commerceChannel = _getCommerceChannel(
				notificationQueueEntry);

			commerceNotificationQueueEntry =
				_commerceNotificationQueueEntryService.
					addCommerceNotificationQueueEntry(
						externalReferenceCode, commerceChannel.getGroupId(),
						className,
						_getClassPK(
							notificationQueueEntry.
								getClassExternalReferenceCode(),
							className),
						commerceNotificationTemplateId,
						notificationQueueEntry.getFrom(),
						notificationQueueEntry.getFromName(),
						notificationQueueEntry.getTo(),
						notificationQueueEntry.getToName(),
						notificationQueueEntry.getCc(),
						notificationQueueEntry.getBcc(),
						notificationQueueEntry.getSubject(),
						notificationQueueEntry.getBody(),
						GetterUtil.getDouble(
							notificationQueueEntry.getPriority()));
		}

		Date sentDate = notificationQueueEntry.getSentDate();

		if (sentDate == null) {
			sentDate = commerceNotificationQueueEntry.getSentDate();
		}

		return _commerceNotificationQueueEntryService.
			updateCommerceNotificationQueueEntry(
				commerceNotificationQueueEntry.
					getCommerceNotificationQueueEntryId(),
				commerceNotificationTemplateId,
				GetterUtil.getString(
					notificationQueueEntry.getFrom(),
					commerceNotificationQueueEntry.getFrom()),
				GetterUtil.getString(
					notificationQueueEntry.getFromName(),
					commerceNotificationQueueEntry.getFromName()),
				GetterUtil.getString(
					notificationQueueEntry.getTo(),
					commerceNotificationQueueEntry.getTo()),
				GetterUtil.getString(
					notificationQueueEntry.getToName(),
					commerceNotificationQueueEntry.getToName()),
				GetterUtil.getString(
					notificationQueueEntry.getCc(),
					commerceNotificationQueueEntry.getCc()),
				GetterUtil.getString(
					notificationQueueEntry.getBcc(),
					commerceNotificationQueueEntry.getBcc()),
				GetterUtil.getString(
					notificationQueueEntry.getSubject(),
					commerceNotificationQueueEntry.getSubject()),
				GetterUtil.getString(
					notificationQueueEntry.getBody(),
					commerceNotificationQueueEntry.getBody()),
				GetterUtil.getDouble(
					notificationQueueEntry.getPriority(),
					commerceNotificationQueueEntry.getPriority()),
				GetterUtil.getBoolean(
					notificationQueueEntry.getSent(),
					commerceNotificationQueueEntry.isSent()),
				sentDate);
	}

	private long _getClassPK(
			String classExternalReferenceCode, String className)
		throws Exception {

		if (Validator.isNull(className)) {
			return 0;
		}

		if (!Objects.equals(className, CommerceOrder.class.getName())) {
			throw new IllegalArgumentException(
				"Unable to reference an entity of class " + className);
		}

		CommerceOrder commerceOrder =
			_commerceOrderService.fetchCommerceOrderByExternalReferenceCode(
				classExternalReferenceCode, contextCompany.getCompanyId());

		if (commerceOrder == null) {
			throw new NoSuchOrderException(
				"Unable to find order with external reference code " +
					classExternalReferenceCode);
		}

		return commerceOrder.getCommerceOrderId();
	}

	private CommerceChannel _getCommerceChannel(
			NotificationQueueEntry notificationQueueEntry)
		throws Exception {

		String channelExternalReferenceCode =
			notificationQueueEntry.getChannelExternalReferenceCode();

		if (Validator.isNull(channelExternalReferenceCode)) {
			return _commerceChannelService.getCommerceChannel(
				GetterUtil.getLong(notificationQueueEntry.getChannelId()));
		}

		CommerceChannel commerceChannel =
			_commerceChannelService.fetchCommerceChannelByExternalReferenceCode(
				channelExternalReferenceCode, contextCompany.getCompanyId());

		if (commerceChannel == null) {
			throw new NoSuchChannelException(
				"Unable to find channel with external reference code " +
					channelExternalReferenceCode);
		}

		return commerceChannel;
	}

	private CommerceNotificationQueueEntry _getCommerceNotificationQueueEntry(
			String externalReferenceCode)
		throws Exception {

		CommerceNotificationQueueEntry commerceNotificationQueueEntry =
			_commerceNotificationQueueEntryService.
				fetchCommerceNotificationQueueEntryByExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId());

		if (commerceNotificationQueueEntry == null) {
			throw new NoSuchNotificationQueueEntryException(
				"Unable to find notification queue entry with external " +
					"reference code " + externalReferenceCode);
		}

		return commerceNotificationQueueEntry;
	}

	private long _getCommerceNotificationTemplateId(
			CommerceNotificationQueueEntry commerceNotificationQueueEntry,
			NotificationQueueEntry notificationQueueEntry)
		throws Exception {

		String notificationTemplateExternalReferenceCode =
			notificationQueueEntry.
				getNotificationTemplateExternalReferenceCode();

		if (Validator.isNotNull(notificationTemplateExternalReferenceCode)) {
			CommerceNotificationTemplate commerceNotificationTemplate =
				_commerceNotificationTemplateService.
					fetchCommerceNotificationTemplateByExternalReferenceCode(
						notificationTemplateExternalReferenceCode,
						contextCompany.getCompanyId());

			if (commerceNotificationTemplate == null) {
				throw new NoSuchNotificationTemplateException(
					"Unable to find notification template with external " +
						"reference code " +
							notificationTemplateExternalReferenceCode);
			}

			return commerceNotificationTemplate.
				getCommerceNotificationTemplateId();
		}

		long notificationTemplateId = GetterUtil.getLong(
			notificationQueueEntry.getNotificationTemplateId());

		if (notificationTemplateId > 0) {
			CommerceNotificationTemplate commerceNotificationTemplate =
				_commerceNotificationTemplateService.
					getCommerceNotificationTemplate(notificationTemplateId);

			if (commerceNotificationTemplate.getCompanyId() !=
					contextCompany.getCompanyId()) {

				throw new NoSuchNotificationTemplateException(
					"Unable to find notification template " +
						notificationTemplateId);
			}

			return notificationTemplateId;
		}

		if (commerceNotificationQueueEntry == null) {
			return 0;
		}

		return commerceNotificationQueueEntry.
			getCommerceNotificationTemplateId();
	}

	private NotificationQueueEntry _toNotificationQueueEntry(
			long commerceNotificationQueueEntryId)
		throws Exception {

		return _notificationQueueEntryDTOConverter.toDTO(
			new DefaultDTOConverterContext(
				commerceNotificationQueueEntryId,
				contextAcceptLanguage.getPreferredLocale()));
	}

	private static final EntityModel _entityModel =
		new NotificationQueueEntryEntityModel();

	@Reference
	private CommerceChannelLocalService _commerceChannelLocalService;

	@Reference
	private CommerceChannelService _commerceChannelService;

	@Reference
	private CommerceNotificationQueueEntryService
		_commerceNotificationQueueEntryService;

	@Reference
	private CommerceNotificationTemplateService
		_commerceNotificationTemplateService;

	@Reference
	private CommerceOrderService _commerceOrderService;

	@Reference(
		target = "(component.name=com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter.NotificationQueueEntryDTOConverter)"
	)
	private DTOConverter<CommerceNotificationQueueEntry, NotificationQueueEntry>
		_notificationQueueEntryDTOConverter;

	@Reference(
		target = "(resource.name=" + CPConstants.RESOURCE_NAME_CHANNEL + ")"
	)
	private PortletResourcePermission _portletResourcePermission;

}