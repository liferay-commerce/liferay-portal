/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.util;

import com.liferay.account.constants.AccountConstants;
import com.liferay.account.model.AccountEntry;
import com.liferay.account.model.AccountGroup;
import com.liferay.account.model.AccountRole;
import com.liferay.account.service.AccountEntryLocalServiceUtil;
import com.liferay.account.service.AccountGroupRelLocalServiceUtil;
import com.liferay.account.service.AccountGroupServiceUtil;
import com.liferay.account.service.AccountRoleLocalServiceUtil;
import com.liferay.commerce.product.constants.CPDefinitionVisibilityRelConstants;
import com.liferay.commerce.product.definitions.web.internal.model.CProductAccount;
import com.liferay.commerce.product.definitions.web.internal.model.CProductRole;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.service.CPDefinitionVisibilityRelServiceUtil;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.search.BaseModelSearchResult;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermissionRegistryUtil;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * @author Fabio Monaco
 */
public class CProductVisibilityUtil {

	public static long[] getAccountGroupIds(long companyId)
		throws PortalException {

		BaseModelSearchResult<AccountGroup> baseModelSearchResult =
			AccountGroupServiceUtil.searchAccountGroups(
				companyId, null, QueryUtil.ALL_POS, QueryUtil.ALL_POS, null);

		return TransformUtil.transformToLongArray(
			baseModelSearchResult.getBaseModels(),
			AccountGroup::getAccountGroupId);
	}

	public static int getAccountGroupRelsCount(
			CPDefinition cpDefinition, String keywords)
		throws PortalException {

		long[] accountGroupIds = getAccountGroupIds(
			cpDefinition.getCompanyId());

		if (ArrayUtil.isEmpty(accountGroupIds)) {
			return 0;
		}

		return AccountGroupRelLocalServiceUtil.getAccountGroupRelsCount(
			accountGroupIds, CPDefinition.class.getName(),
			cpDefinition.getCPDefinitionId(), keywords);
	}

	public static List<CProductAccount> getCProductAccounts(
			long cpDefinitionId, String keywords)
		throws PortalException {

		ModelResourcePermission<AccountEntry> modelResourcePermission =
			ModelResourcePermissionRegistryUtil.getModelResourcePermission(
				AccountEntry.class.getName());
		PermissionChecker permissionChecker =
			PermissionThreadLocal.getPermissionChecker();

		List<CProductAccount> cProductAccounts = TransformUtil.unsafeTransform(
			CPDefinitionVisibilityRelServiceUtil.getCPDefinitionVisibilityRels(
				cpDefinitionId, AccountEntry.class.getName(), QueryUtil.ALL_POS,
				QueryUtil.ALL_POS, null),
			cpDefinitionVisibilityRel -> {
				AccountEntry accountEntry =
					AccountEntryLocalServiceUtil.fetchAccountEntry(
						cpDefinitionVisibilityRel.getClassPK());

				if ((accountEntry == null) ||
					!modelResourcePermission.contains(
						permissionChecker, accountEntry, ActionKeys.VIEW) ||
					!hasKeywords(accountEntry.getName(), keywords)) {

					return null;
				}

				return new CProductAccount(
					cpDefinitionVisibilityRel.getCPDefinitionVisibilityRelId(),
					accountEntry.getName());
			});

		cProductAccounts.sort(Comparator.comparing(CProductAccount::getName));

		return cProductAccounts;
	}

	public static boolean hasKeywords(String name, String keywords) {
		if (Validator.isNull(keywords)) {
			return true;
		}

		String lowerCaseName = StringUtil.toLowerCase(name);

		return lowerCaseName.contains(StringUtil.toLowerCase(keywords));
	}

	public static CProductRole toCProductRole(
		long cpDefinitionVisibilityRelId, HttpServletRequest httpServletRequest,
		Role role) {

		return new CProductRole(
			cpDefinitionVisibilityRelId, _getExternalReferenceCode(role),
			_getName(httpServletRequest, role),
			_getScope(httpServletRequest, role));
	}

	private static String _getExternalReferenceCode(Role role) {
		if (Objects.equals(role.getName(), RoleConstants.GUEST)) {
			return CPDefinitionVisibilityRelConstants.
				EXTERNAL_REFERENCE_CODE_GUESTS;
		}

		if (Objects.equals(role.getName(), RoleConstants.USER)) {
			return CPDefinitionVisibilityRelConstants.
				EXTERNAL_REFERENCE_CODE_SIGNED_IN_USERS;
		}

		return role.getExternalReferenceCode();
	}

	private static String _getName(
		HttpServletRequest httpServletRequest, Role role) {

		if (Objects.equals(role.getName(), RoleConstants.GUEST)) {
			return LanguageUtil.get(httpServletRequest, "guests");
		}

		if (Objects.equals(role.getName(), RoleConstants.USER)) {
			return LanguageUtil.get(httpServletRequest, "any-signed-in-user");
		}

		return role.getTitle(PortalUtil.getLocale(httpServletRequest));
	}

	private static String _getScope(
		HttpServletRequest httpServletRequest, Role role) {

		if (role.getType() != RoleConstants.TYPE_ACCOUNT) {
			return StringPool.BLANK;
		}

		AccountRole accountRole =
			AccountRoleLocalServiceUtil.fetchAccountRoleByRoleId(
				role.getRoleId());

		if ((accountRole == null) ||
			(accountRole.getAccountEntryId() ==
				AccountConstants.ACCOUNT_ENTRY_ID_DEFAULT)) {

			return LanguageUtil.get(httpServletRequest, "all-accounts");
		}

		AccountEntry accountEntry =
			AccountEntryLocalServiceUtil.fetchAccountEntry(
				accountRole.getAccountEntryId());

		if (accountEntry == null) {
			return StringPool.BLANK;
		}

		return LanguageUtil.format(
			httpServletRequest, "x-only", accountEntry.getName());
	}

}