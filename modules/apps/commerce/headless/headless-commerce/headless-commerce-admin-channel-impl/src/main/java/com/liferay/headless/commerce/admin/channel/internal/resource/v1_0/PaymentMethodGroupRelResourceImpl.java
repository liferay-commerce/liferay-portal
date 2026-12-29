/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.internal.resource.v1_0;

import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.commerce.payment.model.CommercePaymentMethodGroupRel;
import com.liferay.commerce.payment.model.CommercePaymentMethodGroupRelQualifier;
import com.liferay.commerce.payment.service.CommercePaymentMethodGroupRelQualifierService;
import com.liferay.commerce.payment.service.CommercePaymentMethodGroupRelService;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelLocalService;
import com.liferay.commerce.product.service.CommerceChannelService;
import com.liferay.commerce.service.CommerceOrderTypeService;
import com.liferay.commerce.term.model.CommerceTermEntry;
import com.liferay.commerce.term.service.CommerceTermEntryService;
import com.liferay.exportimport.kernel.lar.ExportImportThreadLocal;
import com.liferay.exportimport.report.constants.ExportImportReportEntryConstants;
import com.liferay.exportimport.report.service.ExportImportReportEntryLocalService;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.PaymentMethodGroupRel;
import com.liferay.headless.commerce.admin.channel.internal.util.v1_0.PaymentMethodGroupRelOrderTypeUtil;
import com.liferay.headless.commerce.admin.channel.internal.util.v1_0.PaymentMethodGroupRelTermUtil;
import com.liferay.headless.commerce.admin.channel.resource.v1_0.PaymentMethodGroupRelResource;
import com.liferay.headless.commerce.core.util.LanguageUtils;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.search.filter.Filter;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.UnicodeProperties;
import com.liferay.portal.kernel.util.UnicodePropertiesBuilder;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DTOConverterRegistry;
import com.liferay.portal.vulcan.dto.converter.DefaultDTOConverterContext;
import com.liferay.portal.vulcan.pagination.Page;
import com.liferay.portal.vulcan.pagination.Pagination;
import com.liferay.portal.vulcan.util.ActionUtil;

import java.io.Serializable;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ServiceScope;

/**
 * @author Lianne Louie
 */
@Component(
	properties = "OSGI-INF/liferay/rest/v1_0/payment-method-group-rel.properties",
	scope = ServiceScope.PROTOTYPE,
	service = PaymentMethodGroupRelResource.class
)
public class PaymentMethodGroupRelResourceImpl
	extends BasePaymentMethodGroupRelResourceImpl {

	@Override
	public void deleteChannelByExternalReferenceCodePaymentMethodGroupRel(
			String externalReferenceCode, String paymentIntegrationKey)
		throws Exception {

		CommercePaymentMethodGroupRel commercePaymentMethodGroupRel =
			_getCommercePaymentMethodGroupRel(
				externalReferenceCode, paymentIntegrationKey);

		_commercePaymentMethodGroupRelService.
			deleteCommercePaymentMethodGroupRel(
				commercePaymentMethodGroupRel.
					getCommercePaymentMethodGroupRelId());
	}

	@Override
	public PaymentMethodGroupRel
			getChannelByExternalReferenceCodePaymentMethodGroupRel(
				String externalReferenceCode, String paymentIntegrationKey)
		throws Exception {

		return _toPaymentMethodGroupRel(
			_getCommercePaymentMethodGroupRel(
				externalReferenceCode, paymentIntegrationKey));
	}

	@Override
	public Page<PaymentMethodGroupRel>
			getChannelByExternalReferenceCodePaymentMethodGroupRelsPage(
				String externalReferenceCode, Pagination pagination)
		throws Exception {

		CommerceChannel commerceChannel =
			_commerceChannelLocalService.
				getCommerceChannelByExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId());

		return getChannelPaymentMethodGroupRelsPage(
			commerceChannel.getCommerceChannelId(), pagination);
	}

	@Override
	public Page<PaymentMethodGroupRel> getChannelPaymentMethodGroupRelsPage(
			Long channelId, Pagination pagination)
		throws Exception {

		CommerceChannel commerceChannel =
			_commerceChannelService.getCommerceChannel(channelId);

		return Page.of(
			HashMapBuilder.put(
				"createBatch",
				ActionUtil.addAction(
					ActionKeys.UPDATE, getClass(), channelId,
					"postChannelPaymentMethodGroupRelBatch",
					contextScopeChecker, contextUser.getUserId(),
					CommerceChannel.class.getName(),
					commerceChannel.getGroupId(),
					HashMapBuilder.put(
						"channelId", String.valueOf(channelId)
					).build(),
					contextUriInfo)
			).build(),
			transform(
				_commercePaymentMethodGroupRelService.
					getCommercePaymentMethodGroupRels(
						commerceChannel.getGroupId(),
						pagination.getStartPosition(),
						pagination.getEndPosition(), null),
				this::_toPaymentMethodGroupRel),
			pagination,
			_commercePaymentMethodGroupRelService.
				getCommercePaymentMethodGroupRelsCount(
					commerceChannel.getGroupId()));
	}

	@Override
	public PaymentMethodGroupRel
			patchChannelByExternalReferenceCodePaymentMethodGroupRel(
				String externalReferenceCode, String paymentIntegrationKey,
				PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		return _toPaymentMethodGroupRel(
			_patchCommercePaymentMethodGroupRel(
				_getCommercePaymentMethodGroupRel(
					externalReferenceCode, paymentIntegrationKey),
				paymentMethodGroupRel));
	}

	@Override
	public PaymentMethodGroupRel
			postChannelByExternalReferenceCodePaymentMethodGroupRel(
				String externalReferenceCode,
				PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		CommerceChannel commerceChannel =
			_commerceChannelLocalService.
				getCommerceChannelByExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId());

		return postChannelPaymentMethodGroupRel(
			commerceChannel.getCommerceChannelId(), paymentMethodGroupRel);
	}

	@Override
	public PaymentMethodGroupRel postChannelPaymentMethodGroupRel(
			Long channelId, PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		CommerceChannel commerceChannel =
			_commerceChannelService.getCommerceChannel(channelId);

		CommercePaymentMethodGroupRel commercePaymentMethodGroupRel =
			_commercePaymentMethodGroupRelService.
				fetchCommercePaymentMethodGroupRel(
					commerceChannel.getGroupId(),
					paymentMethodGroupRel.getPaymentIntegrationKey());

		if (commercePaymentMethodGroupRel != null) {
			return _toPaymentMethodGroupRel(
				_patchCommercePaymentMethodGroupRel(
					commercePaymentMethodGroupRel, paymentMethodGroupRel));
		}

		return _toPaymentMethodGroupRel(
			_addCommercePaymentMethodGroupRel(
				commerceChannel.getGroupId(),
				paymentMethodGroupRel.getPaymentIntegrationKey(),
				paymentMethodGroupRel));
	}

	@Override
	public PaymentMethodGroupRel
			putChannelByExternalReferenceCodePaymentMethodGroupRel(
				String externalReferenceCode, String paymentIntegrationKey,
				PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		CommerceChannel commerceChannel =
			_commerceChannelLocalService.
				getCommerceChannelByExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId());

		CommercePaymentMethodGroupRel commercePaymentMethodGroupRel =
			_commercePaymentMethodGroupRelService.
				fetchCommercePaymentMethodGroupRel(
					commerceChannel.getGroupId(), paymentIntegrationKey);

		if (commercePaymentMethodGroupRel == null) {
			return _toPaymentMethodGroupRel(
				_addCommercePaymentMethodGroupRel(
					commerceChannel.getGroupId(), paymentIntegrationKey,
					paymentMethodGroupRel));
		}

		Map<String, String> descriptionMap =
			paymentMethodGroupRel.getDescription();

		if (descriptionMap == null) {
			descriptionMap = Collections.emptyMap();
		}

		return _toPaymentMethodGroupRel(
			_updateCommercePaymentMethodGroupRel(
				GetterUtil.getBoolean(paymentMethodGroupRel.getActive()),
				commercePaymentMethodGroupRel, descriptionMap,
				paymentMethodGroupRel.getName(), paymentMethodGroupRel,
				GetterUtil.getDouble(paymentMethodGroupRel.getPriority())));
	}

	@Override
	public Page<PaymentMethodGroupRel> read(
			Filter filter, Pagination pagination, Sort[] sorts,
			Map<String, Serializable> parameters, String search)
		throws Exception {

		Page<PaymentMethodGroupRel> page = super.read(
			filter, pagination, sorts, parameters, search);

		for (PaymentMethodGroupRel paymentMethodGroupRel : page.getItems()) {
			Map<String, String> typeSettings =
				paymentMethodGroupRel.getTypeSettings();

			typeSettings.replaceAll((key, value) -> StringPool.BLANK);
		}

		return page;
	}

	private CommercePaymentMethodGroupRel _addCommercePaymentMethodGroupRel(
			long groupId, String paymentIntegrationKey,
			PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		Set<Long> commerceOrderTypeIds = _getCommerceOrderTypeIds(
			paymentMethodGroupRel);
		Set<Long> commerceTermEntryIds = _getCommerceTermEntryIds(
			paymentMethodGroupRel);

		CommercePaymentMethodGroupRel commercePaymentMethodGroupRel =
			_commercePaymentMethodGroupRelService.
				addCommercePaymentMethodGroupRel(
					groupId,
					LanguageUtils.getLocalizedMap(
						paymentMethodGroupRel.getName()),
					LanguageUtils.getLocalizedMap(
						paymentMethodGroupRel.getDescription()),
					GetterUtil.getBoolean(paymentMethodGroupRel.getActive()),
					null, paymentIntegrationKey,
					GetterUtil.getDouble(paymentMethodGroupRel.getPriority()),
					_getTypeSettings(paymentMethodGroupRel, null));

		_updateCommercePaymentMethodGroupRelQualifiers(
			CommerceOrderType.class.getName(), commerceOrderTypeIds,
			commercePaymentMethodGroupRel);
		_updateCommercePaymentMethodGroupRelQualifiers(
			CommerceTermEntry.class.getName(), commerceTermEntryIds,
			commercePaymentMethodGroupRel);

		_addExportImportReportEntry(
			commercePaymentMethodGroupRel, paymentMethodGroupRel);

		return commercePaymentMethodGroupRel;
	}

	private void _addExportImportReportEntry(
			CommercePaymentMethodGroupRel commercePaymentMethodGroupRel,
			PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		if (!ExportImportThreadLocal.isImportInProcess() ||
			(paymentMethodGroupRel.getTypeSettings() == null)) {

			return;
		}

		Map<String, String> typeSettings =
			paymentMethodGroupRel.getTypeSettings();

		Set<String> keys = new TreeSet<>(typeSettings.keySet());

		UnicodeProperties typeSettingsUnicodeProperties =
			_getTypeSettingsUnicodeProperties(
				commercePaymentMethodGroupRel.getTypeSettings());

		keys.removeAll(typeSettingsUnicodeProperties.keySet());

		if (keys.isEmpty()) {
			return;
		}

		CommerceChannel commerceChannel =
			_commerceChannelLocalService.getCommerceChannelByGroupId(
				commercePaymentMethodGroupRel.getGroupId());

		_exportImportReportEntryLocalService.getOrAddExportImportReportEntry(
			0, contextCompany.getCompanyId(),
			commerceChannel.getExternalReferenceCode() + StringPool.POUND +
				commercePaymentMethodGroupRel.getPaymentIntegrationKey(),
			_portal.getClassNameId(CommercePaymentMethodGroupRel.class),
			commercePaymentMethodGroupRel.getCommercePaymentMethodGroupRelId(),
			GetterUtil.getLong(
				ExportImportThreadLocal.getExportImportConfigurationId()),
			ExportImportReportEntryConstants.TYPE_WARNING,
			_language.format(
				LocaleUtil.US,
				"the-following-settings-of-the-payment-method-x-were-not-" +
					"exported-and-must-be-entered-again-x",
				new Object[] {
					commercePaymentMethodGroupRel.getPaymentIntegrationKey(),
					StringUtil.merge(keys, StringPool.COMMA_AND_SPACE)
				},
				false),
			null, "payment-method");
	}

	private Set<Long> _getCommerceOrderTypeIds(
			PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		if (paymentMethodGroupRel.getPaymentMethodGroupRelOrderTypes() ==
				null) {

			return null;
		}

		return SetUtil.fromArray(
			unsafeTransform(
				paymentMethodGroupRel.getPaymentMethodGroupRelOrderTypes(),
				paymentMethodGroupRelOrderType -> {
					CommerceOrderType commerceOrderType =
						PaymentMethodGroupRelOrderTypeUtil.getCommerceOrderType(
							_commerceOrderTypeService,
							contextCompany.getCompanyId(),
							paymentMethodGroupRelOrderType);

					return commerceOrderType.getCommerceOrderTypeId();
				},
				Long.class));
	}

	private CommercePaymentMethodGroupRel _getCommercePaymentMethodGroupRel(
			String externalReferenceCode, String paymentIntegrationKey)
		throws Exception {

		CommerceChannel commerceChannel =
			_commerceChannelLocalService.
				getCommerceChannelByExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId());

		return _commercePaymentMethodGroupRelService.
			getCommercePaymentMethodGroupRel(
				commerceChannel.getGroupId(), paymentIntegrationKey);
	}

	private Set<Long> _getCommerceTermEntryIds(
			PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		if (paymentMethodGroupRel.getPaymentMethodGroupRelTerms() == null) {
			return null;
		}

		return SetUtil.fromArray(
			unsafeTransform(
				paymentMethodGroupRel.getPaymentMethodGroupRelTerms(),
				paymentMethodGroupRelTerm -> {
					CommerceTermEntry commerceTermEntry =
						PaymentMethodGroupRelTermUtil.getCommerceTermEntry(
							_commerceTermEntryService,
							contextCompany.getCompanyId(),
							paymentMethodGroupRelTerm);

					return commerceTermEntry.getCommerceTermEntryId();
				},
				Long.class));
	}

	private String _getTypeSettings(
		PaymentMethodGroupRel paymentMethodGroupRel, String typeSettings) {

		if (paymentMethodGroupRel.getTypeSettings() == null) {
			return typeSettings;
		}

		UnicodeProperties typeSettingsUnicodeProperties =
			UnicodePropertiesBuilder.create(
				paymentMethodGroupRel.getTypeSettings(), true
			).build();

		if ((contextBatchUnsafeBiConsumer != null) ||
			ExportImportThreadLocal.isImportInProcess()) {

			UnicodeProperties currentTypeSettingsUnicodeProperties =
				_getTypeSettingsUnicodeProperties(typeSettings);

			typeSettingsUnicodeProperties.replaceAll(
				(key, value) -> {
					if (Validator.isNull(value)) {
						return currentTypeSettingsUnicodeProperties.get(key);
					}

					return value;
				});
		}

		return typeSettingsUnicodeProperties.toString();
	}

	private UnicodeProperties _getTypeSettingsUnicodeProperties(
		String typeSettings) {

		return UnicodePropertiesBuilder.create(
			true
		).fastLoad(
			typeSettings
		).build();
	}

	private CommercePaymentMethodGroupRel _patchCommercePaymentMethodGroupRel(
			CommercePaymentMethodGroupRel commercePaymentMethodGroupRel,
			PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		Map<String, String> descriptionMap =
			paymentMethodGroupRel.getDescription();

		if (descriptionMap == null) {
			descriptionMap = LanguageUtils.getLanguageIdMap(
				commercePaymentMethodGroupRel.getDescriptionMap());
		}

		Map<String, String> nameMap = paymentMethodGroupRel.getName();

		if (nameMap == null) {
			nameMap = LanguageUtils.getLanguageIdMap(
				commercePaymentMethodGroupRel.getNameMap());
		}

		return _updateCommercePaymentMethodGroupRel(
			GetterUtil.getBoolean(
				paymentMethodGroupRel.getActive(),
				commercePaymentMethodGroupRel.isActive()),
			commercePaymentMethodGroupRel, descriptionMap, nameMap,
			paymentMethodGroupRel,
			GetterUtil.getDouble(
				paymentMethodGroupRel.getPriority(),
				commercePaymentMethodGroupRel.getPriority()));
	}

	private PaymentMethodGroupRel _toPaymentMethodGroupRel(
			CommercePaymentMethodGroupRel commercePaymentMethodGroupRel)
		throws Exception {

		return _paymentMethodGroupRelDTOConverter.toDTO(
			new DefaultDTOConverterContext(
				contextAcceptLanguage.isAcceptAllLanguages(), null,
				_dtoConverterRegistry,
				commercePaymentMethodGroupRel.
					getCommercePaymentMethodGroupRelId(),
				contextAcceptLanguage.getPreferredLocale(), contextUriInfo,
				contextUser),
			commercePaymentMethodGroupRel);
	}

	private CommercePaymentMethodGroupRel _updateCommercePaymentMethodGroupRel(
			boolean active,
			CommercePaymentMethodGroupRel commercePaymentMethodGroupRel,
			Map<String, String> descriptionMap, Map<String, String> nameMap,
			PaymentMethodGroupRel paymentMethodGroupRel, double priority)
		throws Exception {

		Set<Long> commerceOrderTypeIds = _getCommerceOrderTypeIds(
			paymentMethodGroupRel);
		Set<Long> commerceTermEntryIds = _getCommerceTermEntryIds(
			paymentMethodGroupRel);

		commercePaymentMethodGroupRel =
			_commercePaymentMethodGroupRelService.
				updateCommercePaymentMethodGroupRel(
					commercePaymentMethodGroupRel.
						getCommercePaymentMethodGroupRelId(),
					LanguageUtils.getLocalizedMap(nameMap),
					LanguageUtils.getLocalizedMap(descriptionMap), null,
					priority, active);

		if (paymentMethodGroupRel.getTypeSettings() != null) {
			commercePaymentMethodGroupRel.setTypeSettings(
				_getTypeSettings(
					paymentMethodGroupRel,
					commercePaymentMethodGroupRel.getTypeSettings()));

			commercePaymentMethodGroupRel =
				_commercePaymentMethodGroupRelService.
					updateCommercePaymentMethodGroupRel(
						commercePaymentMethodGroupRel);
		}

		_updateCommercePaymentMethodGroupRelQualifiers(
			CommerceOrderType.class.getName(), commerceOrderTypeIds,
			commercePaymentMethodGroupRel);
		_updateCommercePaymentMethodGroupRelQualifiers(
			CommerceTermEntry.class.getName(), commerceTermEntryIds,
			commercePaymentMethodGroupRel);

		_addExportImportReportEntry(
			commercePaymentMethodGroupRel, paymentMethodGroupRel);

		return commercePaymentMethodGroupRel;
	}

	private void _updateCommercePaymentMethodGroupRelQualifiers(
			String className, Set<Long> classPKs,
			CommercePaymentMethodGroupRel commercePaymentMethodGroupRel)
		throws Exception {

		if (classPKs == null) {
			return;
		}

		for (CommercePaymentMethodGroupRelQualifier
				commercePaymentMethodGroupRelQualifier :
					_commercePaymentMethodGroupRelQualifierService.
						getCommercePaymentMethodGroupRelQualifiers(
							className,
							commercePaymentMethodGroupRel.
								getCommercePaymentMethodGroupRelId())) {

			if (classPKs.remove(
					commercePaymentMethodGroupRelQualifier.getClassPK())) {

				continue;
			}

			_commercePaymentMethodGroupRelQualifierService.
				deleteCommercePaymentMethodGroupRelQualifier(
					commercePaymentMethodGroupRelQualifier.
						getCommercePaymentMethodGroupRelQualifierId());
		}

		for (long classPK : classPKs) {
			_commercePaymentMethodGroupRelQualifierService.
				addCommercePaymentMethodGroupRelQualifier(
					className, classPK,
					commercePaymentMethodGroupRel.
						getCommercePaymentMethodGroupRelId());
		}
	}

	@Reference
	private CommerceChannelLocalService _commerceChannelLocalService;

	@Reference
	private CommerceChannelService _commerceChannelService;

	@Reference
	private CommerceOrderTypeService _commerceOrderTypeService;

	@Reference
	private CommercePaymentMethodGroupRelQualifierService
		_commercePaymentMethodGroupRelQualifierService;

	@Reference
	private CommercePaymentMethodGroupRelService
		_commercePaymentMethodGroupRelService;

	@Reference
	private CommerceTermEntryService _commerceTermEntryService;

	@Reference
	private DTOConverterRegistry _dtoConverterRegistry;

	@Reference
	private ExportImportReportEntryLocalService
		_exportImportReportEntryLocalService;

	@Reference
	private Language _language;

	@Reference(
		target = "(component.name=com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter.PaymentMethodGroupRelDTOConverter)"
	)
	private DTOConverter<CommercePaymentMethodGroupRel, PaymentMethodGroupRel>
		_paymentMethodGroupRelDTOConverter;

	@Reference
	private Portal _portal;

}