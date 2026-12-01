/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.frontend.data.set.provider;

import com.liferay.account.constants.AccountActionKeys;
import com.liferay.account.model.AccountEntry;
import com.liferay.account.model.AccountGroup;
import com.liferay.account.service.AccountEntryLocalService;
import com.liferay.account.service.AccountGroupLocalService;
import com.liferay.commerce.product.definitions.web.internal.constants.CommerceProductFDSNames;
import com.liferay.commerce.product.definitions.web.internal.model.Account;
import com.liferay.commerce.product.definitions.web.internal.model.AccountGroupBrief;
import com.liferay.commerce.product.definitions.web.internal.security.permission.resource.CommerceCatalogPermission;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CPDefinitionVisibilityRel;
import com.liferay.commerce.product.service.CPDefinitionService;
import com.liferay.commerce.product.service.CPDefinitionVisibilityRelService;
import com.liferay.frontend.data.set.provider.FDSDataProvider;
import com.liferay.frontend.data.set.provider.search.FDSKeywords;
import com.liferay.frontend.data.set.provider.search.FDSPagination;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.reflect.ReflectionUtil;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.search.BooleanClauseOccur;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.search.filter.BooleanFilter;
import com.liferay.portal.kernel.search.filter.TermsFilter;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.vulcan.pagination.Page;
import com.liferay.portal.vulcan.pagination.Pagination;
import com.liferay.portal.vulcan.util.SearchUtil;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Fabio Monaco
 */
@Component(
	property = "fds.data.provider.key=" + CommerceProductFDSNames.PRODUCT_ACCOUNTS_ITEM_SELECTOR,
	service = FDSDataProvider.class
)
public class CommerceProductAccountItemSelectorFDSDataProvider
	implements FDSDataProvider<Account> {

	@Override
	public List<Account> getItems(
			FDSKeywords fdsKeywords, FDSPagination fdsPagination,
			HttpServletRequest httpServletRequest, Sort sort)
		throws PortalException {

		Page<Account> page = _getPage(
			fdsKeywords,
			Pagination.of(fdsPagination.getPage(), fdsPagination.getPageSize()),
			httpServletRequest, sort);

		return new ArrayList<>(page.getItems());
	}

	@Override
	public int getItemsCount(
			FDSKeywords fdsKeywords, HttpServletRequest httpServletRequest)
		throws PortalException {

		Page<Account> page = _getPage(
			fdsKeywords, Pagination.of(1, 1), httpServletRequest, null);

		return (int)page.getTotalCount();
	}

	private Page<Account> _getPage(
			FDSKeywords fdsKeywords, Pagination pagination,
			HttpServletRequest httpServletRequest, Sort sort)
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

		long[] accountEntryIds = TransformUtil.transformToLongArray(
			_cpDefinitionVisibilityRelService.getCPDefinitionVisibilityRels(
				cpDefinition.getCPDefinitionId(), AccountEntry.class.getName(),
				QueryUtil.ALL_POS, QueryUtil.ALL_POS, null),
			CPDefinitionVisibilityRel::getClassPK);

		try {
			return SearchUtil.search(
				null,
				booleanQuery -> {
					if (ArrayUtil.isNotEmpty(accountEntryIds)) {
						BooleanFilter booleanFilter =
							booleanQuery.getPreBooleanFilter();

						TermsFilter termsFilter = new TermsFilter(
							Field.ENTRY_CLASS_PK);

						termsFilter.addValues(
							ArrayUtil.toStringArray(accountEntryIds));

						booleanFilter.add(
							termsFilter, BooleanClauseOccur.MUST_NOT);
					}
				},
				null, AccountEntry.class.getName(), fdsKeywords.getKeywords(),
				pagination,
				queryConfig -> {
				},
				searchContext -> searchContext.setCompanyId(
					cpDefinition.getCompanyId()),
				(sort == null) ? null : new Sort[] {sort},
				document -> {
					AccountEntry accountEntry =
						_accountEntryLocalService.fetchAccountEntry(
							GetterUtil.getLong(
								document.get(Field.ENTRY_CLASS_PK)));

					if (accountEntry == null) {
						return null;
					}

					return _toAccount(accountEntry, permissionChecker);
				});
		}
		catch (Exception exception) {
			return ReflectionUtil.throwException(exception);
		}
	}

	private Account _toAccount(
			AccountEntry accountEntry, PermissionChecker permissionChecker)
		throws PortalException {

		List<AccountGroup> accountGroups = Collections.emptyList();

		if (_accountEntryModelResourcePermission.contains(
				permissionChecker, accountEntry,
				AccountActionKeys.VIEW_ACCOUNT_GROUPS)) {

			accountGroups =
				_accountGroupLocalService.getAccountGroupsByAccountEntryId(
					accountEntry.getAccountEntryId(), QueryUtil.ALL_POS,
					QueryUtil.ALL_POS);
		}

		return new Account(
			TransformUtil.transform(
				accountGroups,
				accountGroup -> new AccountGroupBrief(
					accountGroup.getAccountGroupId(), accountGroup.getName())),
			accountEntry.getExternalReferenceCode(),
			accountEntry.getAccountEntryId(), accountEntry.getName(),
			accountEntry.getType());
	}

	@Reference
	private AccountEntryLocalService _accountEntryLocalService;

	@Reference(
		target = "(model.class.name=com.liferay.account.model.AccountEntry)"
	)
	private ModelResourcePermission<AccountEntry>
		_accountEntryModelResourcePermission;

	@Reference
	private AccountGroupLocalService _accountGroupLocalService;

	@Reference
	private CPDefinitionService _cpDefinitionService;

	@Reference
	private CPDefinitionVisibilityRelService _cpDefinitionVisibilityRelService;

}