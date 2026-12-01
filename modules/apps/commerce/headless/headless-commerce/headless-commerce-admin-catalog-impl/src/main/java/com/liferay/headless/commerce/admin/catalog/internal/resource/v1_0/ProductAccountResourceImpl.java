/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.internal.resource.v1_0;

import com.liferay.account.model.AccountEntry;
import com.liferay.account.service.AccountEntryLocalService;
import com.liferay.account.service.AccountEntryService;
import com.liferay.commerce.product.exception.NoSuchCPDefinitionVisibilityRelException;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CPDefinitionVisibilityRel;
import com.liferay.commerce.product.service.CPDefinitionService;
import com.liferay.commerce.product.service.CPDefinitionVisibilityRelLocalService;
import com.liferay.commerce.product.service.CPDefinitionVisibilityRelService;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.ProductAccount;
import com.liferay.headless.commerce.admin.catalog.internal.dto.v1_0.converter.constants.DTOConverterConstants;
import com.liferay.headless.commerce.admin.catalog.internal.util.v1_0.ProductVisibilityUtil;
import com.liferay.headless.commerce.admin.catalog.resource.v1_0.ProductAccountResource;
import com.liferay.portal.kernel.change.tracking.CTAware;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DefaultDTOConverterContext;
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
 * @author Fabio Monaco
 */
@Component(
	properties = "OSGI-INF/liferay/rest/v1_0/product-account.properties",
	scope = ServiceScope.PROTOTYPE, service = ProductAccountResource.class
)
@CTAware
public class ProductAccountResourceImpl extends BaseProductAccountResourceImpl {

	@Override
	public void create(
			Collection<ProductAccount> productAccounts,
			Map<String, Serializable> parameters)
		throws Exception {

		ProductVisibilityUtil.processBatchItems(
			contextBatchUnsafeBiConsumer, productAccounts,
			productAccount -> {
				CPDefinition cpDefinition = _getCPDefinition(
					productAccount.getProductExternalReferenceCode(),
					productAccount.getProductId());

				long accountEntryId = ProductVisibilityUtil.getAccountEntryId(
					_accountEntryLocalService, _accountEntryService,
					contextCompany.getCompanyId(), productAccount);

				CPDefinitionVisibilityRel cpDefinitionVisibilityRel =
					_fetchCPDefinitionVisibilityRel(
						cpDefinition, accountEntryId);

				if (cpDefinitionVisibilityRel != null) {
					return null;
				}

				_addCPDefinitionVisibilityRel(cpDefinition, accountEntryId);

				return cpDefinition.getCPDefinitionId();
			});
	}

	@Override
	public void delete(
			Collection<ProductAccount> productAccounts,
			Map<String, Serializable> parameters)
		throws Exception {

		ProductVisibilityUtil.processBatchItems(
			contextBatchUnsafeBiConsumer, productAccounts,
			this::_deleteProductAccount);
	}

	@Override
	public void deleteProductAccount(Long id) throws Exception {
		_deleteCPDefinitionVisibilityRel(_getCPDefinitionVisibilityRel(id));
	}

	@Override
	public ProductAccount getProductAccount(Long id) throws Exception {
		return _toProductAccount(_getCPDefinitionVisibilityRel(id));
	}

	@Override
	public Page<ProductAccount>
			getProductByExternalReferenceCodeProductAccountsPage(
				String externalReferenceCode, Pagination pagination)
		throws Exception {

		return _getProductAccountsPage(
			_cpDefinitionService.
				fetchCPDefinitionByCProductExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId(),
					false),
			pagination);
	}

	@Override
	public Page<ProductAccount> getProductIdProductAccountsPage(
			Long id, Pagination pagination)
		throws Exception {

		return _getProductAccountsPage(
			_cpDefinitionService.fetchCPDefinitionByCProductId(id, false),
			pagination);
	}

	@Override
	public ProductAccount postProductByExternalReferenceCodeProductAccount(
			String externalReferenceCode, ProductAccount productAccount)
		throws Exception {

		return _addProductAccount(
			_getCPDefinition(externalReferenceCode, null), productAccount);
	}

	@Override
	public ProductAccount postProductIdProductAccount(
			Long id, ProductAccount productAccount)
		throws Exception {

		return _addProductAccount(_getCPDefinition(null, id), productAccount);
	}

	private CPDefinitionVisibilityRel _addCPDefinitionVisibilityRel(
			CPDefinition cpDefinition, long accountEntryId)
		throws Exception {

		return _cpDefinitionVisibilityRelLocalService.
			addCPDefinitionVisibilityRel(
				null, contextUser.getUserId(), cpDefinition.getCPDefinitionId(),
				AccountEntry.class.getName(), accountEntryId);
	}

	private ProductAccount _addProductAccount(
			CPDefinition cpDefinition, ProductAccount productAccount)
		throws Exception {

		long accountEntryId = ProductVisibilityUtil.getAccountEntryId(
			_accountEntryLocalService, _accountEntryService,
			contextCompany.getCompanyId(), productAccount);

		CPDefinitionVisibilityRel cpDefinitionVisibilityRel =
			_fetchCPDefinitionVisibilityRel(cpDefinition, accountEntryId);

		if (cpDefinitionVisibilityRel == null) {
			cpDefinitionVisibilityRel = _addCPDefinitionVisibilityRel(
				cpDefinition, accountEntryId);
		}

		return _toProductAccount(cpDefinitionVisibilityRel);
	}

	private long _deleteCPDefinitionVisibilityRel(
			CPDefinitionVisibilityRel cpDefinitionVisibilityRel)
		throws Exception {

		_cpDefinitionModelResourcePermission.check(
			PermissionThreadLocal.getPermissionChecker(),
			cpDefinitionVisibilityRel.getCPDefinitionId(), ActionKeys.UPDATE);

		_cpDefinitionVisibilityRelLocalService.deleteCPDefinitionVisibilityRel(
			cpDefinitionVisibilityRel);

		return cpDefinitionVisibilityRel.getCPDefinitionId();
	}

	private Long _deleteProductAccount(ProductAccount productAccount)
		throws Exception {

		if (productAccount.getId() != null) {
			return _deleteCPDefinitionVisibilityRel(
				_getCPDefinitionVisibilityRel(productAccount.getId()));
		}

		CPDefinitionVisibilityRel cpDefinitionVisibilityRel =
			_fetchCPDefinitionVisibilityRel(
				_getCPDefinition(
					productAccount.getProductExternalReferenceCode(),
					productAccount.getProductId()),
				ProductVisibilityUtil.getAccountEntryId(
					_accountEntryLocalService, _accountEntryService,
					contextCompany.getCompanyId(), productAccount));

		if (cpDefinitionVisibilityRel == null) {
			return null;
		}

		return _deleteCPDefinitionVisibilityRel(cpDefinitionVisibilityRel);
	}

	private CPDefinitionVisibilityRel _fetchCPDefinitionVisibilityRel(
		CPDefinition cpDefinition, long accountEntryId) {

		return _cpDefinitionVisibilityRelLocalService.
			fetchCPDefinitionVisibilityRel(
				cpDefinition.getCPDefinitionId(), AccountEntry.class.getName(),
				accountEntryId);
	}

	private CPDefinition _getCPDefinition(String externalReferenceCode, Long id)
		throws Exception {

		return ProductVisibilityUtil.getCPDefinition(
			_cpDefinitionModelResourcePermission, _cpDefinitionService,
			contextCompany.getCompanyId(), externalReferenceCode, id);
	}

	private CPDefinitionVisibilityRel _getCPDefinitionVisibilityRel(long id)
		throws Exception {

		CPDefinitionVisibilityRel cpDefinitionVisibilityRel =
			_cpDefinitionVisibilityRelService.getCPDefinitionVisibilityRel(id);

		if (!Objects.equals(
				cpDefinitionVisibilityRel.getClassName(),
				AccountEntry.class.getName())) {

			throw new NoSuchCPDefinitionVisibilityRelException();
		}

		return cpDefinitionVisibilityRel;
	}

	private Page<ProductAccount> _getProductAccountsPage(
			CPDefinition cpDefinition, Pagination pagination)
		throws Exception {

		if (cpDefinition == null) {
			return Page.of(Collections.emptyList());
		}

		return Page.of(
			transform(
				_cpDefinitionVisibilityRelService.getCPDefinitionVisibilityRels(
					cpDefinition.getCPDefinitionId(),
					AccountEntry.class.getName(), pagination.getStartPosition(),
					pagination.getEndPosition(), null),
				this::_toProductAccount),
			pagination,
			_cpDefinitionVisibilityRelService.
				getCPDefinitionVisibilityRelsCount(
					cpDefinition.getCPDefinitionId(),
					AccountEntry.class.getName()));
	}

	private ProductAccount _toProductAccount(
			CPDefinitionVisibilityRel cpDefinitionVisibilityRel)
		throws Exception {

		return _productAccountDTOConverter.toDTO(
			new DefaultDTOConverterContext(
				cpDefinitionVisibilityRel.getCPDefinitionVisibilityRelId(),
				contextAcceptLanguage.getPreferredLocale()),
			cpDefinitionVisibilityRel);
	}

	@Reference
	private AccountEntryLocalService _accountEntryLocalService;

	@Reference
	private AccountEntryService _accountEntryService;

	@Reference(
		target = "(model.class.name=com.liferay.commerce.product.model.CPDefinition)"
	)
	private ModelResourcePermission<CPDefinition>
		_cpDefinitionModelResourcePermission;

	@Reference
	private CPDefinitionService _cpDefinitionService;

	@Reference
	private CPDefinitionVisibilityRelLocalService
		_cpDefinitionVisibilityRelLocalService;

	@Reference
	private CPDefinitionVisibilityRelService _cpDefinitionVisibilityRelService;

	@Reference(target = DTOConverterConstants.PRODUCT_ACCOUNT_DTO_CONVERTER)
	private DTOConverter<CPDefinitionVisibilityRel, ProductAccount>
		_productAccountDTOConverter;

}