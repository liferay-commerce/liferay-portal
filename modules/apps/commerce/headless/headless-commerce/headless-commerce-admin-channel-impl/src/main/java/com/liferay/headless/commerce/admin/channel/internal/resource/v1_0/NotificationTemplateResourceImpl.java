/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.internal.resource.v1_0;

import com.liferay.account.exception.NoSuchGroupException;
import com.liferay.account.model.AccountGroup;
import com.liferay.account.service.AccountGroupService;
import com.liferay.commerce.notification.exception.NoSuchNotificationTemplateException;
import com.liferay.commerce.notification.model.CommerceNotificationTemplate;
import com.liferay.commerce.notification.model.CommerceNotificationTemplateCommerceAccountGroupRel;
import com.liferay.commerce.notification.service.CommerceNotificationTemplateCommerceAccountGroupRelService;
import com.liferay.commerce.notification.service.CommerceNotificationTemplateService;
import com.liferay.commerce.product.constants.CPPortletKeys;
import com.liferay.commerce.product.exception.NoSuchChannelException;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelService;
import com.liferay.exportimport.constants.ExportImportConstants;
import com.liferay.exportimport.vulcan.batch.engine.ExportImportVulcanBatchEngineTaskItemDelegate;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.NotificationTemplate;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.NotificationTemplateAccountGroup;
import com.liferay.headless.commerce.admin.channel.internal.odata.entity.v1_0.NotificationTemplateEntityModel;
import com.liferay.headless.commerce.admin.channel.resource.v1_0.NotificationTemplateResource;
import com.liferay.headless.commerce.core.helper.ServiceContextHelper;
import com.liferay.headless.commerce.core.util.LanguageUtils;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.search.filter.Filter;
import com.liferay.portal.kernel.service.ServiceContext;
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
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ServiceScope;

/**
 * @author Matyas Wollner
 */
@Component(
	properties = "OSGI-INF/liferay/rest/v1_0/notification-template.properties",
	property = "export.import.vulcan.batch.engine.task.item.delegate=true",
	scope = ServiceScope.PROTOTYPE, service = NotificationTemplateResource.class
)
public class NotificationTemplateResourceImpl
	extends BaseNotificationTemplateResourceImpl
	implements ExportImportVulcanBatchEngineTaskItemDelegate
		<NotificationTemplate> {

	@Override
	public void deleteNotificationTemplate(Long id) throws Exception {
		_commerceNotificationTemplateService.deleteCommerceNotificationTemplate(
			id);
	}

	@Override
	public void deleteNotificationTemplateByExternalReferenceCode(
			String externalReferenceCode)
		throws Exception {

		CommerceNotificationTemplate commerceNotificationTemplate =
			_getCommerceNotificationTemplate(externalReferenceCode);

		_commerceNotificationTemplateService.deleteCommerceNotificationTemplate(
			commerceNotificationTemplate.getCommerceNotificationTemplateId());
	}

	@Override
	public EntityModel getEntityModel(MultivaluedMap multivaluedMap) {
		return _entityModel;
	}

	@Override
	public ExportImportDescriptor<CommerceNotificationTemplate>
		getExportImportDescriptor() {

		return new ExportImportDescriptor<>() {

			@Override
			public String getKey() {
				return NotificationTemplateResourceImpl.class.getName();
			}

			@Override
			public String getLabelLanguageKey() {
				return "notification-templates";
			}

			@Override
			public Class<CommerceNotificationTemplate> getModelClass() {
				return CommerceNotificationTemplate.class;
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
	protected NotificationTemplate doGetNotificationTemplate(Long id)
		throws Exception {

		return _toNotificationTemplate(GetterUtil.getLong(id));
	}

	@Override
	protected NotificationTemplate
			doGetNotificationTemplateByExternalReferenceCode(
				String externalReferenceCode)
		throws Exception {

		CommerceNotificationTemplate commerceNotificationTemplate =
			_getCommerceNotificationTemplate(externalReferenceCode);

		return _toNotificationTemplate(
			commerceNotificationTemplate.getCommerceNotificationTemplateId());
	}

	@Override
	protected Page<NotificationTemplate> doGetNotificationTemplatesPage(
			String search, Filter filter, Pagination pagination, Sort[] sorts)
		throws Exception {

		return SearchUtil.search(
			Collections.emptyMap(),
			booleanQuery -> booleanQuery.getPreBooleanFilter(), filter,
			CommerceNotificationTemplate.class.getName(), search, pagination,
			queryConfig -> queryConfig.setSelectedFieldNames(
				Field.ENTRY_CLASS_PK),
			searchContext -> searchContext.setCompanyId(
				contextCompany.getCompanyId()),
			sorts,
			document -> _toNotificationTemplate(
				GetterUtil.getLong(document.get(Field.ENTRY_CLASS_PK))));
	}

	@Override
	protected NotificationTemplate doPostNotificationTemplate(
			NotificationTemplate notificationTemplate)
		throws Exception {

		CommerceNotificationTemplate commerceNotificationTemplate =
			_addOrUpdateCommerceNotificationTemplate(
				notificationTemplate.getExternalReferenceCode(),
				notificationTemplate);

		return _toNotificationTemplate(
			commerceNotificationTemplate.getCommerceNotificationTemplateId());
	}

	@Override
	protected NotificationTemplate
			doPutNotificationTemplateByExternalReferenceCode(
				String externalReferenceCode,
				NotificationTemplate notificationTemplate)
		throws Exception {

		CommerceNotificationTemplate commerceNotificationTemplate =
			_addOrUpdateCommerceNotificationTemplate(
				externalReferenceCode, notificationTemplate);

		return _toNotificationTemplate(
			commerceNotificationTemplate.getCommerceNotificationTemplateId());
	}

	@Override
	protected Long getPermissionCheckerGroupId(Object id) throws Exception {
		CommerceNotificationTemplate commerceNotificationTemplate =
			_commerceNotificationTemplateService.
				getCommerceNotificationTemplate(GetterUtil.getLong(id));

		return commerceNotificationTemplate.getGroupId();
	}

	@Override
	protected String getPermissionCheckerResourceName(Object id) {
		return CommerceNotificationTemplate.class.getName();
	}

	private void _addCommerceNotificationTemplateCommerceAccountGroupRels(
			CommerceNotificationTemplate commerceNotificationTemplate,
			NotificationTemplateAccountGroup[]
				notificationTemplateAccountGroups,
			ServiceContext serviceContext)
		throws Exception {

		if (notificationTemplateAccountGroups == null) {
			return;
		}

		for (NotificationTemplateAccountGroup notificationTemplateAccountGroup :
				notificationTemplateAccountGroups) {

			AccountGroup accountGroup = _getAccountGroup(
				notificationTemplateAccountGroup);

			CommerceNotificationTemplateCommerceAccountGroupRel
				commerceNotificationTemplateCommerceAccountGroupRel =
					_commerceNotificationTemplateCommerceAccountGroupRelService.
						fetchCommerceNotificationTemplateCommerceAccountGroupRel(
							commerceNotificationTemplate.
								getCommerceNotificationTemplateId(),
							accountGroup.getAccountGroupId());

			if (commerceNotificationTemplateCommerceAccountGroupRel != null) {
				continue;
			}

			_commerceNotificationTemplateCommerceAccountGroupRelService.
				addCommerceNotificationTemplateCommerceAccountGroupRel(
					commerceNotificationTemplate.
						getCommerceNotificationTemplateId(),
					accountGroup.getAccountGroupId(), serviceContext);
		}
	}

	private CommerceNotificationTemplate
			_addOrUpdateCommerceNotificationTemplate(
				String externalReferenceCode,
				NotificationTemplate notificationTemplate)
		throws Exception {

		CommerceNotificationTemplate commerceNotificationTemplate = null;

		if (Validator.isNotNull(externalReferenceCode)) {
			commerceNotificationTemplate =
				_commerceNotificationTemplateService.
					fetchCommerceNotificationTemplateByExternalReferenceCode(
						externalReferenceCode, contextCompany.getCompanyId());
		}

		ServiceContext serviceContext = null;

		if (commerceNotificationTemplate == null) {
			CommerceChannel commerceChannel = _getCommerceChannel(
				notificationTemplate);

			serviceContext = _serviceContextHelper.getServiceContext(
				commerceChannel.getGroupId());

			commerceNotificationTemplate =
				_commerceNotificationTemplateService.
					addCommerceNotificationTemplate(
						externalReferenceCode, commerceChannel.getGroupId(),
						notificationTemplate.getName(),
						notificationTemplate.getDescription(),
						notificationTemplate.getFrom(),
						LanguageUtils.getLocalizedMap(
							notificationTemplate.getFromName()),
						notificationTemplate.getTo(),
						notificationTemplate.getCc(),
						notificationTemplate.getBcc(),
						notificationTemplate.getType(),
						GetterUtil.getBoolean(
							notificationTemplate.getEnabled()),
						LanguageUtils.getLocalizedMap(
							notificationTemplate.getSubject()),
						LanguageUtils.getLocalizedMap(
							notificationTemplate.getBody()),
						serviceContext);
		}
		else {
			serviceContext = _serviceContextHelper.getServiceContext(
				commerceNotificationTemplate.getGroupId());

			commerceNotificationTemplate =
				_commerceNotificationTemplateService.
					updateCommerceNotificationTemplate(
						commerceNotificationTemplate.
							getCommerceNotificationTemplateId(),
						GetterUtil.getString(
							notificationTemplate.getName(),
							commerceNotificationTemplate.getName()),
						GetterUtil.getString(
							notificationTemplate.getDescription(),
							commerceNotificationTemplate.getDescription()),
						GetterUtil.getString(
							notificationTemplate.getFrom(),
							commerceNotificationTemplate.getFrom()),
						LanguageUtils.getLocalizedMap(
							_getLanguageIdMap(
								notificationTemplate.getFromName(),
								commerceNotificationTemplate.getFromNameMap())),
						GetterUtil.getString(
							notificationTemplate.getTo(),
							commerceNotificationTemplate.getTo()),
						GetterUtil.getString(
							notificationTemplate.getCc(),
							commerceNotificationTemplate.getCc()),
						GetterUtil.getString(
							notificationTemplate.getBcc(),
							commerceNotificationTemplate.getBcc()),
						GetterUtil.getString(
							notificationTemplate.getType(),
							commerceNotificationTemplate.getType()),
						GetterUtil.getBoolean(
							notificationTemplate.getEnabled(),
							commerceNotificationTemplate.isEnabled()),
						LanguageUtils.getLocalizedMap(
							_getLanguageIdMap(
								notificationTemplate.getSubject(),
								commerceNotificationTemplate.getSubjectMap())),
						LanguageUtils.getLocalizedMap(
							_getLanguageIdMap(
								notificationTemplate.getBody(),
								commerceNotificationTemplate.getBodyMap())),
						serviceContext);
		}

		_addCommerceNotificationTemplateCommerceAccountGroupRels(
			commerceNotificationTemplate,
			notificationTemplate.getNotificationTemplateAccountGroups(),
			serviceContext);

		return commerceNotificationTemplate;
	}

	private AccountGroup _getAccountGroup(
			NotificationTemplateAccountGroup notificationTemplateAccountGroup)
		throws Exception {

		String accountGroupExternalReferenceCode =
			notificationTemplateAccountGroup.
				getAccountGroupExternalReferenceCode();

		if (Validator.isNotNull(accountGroupExternalReferenceCode)) {
			AccountGroup accountGroup =
				_accountGroupService.fetchAccountGroupByExternalReferenceCode(
					accountGroupExternalReferenceCode,
					contextCompany.getCompanyId());

			if (accountGroup == null) {
				throw new NoSuchGroupException(
					"Unable to find account group with external reference " +
						"code " + accountGroupExternalReferenceCode);
			}

			return accountGroup;
		}

		AccountGroup accountGroup = _accountGroupService.fetchAccountGroup(
			GetterUtil.getLong(
				notificationTemplateAccountGroup.getAccountGroupId()));

		if ((accountGroup == null) ||
			(accountGroup.getCompanyId() != contextCompany.getCompanyId())) {

			throw new NoSuchGroupException(
				"Unable to find account group " +
					notificationTemplateAccountGroup.getAccountGroupId());
		}

		return accountGroup;
	}

	private CommerceChannel _getCommerceChannel(
			NotificationTemplate notificationTemplate)
		throws Exception {

		String channelExternalReferenceCode =
			notificationTemplate.getChannelExternalReferenceCode();

		if (Validator.isNull(channelExternalReferenceCode)) {
			return _commerceChannelService.getCommerceChannel(
				GetterUtil.getLong(notificationTemplate.getChannelId()));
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

	private CommerceNotificationTemplate _getCommerceNotificationTemplate(
			String externalReferenceCode)
		throws Exception {

		CommerceNotificationTemplate commerceNotificationTemplate =
			_commerceNotificationTemplateService.
				fetchCommerceNotificationTemplateByExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId());

		if (commerceNotificationTemplate == null) {
			throw new NoSuchNotificationTemplateException(
				"Unable to find notification template with external " +
					"reference code " + externalReferenceCode);
		}

		return commerceNotificationTemplate;
	}

	private Map<String, String> _getLanguageIdMap(
		Map<String, String> languageIdMap, Map<Locale, String> localizedMap) {

		if (languageIdMap != null) {
			return languageIdMap;
		}

		return LanguageUtils.getLanguageIdMap(localizedMap);
	}

	private NotificationTemplate _toNotificationTemplate(
			long commerceNotificationTemplateId)
		throws Exception {

		return _notificationTemplateDTOConverter.toDTO(
			new DefaultDTOConverterContext(
				commerceNotificationTemplateId,
				contextAcceptLanguage.getPreferredLocale()));
	}

	private static final EntityModel _entityModel =
		new NotificationTemplateEntityModel();

	@Reference
	private AccountGroupService _accountGroupService;

	@Reference
	private CommerceChannelService _commerceChannelService;

	@Reference
	private CommerceNotificationTemplateCommerceAccountGroupRelService
		_commerceNotificationTemplateCommerceAccountGroupRelService;

	@Reference
	private CommerceNotificationTemplateService
		_commerceNotificationTemplateService;

	@Reference(
		target = "(component.name=com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter.NotificationTemplateDTOConverter)"
	)
	private DTOConverter<CommerceNotificationTemplate, NotificationTemplate>
		_notificationTemplateDTOConverter;

	@Reference
	private ServiceContextHelper _serviceContextHelper;

}