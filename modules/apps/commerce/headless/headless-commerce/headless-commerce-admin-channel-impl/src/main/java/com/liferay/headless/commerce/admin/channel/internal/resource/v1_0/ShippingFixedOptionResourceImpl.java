/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.internal.resource.v1_0;

import com.liferay.commerce.exception.NoSuchOrderTypeException;
import com.liferay.commerce.exception.NoSuchShippingMethodException;
import com.liferay.commerce.inventory.exception.NoSuchInventoryWarehouseException;
import com.liferay.commerce.inventory.model.CommerceInventoryWarehouse;
import com.liferay.commerce.inventory.service.CommerceInventoryWarehouseService;
import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.commerce.model.CommerceShippingMethod;
import com.liferay.commerce.service.CommerceOrderTypeService;
import com.liferay.commerce.service.CommerceShippingMethodService;
import com.liferay.commerce.shipping.engine.fixed.exception.CommerceShippingFixedOptionKeyException;
import com.liferay.commerce.shipping.engine.fixed.exception.NoSuchShippingFixedOptionException;
import com.liferay.commerce.shipping.engine.fixed.model.CommerceShippingFixedOption;
import com.liferay.commerce.shipping.engine.fixed.model.CommerceShippingFixedOptionQualifier;
import com.liferay.commerce.shipping.engine.fixed.model.CommerceShippingFixedOptionRel;
import com.liferay.commerce.shipping.engine.fixed.service.CommerceShippingFixedOptionQualifierService;
import com.liferay.commerce.shipping.engine.fixed.service.CommerceShippingFixedOptionRelService;
import com.liferay.commerce.shipping.engine.fixed.service.CommerceShippingFixedOptionService;
import com.liferay.commerce.shipping.engine.fixed.util.comparator.CommerceShippingFixedOptionPriorityComparator;
import com.liferay.commerce.term.exception.NoSuchTermEntryException;
import com.liferay.commerce.term.model.CommerceTermEntry;
import com.liferay.commerce.term.service.CommerceTermEntryService;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.ShippingFixedOption;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.ShippingFixedOptionOrderType;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.ShippingFixedOptionRel;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.ShippingFixedOptionTerm;
import com.liferay.headless.commerce.admin.channel.resource.v1_0.ShippingFixedOptionResource;
import com.liferay.headless.commerce.core.util.LanguageUtils;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.model.Country;
import com.liferay.portal.kernel.model.Region;
import com.liferay.portal.kernel.service.CountryService;
import com.liferay.portal.kernel.service.RegionService;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DefaultDTOConverterContext;
import com.liferay.portal.vulcan.pagination.Page;
import com.liferay.portal.vulcan.pagination.Pagination;

import java.math.BigDecimal;

import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ServiceScope;

/**
 * @author Matyas Wollner
 */
@Component(
	properties = "OSGI-INF/liferay/rest/v1_0/shipping-fixed-option.properties",
	scope = ServiceScope.PROTOTYPE, service = ShippingFixedOptionResource.class
)
public class ShippingFixedOptionResourceImpl
	extends BaseShippingFixedOptionResourceImpl {

	@Override
	public void deleteShippingFixedOptionByKey(String key) throws Exception {
		CommerceShippingFixedOption commerceShippingFixedOption =
			_getCommerceShippingFixedOption(key);

		_commerceShippingFixedOptionService.deleteCommerceShippingFixedOption(
			commerceShippingFixedOption.getCommerceShippingFixedOptionId());
	}

	@Override
	public ShippingFixedOption getShippingFixedOptionByKey(String key)
		throws Exception {

		return _toShippingFixedOption(_getCommerceShippingFixedOption(key));
	}

	@Override
	public Page<ShippingFixedOption>
			getShippingMethodByExternalReferenceCodeShippingFixedOptionsPage(
				String externalReferenceCode, Pagination pagination)
		throws Exception {

		CommerceShippingMethod commerceShippingMethod =
			_getCommerceShippingMethod(externalReferenceCode);

		return Page.of(
			transform(
				_commerceShippingFixedOptionService.
					getCommerceShippingFixedOptions(
						commerceShippingMethod.getCommerceShippingMethodId(),
						pagination.getStartPosition(),
						pagination.getEndPosition(),
						CommerceShippingFixedOptionPriorityComparator.
							getInstance(true)),
				this::_toShippingFixedOption),
			pagination,
			_commerceShippingFixedOptionService.
				getCommerceShippingFixedOptionsCount(
					commerceShippingMethod.getCommerceShippingMethodId()));
	}

	@Override
	public ShippingFixedOption patchShippingFixedOptionByKey(
			String key, ShippingFixedOption shippingFixedOption)
		throws Exception {

		return _toShippingFixedOption(
			_updateCommerceShippingFixedOption(
				_getCommerceShippingFixedOption(key), shippingFixedOption));
	}

	@Override
	public ShippingFixedOption
			postShippingMethodByExternalReferenceCodeShippingFixedOption(
				String externalReferenceCode,
				ShippingFixedOption shippingFixedOption)
		throws Exception {

		CommerceShippingFixedOption commerceShippingFixedOption =
			_commerceShippingFixedOptionService.
				fetchCommerceShippingFixedOption(
					contextCompany.getCompanyId(),
					shippingFixedOption.getKey());
		CommerceShippingMethod commerceShippingMethod =
			_getCommerceShippingMethod(externalReferenceCode);

		if (commerceShippingFixedOption == null) {
			return _toShippingFixedOption(
				_addCommerceShippingFixedOption(
					commerceShippingMethod, shippingFixedOption.getKey(),
					shippingFixedOption));
		}

		if (commerceShippingFixedOption.getCommerceShippingMethodId() !=
				commerceShippingMethod.getCommerceShippingMethodId()) {

			throw new CommerceShippingFixedOptionKeyException();
		}

		return _toShippingFixedOption(
			_updateCommerceShippingFixedOption(
				commerceShippingFixedOption, shippingFixedOption));
	}

	@Override
	public ShippingFixedOption putShippingFixedOptionByKey(
			String key, ShippingFixedOption shippingFixedOption)
		throws Exception {

		CommerceShippingFixedOption commerceShippingFixedOption =
			_commerceShippingFixedOptionService.
				fetchCommerceShippingFixedOption(
					contextCompany.getCompanyId(), key);

		if (commerceShippingFixedOption == null) {
			return _toShippingFixedOption(
				_addCommerceShippingFixedOption(
					_getCommerceShippingMethod(
						shippingFixedOption.
							getShippingMethodExternalReferenceCode()),
					key, shippingFixedOption));
		}

		return _toShippingFixedOption(
			_updateCommerceShippingFixedOption(
				commerceShippingFixedOption, shippingFixedOption));
	}

	private CommerceShippingFixedOption _addCommerceShippingFixedOption(
			CommerceShippingMethod commerceShippingMethod, String key,
			ShippingFixedOption shippingFixedOption)
		throws Exception {

		CommerceShippingFixedOption commerceShippingFixedOption =
			_commerceShippingFixedOptionService.addCommerceShippingFixedOption(
				commerceShippingMethod.getGroupId(),
				commerceShippingMethod.getCommerceShippingMethodId(),
				BigDecimal.valueOf(
					GetterUtil.getDouble(shippingFixedOption.getAmount())),
				LanguageUtils.getLocalizedMap(
					shippingFixedOption.getDescription()),
				key,
				LanguageUtils.getLocalizedMap(shippingFixedOption.getName()),
				GetterUtil.getDouble(shippingFixedOption.getPriority()));

		_updateNestedFields(commerceShippingFixedOption, shippingFixedOption);

		return commerceShippingFixedOption;
	}

	private long _getCommerceInventoryWarehouseId(
			ShippingFixedOptionRel shippingFixedOptionRel)
		throws Exception {

		String warehouseExternalReferenceCode =
			shippingFixedOptionRel.getWarehouseExternalReferenceCode();

		if (Validator.isNull(warehouseExternalReferenceCode)) {
			return GetterUtil.getLong(shippingFixedOptionRel.getWarehouseId());
		}

		CommerceInventoryWarehouse commerceInventoryWarehouse =
			_commerceInventoryWarehouseService.
				fetchCommerceInventoryWarehouseByExternalReferenceCode(
					warehouseExternalReferenceCode,
					contextCompany.getCompanyId());

		if (commerceInventoryWarehouse == null) {
			throw new NoSuchInventoryWarehouseException();
		}

		return commerceInventoryWarehouse.getCommerceInventoryWarehouseId();
	}

	private long _getCommerceOrderTypeId(
			ShippingFixedOptionOrderType shippingFixedOptionOrderType)
		throws Exception {

		String orderTypeExternalReferenceCode =
			shippingFixedOptionOrderType.getOrderTypeExternalReferenceCode();

		if (Validator.isNull(orderTypeExternalReferenceCode)) {
			CommerceOrderType commerceOrderType =
				_commerceOrderTypeService.getCommerceOrderType(
					GetterUtil.getLong(
						shippingFixedOptionOrderType.getOrderTypeId()));

			return commerceOrderType.getCommerceOrderTypeId();
		}

		CommerceOrderType commerceOrderType =
			_commerceOrderTypeService.
				fetchCommerceOrderTypeByExternalReferenceCode(
					orderTypeExternalReferenceCode,
					contextCompany.getCompanyId());

		if (commerceOrderType == null) {
			throw new NoSuchOrderTypeException();
		}

		return commerceOrderType.getCommerceOrderTypeId();
	}

	private CommerceShippingFixedOption _getCommerceShippingFixedOption(
			String key)
		throws Exception {

		CommerceShippingFixedOption commerceShippingFixedOption =
			_commerceShippingFixedOptionService.
				fetchCommerceShippingFixedOption(
					contextCompany.getCompanyId(), key);

		if (commerceShippingFixedOption == null) {
			throw new NoSuchShippingFixedOptionException();
		}

		return commerceShippingFixedOption;
	}

	private CommerceShippingMethod _getCommerceShippingMethod(
			String externalReferenceCode)
		throws Exception {

		CommerceShippingMethod commerceShippingMethod =
			_commerceShippingMethodService.
				fetchCommerceShippingMethodByExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId());

		if (commerceShippingMethod == null) {
			throw new NoSuchShippingMethodException();
		}

		return commerceShippingMethod;
	}

	private long _getCommerceTermEntryId(
			ShippingFixedOptionTerm shippingFixedOptionTerm)
		throws Exception {

		String termExternalReferenceCode =
			shippingFixedOptionTerm.getTermExternalReferenceCode();

		if (Validator.isNull(termExternalReferenceCode)) {
			CommerceTermEntry commerceTermEntry =
				_commerceTermEntryService.getCommerceTermEntry(
					GetterUtil.getLong(shippingFixedOptionTerm.getTermId()));

			return commerceTermEntry.getCommerceTermEntryId();
		}

		CommerceTermEntry commerceTermEntry =
			_commerceTermEntryService.
				fetchCommerceTermEntryByExternalReferenceCode(
					contextCompany.getCompanyId(), termExternalReferenceCode);

		if (commerceTermEntry == null) {
			throw new NoSuchTermEntryException();
		}

		return commerceTermEntry.getCommerceTermEntryId();
	}

	private ShippingFixedOption _toShippingFixedOption(
			CommerceShippingFixedOption commerceShippingFixedOption)
		throws Exception {

		return _shippingFixedOptionDTOConverter.toDTO(
			new DefaultDTOConverterContext(
				commerceShippingFixedOption.getCommerceShippingFixedOptionId(),
				contextAcceptLanguage.getPreferredLocale()));
	}

	private CommerceShippingFixedOption _updateCommerceShippingFixedOption(
			CommerceShippingFixedOption commerceShippingFixedOption,
			ShippingFixedOption shippingFixedOption)
		throws Exception {

		Map<String, String> descriptionMap =
			shippingFixedOption.getDescription();

		if (descriptionMap == null) {
			descriptionMap = LanguageUtils.getLanguageIdMap(
				commerceShippingFixedOption.getDescriptionMap());
		}

		Map<String, String> nameMap = shippingFixedOption.getName();

		if (nameMap == null) {
			nameMap = LanguageUtils.getLanguageIdMap(
				commerceShippingFixedOption.getNameMap());
		}

		commerceShippingFixedOption =
			_commerceShippingFixedOptionService.
				updateCommerceShippingFixedOption(
					commerceShippingFixedOption.
						getCommerceShippingFixedOptionId(),
					(shippingFixedOption.getAmount() != null) ?
						BigDecimal.valueOf(shippingFixedOption.getAmount()) :
							commerceShippingFixedOption.getAmount(),
					LanguageUtils.getLocalizedMap(descriptionMap),
					commerceShippingFixedOption.getKey(),
					LanguageUtils.getLocalizedMap(nameMap),
					GetterUtil.getDouble(
						shippingFixedOption.getPriority(),
						commerceShippingFixedOption.getPriority()));

		_updateNestedFields(commerceShippingFixedOption, shippingFixedOption);

		return commerceShippingFixedOption;
	}

	private void _updateCommerceShippingFixedOptionQualifiers(
			String className, Set<Long> classPKs,
			long commerceShippingFixedOptionId)
		throws Exception {

		for (CommerceShippingFixedOptionQualifier
				commerceShippingFixedOptionQualifier :
					_commerceShippingFixedOptionQualifierService.
						getCommerceShippingFixedOptionQualifiers(
							commerceShippingFixedOptionId)) {

			if (!Objects.equals(
					commerceShippingFixedOptionQualifier.getClassName(),
					className) ||
				classPKs.remove(
					commerceShippingFixedOptionQualifier.getClassPK())) {

				continue;
			}

			_commerceShippingFixedOptionQualifierService.
				deleteCommerceShippingFixedOptionQualifier(
					commerceShippingFixedOptionQualifier.
						getCommerceShippingFixedOptionQualifierId());
		}

		for (long classPK : classPKs) {
			_commerceShippingFixedOptionQualifierService.
				addCommerceShippingFixedOptionQualifier(
					className, classPK, commerceShippingFixedOptionId);
		}
	}

	private void _updateCommerceShippingFixedOptionRels(
			CommerceShippingFixedOption commerceShippingFixedOption,
			ShippingFixedOptionRel[] shippingFixedOptionRels)
		throws Exception {

		for (CommerceShippingFixedOptionRel commerceShippingFixedOptionRel :
				_commerceShippingFixedOptionRelService.
					getCommerceShippingFixedOptionRels(
						commerceShippingFixedOption.
							getCommerceShippingFixedOptionId(),
						commerceShippingFixedOption.
							getCommerceShippingMethodId(),
						QueryUtil.ALL_POS, QueryUtil.ALL_POS, null)) {

			_commerceShippingFixedOptionRelService.
				deleteCommerceShippingFixedOptionRel(
					commerceShippingFixedOptionRel.
						getCommerceShippingFixedOptionRelId());
		}

		for (ShippingFixedOptionRel shippingFixedOptionRel :
				shippingFixedOptionRels) {

			long countryId = 0;
			long regionId = 0;

			if (Validator.isNotNull(
					shippingFixedOptionRel.getCountryISOCode())) {

				Country country = _countryService.getCountryByA2(
					contextCompany.getCompanyId(),
					shippingFixedOptionRel.getCountryISOCode());

				countryId = country.getCountryId();

				if (Validator.isNotNull(
						shippingFixedOptionRel.getRegionISOCode())) {

					Region region = _regionService.getRegion(
						countryId, shippingFixedOptionRel.getRegionISOCode());

					regionId = region.getRegionId();
				}
			}

			_commerceShippingFixedOptionRelService.
				addCommerceShippingFixedOptionRel(
					commerceShippingFixedOption.getGroupId(),
					_getCommerceInventoryWarehouseId(shippingFixedOptionRel),
					commerceShippingFixedOption.
						getCommerceShippingFixedOptionId(),
					commerceShippingFixedOption.getCommerceShippingMethodId(),
					countryId, regionId,
					BigDecimal.valueOf(
						GetterUtil.getDouble(
							shippingFixedOptionRel.getFixedPrice())),
					GetterUtil.getDouble(
						shippingFixedOptionRel.getRatePercentage()),
					BigDecimal.valueOf(
						GetterUtil.getDouble(
							shippingFixedOptionRel.getRateUnitWeightPrice())),
					GetterUtil.getDouble(
						shippingFixedOptionRel.getWeightFrom()),
					GetterUtil.getDouble(shippingFixedOptionRel.getWeightTo()),
					shippingFixedOptionRel.getZip());
		}
	}

	private void _updateNestedFields(
			CommerceShippingFixedOption commerceShippingFixedOption,
			ShippingFixedOption shippingFixedOption)
		throws Exception {

		if (shippingFixedOption.getShippingFixedOptionOrderTypes() != null) {
			Set<Long> classPKs = new HashSet<>();

			for (ShippingFixedOptionOrderType shippingFixedOptionOrderType :
					shippingFixedOption.getShippingFixedOptionOrderTypes()) {

				classPKs.add(
					_getCommerceOrderTypeId(shippingFixedOptionOrderType));
			}

			_updateCommerceShippingFixedOptionQualifiers(
				CommerceOrderType.class.getName(), classPKs,
				commerceShippingFixedOption.getCommerceShippingFixedOptionId());
		}

		if (shippingFixedOption.getShippingFixedOptionRels() != null) {
			_updateCommerceShippingFixedOptionRels(
				commerceShippingFixedOption,
				shippingFixedOption.getShippingFixedOptionRels());
		}

		if (shippingFixedOption.getShippingFixedOptionTerms() != null) {
			Set<Long> classPKs = new HashSet<>();

			for (ShippingFixedOptionTerm shippingFixedOptionTerm :
					shippingFixedOption.getShippingFixedOptionTerms()) {

				classPKs.add(_getCommerceTermEntryId(shippingFixedOptionTerm));
			}

			_updateCommerceShippingFixedOptionQualifiers(
				CommerceTermEntry.class.getName(), classPKs,
				commerceShippingFixedOption.getCommerceShippingFixedOptionId());
		}
	}

	@Reference
	private CommerceInventoryWarehouseService
		_commerceInventoryWarehouseService;

	@Reference
	private CommerceOrderTypeService _commerceOrderTypeService;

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
	private CommerceShippingMethodService _commerceShippingMethodService;

	@Reference
	private CommerceTermEntryService _commerceTermEntryService;

	@Reference
	private CountryService _countryService;

	@Reference
	private RegionService _regionService;

	@Reference(
		target = "(component.name=com.liferay.headless.commerce.admin.channel.internal.dto.v1_0.converter.ShippingFixedOptionDTOConverter)"
	)
	private DTOConverter<CommerceShippingFixedOption, ShippingFixedOption>
		_shippingFixedOptionDTOConverter;

}