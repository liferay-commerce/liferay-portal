/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.frontend.data.set.provider;

import com.liferay.commerce.product.definitions.web.internal.constants.CommerceProductFDSNames;
import com.liferay.commerce.product.definitions.web.internal.model.CProductAccount;
import com.liferay.commerce.product.definitions.web.internal.util.CProductVisibilityUtil;
import com.liferay.frontend.data.set.provider.FDSDataProvider;
import com.liferay.frontend.data.set.provider.search.FDSKeywords;
import com.liferay.frontend.data.set.provider.search.FDSPagination;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.ParamUtil;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

import org.osgi.service.component.annotations.Component;

/**
 * @author Fabio Monaco
 */
@Component(
	property = "fds.data.provider.key=" + CommerceProductFDSNames.PRODUCT_ACCOUNTS,
	service = FDSDataProvider.class
)
public class CommerceProductAccountFDSDataProvider
	implements FDSDataProvider<CProductAccount> {

	@Override
	public List<CProductAccount> getItems(
			FDSKeywords fdsKeywords, FDSPagination fdsPagination,
			HttpServletRequest httpServletRequest, Sort sort)
		throws PortalException {

		return ListUtil.subList(
			CProductVisibilityUtil.getCProductAccounts(
				ParamUtil.getLong(httpServletRequest, "cpDefinitionId"),
				fdsKeywords.getKeywords()),
			fdsPagination.getStartPosition(), fdsPagination.getEndPosition());
	}

	@Override
	public int getItemsCount(
			FDSKeywords fdsKeywords, HttpServletRequest httpServletRequest)
		throws PortalException {

		List<CProductAccount> cProductAccounts =
			CProductVisibilityUtil.getCProductAccounts(
				ParamUtil.getLong(httpServletRequest, "cpDefinitionId"),
				fdsKeywords.getKeywords());

		return cProductAccounts.size();
	}

}