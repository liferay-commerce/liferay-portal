/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.upgrade.v15_1_9;

import com.liferay.account.constants.AccountRoleConstants;
import com.liferay.commerce.currency.constants.CommerceCurrencyActionKeys;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.upgrade.UpgradeProcess;

/**
 * @author Fabio Monaco
 */
public class ReturnsManagerRoleUpgradeProcess extends UpgradeProcess {

	public ReturnsManagerRoleUpgradeProcess(
		CompanyLocalService companyLocalService,
		ResourcePermissionLocalService resourcePermissionLocalService,
		RoleLocalService roleLocalService) {

		_companyLocalService = companyLocalService;
		_resourcePermissionLocalService = resourcePermissionLocalService;
		_roleLocalService = roleLocalService;
	}

	@Override
	protected void doUpgrade() throws Exception {
		_companyLocalService.forEachCompany(
			company -> _removeResourcePermissions(company.getCompanyId()));
	}

	private void _removeResourcePermissions(long companyId)
		throws PortalException {

		Role role = _roleLocalService.fetchRole(
			companyId, AccountRoleConstants.ROLE_NAME_RETURNS_MANAGER);

		if (role == null) {
			return;
		}

		_resourcePermissionLocalService.removeResourcePermission(
			companyId, CommerceChannel.class.getName(),
			ResourceConstants.SCOPE_COMPANY, String.valueOf(companyId),
			role.getRoleId(), ActionKeys.UPDATE);
		_resourcePermissionLocalService.removeResourcePermission(
			companyId, "com.liferay.commerce.currency",
			ResourceConstants.SCOPE_COMPANY, String.valueOf(companyId),
			role.getRoleId(),
			CommerceCurrencyActionKeys.MANAGE_COMMERCE_CURRENCIES);
	}

	private final CompanyLocalService _companyLocalService;
	private final ResourcePermissionLocalService
		_resourcePermissionLocalService;
	private final RoleLocalService _roleLocalService;

}