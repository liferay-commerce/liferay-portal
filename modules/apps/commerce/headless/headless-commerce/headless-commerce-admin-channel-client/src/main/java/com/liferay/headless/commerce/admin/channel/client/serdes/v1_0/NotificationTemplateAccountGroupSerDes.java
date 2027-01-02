/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.client.serdes.v1_0;

import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.NotificationTemplateAccountGroup;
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
public class NotificationTemplateAccountGroupSerDes {

	public static NotificationTemplateAccountGroup toDTO(String json) {
		NotificationTemplateAccountGroupJSONParser
			notificationTemplateAccountGroupJSONParser =
				new NotificationTemplateAccountGroupJSONParser();

		return notificationTemplateAccountGroupJSONParser.parseToDTO(json);
	}

	public static NotificationTemplateAccountGroup[] toDTOs(String json) {
		NotificationTemplateAccountGroupJSONParser
			notificationTemplateAccountGroupJSONParser =
				new NotificationTemplateAccountGroupJSONParser();

		return notificationTemplateAccountGroupJSONParser.parseToDTOs(json);
	}

	public static String toJSON(
		NotificationTemplateAccountGroup notificationTemplateAccountGroup) {

		if (notificationTemplateAccountGroup == null) {
			return "null";
		}

		StringBuilder sb = new StringBuilder();

		sb.append("{");

		if (notificationTemplateAccountGroup.
				getAccountGroupExternalReferenceCode() != null) {

			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"accountGroupExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(
				_escape(
					notificationTemplateAccountGroup.
						getAccountGroupExternalReferenceCode()));

			sb.append("\"");
		}

		if (notificationTemplateAccountGroup.getAccountGroupId() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"accountGroupId\": ");

			sb.append(notificationTemplateAccountGroup.getAccountGroupId());
		}

		if (notificationTemplateAccountGroup.getId() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"id\": ");

			sb.append(notificationTemplateAccountGroup.getId());
		}

		sb.append("}");

		return sb.toString();
	}

	public static Map<String, Object> toMap(String json) {
		NotificationTemplateAccountGroupJSONParser
			notificationTemplateAccountGroupJSONParser =
				new NotificationTemplateAccountGroupJSONParser();

		return notificationTemplateAccountGroupJSONParser.parseToMap(json);
	}

	public static Map<String, String> toMap(
		NotificationTemplateAccountGroup notificationTemplateAccountGroup) {

		if (notificationTemplateAccountGroup == null) {
			return null;
		}

		Map<String, String> map = new TreeMap<>();

		if (notificationTemplateAccountGroup.
				getAccountGroupExternalReferenceCode() == null) {

			map.put("accountGroupExternalReferenceCode", null);
		}
		else {
			map.put(
				"accountGroupExternalReferenceCode",
				String.valueOf(
					notificationTemplateAccountGroup.
						getAccountGroupExternalReferenceCode()));
		}

		if (notificationTemplateAccountGroup.getAccountGroupId() == null) {
			map.put("accountGroupId", null);
		}
		else {
			map.put(
				"accountGroupId",
				String.valueOf(
					notificationTemplateAccountGroup.getAccountGroupId()));
		}

		if (notificationTemplateAccountGroup.getId() == null) {
			map.put("id", null);
		}
		else {
			map.put(
				"id", String.valueOf(notificationTemplateAccountGroup.getId()));
		}

		return map;
	}

	public static class NotificationTemplateAccountGroupJSONParser
		extends BaseJSONParser<NotificationTemplateAccountGroup> {

		@Override
		protected NotificationTemplateAccountGroup createDTO() {
			return new NotificationTemplateAccountGroup();
		}

		@Override
		protected NotificationTemplateAccountGroup[] createDTOArray(int size) {
			return new NotificationTemplateAccountGroup[size];
		}

		@Override
		protected boolean parseMaps(String jsonParserFieldName) {
			if (Objects.equals(
					jsonParserFieldName, "accountGroupExternalReferenceCode")) {

				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "accountGroupId")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "id")) {
				return false;
			}

			return false;
		}

		@Override
		protected void setField(
			NotificationTemplateAccountGroup notificationTemplateAccountGroup,
			String jsonParserFieldName, Object jsonParserFieldValue) {

			if (Objects.equals(
					jsonParserFieldName, "accountGroupExternalReferenceCode")) {

				if (jsonParserFieldValue != null) {
					notificationTemplateAccountGroup.
						setAccountGroupExternalReferenceCode(
							(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "accountGroupId")) {
				if (jsonParserFieldValue != null) {
					notificationTemplateAccountGroup.setAccountGroupId(
						Long.valueOf((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(jsonParserFieldName, "id")) {
				if (jsonParserFieldValue != null) {
					notificationTemplateAccountGroup.setId(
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
// LIFERAY-REST-BUILDER-HASH:630125840