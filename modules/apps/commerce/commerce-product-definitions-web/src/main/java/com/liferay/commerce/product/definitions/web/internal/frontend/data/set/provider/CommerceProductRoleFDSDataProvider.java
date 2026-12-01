/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.frontend.data.set.provider;

import com.liferay.commerce.product.definitions.web.internal.constants.CommerceProductFDSNames;
import com.liferay.commerce.product.definitions.web.internal.model.CProductRole;
import com.liferay.commerce.product.definitions.web.internal.util.CProductVisibilityUtil;
import com.liferay.commerce.product.service.CPDefinitionVisibilityRelService;
import com.liferay.frontend.data.set.provider.FDSDataProvider;
import com.liferay.frontend.data.set.provider.search.FDSKeywords;
import com.liferay.frontend.data.set.provider.search.FDSPagination;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.permission.RolePermissionUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.ParamUtil;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Fabio Monaco
 */
@Component(
	property = {
		"fds.data.provider.key=" + CommerceProductFDSNames.PRODUCT_ACCOUNT_ROLES,
		"fds.data.provider.key=" + CommerceProductFDSNames.PRODUCT_REGULAR_ROLES
	},
	service = FDSDataProvider.class
)
public class CommerceProductRoleFDSDataProvider
	implements FDSDataProvider<CProductRole> {

	@Override
	public List<CProductRole> getItems(
			FDSKeywords fdsKeywords, FDSPagination fdsPagination,
			HttpServletRequest httpServletRequest, Sort sort)
		throws PortalException {

		return ListUtil.subList(
			_getCProductRoles(fdsKeywords, httpServletRequest),
			fdsPagination.getStartPosition(), fdsPagination.getEndPosition());
	}

	@Override
	public int getItemsCount(
			FDSKeywords fdsKeywords, HttpServletRequest httpServletRequest)
		throws PortalException {

		List<CProductRole> cProductRoles = _getCProductRoles(
			fdsKeywords, httpServletRequest);

		return cProductRoles.size();
	}

	private List<CProductRole> _getCProductRoles(
			FDSKeywords fdsKeywords, HttpServletRequest httpServletRequest)
		throws PortalException {

		boolean accountRoles = Objects.equals(
			ParamUtil.getString(httpServletRequest, "roleType"), "account");
		PermissionChecker permissionChecker =
			PermissionThreadLocal.getPermissionChecker();

		List<CProductRole> cProductRoles = TransformUtil.transform(
			_cpDefinitionVisibilityRelService.getCPDefinitionVisibilityRels(
				ParamUtil.getLong(httpServletRequest, "cpDefinitionId"),
				Role.class.getName(), QueryUtil.ALL_POS, QueryUtil.ALL_POS,
				null),
			cpDefinitionVisibilityRel -> {
				Role role = _roleLocalService.fetchRole(
					cpDefinitionVisibilityRel.getClassPK());

				if ((role == null) ||
					(accountRoles !=
						(role.getType() == RoleConstants.TYPE_ACCOUNT)) ||
					!RolePermissionUtil.contains(
						permissionChecker, role.getRoleId(), ActionKeys.VIEW)) {

					return null;
				}

				CProductRole cProductRole =
					CProductVisibilityUtil.toCProductRole(
						cpDefinitionVisibilityRel.
							getCPDefinitionVisibilityRelId(),
						httpServletRequest, role);

				if (!CProductVisibilityUtil.hasKeywords(
						cProductRole.getName(), fdsKeywords.getKeywords())) {

					return null;
				}

				return cProductRole;
			});

		cProductRoles.sort(Comparator.comparing(CProductRole::getName));

		return cProductRoles;
	}

	@Reference
	private CPDefinitionVisibilityRelService _cpDefinitionVisibilityRelService;

	@Reference
	private RoleLocalService _roleLocalService;

}