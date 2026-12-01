/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.frontend.data.set.provider;

import com.liferay.commerce.product.definitions.web.internal.constants.CommerceProductFDSNames;
import com.liferay.commerce.product.definitions.web.internal.model.CProductRole;
import com.liferay.commerce.product.definitions.web.internal.security.permission.resource.CommerceCatalogPermission;
import com.liferay.commerce.product.definitions.web.internal.util.CProductVisibilityUtil;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CPDefinitionVisibilityRel;
import com.liferay.commerce.product.service.CPDefinitionService;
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
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.permission.RolePermissionUtil;
import com.liferay.portal.kernel.util.ArrayUtil;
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
	property = "fds.data.provider.key=" + CommerceProductFDSNames.PRODUCT_ROLES_ITEM_SELECTOR,
	service = FDSDataProvider.class
)
public class CommerceProductRoleItemSelectorFDSDataProvider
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

		CPDefinition cpDefinition = _cpDefinitionService.getCPDefinition(
			ParamUtil.getLong(httpServletRequest, "cpDefinitionId"));
		PermissionChecker permissionChecker =
			PermissionThreadLocal.getPermissionChecker();

		if (!CommerceCatalogPermission.contains(
				permissionChecker, cpDefinition, ActionKeys.UPDATE)) {

			throw new PrincipalException.MustHavePermission(
				permissionChecker, CPDefinition.class.getName(),
				cpDefinition.getCPDefinitionId(), ActionKeys.UPDATE);
		}

		long[] roleIds = TransformUtil.transformToLongArray(
			_cpDefinitionVisibilityRelService.getCPDefinitionVisibilityRels(
				cpDefinition.getCPDefinitionId(), Role.class.getName(),
				QueryUtil.ALL_POS, QueryUtil.ALL_POS, null),
			CPDefinitionVisibilityRel::getClassPK);

		int type = RoleConstants.TYPE_REGULAR;

		if (Objects.equals(
				ParamUtil.getString(httpServletRequest, "roleType"),
				"account")) {

			type = RoleConstants.TYPE_ACCOUNT;
		}

		List<CProductRole> cProductRoles = TransformUtil.transform(
			_roleLocalService.getRoles(
				cpDefinition.getCompanyId(), new int[] {type}),
			role -> {
				if (ArrayUtil.contains(roleIds, role.getRoleId()) ||
					!RolePermissionUtil.contains(
						permissionChecker, role.getRoleId(), ActionKeys.VIEW)) {

					return null;
				}

				CProductRole cProductRole =
					CProductVisibilityUtil.toCProductRole(
						0, httpServletRequest, role);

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
	private CPDefinitionService _cpDefinitionService;

	@Reference
	private CPDefinitionVisibilityRelService _cpDefinitionVisibilityRelService;

	@Reference
	private RoleLocalService _roleLocalService;

}