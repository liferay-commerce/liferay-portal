/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.client.serdes.v1_0;

import com.liferay.headless.commerce.admin.catalog.client.dto.v1_0.WishListItem;
import com.liferay.headless.commerce.admin.catalog.client.json.BaseJSONParser;

import jakarta.annotation.Generated;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * @author Zoltán Takács
 * @generated
 */
@Generated("")
public class WishListItemSerDes {

	public static WishListItem toDTO(String json) {
		WishListItemJSONParser wishListItemJSONParser =
			new WishListItemJSONParser();

		return wishListItemJSONParser.parseToDTO(json);
	}

	public static WishListItem[] toDTOs(String json) {
		WishListItemJSONParser wishListItemJSONParser =
			new WishListItemJSONParser();

		return wishListItemJSONParser.parseToDTOs(json);
	}

	public static String toJSON(WishListItem wishListItem) {
		if (wishListItem == null) {
			return "null";
		}

		StringBuilder sb = new StringBuilder();

		sb.append("{");

		if (wishListItem.getCatalogCurrencyCode() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"catalogCurrencyCode\": ");

			sb.append("\"");

			sb.append(_escape(wishListItem.getCatalogCurrencyCode()));

			sb.append("\"");
		}

		if (wishListItem.getCatalogCurrencyExternalReferenceCode() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"catalogCurrencyExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(
				_escape(
					wishListItem.getCatalogCurrencyExternalReferenceCode()));

			sb.append("\"");
		}

		if (wishListItem.getCatalogExternalReferenceCode() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"catalogExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(_escape(wishListItem.getCatalogExternalReferenceCode()));

			sb.append("\"");
		}

		if (wishListItem.getId() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"id\": ");

			sb.append(wishListItem.getId());
		}

		if (wishListItem.getJson() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"json\": ");

			sb.append("\"");

			sb.append(_escape(wishListItem.getJson()));

			sb.append("\"");
		}

		if (wishListItem.getProductExternalReferenceCode() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"productExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(_escape(wishListItem.getProductExternalReferenceCode()));

			sb.append("\"");
		}

		if (wishListItem.getProductId() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"productId\": ");

			sb.append(wishListItem.getProductId());
		}

		if (wishListItem.getProductType() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"productType\": ");

			sb.append("\"");

			sb.append(_escape(wishListItem.getProductType()));

			sb.append("\"");
		}

		if (wishListItem.getSkuExternalReferenceCode() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"skuExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(_escape(wishListItem.getSkuExternalReferenceCode()));

			sb.append("\"");
		}

		if (wishListItem.getSkuId() != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"skuId\": ");

			sb.append(wishListItem.getSkuId());
		}

		sb.append("}");

		return sb.toString();
	}

	public static Map<String, Object> toMap(String json) {
		WishListItemJSONParser wishListItemJSONParser =
			new WishListItemJSONParser();

		return wishListItemJSONParser.parseToMap(json);
	}

	public static Map<String, String> toMap(WishListItem wishListItem) {
		if (wishListItem == null) {
			return null;
		}

		Map<String, String> map = new TreeMap<>();

		if (wishListItem.getCatalogCurrencyCode() == null) {
			map.put("catalogCurrencyCode", null);
		}
		else {
			map.put(
				"catalogCurrencyCode",
				String.valueOf(wishListItem.getCatalogCurrencyCode()));
		}

		if (wishListItem.getCatalogCurrencyExternalReferenceCode() == null) {
			map.put("catalogCurrencyExternalReferenceCode", null);
		}
		else {
			map.put(
				"catalogCurrencyExternalReferenceCode",
				String.valueOf(
					wishListItem.getCatalogCurrencyExternalReferenceCode()));
		}

		if (wishListItem.getCatalogExternalReferenceCode() == null) {
			map.put("catalogExternalReferenceCode", null);
		}
		else {
			map.put(
				"catalogExternalReferenceCode",
				String.valueOf(wishListItem.getCatalogExternalReferenceCode()));
		}

		if (wishListItem.getId() == null) {
			map.put("id", null);
		}
		else {
			map.put("id", String.valueOf(wishListItem.getId()));
		}

		if (wishListItem.getJson() == null) {
			map.put("json", null);
		}
		else {
			map.put("json", String.valueOf(wishListItem.getJson()));
		}

		if (wishListItem.getProductExternalReferenceCode() == null) {
			map.put("productExternalReferenceCode", null);
		}
		else {
			map.put(
				"productExternalReferenceCode",
				String.valueOf(wishListItem.getProductExternalReferenceCode()));
		}

		if (wishListItem.getProductId() == null) {
			map.put("productId", null);
		}
		else {
			map.put("productId", String.valueOf(wishListItem.getProductId()));
		}

		if (wishListItem.getProductType() == null) {
			map.put("productType", null);
		}
		else {
			map.put(
				"productType", String.valueOf(wishListItem.getProductType()));
		}

		if (wishListItem.getSkuExternalReferenceCode() == null) {
			map.put("skuExternalReferenceCode", null);
		}
		else {
			map.put(
				"skuExternalReferenceCode",
				String.valueOf(wishListItem.getSkuExternalReferenceCode()));
		}

		if (wishListItem.getSkuId() == null) {
			map.put("skuId", null);
		}
		else {
			map.put("skuId", String.valueOf(wishListItem.getSkuId()));
		}

		return map;
	}

	public static class WishListItemJSONParser
		extends BaseJSONParser<WishListItem> {

		@Override
		protected WishListItem createDTO() {
			return new WishListItem();
		}

		@Override
		protected WishListItem[] createDTOArray(int size) {
			return new WishListItem[size];
		}

		@Override
		protected boolean parseMaps(String jsonParserFieldName) {
			if (Objects.equals(jsonParserFieldName, "catalogCurrencyCode")) {
				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName,
						"catalogCurrencyExternalReferenceCode")) {

				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName, "catalogExternalReferenceCode")) {

				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "id")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "json")) {
				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName, "productExternalReferenceCode")) {

				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "productId")) {
				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "productType")) {
				return false;
			}
			else if (Objects.equals(
						jsonParserFieldName, "skuExternalReferenceCode")) {

				return false;
			}
			else if (Objects.equals(jsonParserFieldName, "skuId")) {
				return false;
			}

			return false;
		}

		@Override
		protected void setField(
			WishListItem wishListItem, String jsonParserFieldName,
			Object jsonParserFieldValue) {

			if (Objects.equals(jsonParserFieldName, "catalogCurrencyCode")) {
				if (jsonParserFieldValue != null) {
					wishListItem.setCatalogCurrencyCode(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(
						jsonParserFieldName,
						"catalogCurrencyExternalReferenceCode")) {

				if (jsonParserFieldValue != null) {
					wishListItem.setCatalogCurrencyExternalReferenceCode(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(
						jsonParserFieldName, "catalogExternalReferenceCode")) {

				if (jsonParserFieldValue != null) {
					wishListItem.setCatalogExternalReferenceCode(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "id")) {
				if (jsonParserFieldValue != null) {
					wishListItem.setId(
						Long.valueOf((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(jsonParserFieldName, "json")) {
				if (jsonParserFieldValue != null) {
					wishListItem.setJson((String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(
						jsonParserFieldName, "productExternalReferenceCode")) {

				if (jsonParserFieldValue != null) {
					wishListItem.setProductExternalReferenceCode(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "productId")) {
				if (jsonParserFieldValue != null) {
					wishListItem.setProductId(
						Long.valueOf((String)jsonParserFieldValue));
				}
			}
			else if (Objects.equals(jsonParserFieldName, "productType")) {
				if (jsonParserFieldValue != null) {
					wishListItem.setProductType((String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(
						jsonParserFieldName, "skuExternalReferenceCode")) {

				if (jsonParserFieldValue != null) {
					wishListItem.setSkuExternalReferenceCode(
						(String)jsonParserFieldValue);
				}
			}
			else if (Objects.equals(jsonParserFieldName, "skuId")) {
				if (jsonParserFieldValue != null) {
					wishListItem.setSkuId(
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
// LIFERAY-REST-BUILDER-HASH:-2038369171