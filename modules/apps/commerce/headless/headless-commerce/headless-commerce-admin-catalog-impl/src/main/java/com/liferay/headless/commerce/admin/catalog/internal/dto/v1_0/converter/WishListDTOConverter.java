/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.internal.dto.v1_0.converter;

import com.liferay.commerce.wish.list.model.CommerceWishList;
import com.liferay.commerce.wish.list.model.CommerceWishListItem;
import com.liferay.commerce.wish.list.service.CommerceWishListItemService;
import com.liferay.commerce.wish.list.service.CommerceWishListService;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.WishList;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.WishListItem;
import com.liferay.headless.delivery.dto.v1_0.util.CreatorUtil;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DTOConverterContext;
import com.liferay.portal.vulcan.dto.converter.DefaultDTOConverterContext;
import com.liferay.portal.vulcan.fields.NestedFieldsSupplier;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Matyas Wollner
 */
@Component(
	property = {
		"application.name=Liferay.Headless.Commerce.Admin.Catalog",
		"dto.class.name=com.liferay.commerce.wish.list.model.CommerceWishList",
		"version=v1.0"
	},
	service = DTOConverter.class
)
public class WishListDTOConverter
	implements DTOConverter<CommerceWishList, WishList> {

	@Override
	public String getContentType() {
		return WishList.class.getSimpleName();
	}

	@Override
	public WishList toDTO(DTOConverterContext dtoConverterContext)
		throws Exception {

		CommerceWishList commerceWishList =
			_commerceWishListService.getCommerceWishList(
				(Long)dtoConverterContext.getId());

		return new WishList() {
			{
				setCreator(
					() -> NestedFieldsSupplier.supply(
						"creator",
						fieldName -> CreatorUtil.toCreator(
							_portal,
							_userLocalService.fetchUser(
								commerceWishList.getUserId()))));
				setDateCreated(commerceWishList::getCreateDate);
				setDateModified(commerceWishList::getModifiedDate);
				setDefaultWishList(commerceWishList::isDefaultWishList);
				setExternalReferenceCode(
					commerceWishList::getExternalReferenceCode);
				setId(commerceWishList::getCommerceWishListId);
				setName(commerceWishList::getName);
				setSiteExternalReferenceCode(
					() -> {
						Group group = _groupLocalService.fetchGroup(
							commerceWishList.getGroupId());

						if (group == null) {
							return null;
						}

						return group.getExternalReferenceCode();
					});
				setSiteId(commerceWishList::getGroupId);
				setWishListItems(
					() -> TransformUtil.transformToArray(
						_commerceWishListItemService.getCommerceWishListItems(
							commerceWishList.getCommerceWishListId(),
							QueryUtil.ALL_POS, QueryUtil.ALL_POS, null),
						commerceWishListItem -> _wishListItemDTOConverter.toDTO(
							new DefaultDTOConverterContext(
								commerceWishListItem.
									getCommerceWishListItemId(),
								dtoConverterContext.getLocale())),
						WishListItem.class));
			}
		};
	}

	@Reference
	private CommerceWishListItemService _commerceWishListItemService;

	@Reference
	private CommerceWishListService _commerceWishListService;

	@Reference
	private GroupLocalService _groupLocalService;

	@Reference
	private Portal _portal;

	@Reference
	private UserLocalService _userLocalService;

	@Reference(
		target = "(component.name=com.liferay.headless.commerce.admin.catalog.internal.dto.v1_0.converter.WishListItemDTOConverter)"
	)
	private DTOConverter<CommerceWishListItem, WishListItem>
		_wishListItemDTOConverter;

}