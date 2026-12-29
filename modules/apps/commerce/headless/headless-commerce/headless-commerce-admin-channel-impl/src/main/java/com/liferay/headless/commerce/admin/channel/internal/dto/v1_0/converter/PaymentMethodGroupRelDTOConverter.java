/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter;

import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.commerce.payment.model.CommercePaymentMethodGroupRel;
import com.liferay.commerce.payment.model.CommercePaymentMethodGroupRelQualifier;
import com.liferay.commerce.payment.service.CommercePaymentMethodGroupRelQualifierService;
import com.liferay.commerce.term.model.CommerceTermEntry;
import com.liferay.exportimport.kernel.lar.ExportImportThreadLocal;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.PaymentMethodGroupRel;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.PaymentMethodGroupRelOrderType;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.PaymentMethodGroupRelTerm;
import com.liferay.headless.commerce.core.util.LanguageUtils;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.UnicodePropertiesBuilder;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DTOConverterContext;
import com.liferay.portal.vulcan.dto.converter.DefaultDTOConverterContext;

import java.util.Map;
import java.util.TreeMap;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Lianne Louie
 */
@Component(
	property = "dto.class.name=com.liferay.commerce.payment.model.CommercePaymentMethodGroupRel",
	service = DTOConverter.class
)
public class PaymentMethodGroupRelDTOConverter
	implements DTOConverter
		<CommercePaymentMethodGroupRel, PaymentMethodGroupRel> {

	@Override
	public String getContentType() {
		return PaymentMethodGroupRel.class.getSimpleName();
	}

	@Override
	public PaymentMethodGroupRel toDTO(
			DTOConverterContext dtoConverterContext,
			CommercePaymentMethodGroupRel commercePaymentMethodGroupRel)
		throws Exception {

		return new PaymentMethodGroupRel() {
			{
				setActive(commercePaymentMethodGroupRel::isActive);
				setDescription(
					() -> LanguageUtils.getLanguageIdMap(
						commercePaymentMethodGroupRel.getDescriptionMap()));
				setId(
					commercePaymentMethodGroupRel::
						getCommercePaymentMethodGroupRelId);
				setName(
					() -> LanguageUtils.getLanguageIdMap(
						commercePaymentMethodGroupRel.getNameMap()));
				setPaymentIntegrationKey(
					commercePaymentMethodGroupRel::getPaymentIntegrationKey);
				setPaymentMethodGroupRelOrderTypes(
					() -> TransformUtil.transformToArray(
						_commercePaymentMethodGroupRelQualifierService.
							getCommercePaymentMethodGroupRelQualifiers(
								CommerceOrderType.class.getName(),
								commercePaymentMethodGroupRel.
									getCommercePaymentMethodGroupRelId()),
						commercePaymentMethodGroupRelQualifier ->
							_paymentMethodGroupRelOrderTypeDTOConverter.toDTO(
								_getDTOConverterContext(
									commercePaymentMethodGroupRelQualifier,
									dtoConverterContext)),
						PaymentMethodGroupRelOrderType.class));
				setPaymentMethodGroupRelTerms(
					() -> TransformUtil.transformToArray(
						_commercePaymentMethodGroupRelQualifierService.
							getCommercePaymentMethodGroupRelQualifiers(
								CommerceTermEntry.class.getName(),
								commercePaymentMethodGroupRel.
									getCommercePaymentMethodGroupRelId()),
						commercePaymentMethodGroupRelQualifier ->
							_paymentMethodGroupRelTermDTOConverter.toDTO(
								_getDTOConverterContext(
									commercePaymentMethodGroupRelQualifier,
									dtoConverterContext)),
						PaymentMethodGroupRelTerm.class));
				setPriority(commercePaymentMethodGroupRel::getPriority);
				setTypeSettings(
					() -> _getTypeSettings(commercePaymentMethodGroupRel));
			}
		};
	}

	private DTOConverterContext _getDTOConverterContext(
		CommercePaymentMethodGroupRelQualifier
			commercePaymentMethodGroupRelQualifier,
		DTOConverterContext dtoConverterContext) {

		return new DefaultDTOConverterContext(
			dtoConverterContext.isAcceptAllLanguages(), null,
			dtoConverterContext.getDTOConverterRegistry(),
			commercePaymentMethodGroupRelQualifier.
				getCommercePaymentMethodGroupRelQualifierId(),
			dtoConverterContext.getLocale(), dtoConverterContext.getUriInfo(),
			dtoConverterContext.getUser());
	}

	private Map<String, String> _getTypeSettings(
		CommercePaymentMethodGroupRel commercePaymentMethodGroupRel) {

		Map<String, String> typeSettings = new TreeMap<>(
			UnicodePropertiesBuilder.create(
				true
			).fastLoad(
				commercePaymentMethodGroupRel.getTypeSettings()
			).build());

		if (ExportImportThreadLocal.isExportInProcess()) {
			typeSettings.replaceAll((key, value) -> StringPool.BLANK);
		}

		return typeSettings;
	}

	@Reference
	private CommercePaymentMethodGroupRelQualifierService
		_commercePaymentMethodGroupRelQualifierService;

	@Reference(
		target = "(component.name=com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter.PaymentMethodGroupRelOrderTypeDTOConverter)"
	)
	private DTOConverter
		<CommercePaymentMethodGroupRelQualifier, PaymentMethodGroupRelOrderType>
			_paymentMethodGroupRelOrderTypeDTOConverter;

	@Reference(
		target = "(component.name=com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter.PaymentMethodGroupRelTermDTOConverter)"
	)
	private DTOConverter
		<CommercePaymentMethodGroupRelQualifier, PaymentMethodGroupRelTerm>
			_paymentMethodGroupRelTermDTOConverter;

}