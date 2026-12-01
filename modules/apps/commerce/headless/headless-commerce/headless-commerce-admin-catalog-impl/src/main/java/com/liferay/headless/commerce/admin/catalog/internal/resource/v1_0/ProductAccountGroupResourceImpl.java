/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.internal.resource.v1_0;

import com.liferay.account.exception.NoSuchGroupRelException;
import com.liferay.account.model.AccountGroup;
import com.liferay.account.model.AccountGroupRel;
import com.liferay.account.service.AccountGroupLocalService;
import com.liferay.account.service.AccountGroupRelLocalService;
import com.liferay.account.service.AccountGroupRelService;
import com.liferay.account.service.AccountGroupService;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.service.CPDefinitionService;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.Product;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.ProductAccountGroup;
import com.liferay.headless.commerce.admin.catalog.internal.util.v1_0.ProductVisibilityUtil;
import com.liferay.headless.commerce.admin.catalog.resource.v1_0.ProductAccountGroupResource;
import com.liferay.portal.kernel.change.tracking.CTAware;
import com.liferay.portal.kernel.feature.flag.FeatureFlagManagerUtil;
import com.liferay.portal.kernel.search.Indexer;
import com.liferay.portal.kernel.search.IndexerRegistryUtil;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.vulcan.fields.NestedField;
import com.liferay.portal.vulcan.fields.NestedFieldId;
import com.liferay.portal.vulcan.pagination.Page;
import com.liferay.portal.vulcan.pagination.Pagination;

import java.io.Serializable;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ServiceScope;

/**
 * @author Zoltán Takács
 */
@Component(
	properties = "OSGI-INF/liferay/rest/v1_0/product-account-group.properties",
	property = "nested.field.support=true", scope = ServiceScope.PROTOTYPE,
	service = ProductAccountGroupResource.class
)
@CTAware
public class ProductAccountGroupResourceImpl
	extends BaseProductAccountGroupResourceImpl {

	@Override
	public void create(
			Collection<ProductAccountGroup> productAccountGroups,
			Map<String, Serializable> parameters)
		throws Exception {

		ProductVisibilityUtil.processBatchItems(
			contextBatchUnsafeBiConsumer, productAccountGroups,
			productAccountGroup -> {
				CPDefinition cpDefinition = _getCPDefinition(
					productAccountGroup.getProductExternalReferenceCode(),
					productAccountGroup.getProductId());

				long accountGroupId = ProductVisibilityUtil.getAccountGroupId(
					_accountGroupService, contextCompany.getCompanyId(),
					productAccountGroup);

				AccountGroupRel accountGroupRel = _fetchAccountGroupRel(
					cpDefinition, accountGroupId);

				if (accountGroupRel != null) {
					return null;
				}

				_addAccountGroupRel(cpDefinition, accountGroupId);

				return cpDefinition.getCPDefinitionId();
			});
	}

	@Override
	public void delete(
			Collection<ProductAccountGroup> productAccountGroups,
			Map<String, Serializable> parameters)
		throws Exception {

		if (!FeatureFlagManagerUtil.isEnabled(
				contextCompany.getCompanyId(), "LPD-112683")) {

			super.delete(productAccountGroups, parameters);

			return;
		}

		ProductVisibilityUtil.processBatchItems(
			contextBatchUnsafeBiConsumer, productAccountGroups,
			this::_deleteProductAccountGroup);
	}

	@Override
	public void deleteProductAccountGroup(Long id) throws Exception {
		if (!FeatureFlagManagerUtil.isEnabled(
				contextCompany.getCompanyId(), "LPD-112683")) {

			_accountGroupRelService.deleteAccountGroupRel(id);

			return;
		}

		_deleteAccountGroupRel(_getAccountGroupRel(id));
	}

	@Override
	public ProductAccountGroup getProductAccountGroup(Long id)
		throws Exception {

		return toProductAccountGroup(
			_accountGroupRelService.getAccountGroupRel(id));
	}

	@Override
	public Page<ProductAccountGroup>
			getProductByExternalReferenceCodeProductAccountGroupsPage(
				String externalReferenceCode, Pagination pagination)
		throws Exception {

		CPDefinition cpDefinition =
			_cpDefinitionService.
				fetchCPDefinitionByCProductExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId(),
					false);

		if (cpDefinition == null) {
			return Page.of(Collections.emptyList());
		}

		return Page.of(
			transform(
				_accountGroupRelLocalService.getAccountGroupRels(
					CPDefinition.class.getName(),
					cpDefinition.getCPDefinitionId(),
					pagination.getStartPosition(), pagination.getEndPosition(),
					null),
				this::toProductAccountGroup),
			pagination,
			_accountGroupRelLocalService.getAccountGroupRelsCount(
				CPDefinition.class.getName(),
				cpDefinition.getCPDefinitionId()));
	}

	@NestedField(parentClass = Product.class, value = "productAccountGroups")
	@Override
	public Page<ProductAccountGroup> getProductIdProductAccountGroupsPage(
			@NestedFieldId(value = "productId") Long id, Pagination pagination)
		throws Exception {

		CPDefinition cpDefinition =
			_cpDefinitionService.fetchCPDefinitionByCProductId(id, false);

		if (cpDefinition == null) {
			return Page.of(Collections.emptyList());
		}

		return Page.of(
			transform(
				_accountGroupRelLocalService.getAccountGroupRels(
					CPDefinition.class.getName(),
					cpDefinition.getCPDefinitionId(),
					pagination.getStartPosition(), pagination.getEndPosition(),
					null),
				this::toProductAccountGroup),
			pagination,
			_accountGroupRelLocalService.getAccountGroupRelsCount(
				CPDefinition.class.getName(),
				cpDefinition.getCPDefinitionId()));
	}

	@Override
	public ProductAccountGroup
			postProductByExternalReferenceCodeProductAccountGroup(
				String externalReferenceCode,
				ProductAccountGroup productAccountGroup)
		throws Exception {

		return _addProductAccountGroup(
			_getCPDefinition(externalReferenceCode, null), productAccountGroup);
	}

	@Override
	public ProductAccountGroup postProductIdProductAccountGroup(
			Long id, ProductAccountGroup productAccountGroup)
		throws Exception {

		return _addProductAccountGroup(
			_getCPDefinition(null, id), productAccountGroup);
	}

	public ProductAccountGroup toProductAccountGroup(
			AccountGroupRel accountGroupRel)
		throws Exception {

		AccountGroup accountGroup = _accountGroupLocalService.getAccountGroup(
			accountGroupRel.getAccountGroupId());

		return new ProductAccountGroup() {
			{
				setAccountGroupId(accountGroupRel::getAccountGroupId);
				setExternalReferenceCode(
					accountGroup::getExternalReferenceCode);
				setId(accountGroupRel::getAccountGroupRelId);
				setName(accountGroup::getName);
			}
		};
	}

	private AccountGroupRel _addAccountGroupRel(
			CPDefinition cpDefinition, long accountGroupId)
		throws Exception {

		AccountGroupRel accountGroupRel =
			_accountGroupRelLocalService.addAccountGroupRel(
				accountGroupId, CPDefinition.class.getName(),
				cpDefinition.getCPDefinitionId());

		Indexer<CPDefinition> indexer = IndexerRegistryUtil.nullSafeGetIndexer(
			CPDefinition.class);

		indexer.reindex(cpDefinition);

		return accountGroupRel;
	}

	private ProductAccountGroup _addProductAccountGroup(
			CPDefinition cpDefinition, ProductAccountGroup productAccountGroup)
		throws Exception {

		long accountGroupId = ProductVisibilityUtil.getAccountGroupId(
			_accountGroupService, contextCompany.getCompanyId(),
			productAccountGroup);

		AccountGroupRel accountGroupRel = _fetchAccountGroupRel(
			cpDefinition, accountGroupId);

		if (accountGroupRel == null) {
			accountGroupRel = _addAccountGroupRel(cpDefinition, accountGroupId);
		}

		return toProductAccountGroup(accountGroupRel);
	}

	private long _deleteAccountGroupRel(AccountGroupRel accountGroupRel)
		throws Exception {

		_cpDefinitionModelResourcePermission.check(
			PermissionThreadLocal.getPermissionChecker(),
			accountGroupRel.getClassPK(), ActionKeys.UPDATE);

		_accountGroupRelLocalService.deleteAccountGroupRel(accountGroupRel);

		return accountGroupRel.getClassPK();
	}

	private Long _deleteProductAccountGroup(
			ProductAccountGroup productAccountGroup)
		throws Exception {

		if (productAccountGroup.getId() != null) {
			return _deleteAccountGroupRel(
				_getAccountGroupRel(productAccountGroup.getId()));
		}

		AccountGroupRel accountGroupRel = _fetchAccountGroupRel(
			_getCPDefinition(
				productAccountGroup.getProductExternalReferenceCode(),
				productAccountGroup.getProductId()),
			ProductVisibilityUtil.getAccountGroupId(
				_accountGroupService, contextCompany.getCompanyId(),
				productAccountGroup));

		if (accountGroupRel == null) {
			return null;
		}

		return _deleteAccountGroupRel(accountGroupRel);
	}

	private AccountGroupRel _fetchAccountGroupRel(
		CPDefinition cpDefinition, long accountGroupId) {

		return _accountGroupRelLocalService.fetchAccountGroupRel(
			accountGroupId, CPDefinition.class.getName(),
			cpDefinition.getCPDefinitionId());
	}

	private AccountGroupRel _getAccountGroupRel(long id) throws Exception {
		AccountGroupRel accountGroupRel =
			_accountGroupRelLocalService.getAccountGroupRel(id);

		if (!Objects.equals(
				accountGroupRel.getClassName(), CPDefinition.class.getName())) {

			throw new NoSuchGroupRelException();
		}

		return accountGroupRel;
	}

	private CPDefinition _getCPDefinition(String externalReferenceCode, Long id)
		throws Exception {

		return ProductVisibilityUtil.getCPDefinition(
			_cpDefinitionModelResourcePermission, _cpDefinitionService,
			contextCompany.getCompanyId(), externalReferenceCode, id);
	}

	@Reference
	private AccountGroupLocalService _accountGroupLocalService;

	@Reference
	private AccountGroupRelLocalService _accountGroupRelLocalService;

	@Reference
	private AccountGroupRelService _accountGroupRelService;

	@Reference
	private AccountGroupService _accountGroupService;

	@Reference(
		target = "(model.class.name=com.liferay.commerce.product.model.CPDefinition)"
	)
	private ModelResourcePermission<CPDefinition>
		_cpDefinitionModelResourcePermission;

	@Reference
	private CPDefinitionService _cpDefinitionService;

}