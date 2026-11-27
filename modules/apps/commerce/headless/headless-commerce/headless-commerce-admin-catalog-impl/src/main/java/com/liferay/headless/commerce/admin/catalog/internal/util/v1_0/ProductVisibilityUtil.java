/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.internal.util.v1_0;

import com.liferay.account.model.AccountEntry;
import com.liferay.account.model.AccountGroup;
import com.liferay.account.service.AccountEntryLocalService;
import com.liferay.account.service.AccountEntryService;
import com.liferay.account.service.AccountGroupService;
import com.liferay.commerce.product.exception.CPDefinitionVisibilityRelClassPKException;
import com.liferay.commerce.product.exception.NoSuchCPDefinitionException;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CPDefinitionService;
import com.liferay.commerce.product.service.CommerceChannelService;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.ProductAccount;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.ProductAccountGroup;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.ProductChannel;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.ProductRole;
import com.liferay.petra.function.UnsafeBiConsumer;
import com.liferay.petra.function.UnsafeFunction;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.feature.flag.FeatureFlagManagerUtil;
import com.liferay.portal.kernel.lazy.referencing.LazyReferencingThreadLocal;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.search.IndexStatusManagerThreadLocal;
import com.liferay.portal.kernel.search.Indexer;
import com.liferay.portal.kernel.search.IndexerRegistryUtil;
import com.liferay.portal.kernel.search.SearchException;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.kernel.service.RoleService;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Validator;

import jakarta.ws.rs.NotFoundException;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * @author Fabio Monaco
 */
public class ProductVisibilityUtil {

	public static AccountGroup fetchAccountGroup(
			AccountGroupService accountGroupService, long companyId,
			ProductAccountGroup productAccountGroup)
		throws Exception {

		String externalReferenceCode =
			productAccountGroup.getExternalReferenceCode();

		if (Validator.isNull(externalReferenceCode)) {
			return accountGroupService.fetchAccountGroup(
				GetterUtil.getLong(productAccountGroup.getAccountGroupId()));
		}

		if (LazyReferencingThreadLocal.isEnabled()) {
			return accountGroupService.getOrAddEmptyAccountGroup(
				externalReferenceCode,
				GetterUtil.getString(
					productAccountGroup.getName(), externalReferenceCode));
		}

		return accountGroupService.fetchAccountGroupByExternalReferenceCode(
			externalReferenceCode, companyId);
	}

	public static CommerceChannel fetchCommerceChannel(
			CommerceChannelService commerceChannelService, long companyId,
			ProductChannel productChannel)
		throws PortalException {

		String externalReferenceCode =
			productChannel.getExternalReferenceCode();

		if (Validator.isNull(externalReferenceCode)) {
			return commerceChannelService.fetchCommerceChannel(
				GetterUtil.getLong(productChannel.getChannelId()));
		}

		if (LazyReferencingThreadLocal.isEnabled()) {
			return commerceChannelService.getOrAddEmptyCommerceChannel(
				externalReferenceCode);
		}

		return commerceChannelService.
			fetchCommerceChannelByExternalReferenceCode(
				externalReferenceCode, companyId);
	}

	public static long getAccountEntryId(
			AccountEntryLocalService accountEntryLocalService,
			AccountEntryService accountEntryService, long companyId,
			ProductAccount productAccount)
		throws PortalException {

		String externalReferenceCode =
			productAccount.getExternalReferenceCode();

		if (Validator.isNull(externalReferenceCode)) {
			long accountEntryId = GetterUtil.getLong(
				productAccount.getAccountId());

			if (accountEntryLocalService.fetchAccountEntry(accountEntryId) ==
					null) {

				throw new CPDefinitionVisibilityRelClassPKException(
					"Unable to find account with ID " + accountEntryId);
			}

			AccountEntry accountEntry = accountEntryService.getAccountEntry(
				accountEntryId);

			return accountEntry.getAccountEntryId();
		}

		AccountEntry accountEntry = null;
		ProductAccount.AccountType accountType =
			productAccount.getAccountType();

		if (LazyReferencingThreadLocal.isEnabled() && (accountType != null)) {
			accountEntry = accountEntryService.getOrAddEmptyAccountEntry(
				externalReferenceCode, externalReferenceCode,
				accountType.getValue());
		}
		else {
			accountEntry =
				accountEntryService.fetchAccountEntryByExternalReferenceCode(
					externalReferenceCode, companyId);
		}

		if (accountEntry == null) {
			throw new CPDefinitionVisibilityRelClassPKException(
				"Unable to find account with external reference code " +
					externalReferenceCode);
		}

		return accountEntry.getAccountEntryId();
	}

	public static long getAccountGroupId(
			AccountGroupService accountGroupService, long companyId,
			ProductAccountGroup productAccountGroup)
		throws Exception {

		AccountGroup accountGroup = fetchAccountGroup(
			accountGroupService, companyId, productAccountGroup);

		if (accountGroup != null) {
			return accountGroup.getAccountGroupId();
		}

		if (Validator.isNull(productAccountGroup.getExternalReferenceCode())) {
			throw new CPDefinitionVisibilityRelClassPKException(
				"Unable to find account group with ID " +
					productAccountGroup.getAccountGroupId());
		}

		throw new CPDefinitionVisibilityRelClassPKException(
			"Unable to find account group with external reference code " +
				productAccountGroup.getExternalReferenceCode());
	}

	public static CPDefinition getCPDefinition(
			ModelResourcePermission<CPDefinition>
				cpDefinitionModelResourcePermission,
			CPDefinitionService cpDefinitionService, long companyId,
			String externalReferenceCode, Long id)
		throws PortalException {

		CPDefinition cpDefinition = null;

		if (Validator.isNull(externalReferenceCode)) {
			cpDefinition = ProductUtil.fetchCPDefinitionByCProductId(
				GetterUtil.getLong(id), cpDefinitionService);

			if (cpDefinition == null) {
				throw new NoSuchCPDefinitionException(
					"Unable to find product with ID " + id);
			}
		}
		else {
			cpDefinition =
				ProductUtil.fetchCPDefinitionByCProductExternalReferenceCode(
					externalReferenceCode, companyId, cpDefinitionService);

			if (cpDefinition == null) {
				throw new NoSuchCPDefinitionException(
					"Unable to find product with external reference code " +
						externalReferenceCode);
			}
		}

		cpDefinitionModelResourcePermission.check(
			PermissionThreadLocal.getPermissionChecker(), cpDefinition,
			ActionKeys.UPDATE);

		return cpDefinition;
	}

	public static long getCommerceChannelId(
			CommerceChannelService commerceChannelService, long companyId,
			ProductChannel productChannel)
		throws PortalException {

		CommerceChannel commerceChannel = fetchCommerceChannel(
			commerceChannelService, companyId, productChannel);

		if (commerceChannel != null) {
			return commerceChannel.getCommerceChannelId();
		}

		if (Validator.isNull(productChannel.getExternalReferenceCode())) {
			throw new CPDefinitionVisibilityRelClassPKException(
				"Unable to find channel with ID " +
					productChannel.getChannelId());
		}

		throw new CPDefinitionVisibilityRelClassPKException(
			"Unable to find channel with external reference code " +
				productChannel.getExternalReferenceCode());
	}

	public static long getRoleId(
			RoleService roleService, long companyId, ProductRole productRole)
		throws PortalException {

		String externalReferenceCode = productRole.getExternalReferenceCode();

		Role role = null;

		if (Validator.isNull(externalReferenceCode)) {
			role = roleService.fetchRole(
				GetterUtil.getLong(productRole.getRoleId()));

			if (role == null) {
				throw new CPDefinitionVisibilityRelClassPKException(
					"Unable to find role with ID " + productRole.getRoleId());
			}
		}
		else {
			role = roleService.fetchRoleByExternalReferenceCode(
				externalReferenceCode, companyId);

			if (role == null) {
				throw new CPDefinitionVisibilityRelClassPKException(
					"Unable to find role with external reference code " +
						externalReferenceCode);
			}
		}

		ProductRole.RoleType roleType = productRole.getRoleType();

		if ((roleType != null) &&
			!Objects.equals(roleType.getValue(), role.getTypeLabel())) {

			throw new CPDefinitionVisibilityRelClassPKException(
				StringBundler.concat(
					"Role ", role.getRoleId(), " is not of type ",
					roleType.getValue()));
		}

		return role.getRoleId();
	}

	public static <T> void processBatchItems(
			UnsafeBiConsumer
				<Collection<T>, UnsafeFunction<T, T, Exception>, Exception>
					contextBatchUnsafeBiConsumer,
			Collection<T> items,
			UnsafeFunction<T, Long, Exception> unsafeFunction)
		throws Exception {

		if (!FeatureFlagManagerUtil.isEnabled(
				CompanyThreadLocal.getCompanyId(), "LPD-112683")) {

			throw new NotFoundException();
		}

		Set<Long> cpDefinitionIds = new HashSet<>();

		UnsafeFunction<T, T, Exception> itemUnsafeFunction = item -> {
			Long cpDefinitionId = unsafeFunction.apply(item);

			if (cpDefinitionId != null) {
				cpDefinitionIds.add(cpDefinitionId);
			}

			return item;
		};

		boolean indexReadOnly = IndexStatusManagerThreadLocal.isIndexReadOnly();

		IndexStatusManagerThreadLocal.setIndexReadOnly(true);

		try {
			for (T item : items) {
				try {
					contextBatchUnsafeBiConsumer.accept(
						Collections.singletonList(item), itemUnsafeFunction);
				}
				catch (Exception exception) {
					if (_log.isDebugEnabled()) {
						_log.debug(exception);
					}
				}
			}
		}
		finally {
			IndexStatusManagerThreadLocal.setIndexReadOnly(indexReadOnly);

			Indexer<CPDefinition> indexer =
				IndexerRegistryUtil.nullSafeGetIndexer(CPDefinition.class);

			for (long cpDefinitionId : cpDefinitionIds) {
				try {
					indexer.reindex(
						CPDefinition.class.getName(), cpDefinitionId);
				}
				catch (SearchException searchException) {
					_log.error(searchException);
				}
			}
		}
	}

	private static final Log _log = LogFactoryUtil.getLog(
		ProductVisibilityUtil.class);

}