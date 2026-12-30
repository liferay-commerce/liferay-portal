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

import jakarta.validation.Valid;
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
	description = "Fixed rate shipping option of a fixed or by-weight shipping method, identified by a key that is unique within the company. Carries its weight and address rules and its order type and term qualifiers as nested arrays.",
	value = "ShippingFixedOption"
)
@io.swagger.v3.oas.annotations.media.Schema(
	description = "Fixed rate shipping option of a fixed or by-weight shipping method, identified by a key that is unique within the company. Carries its weight and address rules and its order type and term qualifiers as nested arrays."
)
@JsonFilter("Liferay.Vulcan")
@XmlRootElement(name = "ShippingFixedOption")
public class ShippingFixedOption implements Serializable {

	public static ShippingFixedOption toDTO(String json) {
		return ObjectMapperUtil.readValue(ShippingFixedOption.class, json);
	}

	public static ShippingFixedOption unsafeToDTO(String json) {
		return ObjectMapperUtil.unsafeReadValue(
			ShippingFixedOption.class, json);
	}

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Shipping cost charged for the option, expressed in the currency of the channel.",
		example = "9.99"
	)
	public Double getAmount() {
		if (_amountSupplier != null) {
			amount = _amountSupplier.get();

			_amountSupplier = null;
		}

		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;

		_amountSupplier = null;
	}

	@JsonIgnore
	public void setAmount(
		UnsafeSupplier<Double, Exception> amountUnsafeSupplier) {

		_amountSupplier = () -> {
			try {
				return amountUnsafeSupplier.get();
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
		description = "Shipping cost charged for the option, expressed in the currency of the channel."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Double amount;

	@JsonIgnore
	private Supplier<Double> _amountSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Localized description. Map keys are locale codes; values are the translated strings.",
		example = "{en_US=Standard Delivery, hr_HR=Standardna dostava, hu_HU=Normál szállítás}"
	)
	@Valid
	public Map<String, String> getDescription() {
		if (_descriptionSupplier != null) {
			description = _descriptionSupplier.get();

			_descriptionSupplier = null;
		}

		return description;
	}

	public void setDescription(Map<String, String> description) {
		this.description = description;

		_descriptionSupplier = null;
	}

	@JsonIgnore
	public void setDescription(
		UnsafeSupplier<Map<String, String>, Exception>
			descriptionUnsafeSupplier) {

		_descriptionSupplier = () -> {
			try {
				return descriptionUnsafeSupplier.get();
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
		description = "Localized description. Map keys are locale codes; values are the translated strings."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Map<String, String> description;

	@JsonIgnore
	private Supplier<Map<String, String>> _descriptionSupplier;

	@DecimalMin("0")
	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Internal long ID of the shipping fixed option; read-only.",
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

	@GraphQLField(
		description = "Internal long ID of the shipping fixed option; read-only."
	)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	protected Long id;

	@JsonIgnore
	private Supplier<Long> _idSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Key of the shipping fixed option, unique within the company. Required on create; on the by-key paths the path parameter wins.",
		example = "standard-delivery"
	)
	public String getKey() {
		if (_keySupplier != null) {
			key = _keySupplier.get();

			_keySupplier = null;
		}

		return key;
	}

	public void setKey(String key) {
		this.key = key;

		_keySupplier = null;
	}

	@JsonIgnore
	public void setKey(UnsafeSupplier<String, Exception> keyUnsafeSupplier) {
		_keySupplier = () -> {
			try {
				return keyUnsafeSupplier.get();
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
		description = "Key of the shipping fixed option, unique within the company. Required on create; on the by-key paths the path parameter wins."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String key;

	@JsonIgnore
	private Supplier<String> _keySupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Localized name. Map keys are locale codes; values are the translated strings.",
		example = "{en_US=Standard Delivery, hr_HR=Standardna dostava, hu_HU=Normál szállítás}"
	)
	@Valid
	public Map<String, String> getName() {
		if (_nameSupplier != null) {
			name = _nameSupplier.get();

			_nameSupplier = null;
		}

		return name;
	}

	public void setName(Map<String, String> name) {
		this.name = name;

		_nameSupplier = null;
	}

	@JsonIgnore
	public void setName(
		UnsafeSupplier<Map<String, String>, Exception> nameUnsafeSupplier) {

		_nameSupplier = () -> {
			try {
				return nameUnsafeSupplier.get();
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
		description = "Localized name. Map keys are locale codes; values are the translated strings."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Map<String, String> name;

	@JsonIgnore
	private Supplier<Map<String, String>> _nameSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Sort weight among the options of the shipping method; lower values are listed first.",
		example = "1.2"
	)
	public Double getPriority() {
		if (_prioritySupplier != null) {
			priority = _prioritySupplier.get();

			_prioritySupplier = null;
		}

		return priority;
	}

	public void setPriority(Double priority) {
		this.priority = priority;

		_prioritySupplier = null;
	}

	@JsonIgnore
	public void setPriority(
		UnsafeSupplier<Double, Exception> priorityUnsafeSupplier) {

		_prioritySupplier = () -> {
			try {
				return priorityUnsafeSupplier.get();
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
		description = "Sort weight among the options of the shipping method; lower values are listed first."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Double priority;

	@JsonIgnore
	private Supplier<Double> _prioritySupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Order types the option is restricted to, each referenced by orderTypeExternalReferenceCode or orderTypeId. When supplied on write, the array replaces the existing set."
	)
	@Valid
	public ShippingFixedOptionOrderType[] getShippingFixedOptionOrderTypes() {
		if (_shippingFixedOptionOrderTypesSupplier != null) {
			shippingFixedOptionOrderTypes =
				_shippingFixedOptionOrderTypesSupplier.get();

			_shippingFixedOptionOrderTypesSupplier = null;
		}

		return shippingFixedOptionOrderTypes;
	}

	public void setShippingFixedOptionOrderTypes(
		ShippingFixedOptionOrderType[] shippingFixedOptionOrderTypes) {

		this.shippingFixedOptionOrderTypes = shippingFixedOptionOrderTypes;

		_shippingFixedOptionOrderTypesSupplier = null;
	}

	@JsonIgnore
	public void setShippingFixedOptionOrderTypes(
		UnsafeSupplier<ShippingFixedOptionOrderType[], Exception>
			shippingFixedOptionOrderTypesUnsafeSupplier) {

		_shippingFixedOptionOrderTypesSupplier = () -> {
			try {
				return shippingFixedOptionOrderTypesUnsafeSupplier.get();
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
		description = "Order types the option is restricted to, each referenced by orderTypeExternalReferenceCode or orderTypeId. When supplied on write, the array replaces the existing set."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected ShippingFixedOptionOrderType[] shippingFixedOptionOrderTypes;

	@JsonIgnore
	private Supplier<ShippingFixedOptionOrderType[]>
		_shippingFixedOptionOrderTypesSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Weight and address rules of the option, used by the by-weight engine. When supplied on write, the array replaces the existing set."
	)
	@Valid
	public ShippingFixedOptionRel[] getShippingFixedOptionRels() {
		if (_shippingFixedOptionRelsSupplier != null) {
			shippingFixedOptionRels = _shippingFixedOptionRelsSupplier.get();

			_shippingFixedOptionRelsSupplier = null;
		}

		return shippingFixedOptionRels;
	}

	public void setShippingFixedOptionRels(
		ShippingFixedOptionRel[] shippingFixedOptionRels) {

		this.shippingFixedOptionRels = shippingFixedOptionRels;

		_shippingFixedOptionRelsSupplier = null;
	}

	@JsonIgnore
	public void setShippingFixedOptionRels(
		UnsafeSupplier<ShippingFixedOptionRel[], Exception>
			shippingFixedOptionRelsUnsafeSupplier) {

		_shippingFixedOptionRelsSupplier = () -> {
			try {
				return shippingFixedOptionRelsUnsafeSupplier.get();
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
		description = "Weight and address rules of the option, used by the by-weight engine. When supplied on write, the array replaces the existing set."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected ShippingFixedOptionRel[] shippingFixedOptionRels;

	@JsonIgnore
	private Supplier<ShippingFixedOptionRel[]> _shippingFixedOptionRelsSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Terms the option is restricted to, each referenced by termExternalReferenceCode or termId. When supplied on write, the array replaces the existing set."
	)
	@Valid
	public ShippingFixedOptionTerm[] getShippingFixedOptionTerms() {
		if (_shippingFixedOptionTermsSupplier != null) {
			shippingFixedOptionTerms = _shippingFixedOptionTermsSupplier.get();

			_shippingFixedOptionTermsSupplier = null;
		}

		return shippingFixedOptionTerms;
	}

	public void setShippingFixedOptionTerms(
		ShippingFixedOptionTerm[] shippingFixedOptionTerms) {

		this.shippingFixedOptionTerms = shippingFixedOptionTerms;

		_shippingFixedOptionTermsSupplier = null;
	}

	@JsonIgnore
	public void setShippingFixedOptionTerms(
		UnsafeSupplier<ShippingFixedOptionTerm[], Exception>
			shippingFixedOptionTermsUnsafeSupplier) {

		_shippingFixedOptionTermsSupplier = () -> {
			try {
				return shippingFixedOptionTermsUnsafeSupplier.get();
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
		description = "Terms the option is restricted to, each referenced by termExternalReferenceCode or termId. When supplied on write, the array replaces the existing set."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected ShippingFixedOptionTerm[] shippingFixedOptionTerms;

	@JsonIgnore
	private Supplier<ShippingFixedOptionTerm[]>
		_shippingFixedOptionTermsSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "External reference code of the shipping method the option belongs to. Used to create the option on the by-key PUT; the path wins on the shipping method paths, and it cannot be changed afterward.",
		example = "AB-34098-789-N"
	)
	public String getShippingMethodExternalReferenceCode() {
		if (_shippingMethodExternalReferenceCodeSupplier != null) {
			shippingMethodExternalReferenceCode =
				_shippingMethodExternalReferenceCodeSupplier.get();

			_shippingMethodExternalReferenceCodeSupplier = null;
		}

		return shippingMethodExternalReferenceCode;
	}

	public void setShippingMethodExternalReferenceCode(
		String shippingMethodExternalReferenceCode) {

		this.shippingMethodExternalReferenceCode =
			shippingMethodExternalReferenceCode;

		_shippingMethodExternalReferenceCodeSupplier = null;
	}

	@JsonIgnore
	public void setShippingMethodExternalReferenceCode(
		UnsafeSupplier<String, Exception>
			shippingMethodExternalReferenceCodeUnsafeSupplier) {

		_shippingMethodExternalReferenceCodeSupplier = () -> {
			try {
				return shippingMethodExternalReferenceCodeUnsafeSupplier.get();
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
		description = "External reference code of the shipping method the option belongs to. Used to create the option on the by-key PUT; the path wins on the shipping method paths, and it cannot be changed afterward."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String shippingMethodExternalReferenceCode;

	@JsonIgnore
	private Supplier<String> _shippingMethodExternalReferenceCodeSupplier;

	@DecimalMin("0")
	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Internal long ID of the shipping method the option belongs to; read-only.",
		example = "30130"
	)
	public Long getShippingMethodId() {
		if (_shippingMethodIdSupplier != null) {
			shippingMethodId = _shippingMethodIdSupplier.get();

			_shippingMethodIdSupplier = null;
		}

		return shippingMethodId;
	}

	public void setShippingMethodId(Long shippingMethodId) {
		this.shippingMethodId = shippingMethodId;

		_shippingMethodIdSupplier = null;
	}

	@JsonIgnore
	public void setShippingMethodId(
		UnsafeSupplier<Long, Exception> shippingMethodIdUnsafeSupplier) {

		_shippingMethodIdSupplier = () -> {
			try {
				return shippingMethodIdUnsafeSupplier.get();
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
		description = "Internal long ID of the shipping method the option belongs to; read-only."
	)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	protected Long shippingMethodId;

	@JsonIgnore
	private Supplier<Long> _shippingMethodIdSupplier;

	@Override
	public boolean equals(Object object) {
		if (this == object) {
			return true;
		}

		if (!(object instanceof ShippingFixedOption)) {
			return false;
		}

		ShippingFixedOption shippingFixedOption = (ShippingFixedOption)object;

		return Objects.equals(toString(), shippingFixedOption.toString());
	}

	@Override
	public int hashCode() {
		String string = toString();

		return string.hashCode();
	}

	public String toString() {
		StringBundler sb = new StringBundler();

		sb.append("{");

		Double amount = getAmount();

		if (amount != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"amount\": ");

			sb.append(amount);
		}

		Map<String, String> description = getDescription();

		if (description != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"description\": ");

			sb.append(_toJSON(description));
		}

		Long id = getId();

		if (id != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"id\": ");

			sb.append(id);
		}

		String key = getKey();

		if (key != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"key\": ");

			sb.append("\"");

			sb.append(_escape(key));

			sb.append("\"");
		}

		Map<String, String> name = getName();

		if (name != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"name\": ");

			sb.append(_toJSON(name));
		}

		Double priority = getPriority();

		if (priority != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"priority\": ");

			sb.append(priority);
		}

		ShippingFixedOptionOrderType[] shippingFixedOptionOrderTypes =
			getShippingFixedOptionOrderTypes();

		if (shippingFixedOptionOrderTypes != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"shippingFixedOptionOrderTypes\": ");

			sb.append("[");

			for (int i = 0; i < shippingFixedOptionOrderTypes.length; i++) {
				sb.append(String.valueOf(shippingFixedOptionOrderTypes[i]));

				if ((i + 1) < shippingFixedOptionOrderTypes.length) {
					sb.append(", ");
				}
			}

			sb.append("]");
		}

		ShippingFixedOptionRel[] shippingFixedOptionRels =
			getShippingFixedOptionRels();

		if (shippingFixedOptionRels != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"shippingFixedOptionRels\": ");

			sb.append("[");

			for (int i = 0; i < shippingFixedOptionRels.length; i++) {
				sb.append(String.valueOf(shippingFixedOptionRels[i]));

				if ((i + 1) < shippingFixedOptionRels.length) {
					sb.append(", ");
				}
			}

			sb.append("]");
		}

		ShippingFixedOptionTerm[] shippingFixedOptionTerms =
			getShippingFixedOptionTerms();

		if (shippingFixedOptionTerms != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"shippingFixedOptionTerms\": ");

			sb.append("[");

			for (int i = 0; i < shippingFixedOptionTerms.length; i++) {
				sb.append(String.valueOf(shippingFixedOptionTerms[i]));

				if ((i + 1) < shippingFixedOptionTerms.length) {
					sb.append(", ");
				}
			}

			sb.append("]");
		}

		String shippingMethodExternalReferenceCode =
			getShippingMethodExternalReferenceCode();

		if (shippingMethodExternalReferenceCode != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"shippingMethodExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(_escape(shippingMethodExternalReferenceCode));

			sb.append("\"");
		}

		Long shippingMethodId = getShippingMethodId();

		if (shippingMethodId != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"shippingMethodId\": ");

			sb.append(shippingMethodId);
		}

		sb.append("}");

		return sb.toString();
	}

	@io.swagger.v3.oas.annotations.media.Schema(
		accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY,
		defaultValue = "com.liferay.headless.commerce.admin.channel.dto.v1_0.ShippingFixedOption",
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
// LIFERAY-REST-BUILDER-HASH:223672301