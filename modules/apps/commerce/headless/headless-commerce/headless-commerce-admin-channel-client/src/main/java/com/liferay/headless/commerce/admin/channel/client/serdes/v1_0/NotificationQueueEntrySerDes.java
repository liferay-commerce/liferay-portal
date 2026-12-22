/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.client.serdes.v1_0;

import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.NotificationQueueEntry;
import com.liferay.headless.commerce.admin.channel.client.json.BaseJSONParser;

import jakarta.annotation.Generated;

import java.text.DateFormat;
import java.text.SimpleDateFormat;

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
public class NotificationQueueEntrySerDes {

	public static NotificationQueueEntry toDTO(String json) {
		NotificationQueueEntryJSONParser notificationQueueEntryJSONParser =
			new NotificationQueueEntryJSONParser();

		return notificationQueueEntryJSONParser.parseToDTO(json);
	}

	public static NotificationQueueEntry[] toDTOs(String json) {
		NotificationQueueEntryJSONParser notificationQueueEntryJSONParser =
			new NotificationQueueEntryJSONParser();

		return notificationQueueEntryJSONParser.parseToDTOs(json);
	}

	public static String toJSON(NotificationQueueEntry notificationQueueEntry) {
		if (notificationQueueEntry == null) {
			return "null";
		}

		StringBuilder sb = new StringBuilder();

		sb.append("{");

		DateFormat liferayToJSONDateFormat = new SimpleDateFormat(
			"yyyy-MM-dd'T'HH:mm:ssXX");

		if (notificationQueueEntry.getBcc() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"bcc\": ");

			sb.append("\"");

			sb.append(_escape(notificationQueueEntry.getBcc()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getBody() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"body\": ");

			sb.append("\"");

			sb.append(_escape(notificationQueueEntry.getBody()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getCc() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"cc\": ");

			sb.append("\"");

			sb.append(_escape(notificationQueueEntry.getCc()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getChannelExternalReferenceCode() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"channelExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(
				_escape(
					notificationQueueEntry.getChannelExternalReferenceCode()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getChannelId() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"channelId\": ");

			sb.append(notificationQueueEntry.getChannelId());
		}

		if (notificationQueueEntry.getClassExternalReferenceCode() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"classExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(
				_escape(
					notificationQueueEntry.getClassExternalReferenceCode()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getClassName() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"className\": ");

			sb.append("\"");

			sb.append(_escape(notificationQueueEntry.getClassName()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getCreator() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"creator\": ");

			sb.append(notificationQueueEntry.getCreator());
		}

		if (notificationQueueEntry.getDateCreated() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"dateCreated\": ");

			sb.append("\"");

			sb.append(
				liferayToJSONDateFormat.format(
					notificationQueueEntry.getDateCreated()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getDateModified() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"dateModified\": ");

			sb.append("\"");

			sb.append(
				liferayToJSONDateFormat.format(
					notificationQueueEntry.getDateModified()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getExternalReferenceCode() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"externalReferenceCode\": ");

			sb.append("\"");

			sb.append(
				_escape(notificationQueueEntry.getExternalReferenceCode()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getFrom() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"from\": ");

			sb.append("\"");

			sb.append(_escape(notificationQueueEntry.getFrom()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getFromName() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"fromName\": ");

			sb.append("\"");

			sb.append(_escape(notificationQueueEntry.getFromName()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getId() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"id\": ");

			sb.append(notificationQueueEntry.getId());
		}

		if (notificationQueueEntry.
				getNotificationTemplateExternalReferenceCode() != null) {

			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"notificationTemplateExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(
				_escape(
					notificationQueueEntry.
						getNotificationTemplateExternalReferenceCode()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getNotificationTemplateId() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"notificationTemplateId\": ");

			sb.append(notificationQueueEntry.getNotificationTemplateId());
		}

		if (notificationQueueEntry.getPriority() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"priority\": ");

			sb.append(notificationQueueEntry.getPriority());
		}

		if (notificationQueueEntry.getSent() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"sent\": ");

			sb.append(notificationQueueEntry.getSent());
		}

		if (notificationQueueEntry.getSentDate() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"sentDate\": ");

			sb.append("\"");

			sb.append(
				liferayToJSONDateFormat.format(
					notificationQueueEntry.getSentDate()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getSubject() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"subject\": ");

			sb.append("\"");

			sb.append(_escape(notificationQueueEntry.getSubject()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getTo() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"to\": ");

			sb.append("\"");

			sb.append(_escape(notificationQueueEntry.getTo()));

			sb.append("\"");
		}

		if (notificationQueueEntry.getToName() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"toName\": ");

			sb.append("\"");

			sb.append(_escape(notificationQueueEntry.getToName()));

			sb.append("\"");
		}

		sb.append("}");

		return sb.toString();
	}

	public static Map<String, Object> toMap(String json) {
		NotificationQueueEntryJSONParser notificationQueueEntryJSONParser =
			new NotificationQueueEntryJSONParser();

		return notificationQueueEntryJSONParser.parseToMap(json);
	}

	public static Map<String, String> toMap(
		NotificationQueueEntry notificationQueueEntry) {

		if (notificationQueueEntry == null) {
			return null;
		}

		Map<String, String> map = new TreeMap<>();

		DateFormat liferayToJSONDateFormat = new SimpleDateFormat(
			"yyyy-MM-dd'T'HH:mm:ssXX");

		if (notificationQueueEntry.getBcc() == null) {
			map.put("bcc", null);
		}
		else {
			map.put("bcc", String.valueOf(notificationQueueEntry.getBcc()));
		}

		if (notificationQueueEntry.getBody() == null) {
			map.put("body", null);
		}
		else {
			map.put("body", String.valueOf(notificationQueueEntry.getBody()));
		}

		if (notificationQueueEntry.getCc() == null) {
			map.put("cc", null);
		}
		else {
			map.put("cc", String.valueOf(notificationQueueEntry.getCc()));
		}

		if (notificationQueueEntry.getChannelExternalReferenceCode() == null) {
			map.put("channelExternalReferenceCode", null);
		}
		else {
			map.put(
				"channelExternalReferenceCode",
				String.valueOf(
					notificationQueueEntry.getChannelExternalReferenceCode()));
		}

		if (notificationQueueEntry.getChannelId() == null) {
			map.put("channelId", null);
		}
		else {
			map.put(
				"channelId",
				String.valueOf(notificationQueueEntry.getChannelId()));
		}

		if (notificationQueueEntry.getClassExternalReferenceCode() == null) {
			map.put("classExternalReferenceCode", null);
		}
		else {
			map.put(
				"classExternalReferenceCode",
				String.valueOf(
					notificationQueueEntry.getClassExternalReferenceCode()));
		}

		if (notificationQueueEntry.getClassName() == null) {
			map.put("className", null);
		}
		else {
			map.put(
				"className",
				String.valueOf(notificationQueueEntry.getClassName()));
		}

		if (notificationQueueEntry.getCreator() == null) {
			map.put("creator", null);
		}
		else {
			map.put(
				"creator", String.valueOf(notificationQueueEntry.getCreator()));
		}

		if (notificationQueueEntry.getDateCreated() == null) {
			map.put("dateCreated", null);
		}
		else {
			map.put(
				"dateCreated",
				liferayToJSONDateFormat.format(
					notificationQueueEntry.getDateCreated()));
		}

		if (notificationQueueEntry.getDateModified() == null) {
			map.put("dateModified", null);
		}
		else {
			map.put(
				"dateModified",
				liferayToJSONDateFormat.format(
					notificationQueueEntry.getDateModified()));
		}

		if (notificationQueueEntry.getExternalReferenceCode() == null) {
			map.put("externalReferenceCode", null);
		}
		else {
			map.put(
				"externalReferenceCode",
				String.valueOf(
					notificationQueueEntry.getExternalReferenceCode()));
		}

		if (notificationQueueEntry.getFrom() == null) {
			map.put("from", null);
		}
		else {
			map.put("from", String.valueOf(notificationQueueEntry.getFrom()));
		}

		if (notificationQueueEntry.getFromName() == null) {
			map.put("fromName", null);
		}
		else {
			map.put(
				"fromName",
				String.valueOf(notificationQueueEntry.getFromName()));
		}

		if (notificationQueueEntry.getId() == null) {
			map.put("id", null);
		}
		else {
			map.put("id", String.valueOf(notificationQueueEntry.getId()));
		}

		if (notificationQueueEntry.
				getNotificationTemplateExternalReferenceCode() == null) {

			map.put("notificationTemplateExternalReferenceCode", null);
		}
		else {
			map.put(
				"notificationTemplateExternalReferenceCode",
				String.valueOf(
					notificationQueueEntry.
						getNotificationTemplateExternalReferenceCode()));
		}

		if (notificationQueueEntry.getNotificationTemplateId() == null) {
			map.put("notificationTemplateId", null);
		}
		else {
			map.put(
				"notificationTemplateId",
				String.valueOf(
					notificationQueueEntry.getNotificationTemplateId()));
		}

		if (notificationQueueEntry.getPriority() == null) {
			map.put("priority", null);
		}
		else {
			map.put(
				"priority",
				String.valueOf(notificationQueueEntry.getPriority()));
		}

		if (notificationQueueEntry.getSent() == null) {
			map.put("sent", null);
		}
		else {
			map.put("sent", String.valueOf(notificationQueueEntry.getSent()));
		}

		if (notificationQueueEntry.getSentDate() == null) {
			map.put("sentDate", null);
		}
		else {
			map.put(
				"sentDate",
				liferayToJSONDateFormat.format(
					notificationQueueEntry.getSentDate()));
		}

		if (notificationQueueEntry.getSubject() == null) {
			map.put("subject", null);
		}
		else {
			map.put(
				"subject", String.valueOf(notificationQueueEntry.getSubject()));
		}

		if (notificationQueueEntry.getTo() == null) {
			map.put("to", null);
		}
		else {
			map.put("to", String.valueOf(notificationQueueEntry.getTo()));
		}

		if (notificationQueueEntry.getToName() == null) {
			map.put("toName", null);
		}
		else {
			map.put(
				"toName", String.valueOf(notificationQueueEntry.getToName()));
		}

		return map;
	}

	public static class NotificationQueueEntryJSONParser
		extends BaseJSONParser<NotificationQueueEntry> {

		@Override
		protected NotificationQueueEntry createDTO() {
			return new NotificationQueueEntry();
		}

		@Override
		protected NotificationQueueEntry[] createDTOArray(int size) {
			return new NotificationQueueEntry[size];
		}

		@Override
		protected boolean parseMaps(String jsonParserFieldName) {
			if (Objects.equals(jsonParserFieldName, "bcc")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "body")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "cc")) {
				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName, "channelExternalReferenceCode")) {

				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "channelId")) {
				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName, "classExternalReferenceCode")) {

				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "className")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "creator")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "dateCreated")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "dateModified")) {
				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName, "externalReferenceCode")) {

				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "from")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "fromName")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "id")) {
				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName,
						"notificationTemplateExternalReferenceCode")) {

				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName, "notificationTemplateId")) {

				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "priority")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "sent")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "sentDate")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "subject")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "to")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "toName")) {
				return false;
			}

			return false;
		}

		@Override
		protected void setField(
			NotificationQueueEntry notificationQueueEntry,
			String jsonParserFieldName, Object jsonParserFieldValue) {

			if (Objects.equals(jsonParserFieldName, "bcc")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setBcc((String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "body")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setBody(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "cc")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setCc((String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(
						jsonParserFieldName, "channelExternalReferenceCode")) {

				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setChannelExternalReferenceCode(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "channelId")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setChannelId(
						Long.valueOf((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(
						jsonParserFieldName, "classExternalReferenceCode")) {

				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setClassExternalReferenceCode(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "className")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setClassName(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "creator")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setCreator(
						CreatorSerDes.toDTO((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(jsonParserFieldName, "dateCreated")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setDateCreated(
						toDate((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(jsonParserFieldName, "dateModified")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setDateModified(
						toDate((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(
						jsonParserFieldName, "externalReferenceCode")) {

				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setExternalReferenceCode(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "from")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setFrom(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "fromName")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setFromName(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "id")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setId(
						Long.valueOf((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(
						jsonParserFieldName,
						"notificationTemplateExternalReferenceCode")) {

				if (jsonParserFieldValue != null) {
					notificationQueueEntry.
						setNotificationTemplateExternalReferenceCode(
							(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(
						jsonParserFieldName, "notificationTemplateId")) {

				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setNotificationTemplateId(
						Long.valueOf((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(jsonParserFieldName, "priority")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setPriority(
						Double.valueOf((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(jsonParserFieldName, "sent")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setSent(
						(Boolean)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "sentDate")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setSentDate(
						toDate((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(jsonParserFieldName, "subject")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setSubject(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "to")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setTo((String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "toName")) {
				if (jsonParserFieldValue != null) {
					notificationQueueEntry.setToName(
						(String)jsonParserFieldValue);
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
// LIFERAY-REST-BUILDER-HASH:-1897788118