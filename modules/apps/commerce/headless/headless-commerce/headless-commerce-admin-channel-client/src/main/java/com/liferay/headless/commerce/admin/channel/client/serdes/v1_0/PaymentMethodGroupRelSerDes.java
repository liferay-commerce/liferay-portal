/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.client.serdes.v1_0;

import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.PaymentMethodGroupRel;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.PaymentMethodGroupRelOrderType;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.PaymentMethodGroupRelTerm;
import com.liferay.headless.commerce.admin.channel.client.json.BaseJSONParser;

import jakarta.annotation.Generated;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * @author Andrea Sbarra
 * @generated
 */
@Generated("")
public class PaymentMethodGroupRelSerDes {

	public static PaymentMethodGroupRel toDTO(String json) {
		PaymentMethodGroupRelJSONParser paymentMethodGroupRelJSONParser =
			new PaymentMethodGroupRelJSONParser();

		return paymentMethodGroupRelJSONParser.parseToDTO(json);
	}

	public static PaymentMethodGroupRel[] toDTOs(String json) {
		PaymentMethodGroupRelJSONParser paymentMethodGroupRelJSONParser =
			new PaymentMethodGroupRelJSONParser();

		return paymentMethodGroupRelJSONParser.parseToDTOs(json);
	}

	public static String toJSON(PaymentMethodGroupRel paymentMethodGroupRel) {
		if (paymentMethodGroupRel == null) {
			return "null";
		}

		StringBuilder sb = new StringBuilder();

		sb.append("{");

		if (paymentMethodGroupRel.getActive() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"active\": ");

			sb.append(paymentMethodGroupRel.getActive());
		}

		if (paymentMethodGroupRel.getDescription() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"description\": ");

			sb.append(_toJSON(paymentMethodGroupRel.getDescription()));
		}

		if (paymentMethodGroupRel.getId() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"id\": ");

			sb.append(paymentMethodGroupRel.getId());
		}

		if (paymentMethodGroupRel.getName() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"name\": ");

			sb.append(_toJSON(paymentMethodGroupRel.getName()));
		}

		if (paymentMethodGroupRel.getPaymentIntegrationKey() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"paymentIntegrationKey\": ");

			sb.append("\"");

			sb.append(
				_escape(paymentMethodGroupRel.getPaymentIntegrationKey()));

			sb.append("\"");
		}

		if (paymentMethodGroupRel.getPaymentMethodGroupRelOrderTypes() !=
				null) {

			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"paymentMethodGroupRelOrderTypes\": ");

			sb.append("[");

			for (int i = 0;
				 i < paymentMethodGroupRel.
					 getPaymentMethodGroupRelOrderTypes().length;
				 i++) {

				sb.append(
					String.valueOf(
						paymentMethodGroupRel.
							getPaymentMethodGroupRelOrderTypes()[i]));

				if ((i + 1) < paymentMethodGroupRel.
						getPaymentMethodGroupRelOrderTypes().length) {

					sb.append(", ");
				}
			}

			sb.append("]");
		}

		if (paymentMethodGroupRel.getPaymentMethodGroupRelTerms() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"paymentMethodGroupRelTerms\": ");

			sb.append("[");

			for (int i = 0;
				 i <
					 paymentMethodGroupRel.
						 getPaymentMethodGroupRelTerms().length;
				 i++) {

				sb.append(
					String.valueOf(
						paymentMethodGroupRel.getPaymentMethodGroupRelTerms()
							[i]));

				if ((i + 1) < paymentMethodGroupRel.
						getPaymentMethodGroupRelTerms().length) {

					sb.append(", ");
				}
			}

			sb.append("]");
		}

		if (paymentMethodGroupRel.getPriority() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"priority\": ");

			sb.append(paymentMethodGroupRel.getPriority());
		}

		if (paymentMethodGroupRel.getTypeSettings() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"typeSettings\": ");

			sb.append(_toJSON(paymentMethodGroupRel.getTypeSettings()));
		}

		sb.append("}");

		return sb.toString();
	}

	public static Map<String, Object> toMap(String json) {
		PaymentMethodGroupRelJSONParser paymentMethodGroupRelJSONParser =
			new PaymentMethodGroupRelJSONParser();

		return paymentMethodGroupRelJSONParser.parseToMap(json);
	}

	public static Map<String, String> toMap(
		PaymentMethodGroupRel paymentMethodGroupRel) {

		if (paymentMethodGroupRel == null) {
			return null;
		}

		Map<String, String> map = new TreeMap<>();

		if (paymentMethodGroupRel.getActive() == null) {
			map.put("active", null);
		}
		else {
			map.put(
				"active", String.valueOf(paymentMethodGroupRel.getActive()));
		}

		if (paymentMethodGroupRel.getDescription() == null) {
			map.put("description", null);
		}
		else {
			map.put(
				"description",
				String.valueOf(paymentMethodGroupRel.getDescription()));
		}

		if (paymentMethodGroupRel.getId() == null) {
			map.put("id", null);
		}
		else {
			map.put("id", String.valueOf(paymentMethodGroupRel.getId()));
		}

		if (paymentMethodGroupRel.getName() == null) {
			map.put("name", null);
		}
		else {
			map.put("name", String.valueOf(paymentMethodGroupRel.getName()));
		}

		if (paymentMethodGroupRel.getPaymentIntegrationKey() == null) {
			map.put("paymentIntegrationKey", null);
		}
		else {
			map.put(
				"paymentIntegrationKey",
				String.valueOf(
					paymentMethodGroupRel.getPaymentIntegrationKey()));
		}

		if (paymentMethodGroupRel.getPaymentMethodGroupRelOrderTypes() ==
				null) {

			map.put("paymentMethodGroupRelOrderTypes", null);
		}
		else {
			map.put(
				"paymentMethodGroupRelOrderTypes",
				String.valueOf(
					paymentMethodGroupRel.
						getPaymentMethodGroupRelOrderTypes()));
		}

		if (paymentMethodGroupRel.getPaymentMethodGroupRelTerms() == null) {
			map.put("paymentMethodGroupRelTerms", null);
		}
		else {
			map.put(
				"paymentMethodGroupRelTerms",
				String.valueOf(
					paymentMethodGroupRel.getPaymentMethodGroupRelTerms()));
		}

		if (paymentMethodGroupRel.getPriority() == null) {
			map.put("priority", null);
		}
		else {
			map.put(
				"priority",
				String.valueOf(paymentMethodGroupRel.getPriority()));
		}

		if (paymentMethodGroupRel.getTypeSettings() == null) {
			map.put("typeSettings", null);
		}
		else {
			map.put(
				"typeSettings",
				String.valueOf(paymentMethodGroupRel.getTypeSettings()));
		}

		return map;
	}

	public static class PaymentMethodGroupRelJSONParser
		extends BaseJSONParser<PaymentMethodGroupRel> {

		@Override
		protected PaymentMethodGroupRel createDTO() {
			return new PaymentMethodGroupRel();
		}

		@Override
		protected PaymentMethodGroupRel[] createDTOArray(int size) {
			return new PaymentMethodGroupRel[size];
		}

		@Override
		protected boolean parseMaps(String jsonParserFieldName) {
			if (Objects.equals(jsonParserFieldName, "active")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "description")) {
				return true;
			}
			else if (Objects.equals(jsonParserFieldName, "id")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "name")) {
				return true;
			}
			else if (Objects.equals(
						jsonParserFieldName, "paymentIntegrationKey")) {

				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName,
						"paymentMethodGroupRelOrderTypes")) {

				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName, "paymentMethodGroupRelTerms")) {

				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "priority")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "typeSettings")) {
				return true;
			}

			return false;
		}

		@Override
		protected void setField(
			PaymentMethodGroupRel paymentMethodGroupRel,
			String jsonParserFieldName, Object jsonParserFieldValue) {

			if (Objects.equals(jsonParserFieldName, "active")) {
				if (jsonParserFieldValue != null) {
					paymentMethodGroupRel.setActive(
						(Boolean)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "description")) {
				if (jsonParserFieldValue != null) {
					paymentMethodGroupRel.setDescription(
						(Map<String, String>)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "id")) {
				if (jsonParserFieldValue != null) {
					paymentMethodGroupRel.setId(
						Long.valueOf((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(jsonParserFieldName, "name")) {
				if (jsonParserFieldValue != null) {
					paymentMethodGroupRel.setName(
						(Map<String, String>)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(
						jsonParserFieldName, "paymentIntegrationKey")) {

				if (jsonParserFieldValue != null) {
					paymentMethodGroupRel.setPaymentIntegrationKey(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(
						jsonParserFieldName,
						"paymentMethodGroupRelOrderTypes")) {

				if (jsonParserFieldValue != null) {
					Object[] jsonParserFieldValues =
						(Object[])jsonParserFieldValue;

					PaymentMethodGroupRelOrderType[]
						paymentMethodGroupRelOrderTypesArray =
							new PaymentMethodGroupRelOrderType
								[jsonParserFieldValues.length];

					for (int i = 0;
						 i < paymentMethodGroupRelOrderTypesArray.length; i++) {

						paymentMethodGroupRelOrderTypesArray[i] =
							PaymentMethodGroupRelOrderTypeSerDes.toDTO(
								(String)jsonParserFieldValues[i]);
					}

					paymentMethodGroupRel.setPaymentMethodGroupRelOrderTypes(
						paymentMethodGroupRelOrderTypesArray);
				}
			}
			else if (Objects.equals(
						jsonParserFieldName, "paymentMethodGroupRelTerms")) {

				if (jsonParserFieldValue != null) {
					Object[] jsonParserFieldValues =
						(Object[])jsonParserFieldValue;

					PaymentMethodGroupRelTerm[]
						paymentMethodGroupRelTermsArray =
							new PaymentMethodGroupRelTerm
								[jsonParserFieldValues.length];

					for (int i = 0; i < paymentMethodGroupRelTermsArray.length;
						 i++) {

						paymentMethodGroupRelTermsArray[i] =
							PaymentMethodGroupRelTermSerDes.toDTO(
								(String)jsonParserFieldValues[i]);
					}

					paymentMethodGroupRel.setPaymentMethodGroupRelTerms(
						paymentMethodGroupRelTermsArray);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "priority")) {
				if (jsonParserFieldValue != null) {
					paymentMethodGroupRel.setPriority(
						Double.valueOf((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(jsonParserFieldName, "typeSettings")) {
				if (jsonParserFieldValue != null) {
					paymentMethodGroupRel.setTypeSettings(
						(Map<String, String>)jsonParserFieldValue);
				}
			}
		}

	}

	private static String _escape(Object object) {
		String string = String.valueOf(object);

		for (String[] strings : BaseJSONParser.JSON_ESCAPE_STRINGS) {
			string = string.replace(strings[0], strings[1]);
		}

		return string;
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
			sb.append(entry.getKey());
			sb.append("\": ");

			Object value = entry.getValue();

			sb.append(_toJSON(value));

			if (iterator.hasNext()) {
				sb.append(", ");
			}
		}

		sb.append("}");

		return sb.toString();
	}

	private static String _toJSON(Object value) {
		if (value == null) {
			return "null";
		}

		if (value instanceof Collection) {
			Collection<?> collection = (Collection<?>)value;

			return _toJSON(collection.toArray());
		}

		if (value instanceof Map) {
			return _toJSON((Map)value);
		}

		Class<?> clazz = value.getClass();

		if (clazz.isArray()) {
			StringBuilder sb = new StringBuilder("[");

			Object[] values = (Object[])value;

			for (int i = 0; i < values.length; i++) {
				sb.append(_toJSON(values[i]));

				if ((i + 1) < values.length) {
					sb.append(", ");
				}
			}

			sb.append("]");

			return sb.toString();
		}

		if (value instanceof String) {
			return "\"" + _escape(value) + "\"";
		}

		return String.valueOf(value);
	}

}
// LIFERAY-REST-BUILDER-HASH:1284208187