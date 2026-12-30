/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.dto.v1_0;

import com.fasterxml.jackson.annotation.JsonFilter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import com.liferay.petra.function.UnsafeSupplier;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.vulcan.graphql.annotation.GraphQLField;
import com.liferay.portal.vulcan.graphql.annotation.GraphQLName;
import com.liferay.portal.vulcan.util.ObjectMapperUtil;

import jakarta.annotation.Generated;

import jakarta.validation.constraints.DecimalMin;

import jakarta.xml.bind.annotation.XmlRootElement;

import java.io.Serializable;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

/**
 * @author Andrea Sbarra
 * @generated
 */
@Generated("")
@GraphQLName(
	description = "Weight and address rule of a shipping fixed option, used by the by-weight engine to price an order shipped from a warehouse to a destination within a weight range.",
	value = "ShippingFixedOptionRel"
)
@io.swagger.v3.oas.annotations.media.Schema(
	description = "Weight and address rule of a shipping fixed option, used by the by-weight engine to price an order shipped from a warehouse to a destination within a weight range."
)
@JsonFilter("Liferay.Vulcan")
@XmlRootElement(name = "ShippingFixedOptionRel")
public class ShippingFixedOptionRel implements Serializable {

	public static ShippingFixedOptionRel toDTO(String json) {
		return ObjectMapperUtil.readValue(ShippingFixedOptionRel.class, json);
	}

	public static ShippingFixedOptionRel unsafeToDTO(String json) {
		return ObjectMapperUtil.unsafeReadValue(
			ShippingFixedOptionRel.class, json);
	}

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "ISO 3166-1 alpha-2 code of the destination country; empty matches any country.",
		example = "US"
	)
	public String getCountryISOCode() {
		if (_countryISOCodeSupplier != null) {
			countryISOCode = _countryISOCodeSupplier.get();

			_countryISOCodeSupplier = null;
		}

		return countryISOCode;
	}

	public void setCountryISOCode(String countryISOCode) {
		this.countryISOCode = countryISOCode;

		_countryISOCodeSupplier = null;
	}

	@JsonIgnore
	public void setCountryISOCode(
		UnsafeSupplier<String, Exception> countryISOCodeUnsafeSupplier) {

		_countryISOCodeSupplier = () -> {
			try {
				return countryISOCodeUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "ISO 3166-1 alpha-2 code of the destination country; empty matches any country."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String countryISOCode;

	@JsonIgnore
	private Supplier<String> _countryISOCodeSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Fixed price charged when the rule matches, in the currency of the channel.",
		example = "5.5"
	)
	public Double getFixedPrice() {
		if (_fixedPriceSupplier != null) {
			fixedPrice = _fixedPriceSupplier.get();

			_fixedPriceSupplier = null;
		}

		return fixedPrice;
	}

	public void setFixedPrice(Double fixedPrice) {
		this.fixedPrice = fixedPrice;

		_fixedPriceSupplier = null;
	}

	@JsonIgnore
	public void setFixedPrice(
		UnsafeSupplier<Double, Exception> fixedPriceUnsafeSupplier) {

		_fixedPriceSupplier = () -> {
			try {
				return fixedPriceUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Fixed price charged when the rule matches, in the currency of the channel."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Double fixedPrice;

	@JsonIgnore
	private Supplier<Double> _fixedPriceSupplier;

	@DecimalMin("0")
	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Internal long ID of the rule; read-only.",
		example = "30130"
	)
	public Long getId() {
		if (_idSupplier != null) {
			id = _idSupplier.get();

			_idSupplier = null;
		}

		return id;
	}

	public void setId(Long id) {
		this.id = id;

		_idSupplier = null;
	}

	@JsonIgnore
	public void setId(UnsafeSupplier<Long, Exception> idUnsafeSupplier) {
		_idSupplier = () -> {
			try {
				return idUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(description = "Internal long ID of the rule; read-only.")
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	protected Long id;

	@JsonIgnore
	private Supplier<Long> _idSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Percentage of the order subtotal added to the price when the rule matches.",
		example = "2.5"
	)
	public Double getRatePercentage() {
		if (_ratePercentageSupplier != null) {
			ratePercentage = _ratePercentageSupplier.get();

			_ratePercentageSupplier = null;
		}

		return ratePercentage;
	}

	public void setRatePercentage(Double ratePercentage) {
		this.ratePercentage = ratePercentage;

		_ratePercentageSupplier = null;
	}

	@JsonIgnore
	public void setRatePercentage(
		UnsafeSupplier<Double, Exception> ratePercentageUnsafeSupplier) {

		_ratePercentageSupplier = () -> {
			try {
				return ratePercentageUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Percentage of the order subtotal added to the price when the rule matches."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Double ratePercentage;

	@JsonIgnore
	private Supplier<Double> _ratePercentageSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Price charged per unit of weight when the rule matches, in the currency of the channel.",
		example = "1.25"
	)
	public Double getRateUnitWeightPrice() {
		if (_rateUnitWeightPriceSupplier != null) {
			rateUnitWeightPrice = _rateUnitWeightPriceSupplier.get();

			_rateUnitWeightPriceSupplier = null;
		}

		return rateUnitWeightPrice;
	}

	public void setRateUnitWeightPrice(Double rateUnitWeightPrice) {
		this.rateUnitWeightPrice = rateUnitWeightPrice;

		_rateUnitWeightPriceSupplier = null;
	}

	@JsonIgnore
	public void setRateUnitWeightPrice(
		UnsafeSupplier<Double, Exception> rateUnitWeightPriceUnsafeSupplier) {

		_rateUnitWeightPriceSupplier = () -> {
			try {
				return rateUnitWeightPriceUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Price charged per unit of weight when the rule matches, in the currency of the channel."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Double rateUnitWeightPrice;

	@JsonIgnore
	private Supplier<Double> _rateUnitWeightPriceSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "ISO code of the destination region within the country; empty matches any region.",
		example = "CA"
	)
	public String getRegionISOCode() {
		if (_regionISOCodeSupplier != null) {
			regionISOCode = _regionISOCodeSupplier.get();

			_regionISOCodeSupplier = null;
		}

		return regionISOCode;
	}

	public void setRegionISOCode(String regionISOCode) {
		this.regionISOCode = regionISOCode;

		_regionISOCodeSupplier = null;
	}

	@JsonIgnore
	public void setRegionISOCode(
		UnsafeSupplier<String, Exception> regionISOCodeUnsafeSupplier) {

		_regionISOCodeSupplier = () -> {
			try {
				return regionISOCodeUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "ISO code of the destination region within the country; empty matches any region."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String regionISOCode;

	@JsonIgnore
	private Supplier<String> _regionISOCodeSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "External reference code of the warehouse the order ships from; takes precedence over warehouseId. Empty matches any warehouse.",
		example = "AB-34098-789-N"
	)
	public String getWarehouseExternalReferenceCode() {
		if (_warehouseExternalReferenceCodeSupplier != null) {
			warehouseExternalReferenceCode =
				_warehouseExternalReferenceCodeSupplier.get();

			_warehouseExternalReferenceCodeSupplier = null;
		}

		return warehouseExternalReferenceCode;
	}

	public void setWarehouseExternalReferenceCode(
		String warehouseExternalReferenceCode) {

		this.warehouseExternalReferenceCode = warehouseExternalReferenceCode;

		_warehouseExternalReferenceCodeSupplier = null;
	}

	@JsonIgnore
	public void setWarehouseExternalReferenceCode(
		UnsafeSupplier<String, Exception>
			warehouseExternalReferenceCodeUnsafeSupplier) {

		_warehouseExternalReferenceCodeSupplier = () -> {
			try {
				return warehouseExternalReferenceCodeUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "External reference code of the warehouse the order ships from; takes precedence over warehouseId. Empty matches any warehouse."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String warehouseExternalReferenceCode;

	@JsonIgnore
	private Supplier<String> _warehouseExternalReferenceCodeSupplier;

	@DecimalMin("0")
	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Internal long ID of the warehouse the order ships from; used when warehouseExternalReferenceCode is empty.",
		example = "30130"
	)
	public Long getWarehouseId() {
		if (_warehouseIdSupplier != null) {
			warehouseId = _warehouseIdSupplier.get();

			_warehouseIdSupplier = null;
		}

		return warehouseId;
	}

	public void setWarehouseId(Long warehouseId) {
		this.warehouseId = warehouseId;

		_warehouseIdSupplier = null;
	}

	@JsonIgnore
	public void setWarehouseId(
		UnsafeSupplier<Long, Exception> warehouseIdUnsafeSupplier) {

		_warehouseIdSupplier = () -> {
			try {
				return warehouseIdUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Internal long ID of the warehouse the order ships from; used when warehouseExternalReferenceCode is empty."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Long warehouseId;

	@JsonIgnore
	private Supplier<Long> _warehouseIdSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Lower bound of the order weight range the rule matches.",
		example = "0"
	)
	public Double getWeightFrom() {
		if (_weightFromSupplier != null) {
			weightFrom = _weightFromSupplier.get();

			_weightFromSupplier = null;
		}

		return weightFrom;
	}

	public void setWeightFrom(Double weightFrom) {
		this.weightFrom = weightFrom;

		_weightFromSupplier = null;
	}

	@JsonIgnore
	public void setWeightFrom(
		UnsafeSupplier<Double, Exception> weightFromUnsafeSupplier) {

		_weightFromSupplier = () -> {
			try {
				return weightFromUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Lower bound of the order weight range the rule matches."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Double weightFrom;

	@JsonIgnore
	private Supplier<Double> _weightFromSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Upper bound of the order weight range the rule matches.",
		example = "10"
	)
	public Double getWeightTo() {
		if (_weightToSupplier != null) {
			weightTo = _weightToSupplier.get();

			_weightToSupplier = null;
		}

		return weightTo;
	}

	public void setWeightTo(Double weightTo) {
		this.weightTo = weightTo;

		_weightToSupplier = null;
	}

	@JsonIgnore
	public void setWeightTo(
		UnsafeSupplier<Double, Exception> weightToUnsafeSupplier) {

		_weightToSupplier = () -> {
			try {
				return weightToUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Upper bound of the order weight range the rule matches."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Double weightTo;

	@JsonIgnore
	private Supplier<Double> _weightToSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Destination ZIP or postal code pattern; empty matches any code.",
		example = "90210"
	)
	public String getZip() {
		if (_zipSupplier != null) {
			zip = _zipSupplier.get();

			_zipSupplier = null;
		}

		return zip;
	}

	public void setZip(String zip) {
		this.zip = zip;

		_zipSupplier = null;
	}

	@JsonIgnore
	public void setZip(UnsafeSupplier<String, Exception> zipUnsafeSupplier) {
		_zipSupplier = () -> {
			try {
				return zipUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Destination ZIP or postal code pattern; empty matches any code."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String zip;

	@JsonIgnore
	private Supplier<String> _zipSupplier;

	@Override
	public boolean equals(Object object) {
		if (this == object) {
			return true;
		}

		if (!(object instanceof ShippingFixedOptionRel)) {
			return false;
		}

		ShippingFixedOptionRel shippingFixedOptionRel =
			(ShippingFixedOptionRel)object;

		return Objects.equals(toString(), shippingFixedOptionRel.toString());
	}

	@Override
	public int hashCode() {
		String string = toString();

		return string.hashCode();
	}

	public String toString() {
		StringBundler sb = new StringBundler();

		sb.append("{");

		String countryISOCode = getCountryISOCode();

		if (countryISOCode != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"countryISOCode\": ");

			sb.append("\"");

			sb.append(_escape(countryISOCode));

			sb.append("\"");
		}

		Double fixedPrice = getFixedPrice();

		if (fixedPrice != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"fixedPrice\": ");

			sb.append(fixedPrice);
		}

		Long id = getId();

		if (id != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"id\": ");

			sb.append(id);
		}

		Double ratePercentage = getRatePercentage();

		if (ratePercentage != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"ratePercentage\": ");

			sb.append(ratePercentage);
		}

		Double rateUnitWeightPrice = getRateUnitWeightPrice();

		if (rateUnitWeightPrice != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"rateUnitWeightPrice\": ");

			sb.append(rateUnitWeightPrice);
		}

		String regionISOCode = getRegionISOCode();

		if (regionISOCode != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"regionISOCode\": ");

			sb.append("\"");

			sb.append(_escape(regionISOCode));

			sb.append("\"");
		}

		String warehouseExternalReferenceCode =
			getWarehouseExternalReferenceCode();

		if (warehouseExternalReferenceCode != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"warehouseExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(_escape(warehouseExternalReferenceCode));

			sb.append("\"");
		}

		Long warehouseId = getWarehouseId();

		if (warehouseId != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"warehouseId\": ");

			sb.append(warehouseId);
		}

		Double weightFrom = getWeightFrom();

		if (weightFrom != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"weightFrom\": ");

			sb.append(weightFrom);
		}

		Double weightTo = getWeightTo();

		if (weightTo != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"weightTo\": ");

			sb.append(weightTo);
		}

		String zip = getZip();

		if (zip != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"zip\": ");

			sb.append("\"");

			sb.append(_escape(zip));

			sb.append("\"");
		}

		sb.append("}");

		return sb.toString();
	}

	@io.swagger.v3.oas.annotations.media.Schema(
		accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY,
		defaultValue = "com.liferay.headless.commerce.admin.channel.dto.v1_0.ShippingFixedOptionRel",
		name = "x-class-name"
	)
	public String xClassName;

	private static String _escape(Object object) {
		return StringUtil.replace(
			String.valueOf(object), _JSON_ESCAPE_STRINGS[0],
			_JSON_ESCAPE_STRINGS[1]);
	}

	private static boolean _isArray(Object value) {
		if (value == null) {
			return false;
		}

		Class<?> clazz = value.getClass();

		return clazz.isArray();
	}

	private static String _toJSON(Map<String, ?> map) {
		StringBuilder sb = new StringBuilder("{");

		@SuppressWarnings("unchecked")
		Set set = map.entrySet();

		@SuppressWarnings("unchecked")
		Iterator<Map.Entry<String, ?>> iterator = set.iterator();

		while (iterator.hasNext()) {
			Map.Entry<String, ?> entry = iterator.next();

			sb.append("\"");
			sb.append(_escape(entry.getKey()));
			sb.append("\": ");

			Object value = entry.getValue();

			if (_isArray(value)) {
				sb.append("[");

				Object[] valueArray = (Object[])value;

				for (int i = 0; i < valueArray.length; i++) {
					if (valueArray[i] instanceof Map) {
						sb.append(_toJSON((Map<String, ?>)valueArray[i]));
					}
					else if (valueArray[i] instanceof String) {
						sb.append("\"");
						sb.append(valueArray[i]);
						sb.append("\"");
					}
					else {
						sb.append(valueArray[i]);
					}

					if ((i + 1) < valueArray.length) {
						sb.append(", ");
					}
				}

				sb.append("]");
			}
			else if (value instanceof Map) {
				sb.append(_toJSON((Map<String, ?>)value));
			}
			else if (value instanceof String) {
				sb.append("\"");
				sb.append(_escape(value));
				sb.append("\"");
			}
			else {
				sb.append(value);
			}

			if (iterator.hasNext()) {
				sb.append(", ");
			}
		}

		sb.append("}");

		return sb.toString();
	}

	private static String _toJSON(Object value) {
		if (value instanceof Collection) {
			return String.valueOf(
				JSONFactoryUtil.createJSONArray((Collection<?>)value));
		}
		else if (value instanceof Map) {
			return String.valueOf(
				JSONFactoryUtil.createJSONObject((Map<?, ?>)value));
		}
		else if (value instanceof Object[]) {
			return String.valueOf(
				JSONFactoryUtil.createJSONArray(
					Arrays.asList((Object[])value)));
		}
		else if (value instanceof String) {
			return StringBundler.concat("\"", _escape(value), "\"");
		}

		return String.valueOf(value);
	}

	private static final String[][] _JSON_ESCAPE_STRINGS = {
		{"\\", "\"", "\b", "\f", "\n", "\r", "\t"},
		{"\\\\", "\\\"", "\\b", "\\f", "\\n", "\\r", "\\t"}
	};

	private Map<String, Serializable> _extendedProperties;

}
// LIFERAY-REST-BUILDER-HASH:1518685560