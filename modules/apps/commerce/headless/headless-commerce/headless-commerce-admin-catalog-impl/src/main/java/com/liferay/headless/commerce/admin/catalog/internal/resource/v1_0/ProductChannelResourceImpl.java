/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.internal.resource.v1_0;

import com.liferay.commerce.product.exception.NoSuchChannelRelException;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.model.CommerceChannelRel;
import com.liferay.commerce.product.service.CPDefinitionService;
import com.liferay.commerce.product.service.CommerceChannelRelLocalService;
import com.liferay.commerce.product.service.CommerceChannelRelService;
import com.liferay.commerce.product.service.CommerceChannelService;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.Product;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.ProductChannel;
import com.liferay.headless.commerce.admin.catalog.internal.util.v1_0.ProductVisibilityUtil;
import com.liferay.headless.commerce.admin.catalog.resource.v1_0.ProductChannelResource;
import com.liferay.headless.commerce.core.helper.ServiceContextHelper;
import com.liferay.portal.kernel.change.tracking.CTAware;
import com.liferay.portal.kernel.feature.flag.FeatureFlagManagerUtil;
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
	properties = "OSGI-INF/liferay/rest/v1_0/product-channel.properties",
	property = "nested.field.support=true", scope = ServiceScope.PROTOTYPE,
	service = ProductChannelResource.class
)
@CTAware
public class ProductChannelResourceImpl extends BaseProductChannelResourceImpl {

	@Override
	public void create(
			Collection<ProductChannel> productChannels,
			Map<String, Serializable> parameters)
		throws Exception {

		ProductVisibilityUtil.processBatchItems(
			contextBatchUnsafeBiConsumer, productChannels,
			productChannel -> {
				CPDefinition cpDefinition = _getCPDefinition(
					productChannel.getProductExternalReferenceCode(),
					productChannel.getProductId());

				long commerceChannelId =
					ProductVisibilityUtil.getCommerceChannelId(
						_commerceChannelService, contextCompany.getCompanyId(),
						productChannel);

				CommerceChannelRel commerceChannelRel =
					_fetchCommerceChannelRel(cpDefinition, commerceChannelId);

				if (commerceChannelRel != null) {
					return null;
				}

				_addCommerceChannelRel(cpDefinition, commerceChannelId);

				return cpDefinition.getCPDefinitionId();
			});
	}

	@Override
	public void delete(
			Collection<ProductChannel> productChannels,
			Map<String, Serializable> parameters)
		throws Exception {

		if (!FeatureFlagManagerUtil.isEnabled(
				contextCompany.getCompanyId(), "LPD-112683")) {

			super.delete(productChannels, parameters);

			return;
		}

		ProductVisibilityUtil.processBatchItems(
			contextBatchUnsafeBiConsumer, productChannels,
			this::_deleteProductChannel);
	}

	@Override
	public void deleteProductChannel(Long id) throws Exception {
		if (!FeatureFlagManagerUtil.isEnabled(
				contextCompany.getCompanyId(), "LPD-112683")) {

			_commerceChannelRelService.deleteCommerceChannelRel(id);

			return;
		}

		_deleteCommerceChannelRel(_getCommerceChannelRel(id));
	}

	@Override
	public Page<ProductChannel>
			getProductByExternalReferenceCodeProductChannelsPage(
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

		return _getProductChannelsPage(
			cpDefinition.getCPDefinitionId(), pagination);
	}

	@Override
	public ProductChannel getProductChannel(Long id) throws Exception {
		return _toProductChannel(
			_commerceChannelRelService.getCommerceChannelRel(id));
	}

	@NestedField(parentClass = Product.class, value = "productChannels")
	@Override
	public Page<ProductChannel> getProductIdProductChannelsPage(
			@NestedFieldId(value = "productId") Long id, Pagination pagination)
		throws Exception {

		CPDefinition cpDefinition =
			_cpDefinitionService.fetchCPDefinitionByCProductId(id, false);

		if (cpDefinition == null) {
			return Page.of(Collections.emptyList());
		}

		return _getProductChannelsPage(
			cpDefinition.getCPDefinitionId(), pagination);
	}

	@Override
	public ProductChannel postProductByExternalReferenceCodeProductChannel(
			String externalReferenceCode, ProductChannel productChannel)
		throws Exception {

		return _addProductChannel(
			_getCPDefinition(externalReferenceCode, null), productChannel);
	}

	@Override
	public ProductChannel postProductIdProductChannel(
			Long id, ProductChannel productChannel)
		throws Exception {

		return _addProductChannel(_getCPDefinition(null, id), productChannel);
	}

	private CommerceChannelRel _addCommerceChannelRel(
			CPDefinition cpDefinition, long commerceChannelId)
		throws Exception {

		return _commerceChannelRelLocalService.addCommerceChannelRel(
			CPDefinition.class.getName(), cpDefinition.getCPDefinitionId(),
			commerceChannelId,
			_serviceContextHelper.getServiceContext(contextUser));
	}

	private ProductChannel _addProductChannel(
			CPDefinition cpDefinition, ProductChannel productChannel)
		throws Exception {

		long commerceChannelId = ProductVisibilityUtil.getCommerceChannelId(
			_commerceChannelService, contextCompany.getCompanyId(),
			productChannel);

		CommerceChannelRel commerceChannelRel = _fetchCommerceChannelRel(
			cpDefinition, commerceChannelId);

		if (commerceChannelRel == null) {
			commerceChannelRel = _addCommerceChannelRel(
				cpDefinition, commerceChannelId);
		}

		return _toProductChannel(commerceChannelRel);
	}

	private long _deleteCommerceChannelRel(
			CommerceChannelRel commerceChannelRel)
		throws Exception {

		_cpDefinitionModelResourcePermission.check(
			PermissionThreadLocal.getPermissionChecker(),
			commerceChannelRel.getClassPK(), ActionKeys.UPDATE);

		_commerceChannelRelLocalService.deleteCommerceChannelRel(
			commerceChannelRel);

		return commerceChannelRel.getClassPK();
	}

	private Long _deleteProductChannel(ProductChannel productChannel)
		throws Exception {

		if (productChannel.getId() != null) {
			return _deleteCommerceChannelRel(
				_getCommerceChannelRel(productChannel.getId()));
		}

		CommerceChannelRel commerceChannelRel = _fetchCommerceChannelRel(
			_getCPDefinition(
				productChannel.getProductExternalReferenceCode(),
				productChannel.getProductId()),
			ProductVisibilityUtil.getCommerceChannelId(
				_commerceChannelService, contextCompany.getCompanyId(),
				productChannel));

		if (commerceChannelRel == null) {
			return null;
		}

		return _deleteCommerceChannelRel(commerceChannelRel);
	}

	private CommerceChannelRel _fetchCommerceChannelRel(
		CPDefinition cpDefinition, long commerceChannelId) {

		return _commerceChannelRelLocalService.fetchCommerceChannelRel(
			CPDefinition.class.getName(), cpDefinition.getCPDefinitionId(),
			commerceChannelId);
	}

	private CPDefinition _getCPDefinition(String externalReferenceCode, Long id)
		throws Exception {

		return ProductVisibilityUtil.getCPDefinition(
			_cpDefinitionModelResourcePermission, _cpDefinitionService,
			contextCompany.getCompanyId(), externalReferenceCode, id);
	}

	private CommerceChannelRel _getCommerceChannelRel(long id)
		throws Exception {

		CommerceChannelRel commerceChannelRel =
			_commerceChannelRelLocalService.getCommerceChannelRel(id);

		if (!Objects.equals(
				commerceChannelRel.getClassName(),
				CPDefinition.class.getName())) {

			throw new NoSuchChannelRelException();
		}

		return commerceChannelRel;
	}

	private Page<ProductChannel> _getProductChannelsPage(
			long id, Pagination pagination)
		throws Exception {

		return Page.of(
			transform(
				_commerceChannelRelService.getCommerceChannelRels(
					CPDefinition.class.getName(), id, null,
					pagination.getStartPosition(), pagination.getEndPosition()),
				this::_toProductChannel),
			pagination,
			_commerceChannelRelService.getCommerceChannelRelsCount(
				CPDefinition.class.getName(), id));
	}

	private ProductChannel _toProductChannel(
			CommerceChannelRel commerceChannelRel)
		throws Exception {

		CommerceChannel commerceChannel =
			commerceChannelRel.getCommerceChannel();

		return new ProductChannel() {
			{
				setChannelId(commerceChannel::getCommerceChannelId);
				setCurrencyCode(commerceChannel::getCommerceCurrencyCode);
				setExternalReferenceCode(
					commerceChannel::getExternalReferenceCode);
				setId(commerceChannelRel::getCommerceChannelRelId);
				setName(commerceChannel::getName);
				setType(commerceChannel::getType);
			}
		};
	}

	@Reference
	private CommerceChannelRelLocalService _commerceChannelRelLocalService;

	@Reference
	private CommerceChannelRelService _commerceChannelRelService;

	@Reference
	private CommerceChannelService _commerceChannelService;

	@Reference(
		target = "(model.class.name=com.liferay.commerce.product.model.CPDefinition)"
	)
	private ModelResourcePermission<CPDefinition>
		_cpDefinitionModelResourcePermission;

	@Reference
	private CPDefinitionService _cpDefinitionService;

	@Reference
	private ServiceContextHelper _serviceContextHelper;

}