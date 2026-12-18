/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.object.validation.rule;

import com.liferay.commerce.constants.CommerceActionKeys;
import com.liferay.commerce.constants.CommerceConstants;
import com.liferay.commerce.constants.CommerceReturnConstants;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.service.CommerceOrderLocalService;
import com.liferay.object.model.ObjectEntry;
import com.liferay.object.service.ObjectEntryLocalService;
import com.liferay.object.validation.rule.ObjectValidationRuleEngine;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.kernel.security.permission.resource.PortletResourcePermission;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.StringUtil;

import java.io.Serializable;

import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Crescenzo Rega
 */
@Component(service = ObjectValidationRuleEngine.class)
public class CommerceReturnItemPermissionObjectValidationRuleEngineImpl
	extends BasePermissionObjectValidationRuleEngineImpl {

	@Override
	protected String getObjectDefinitionName() {
		return "CommerceReturnItem";
	}

	@Override
	protected boolean hasValidationCriteriaMet(Map<String, Object> inputObjects)
		throws Exception {

		Map<String, Object> entryDTO = (Map<String, Object>)inputObjects.get(
			"entryDTO");

		Map<String, Object> properties = (Map<String, Object>)entryDTO.get(
			"properties");

		Map<String, Object> originalEntryDTO =
			(Map<String, Object>)inputObjects.get("originalEntryDTO");

		ObjectEntry objectEntry = _objectEntryLocalService.fetchObjectEntry(
			GetterUtil.getLong(
				properties.get(
					"r_commerceReturnToCommerceReturnItems_l_" +
						"commerceReturnId")));

		if (MapUtil.isEmpty(originalEntryDTO)) {
			if (_hasCommerceOrderViewPermission(objectEntry) &&
				(GetterUtil.getDouble(properties.get("authorized")) == 0) &&
				!GetterUtil.getBoolean(
					properties.get(
						"authorizeReturnWithoutReturningProducts")) &&
				(GetterUtil.getDouble(properties.get("received")) == 0)) {

				return true;
			}

			return _portletResourcePermission.contains(
				PermissionThreadLocal.getPermissionChecker(), null,
				CommerceActionKeys.MANAGE_RETURNS);
		}

		Map<String, Object> originalProperties =
			(Map<String, Object>)originalEntryDTO.get("properties");

		ObjectEntry originalObjectEntry =
			_objectEntryLocalService.fetchObjectEntry(
				GetterUtil.getLong(
					originalProperties.get(
						"r_commerceReturnToCommerceReturnItems_l_" +
							"commerceReturnId")));

		if ((objectEntry != null) &&
			(objectEntry.getObjectEntryId() !=
				originalObjectEntry.getObjectEntryId()) &&
			!_hasCommerceOrderViewPermission(objectEntry)) {

			return _portletResourcePermission.contains(
				PermissionThreadLocal.getPermissionChecker(), null,
				CommerceActionKeys.MANAGE_RETURNS);
		}

		Map<String, Serializable> originalValues =
			originalObjectEntry.getValues();

		String currentReturnStatus = GetterUtil.getString(
			originalValues.get("returnStatus"));

		if (StringUtil.equalsIgnoreCase(
				currentReturnStatus,
				CommerceReturnConstants.RETURN_STATUS_DRAFT)) {

			if (StringUtil.equals(
					GetterUtil.getString(entryDTO.get("externalReferenceCode")),
					GetterUtil.getString(
						originalEntryDTO.get("externalReferenceCode"))) &&
				equals(
					originalProperties, properties, "authorized",
					"authorizeReturnWithoutReturningProducts", "received")) {

				return true;
			}

			return _portletResourcePermission.contains(
				PermissionThreadLocal.getPermissionChecker(), null,
				CommerceActionKeys.MANAGE_RETURNS);
		}

		if (StringUtil.equals(
				GetterUtil.getString(entryDTO.get("externalReferenceCode")),
				GetterUtil.getString(
					originalEntryDTO.get("externalReferenceCode"))) &&
			equals(
				originalProperties, properties, "authorized",
				"authorizeReturnWithoutReturningProducts", "quantity",
				"received", "returnReason")) {

			return true;
		}

		return _portletResourcePermission.contains(
			PermissionThreadLocal.getPermissionChecker(), null,
			CommerceActionKeys.MANAGE_RETURNS);
	}

	private boolean _hasCommerceOrderViewPermission(ObjectEntry objectEntry)
		throws Exception {

		if (objectEntry == null) {
			return false;
		}

		Map<String, Serializable> values = objectEntry.getValues();

		CommerceOrder commerceOrder =
			_commerceOrderLocalService.fetchCommerceOrder(
				GetterUtil.getLong(
					values.get(
						"r_commerceOrderToCommerceReturns_commerceOrderId")));

		if (commerceOrder == null) {
			return false;
		}

		return _commerceOrderModelResourcePermission.contains(
			PermissionThreadLocal.getPermissionChecker(), commerceOrder,
			ActionKeys.VIEW);
	}

	@Reference
	private CommerceOrderLocalService _commerceOrderLocalService;

	@Reference(
		target = "(model.class.name=com.liferay.commerce.model.CommerceOrder)"
	)
	private ModelResourcePermission<CommerceOrder>
		_commerceOrderModelResourcePermission;

	@Reference
	private ObjectEntryLocalService _objectEntryLocalService;

	@Reference(
		target = "(resource.name=" + CommerceConstants.RESOURCE_NAME_COMMERCE_RETURN + ")"
	)
	private PortletResourcePermission _portletResourcePermission;

}