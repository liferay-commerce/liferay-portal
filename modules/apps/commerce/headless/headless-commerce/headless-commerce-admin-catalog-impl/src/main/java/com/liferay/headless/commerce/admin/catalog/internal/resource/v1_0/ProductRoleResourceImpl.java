/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.internal.resource.v1_0;

import com.liferay.commerce.product.exception.NoSuchCPDefinitionVisibilityRelException;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CPDefinitionVisibilityRel;
import com.liferay.commerce.product.service.CPDefinitionService;
import com.liferay.commerce.product.service.CPDefinitionVisibilityRelLocalService;
import com.liferay.commerce.product.service.CPDefinitionVisibilityRelService;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.ProductRole;
import com.liferay.headless.commerce.admin.catalog.internal.dto.v1_0.converter.constants.DTOConverterConstants;
import com.liferay.headless.commerce.admin.catalog.internal.util.v1_0.ProductVisibilityUtil;
import com.liferay.headless.commerce.admin.catalog.resource.v1_0.ProductRoleResource;
import com.liferay.portal.kernel.change.tracking.CTAware;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.kernel.service.RoleService;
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
	properties = "OSGI-INF/liferay/rest/v1_0/product-role.properties",
	scope = ServiceScope.PROTOTYPE, service = ProductRoleResource.class
)
@CTAware
public class ProductRoleResourceImpl extends BaseProductRoleResourceImpl {

	@Override
	public void create(
			Collection<ProductRole> productRoles,
			Map<String, Serializable> parameters)
		throws Exception {

		ProductVisibilityUtil.processBatchItems(
			contextBatchUnsafeBiConsumer, productRoles,
			productRole -> {
				CPDefinition cpDefinition = _getCPDefinition(
					productRole.getProductExternalReferenceCode(),
					productRole.getProductId());

				long roleId = ProductVisibilityUtil.getRoleId(
					_roleService, contextCompany.getCompanyId(), productRole);

				CPDefinitionVisibilityRel cpDefinitionVisibilityRel =
					_fetchCPDefinitionVisibilityRel(cpDefinition, roleId);

				if (cpDefinitionVisibilityRel != null) {
					return null;
				}

				_addCPDefinitionVisibilityRel(cpDefinition, roleId);

				return cpDefinition.getCPDefinitionId();
			});
	}

	@Override
	public void delete(
			Collection<ProductRole> productRoles,
			Map<String, Serializable> parameters)
		throws Exception {

		ProductVisibilityUtil.processBatchItems(
			contextBatchUnsafeBiConsumer, productRoles,
			this::_deleteProductRole);
	}

	@Override
	public void deleteProductRole(Long id) throws Exception {
		_deleteCPDefinitionVisibilityRel(_getCPDefinitionVisibilityRel(id));
	}

	@Override
	public Page<ProductRole> getProductByExternalReferenceCodeProductRolesPage(
			String externalReferenceCode, Pagination pagination)
		throws Exception {

		return _getProductRolesPage(
			_cpDefinitionService.
				fetchCPDefinitionByCProductExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId(),
					false),
			pagination);
	}

	@Override
	public Page<ProductRole> getProductIdProductRolesPage(
			Long id, Pagination pagination)
		throws Exception {

		return _getProductRolesPage(
			_cpDefinitionService.fetchCPDefinitionByCProductId(id, false),
			pagination);
	}

	@Override
	public ProductRole getProductRole(Long id) throws Exception {
		return _toProductRole(_getCPDefinitionVisibilityRel(id));
	}

	@Override
	public ProductRole postProductByExternalReferenceCodeProductRole(
			String externalReferenceCode, ProductRole productRole)
		throws Exception {

		return _addProductRole(
			_getCPDefinition(externalReferenceCode, null), productRole);
	}

	@Override
	public ProductRole postProductIdProductRole(
			Long id, ProductRole productRole)
		throws Exception {

		return _addProductRole(_getCPDefinition(null, id), productRole);
	}

	private CPDefinitionVisibilityRel _addCPDefinitionVisibilityRel(
			CPDefinition cpDefinition, long roleId)
		throws Exception {

		return _cpDefinitionVisibilityRelLocalService.
			addCPDefinitionVisibilityRel(
				null, contextUser.getUserId(), cpDefinition.getCPDefinitionId(),
				Role.class.getName(), roleId);
	}

	private ProductRole _addProductRole(
			CPDefinition cpDefinition, ProductRole productRole)
		throws Exception {

		long roleId = ProductVisibilityUtil.getRoleId(
			_roleService, contextCompany.getCompanyId(), productRole);

		CPDefinitionVisibilityRel cpDefinitionVisibilityRel =
			_fetchCPDefinitionVisibilityRel(cpDefinition, roleId);

		if (cpDefinitionVisibilityRel == null) {
			cpDefinitionVisibilityRel = _addCPDefinitionVisibilityRel(
				cpDefinition, roleId);
		}

		return _toProductRole(cpDefinitionVisibilityRel);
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

	private Long _deleteProductRole(ProductRole productRole) throws Exception {
		if (productRole.getId() != null) {
			return _deleteCPDefinitionVisibilityRel(
				_getCPDefinitionVisibilityRel(productRole.getId()));
		}

		CPDefinitionVisibilityRel cpDefinitionVisibilityRel =
			_fetchCPDefinitionVisibilityRel(
				_getCPDefinition(
					productRole.getProductExternalReferenceCode(),
					productRole.getProductId()),
				ProductVisibilityUtil.getRoleId(
					_roleService, contextCompany.getCompanyId(), productRole));

		if (cpDefinitionVisibilityRel == null) {
			return null;
		}

		return _deleteCPDefinitionVisibilityRel(cpDefinitionVisibilityRel);
	}

	private CPDefinitionVisibilityRel _fetchCPDefinitionVisibilityRel(
		CPDefinition cpDefinition, long roleId) {

		return _cpDefinitionVisibilityRelLocalService.
			fetchCPDefinitionVisibilityRel(
				cpDefinition.getCPDefinitionId(), Role.class.getName(), roleId);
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
				Role.class.getName())) {

			throw new NoSuchCPDefinitionVisibilityRelException();
		}

		return cpDefinitionVisibilityRel;
	}

	private Page<ProductRole> _getProductRolesPage(
			CPDefinition cpDefinition, Pagination pagination)
		throws Exception {

		if (cpDefinition == null) {
			return Page.of(Collections.emptyList());
		}

		return Page.of(
			transform(
				_cpDefinitionVisibilityRelService.getCPDefinitionVisibilityRels(
					cpDefinition.getCPDefinitionId(), Role.class.getName(),
					pagination.getStartPosition(), pagination.getEndPosition(),
					null),
				this::_toProductRole),
			pagination,
			_cpDefinitionVisibilityRelService.
				getCPDefinitionVisibilityRelsCount(
					cpDefinition.getCPDefinitionId(), Role.class.getName()));
	}

	private ProductRole _toProductRole(
			CPDefinitionVisibilityRel cpDefinitionVisibilityRel)
		throws Exception {

		return _productRoleDTOConverter.toDTO(
			new DefaultDTOConverterContext(
				cpDefinitionVisibilityRel.getCPDefinitionVisibilityRelId(),
				contextAcceptLanguage.getPreferredLocale()),
			cpDefinitionVisibilityRel);
	}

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

	@Reference(target = DTOConverterConstants.PRODUCT_ROLE_DTO_CONVERTER)
	private DTOConverter<CPDefinitionVisibilityRel, ProductRole>
		_productRoleDTOConverter;

	@Reference
	private RoleService _roleService;

}