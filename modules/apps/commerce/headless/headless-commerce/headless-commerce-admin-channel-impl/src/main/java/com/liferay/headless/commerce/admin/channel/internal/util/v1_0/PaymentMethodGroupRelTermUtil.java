/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.internal.util.v1_0;

import com.liferay.commerce.term.exception.NoSuchTermEntryException;
import com.liferay.commerce.term.model.CommerceTermEntry;
import com.liferay.commerce.term.service.CommerceTermEntryService;
import com.liferay.headless.commerce.admin.channel.dto.v1_0.PaymentMethodGroupRelTerm;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Validator;

/**
 * @author Lianne Louie
 */
public class PaymentMethodGroupRelTermUtil {

	public static CommerceTermEntry getCommerceTermEntry(
			CommerceTermEntryService commerceTermEntryService, long companyId,
			PaymentMethodGroupRelTerm paymentMethodGroupRelTerm)
		throws PortalException {

		String termExternalReferenceCode =
			paymentMethodGroupRelTerm.getTermExternalReferenceCode();

		if (Validator.isNull(termExternalReferenceCode)) {
			return commerceTermEntryService.getCommerceTermEntry(
				GetterUtil.getLong(paymentMethodGroupRelTerm.getTermId()));
		}

		CommerceTermEntry commerceTermEntry =
			commerceTermEntryService.
				fetchCommerceTermEntryByExternalReferenceCode(
					companyId, termExternalReferenceCode);

		if (commerceTermEntry == null) {
			throw new NoSuchTermEntryException(
				"Unable to find term with external reference code " +
					termExternalReferenceCode);
		}

		return commerceTermEntry;
	}

}