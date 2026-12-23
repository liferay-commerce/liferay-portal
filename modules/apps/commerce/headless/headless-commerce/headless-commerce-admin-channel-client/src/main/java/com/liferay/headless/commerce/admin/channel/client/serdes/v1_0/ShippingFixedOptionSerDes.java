/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.client.serdes.v1_0;

import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.ShippingFixedOption;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.ShippingFixedOptionOrderType;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.ShippingFixedOptionRel;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.ShippingFixedOptionTerm;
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
public class ShippingFixedOptionSerDes {

	public static ShippingFixedOption toDTO(String json) {
		ShippingFixedOptionJSONParser shippingFixedOptionJSONParser =
			new ShippingFixedOptionJSONParser();

		return shippingFixedOptionJSONParser.parseToDTO(json);
	}

	public static ShippingFixedOption[] toDTOs(String json) {
		ShippingFixedOptionJSONParser shippingFixedOptionJSONParser =
			new ShippingFixedOptionJSONParser();

		return shippingFixedOptionJSONParser.parseToDTOs(json);
	}

	public static String toJSON(ShippingFixedOption shippingFixedOption) {
		if (shippingFixedOption == null) {
			return "null";
		}

		StringBuilder sb = new StringBuilder();

		sb.append("{");

		if (shippingFixedOption.getAmount() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"amount\": ");

			sb.append(shippingFixedOption.getAmount());
		}

		if (shippingFixedOption.getDescription() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"description\": ");

			sb.append(_toJSON(shippingFixedOption.getDescription()));
		}

		if (shippingFixedOption.getId() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"id\": ");

			sb.append(shippingFixedOption.getId());
		}

		if (shippingFixedOption.getKey() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"key\": ");

			sb.append("\"");

			sb.append(_escape(shippingFixedOption.getKey()));

			sb.append("\"");
		}

		if (shippingFixedOption.getName() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"name\": ");

			sb.append(_toJSON(shippingFixedOption.getName()));
		}

		if (shippingFixedOption.getPriority() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"priority\": ");

			sb.append(shippingFixedOption.getPriority());
		}

		if (shippingFixedOption.getShippingFixedOptionOrderTypes() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"shippingFixedOptionOrderTypes\": ");

			sb.append("[");

			for (int i = 0;
				 i <
					 shippingFixedOption.
						 getShippingFixedOptionOrderTypes().length;
				 i++) {

				sb.append(
					String.valueOf(
						shippingFixedOption.getShippingFixedOptionOrderTypes()
							[i]));

				if ((i + 1) < shippingFixedOption.
						getShippingFixedOptionOrderTypes().length) {

					sb.append(", ");
				}
			}

			sb.append("]");
		}

		if (shippingFixedOption.getShippingFixedOptionRels() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"shippingFixedOptionRels\": ");

			sb.append("[");

			for (int i = 0;
				 i < shippingFixedOption.getShippingFixedOptionRels().length;
				 i++) {

				sb.append(
					String.valueOf(
						shippingFixedOption.getShippingFixedOptionRels()[i]));

				if ((i + 1) <
						shippingFixedOption.
							getShippingFixedOptionRels().length) {

					sb.append(", ");
				}
			}

			sb.append("]");
		}

		if (shippingFixedOption.getShippingFixedOptionTerms() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"shippingFixedOptionTerms\": ");

			sb.append("[");

			for (int i = 0;
				 i < shippingFixedOption.getShippingFixedOptionTerms().length;
				 i++) {

				sb.append(
					String.valueOf(
						shippingFixedOption.getShippingFixedOptionTerms()[i]));

				if ((i + 1) <
						shippingFixedOption.
							getShippingFixedOptionTerms().length) {

					sb.append(", ");
				}
			}

			sb.append("]");
		}

		if (shippingFixedOption.getShippingMethodExternalReferenceCode() !=
				null) {

			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"shippingMethodExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(
				_escape(
					shippingFixedOption.
						getShippingMethodExternalReferenceCode()));

			sb.append("\"");
		}

		if (shippingFixedOption.getShippingMethodId() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"shippingMethodId\": ");

			sb.append(shippingFixedOption.getShippingMethodId());
		}

		sb.append("}");

		return sb.toString();
	}

	public static Map<String, Object> toMap(String json) {
		ShippingFixedOptionJSONParser shippingFixedOptionJSONParser =
			new ShippingFixedOptionJSONParser();

		return shippingFixedOptionJSONParser.parseToMap(json);
	}

	public static Map<String, String> toMap(
		ShippingFixedOption shippingFixedOption) {

		if (shippingFixedOption == null) {
			return null;
		}

		Map<String, String> map = new TreeMap<>();

		if (shippingFixedOption.getAmount() == null) {
			map.put("amount", null);
		}
		else {
			map.put("amount", String.valueOf(shippingFixedOption.getAmount()));
		}

		if (shippingFixedOption.getDescription() == null) {
			map.put("description", null);
		}
		else {
			map.put(
				"description",
				String.valueOf(shippingFixedOption.getDescription()));
		}

		if (shippingFixedOption.getId() == null) {
			map.put("id", null);
		}
		else {
			map.put("id", String.valueOf(shippingFixedOption.getId()));
		}

		if (shippingFixedOption.getKey() == null) {
			map.put("key", null);
		}
		else {
			map.put("key", String.valueOf(shippingFixedOption.getKey()));
		}

		if (shippingFixedOption.getName() == null) {
			map.put("name", null);
		}
		else {
			map.put("name", String.valueOf(shippingFixedOption.getName()));
		}

		if (shippingFixedOption.getPriority() == null) {
			map.put("priority", null);
		}
		else {
			map.put(
				"priority", String.valueOf(shippingFixedOption.getPriority()));
		}

		if (shippingFixedOption.getShippingFixedOptionOrderTypes() == null) {
			map.put("shippingFixedOptionOrderTypes", null);
		}
		else {
			map.put(
				"shippingFixedOptionOrderTypes",
				String.valueOf(
					shippingFixedOption.getShippingFixedOptionOrderTypes()));
		}

		if (shippingFixedOption.getShippingFixedOptionRels() == null) {
			map.put("shippingFixedOptionRels", null);
		}
		else {
			map.put(
				"shippingFixedOptionRels",
				String.valueOf(
					shippingFixedOption.getShippingFixedOptionRels()));
		}

		if (shippingFixedOption.getShippingFixedOptionTerms() == null) {
			map.put("shippingFixedOptionTerms", null);
		}
		else {
			map.put(
				"shippingFixedOptionTerms",
				String.valueOf(
					shippingFixedOption.getShippingFixedOptionTerms()));
		}

		if (shippingFixedOption.getShippingMethodExternalReferenceCode() ==
				null) {

			map.put("shippingMethodExternalReferenceCode", null);
		}
		else {
			map.put(
				"shippingMethodExternalReferenceCode",
				String.valueOf(
					shippingFixedOption.
						getShippingMethodExternalReferenceCode()));
		}

		if (shippingFixedOption.getShippingMethodId() == null) {
			map.put("shippingMethodId", null);
		}
		else {
			map.put(
				"shippingMethodId",
				String.valueOf(shippingFixedOption.getShippingMethodId()));
		}

		return map;
	}

	public static class ShippingFixedOptionJSONParser
		extends BaseJSONParser<ShippingFixedOption> {

		@Override
		protected ShippingFixedOption createDTO() {
			return new ShippingFixedOption();
		}

		@Override
		protected ShippingFixedOption[] createDTOArray(int size) {
			return new ShippingFixedOption[size];
		}

		@Override
		protected boolean parseMaps(String jsonParserFieldName) {
			if (Objects.equals(jsonParserFieldName, "amount")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "description")) {
				return true;
			}
			else if (Objects.equals(jsonParserFieldName, "id")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "key")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "name")) {
				return true;
			}
			else if (Objects.equals(jsonParserFieldName, "priority")) {
				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName, "shippingFixedOptionOrderTypes")) {

				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName, "shippingFixedOptionRels")) {

				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName, "shippingFixedOptionTerms")) {

				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName,
						"shippingMethodExternalReferenceCode")) {

				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "shippingMethodId")) {
				return false;
			}

			return false;
		}

		@Override
		protected void setField(
			ShippingFixedOption shippingFixedOption, String jsonParserFieldName,
			Object jsonParserFieldValue) {

			if (Objects.equals(jsonParserFieldName, "amount")) {
				if (jsonParserFieldValue != null) {
					shippingFixedOption.setAmount(
						Double.valueOf((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(jsonParserFieldName, "description")) {
				if (jsonParserFieldValue != null) {
					shippingFixedOption.setDescription(
						(Map<String, String>)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "id")) {
				if (jsonParserFieldValue != null) {
					shippingFixedOption.setId(
						Long.valueOf((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(jsonParserFieldName, "key")) {
				if (jsonParserFieldValue != null) {
					shippingFixedOption.setKey((String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "name")) {
				if (jsonParserFieldValue != null) {
					shippingFixedOption.setName(
						(Map<String, String>)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "priority")) {
				if (jsonParserFieldValue != null) {
					shippingFixedOption.setPriority(
						Double.valueOf((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(
						jsonParserFieldName, "shippingFixedOptionOrderTypes")) {

				if (jsonParserFieldValue != null) {
					Object[] jsonParserFieldValues =
						(Object[])jsonParserFieldValue;

					ShippingFixedOptionOrderType[]
						shippingFixedOptionOrderTypesArray =
							new ShippingFixedOptionOrderType
								[jsonParserFieldValues.length];

					for (int i = 0;
						 i < shippingFixedOptionOrderTypesArray.length; i++) {

						shippingFixedOptionOrderTypesArray[i] =
							ShippingFixedOptionOrderTypeSerDes.toDTO(
								(String)jsonParserFieldValues[i]);
					}

					shippingFixedOption.setShippingFixedOptionOrderTypes(
						shippingFixedOptionOrderTypesArray);
				}
			}
			else if (Objects.equals(
						jsonParserFieldName, "shippingFixedOptionRels")) {

				if (jsonParserFieldValue != null) {
					Object[] jsonParserFieldValues =
						(Object[])jsonParserFieldValue;

					ShippingFixedOptionRel[] shippingFixedOptionRelsArray =
						new ShippingFixedOptionRel
							[jsonParserFieldValues.length];

					for (int i = 0; i < shippingFixedOptionRelsArray.length;
						 i++) {

						shippingFixedOptionRelsArray[i] =
							ShippingFixedOptionRelSerDes.toDTO(
								(String)jsonParserFieldValues[i]);
					}

					shippingFixedOption.setShippingFixedOptionRels(
						shippingFixedOptionRelsArray);
				}
			}
			else if (Objects.equals(
						jsonParserFieldName, "shippingFixedOptionTerms")) {

				if (jsonParserFieldValue != null) {
					Object[] jsonParserFieldValues =
						(Object[])jsonParserFieldValue;

					ShippingFixedOptionTerm[] shippingFixedOptionTermsArray =
						new ShippingFixedOptionTerm
							[jsonParserFieldValues.length];

					for (int i = 0; i < shippingFixedOptionTermsArray.length;
						 i++) {

						shippingFixedOptionTermsArray[i] =
							ShippingFixedOptionTermSerDes.toDTO(
								(String)jsonParserFieldValues[i]);
					}

					shippingFixedOption.setShippingFixedOptionTerms(
						shippingFixedOptionTermsArray);
				}
			}
			else if (Objects.equals(
						jsonParserFieldName,
						"shippingMethodExternalReferenceCode")) {

				if (jsonParserFieldValue != null) {
					shippingFixedOption.setShippingMethodExternalReferenceCode(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "shippingMethodId")) {
				if (jsonParserFieldValue != null) {
					shippingFixedOption.setShippingMethodId(
						Long.valueOf((String)jsonParserFieldValue));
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
// LIFERAY-REST-BUILDER-HASH:1105618183