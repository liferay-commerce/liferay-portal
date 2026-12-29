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
	description = "This is a payment method of a channel, which customers can select at checkout. The payment integration key identifies it within the channel.",
	value = "PaymentMethodGroupRel"
)
@io.swagger.v3.oas.annotations.media.Schema(
	description = "This is a payment method of a channel, which customers can select at checkout. The payment integration key identifies it within the channel."
)
@JsonFilter("Liferay.Vulcan")
@XmlRootElement(name = "PaymentMethodGroupRel")
public class PaymentMethodGroupRel implements Serializable {

	public static PaymentMethodGroupRel toDTO(String json) {
		return ObjectMapperUtil.readValue(PaymentMethodGroupRel.class, json);
	}

	public static PaymentMethodGroupRel unsafeToDTO(String json) {
		return ObjectMapperUtil.unsafeReadValue(
			PaymentMethodGroupRel.class, json);
	}

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "When true, the payment method is enabled and offered at checkout. When false, it is hidden but preserved.",
		example = "true"
	)
	public Boolean getActive() {
		if (_activeSupplier != null) {
			active = _activeSupplier.get();

			_activeSupplier = null;
		}

		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;

		_activeSupplier = null;
	}

	@JsonIgnore
	public void setActive(
		UnsafeSupplier<Boolean, Exception> activeUnsafeSupplier) {

		_activeSupplier = () -> {
			try {
				return activeUnsafeSupplier.get();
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
		description = "When true, the payment method is enabled and offered at checkout. When false, it is hidden but preserved."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Boolean active;

	@JsonIgnore
	private Supplier<Boolean> _activeSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Localized text. Map keys are locale codes; values are the translated strings.",
		example = "{en_US=Pay with a money order}"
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
		description = "Localized text. Map keys are locale codes; values are the translated strings."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Map<String, String> description;

	@JsonIgnore
	private Supplier<Map<String, String>> _descriptionSupplier;

	@DecimalMin("0")
	@io.swagger.v3.oas.annotations.media.Schema(
		description = "This is the internal ID of the payment method, and it is read-only.",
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
		description = "This is the internal ID of the payment method, and it is read-only."
	)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	protected Long id;

	@JsonIgnore
	private Supplier<Long> _idSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Localized text. Map keys are locale codes; values are the translated strings.",
		example = "{en_US=Money Order}"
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
		description = "Localized text. Map keys are locale codes; values are the translated strings."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Map<String, String> name;

	@JsonIgnore
	private Supplier<Map<String, String>> _nameSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "This is the key of the payment integration behind the payment method. It is unique within the channel and cannot change after the payment method is created.",
		example = "money-order"
	)
	public String getPaymentIntegrationKey() {
		if (_paymentIntegrationKeySupplier != null) {
			paymentIntegrationKey = _paymentIntegrationKeySupplier.get();

			_paymentIntegrationKeySupplier = null;
		}

		return paymentIntegrationKey;
	}

	public void setPaymentIntegrationKey(String paymentIntegrationKey) {
		this.paymentIntegrationKey = paymentIntegrationKey;

		_paymentIntegrationKeySupplier = null;
	}

	@JsonIgnore
	public void setPaymentIntegrationKey(
		UnsafeSupplier<String, Exception> paymentIntegrationKeyUnsafeSupplier) {

		_paymentIntegrationKeySupplier = () -> {
			try {
				return paymentIntegrationKeyUnsafeSupplier.get();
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
		description = "This is the key of the payment integration behind the payment method. It is unique within the channel and cannot change after the payment method is created."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String paymentIntegrationKey;

	@JsonIgnore
	private Supplier<String> _paymentIntegrationKeySupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "These are the order types that can use the payment method. When the list is sent, it replaces the current one."
	)
	@Valid
	public PaymentMethodGroupRelOrderType[]
		getPaymentMethodGroupRelOrderTypes() {

		if (_paymentMethodGroupRelOrderTypesSupplier != null) {
			paymentMethodGroupRelOrderTypes =
				_paymentMethodGroupRelOrderTypesSupplier.get();

			_paymentMethodGroupRelOrderTypesSupplier = null;
		}

		return paymentMethodGroupRelOrderTypes;
	}

	public void setPaymentMethodGroupRelOrderTypes(
		PaymentMethodGroupRelOrderType[] paymentMethodGroupRelOrderTypes) {

		this.paymentMethodGroupRelOrderTypes = paymentMethodGroupRelOrderTypes;

		_paymentMethodGroupRelOrderTypesSupplier = null;
	}

	@JsonIgnore
	public void setPaymentMethodGroupRelOrderTypes(
		UnsafeSupplier<PaymentMethodGroupRelOrderType[], Exception>
			paymentMethodGroupRelOrderTypesUnsafeSupplier) {

		_paymentMethodGroupRelOrderTypesSupplier = () -> {
			try {
				return paymentMethodGroupRelOrderTypesUnsafeSupplier.get();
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
		description = "These are the order types that can use the payment method. When the list is sent, it replaces the current one."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected PaymentMethodGroupRelOrderType[] paymentMethodGroupRelOrderTypes;

	@JsonIgnore
	private Supplier<PaymentMethodGroupRelOrderType[]>
		_paymentMethodGroupRelOrderTypesSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "These are the payment terms available for the payment method. When the list is sent, it replaces the current one."
	)
	@Valid
	public PaymentMethodGroupRelTerm[] getPaymentMethodGroupRelTerms() {
		if (_paymentMethodGroupRelTermsSupplier != null) {
			paymentMethodGroupRelTerms =
				_paymentMethodGroupRelTermsSupplier.get();

			_paymentMethodGroupRelTermsSupplier = null;
		}

		return paymentMethodGroupRelTerms;
	}

	public void setPaymentMethodGroupRelTerms(
		PaymentMethodGroupRelTerm[] paymentMethodGroupRelTerms) {

		this.paymentMethodGroupRelTerms = paymentMethodGroupRelTerms;

		_paymentMethodGroupRelTermsSupplier = null;
	}

	@JsonIgnore
	public void setPaymentMethodGroupRelTerms(
		UnsafeSupplier<PaymentMethodGroupRelTerm[], Exception>
			paymentMethodGroupRelTermsUnsafeSupplier) {

		_paymentMethodGroupRelTermsSupplier = () -> {
			try {
				return paymentMethodGroupRelTermsUnsafeSupplier.get();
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
		description = "These are the payment terms available for the payment method. When the list is sent, it replaces the current one."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected PaymentMethodGroupRelTerm[] paymentMethodGroupRelTerms;

	@JsonIgnore
	private Supplier<PaymentMethodGroupRelTerm[]>
		_paymentMethodGroupRelTermsSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "This is the sort order of the payment method at checkout, and lower values come first.",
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
		description = "This is the sort order of the payment method at checkout, and lower values come first."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Double priority;

	@JsonIgnore
	private Supplier<Double> _prioritySupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "These are the settings of the payment integration. An export keeps the field names and leaves out the values, and an import keeps the values that the channel already has.",
		example = "{environment=sandbox}"
	)
	@Valid
	public Map<String, String> getTypeSettings() {
		if (_typeSettingsSupplier != null) {
			typeSettings = _typeSettingsSupplier.get();

			_typeSettingsSupplier = null;
		}

		return typeSettings;
	}

	public void setTypeSettings(Map<String, String> typeSettings) {
		this.typeSettings = typeSettings;

		_typeSettingsSupplier = null;
	}

	@JsonIgnore
	public void setTypeSettings(
		UnsafeSupplier<Map<String, String>, Exception>
			typeSettingsUnsafeSupplier) {

		_typeSettingsSupplier = () -> {
			try {
				return typeSettingsUnsafeSupplier.get();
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
		description = "These are the settings of the payment integration. An export keeps the field names and leaves out the values, and an import keeps the values that the channel already has."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Map<String, String> typeSettings;

	@JsonIgnore
	private Supplier<Map<String, String>> _typeSettingsSupplier;

	@Override
	public boolean equals(Object object) {
		if (this == object) {
			return true;
		}

		if (!(object instanceof PaymentMethodGroupRel)) {
			return false;
		}

		PaymentMethodGroupRel paymentMethodGroupRel =
			(PaymentMethodGroupRel)object;

		return Objects.equals(toString(), paymentMethodGroupRel.toString());
	}

	@Override
	public int hashCode() {
		String string = toString();

		return string.hashCode();
	}

	public String toString() {
		StringBundler sb = new StringBundler();

		sb.append("{");

		Boolean active = getActive();

		if (active != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"active\": ");

			sb.append(active);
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

		Map<String, String> name = getName();

		if (name != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"name\": ");

			sb.append(_toJSON(name));
		}

		String paymentIntegrationKey = getPaymentIntegrationKey();

		if (paymentIntegrationKey != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"paymentIntegrationKey\": ");

			sb.append("\"");

			sb.append(_escape(paymentIntegrationKey));

			sb.append("\"");
		}

		PaymentMethodGroupRelOrderType[] paymentMethodGroupRelOrderTypes =
			getPaymentMethodGroupRelOrderTypes();

		if (paymentMethodGroupRelOrderTypes != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"paymentMethodGroupRelOrderTypes\": ");

			sb.append("[");

			for (int i = 0; i < paymentMethodGroupRelOrderTypes.length; i++) {
				sb.append(String.valueOf(paymentMethodGroupRelOrderTypes[i]));

				if ((i + 1) < paymentMethodGroupRelOrderTypes.length) {
					sb.append(", ");
				}
			}

			sb.append("]");
		}

		PaymentMethodGroupRelTerm[] paymentMethodGroupRelTerms =
			getPaymentMethodGroupRelTerms();

		if (paymentMethodGroupRelTerms != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"paymentMethodGroupRelTerms\": ");

			sb.append("[");

			for (int i = 0; i < paymentMethodGroupRelTerms.length; i++) {
				sb.append(String.valueOf(paymentMethodGroupRelTerms[i]));

				if ((i + 1) < paymentMethodGroupRelTerms.length) {
					sb.append(", ");
				}
			}

			sb.append("]");
		}

		Double priority = getPriority();

		if (priority != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"priority\": ");

			sb.append(priority);
		}

		Map<String, String> typeSettings = getTypeSettings();

		if (typeSettings != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"typeSettings\": ");

			sb.append(_toJSON(typeSettings));
		}

		sb.append("}");

		return sb.toString();
	}

	@io.swagger.v3.oas.annotations.media.Schema(
		accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY,
		defaultValue = "com.liferay.headless.commerce.admin.channel.dto.v1_0.PaymentMethodGroupRel",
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
// LIFERAY-REST-BUILDER-HASH:-929544587