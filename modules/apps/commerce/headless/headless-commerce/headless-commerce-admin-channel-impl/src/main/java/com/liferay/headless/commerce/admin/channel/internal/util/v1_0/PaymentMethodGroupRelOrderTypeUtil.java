/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.internal.util.v1_0;

import com.liferay.commerce.exception.NoSuchOrderTypeException;
import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.commerce.service.CommerceOrderTypeService;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.PaymentMethodGroupRelOrderType;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Validator;

/**
 * @author Lianne Louie
 */
public class PaymentMethodGroupRelOrderTypeUtil {

	public static CommerceOrderType getCommerceOrderType(
			CommerceOrderTypeService commerceOrderTypeService, long companyId,
			PaymentMethodGroupRelOrderType paymentMethodGroupRelOrderType)
		throws PortalException {

		String orderTypeExternalReferenceCode =
			paymentMethodGroupRelOrderType.getOrderTypeExternalReferenceCode();

		if (Validator.isNull(orderTypeExternalReferenceCode)) {
			return commerceOrderTypeService.getCommerceOrderType(
				GetterUtil.getLong(
					paymentMethodGroupRelOrderType.getOrderTypeId()));
		}

		CommerceOrderType commerceOrderType =
			commerceOrderTypeService.
				fetchCommerceOrderTypeByExternalReferenceCode(
					orderTypeExternalReferenceCode, companyId);

		if (commerceOrderType == null) {
			throw new NoSuchOrderTypeException(
				"Unable to find order type with external reference code " +
					orderTypeExternalReferenceCode);
		}

		return commerceOrderType;
	}

}