/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter;

import com.liferay.commerce.inventory.model.CommerceInventoryWarehouse;
import com.liferay.commerce.inventory.service.CommerceInventoryWarehouseLocalService;
import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.commerce.model.CommerceShippingMethod;
import com.liferay.commerce.service.CommerceShippingMethodLocalService;
import com.liferay.commerce.shipping.engine.fixed.exception.NoSuchShippingFixedOptionException;
import com.liferay.commerce.shipping.engine.fixed.model.CommerceShippingFixedOption;
import com.liferay.commerce.shipping.engine.fixed.model.CommerceShippingFixedOptionQualifier;
import com.liferay.commerce.shipping.engine.fixed.model.CommerceShippingFixedOptionRel;
import com.liferay.commerce.shipping.engine.fixed.service.CommerceShippingFixedOptionQualifierService;
import com.liferay.commerce.shipping.engine.fixed.service.CommerceShippingFixedOptionRelService;
import com.liferay.commerce.shipping.engine.fixed.service.CommerceShippingFixedOptionService;
import com.liferay.commerce.term.model.CommerceTermEntry;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.ShippingFixedOption;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.ShippingFixedOptionOrderType;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.ShippingFixedOptionRel;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.ShippingFixedOptionTerm;
import com.liferay.headless.commerce.core.util.LanguageUtils;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.model.Country;
import com.liferay.portal.kernel.model.Region;
import com.liferay.portal.kernel.service.CountryLocalService;
import com.liferay.portal.kernel.service.RegionLocalService;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DTOConverterContext;
import com.liferay.portal.vulcan.dto.converter.DefaultDTOConverterContext;

import java.math.BigDecimal;

import java.util.List;
import java.util.Objects;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Matyas Wollner
 */
@Component(
	property = "dto.class.name=com.liferay.commerce.shipping.engine.fixed.model.CommerceShippingFixedOption",
	service = DTOConverter.class
)
public class ShippingFixedOptionDTOConverter
	implements DTOConverter<CommerceShippingFixedOption, ShippingFixedOption> {

	@Override
	public String getContentType() {
		return ShippingFixedOption.class.getSimpleName();
	}

	@Override
	public ShippingFixedOption toDTO(DTOConverterContext dtoConverterContext)
		throws Exception {

		CommerceShippingFixedOption commerceShippingFixedOption =
			_commerceShippingFixedOptionService.
				fetchCommerceShippingFixedOption(
					(Long)dtoConverterContext.getId());

		if (commerceShippingFixedOption == null) {
			throw new NoSuchShippingFixedOptionException();
		}

		List<CommerceShippingFixedOptionQualifier>
			commerceShippingFixedOptionQualifiers =
				_commerceShippingFixedOptionQualifierService.
					getCommerceShippingFixedOptionQualifiers(
						commerceShippingFixedOption.
							getCommerceShippingFixedOptionId());
		CommerceShippingMethod commerceShippingMethod =
			_commerceShippingMethodLocalService.getCommerceShippingMethod(
				commerceShippingFixedOption.getCommerceShippingMethodId());

		return new ShippingFixedOption() {
			{
				setAmount(
					() -> _toDouble(commerceShippingFixedOption.getAmount()));
				setDescription(
					() -> LanguageUtils.getLanguageIdMap(
						commerceShippingFixedOption.getDescriptionMap()));
				setId(
					commerceShippingFixedOption::
						getCommerceShippingFixedOptionId);
				setKey(commerceShippingFixedOption::getKey);
				setName(
					() -> LanguageUtils.getLanguageIdMap(
						commerceShippingFixedOption.getNameMap()));
				setPriority(commerceShippingFixedOption::getPriority);
				setShippingFixedOptionOrderTypes(
					() -> TransformUtil.transformToArray(
						commerceShippingFixedOptionQualifiers,
						commerceShippingFixedOptionQualifier -> {
							if (!Objects.equals(
									commerceShippingFixedOptionQualifier.
										getClassName(),
									CommerceOrderType.class.getName())) {

								return null;
							}

							return _shippingFixedOptionOrderTypeDTOConverter.
								toDTO(
									new DefaultDTOConverterContext(
										commerceShippingFixedOptionQualifier.
											getCommerceShippingFixedOptionQualifierId(),
										dtoConverterContext.getLocale()));
						},
						ShippingFixedOptionOrderType.class));
				setShippingFixedOptionRels(
					() -> TransformUtil.transformToArray(
						_commerceShippingFixedOptionRelService.
							getCommerceShippingFixedOptionRels(
								commerceShippingFixedOption.
									getCommerceShippingFixedOptionId(),
								commerceShippingFixedOption.
									getCommerceShippingMethodId(),
								QueryUtil.ALL_POS, QueryUtil.ALL_POS, null),
						commerceShippingFixedOptionRel ->
							_toShippingFixedOptionRel(
								commerceShippingFixedOptionRel),
						ShippingFixedOptionRel.class));
				setShippingFixedOptionTerms(
					() -> TransformUtil.transformToArray(
						commerceShippingFixedOptionQualifiers,
						commerceShippingFixedOptionQualifier -> {
							if (!Objects.equals(
									commerceShippingFixedOptionQualifier.
										getClassName(),
									CommerceTermEntry.class.getName())) {

								return null;
							}

							return _shippingFixedOptionTermDTOConverter.toDTO(
								new DefaultDTOConverterContext(
									commerceShippingFixedOptionQualifier.
										getCommerceShippingFixedOptionQualifierId(),
									dtoConverterContext.getLocale()));
						},
						ShippingFixedOptionTerm.class));
				setShippingMethodExternalReferenceCode(
					commerceShippingMethod::getExternalReferenceCode);
				setShippingMethodId(
					commerceShippingMethod::getCommerceShippingMethodId);
			}
		};
	}

	private Double _toDouble(BigDecimal bigDecimal) {
		if (bigDecimal == null) {
			return null;
		}

		return bigDecimal.doubleValue();
	}

	private ShippingFixedOptionRel _toShippingFixedOptionRel(
		CommerceShippingFixedOptionRel commerceShippingFixedOptionRel) {

		CommerceInventoryWarehouse commerceInventoryWarehouse =
			_commerceInventoryWarehouseLocalService.
				fetchCommerceInventoryWarehouse(
					commerceShippingFixedOptionRel.
						getCommerceInventoryWarehouseId());
		Country country = _countryLocalService.fetchCountry(
			commerceShippingFixedOptionRel.getCountryId());
		Region region = _regionLocalService.fetchRegion(
			commerceShippingFixedOptionRel.getRegionId());

		return new ShippingFixedOptionRel() {
			{
				setCountryISOCode(
					() -> {
						if (country == null) {
							return null;
						}

						return country.getA2();
					});
				setFixedPrice(
					() -> _toDouble(
						commerceShippingFixedOptionRel.getFixedPrice()));
				setId(
					commerceShippingFixedOptionRel::
						getCommerceShippingFixedOptionRelId);
				setRatePercentage(
					commerceShippingFixedOptionRel::getRatePercentage);
				setRateUnitWeightPrice(
					() -> _toDouble(
						commerceShippingFixedOptionRel.
							getRateUnitWeightPrice()));
				setRegionISOCode(
					() -> {
						if (region == null) {
							return null;
						}

						return region.getRegionCode();
					});
				setWarehouseExternalReferenceCode(
					() -> {
						if (commerceInventoryWarehouse == null) {
							return null;
						}

						return commerceInventoryWarehouse.
							getExternalReferenceCode();
					});
				setWarehouseId(
					() -> {
						if (commerceInventoryWarehouse == null) {
							return null;
						}

						return commerceInventoryWarehouse.
							getCommerceInventoryWarehouseId();
					});
				setWeightFrom(commerceShippingFixedOptionRel::getWeightFrom);
				setWeightTo(commerceShippingFixedOptionRel::getWeightTo);
				setZip(commerceShippingFixedOptionRel::getZip);
			}
		};
	}

	@Reference
	private CommerceInventoryWarehouseLocalService
		_commerceInventoryWarehouseLocalService;

	@Reference
	private CommerceShippingFixedOptionQualifierService
		_commerceShippingFixedOptionQualifierService;

	@Reference
	private CommerceShippingFixedOptionRelService
		_commerceShippingFixedOptionRelService;

	@Reference
	private CommerceShippingFixedOptionService
		_commerceShippingFixedOptionService;

	@Reference
	private CommerceShippingMethodLocalService
		_commerceShippingMethodLocalService;

	@Reference
	private CountryLocalService _countryLocalService;

	@Reference
	private RegionLocalService _regionLocalService;

	@Reference(
		target = "(component.name=com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter.ShippingFixedOptionOrderTypeDTOConverter)"
	)
	private DTOConverter
		<CommerceShippingFixedOptionQualifier, ShippingFixedOptionOrderType>
			_shippingFixedOptionOrderTypeDTOConverter;

	@Reference(
		target = "(component.name=com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter.ShippingFixedOptionTermDTOConverter)"
	)
	private DTOConverter
		<CommerceShippingFixedOptionQualifier, ShippingFixedOptionTerm>
			_shippingFixedOptionTermDTOConverter;

}