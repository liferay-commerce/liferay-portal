/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.internal.dto.v1_0.converter;

import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.service.CommerceCurrencyLocalService;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CPInstance;
import com.liferay.commerce.product.model.CProduct;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CPDefinitionLocalService;
import com.liferay.commerce.product.service.CommerceCatalogLocalService;
import com.liferay.commerce.wish.list.model.CommerceWishListItem;
import com.liferay.commerce.wish.list.service.CommerceWishListItemService;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.WishListItem;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DTOConverterContext;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Matyas Wollner
 */
@Component(
	property = {
		"application.name=Liferay.Headless.Commerce.Admin.Catalog",
		"dto.class.name=com.liferay.commerce.wish.list.model.CommerceWishListItem",
		"version=v1.0"
	},
	service = DTOConverter.class
)
public class WishListItemDTOConverter
	implements DTOConverter<CommerceWishListItem, WishListItem> {

	@Override
	public String getContentType() {
		return WishListItem.class.getSimpleName();
	}

	@Override
	public WishListItem toDTO(DTOConverterContext dtoConverterContext)
		throws Exception {

		CommerceWishListItem commerceWishListItem =
			_commerceWishListItemService.getCommerceWishListItem(
				(Long)dtoConverterContext.getId());

		CProduct cProduct = commerceWishListItem.getCProduct();

		CPDefinition cpDefinition = _cpDefinitionLocalService.fetchCPDefinition(
			cProduct.getPublishedCPDefinitionId());

		CommerceCatalog commerceCatalog = null;

		if (cpDefinition != null) {
			commerceCatalog =
				_commerceCatalogLocalService.fetchCommerceCatalogByGroupId(
					cpDefinition.getGroupId());
		}

		CPInstance cpInstance = commerceWishListItem.fetchCPInstance();

		CommerceCatalog finalCommerceCatalog = commerceCatalog;

		return new WishListItem() {
			{
				setCatalogCurrencyCode(
					() -> {
						if (finalCommerceCatalog == null) {
							return null;
						}

						return finalCommerceCatalog.getCommerceCurrencyCode();
					});
				setCatalogCurrencyExternalReferenceCode(
					() -> {
						if (finalCommerceCatalog == null) {
							return null;
						}

						CommerceCurrency commerceCurrency =
							_commerceCurrencyLocalService.fetchCommerceCurrency(
								finalCommerceCatalog.getCompanyId(),
								finalCommerceCatalog.getCommerceCurrencyCode());

						if (commerceCurrency == null) {
							return null;
						}

						return commerceCurrency.getExternalReferenceCode();
					});
				setCatalogExternalReferenceCode(
					() -> {
						if (finalCommerceCatalog == null) {
							return null;
						}

						return finalCommerceCatalog.getExternalReferenceCode();
					});
				setId(commerceWishListItem::getCommerceWishListItemId);
				setJson(commerceWishListItem::getJson);
				setProductExternalReferenceCode(
					cProduct::getExternalReferenceCode);
				setProductId(cProduct::getCProductId);
				setProductType(
					() -> {
						if (cpDefinition == null) {
							return null;
						}

						return cpDefinition.getProductTypeName();
					});
				setSkuExternalReferenceCode(
					() -> {
						if (cpInstance == null) {
							return null;
						}

						return cpInstance.getExternalReferenceCode();
					});
				setSkuId(
					() -> {
						if (cpInstance == null) {
							return null;
						}

						return cpInstance.getCPInstanceId();
					});
			}
		};
	}

	@Reference
	private CommerceCatalogLocalService _commerceCatalogLocalService;

	@Reference
	private CommerceCurrencyLocalService _commerceCurrencyLocalService;

	@Reference
	private CommerceWishListItemService _commerceWishListItemService;

	@Reference
	private CPDefinitionLocalService _cpDefinitionLocalService;

}