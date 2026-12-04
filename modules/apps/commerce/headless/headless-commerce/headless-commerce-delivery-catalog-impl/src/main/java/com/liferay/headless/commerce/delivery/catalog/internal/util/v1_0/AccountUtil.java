/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.delivery.catalog.internal.util.v1_0;

import com.liferay.account.constants.AccountConstants;
import com.liferay.account.exception.NoSuchEntryException;
import com.liferay.account.model.AccountEntry;
import com.liferay.account.service.AccountEntryLocalService;
import com.liferay.account.service.AccountEntryService;
import com.liferay.commerce.helper.CommerceAccountHelper;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.util.GetterUtil;

import jakarta.ws.rs.core.MultivaluedMap;

/**
 * @author Brian I. Kim
 */
public class AccountUtil {

	public static long getAccountId(
			long companyId, long groupId, long userId,
			AccountEntryLocalService accountEntryLocalService,
			AccountEntryService accountEntryService, Long accountId,
			CommerceAccountHelper commerceAccountHelper,
			MultivaluedMap<String, String> queryParameters)
		throws PortalException {

		long accountEntryId = GetterUtil.getLong(accountId);

		int count = commerceAccountHelper.countUserCommerceAccounts(
			userId, groupId);

		if ((accountId == null) && (count > 1) && (queryParameters != null)) {
			accountEntryId = GetterUtil.getLong(
				queryParameters.getFirst("accountId"));
		}

		if (accountEntryId > 0) {
			AccountEntry accountEntry = accountEntryService.fetchAccountEntry(
				accountEntryId);

			if (accountEntry != null) {
				if (accountEntry.isApproved()) {
					return accountEntry.getAccountEntryId();
				}

				return AccountConstants.ACCOUNT_ENTRY_ID_DEFAULT;
			}
		}

		if ((accountId == null) && (count > 1)) {
			throw new NoSuchEntryException();
		}

		long[] accountIds = commerceAccountHelper.getUserCommerceAccountIds(
			userId, groupId);

		for (long curAccountEntryId : accountIds) {
			AccountEntry accountEntry =
				accountEntryLocalService.getAccountEntry(curAccountEntryId);

			if (accountEntry.isApproved()) {
				return curAccountEntryId;
			}
		}

		if (accountIds.length != 0) {
			return AccountConstants.ACCOUNT_ENTRY_ID_DEFAULT;
		}

		AccountEntry accountEntry =
			accountEntryLocalService.getGuestAccountEntry(companyId);

		return accountEntry.getAccountEntryId();
	}

}