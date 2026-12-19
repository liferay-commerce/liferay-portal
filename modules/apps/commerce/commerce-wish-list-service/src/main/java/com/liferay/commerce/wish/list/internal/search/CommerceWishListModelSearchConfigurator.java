/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.wish.list.internal.search;

import com.liferay.commerce.wish.list.model.CommerceWishList;
import com.liferay.commerce.wish.list.service.CommerceWishListLocalService;
import com.liferay.portal.search.spi.model.index.contributor.ModelIndexerWriterContributor;
import com.liferay.portal.search.spi.model.index.contributor.helper.IndexerWriterMode;
import com.liferay.portal.search.spi.model.registrar.ModelSearchConfigurator;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Matyas Wollner
 */
@Component(service = ModelSearchConfigurator.class)
public class CommerceWishListModelSearchConfigurator
	implements ModelSearchConfigurator<CommerceWishList> {

	@Override
	public String getClassName() {
		return CommerceWishList.class.getName();
	}

	@Override
	public ModelIndexerWriterContributor<CommerceWishList>
		getModelIndexerWriterContributor() {

		return _modelIndexerWriterContributor;
	}

	@Override
	public boolean isSearchResultPermissionFilterSuppressed() {
		return true;
	}

	@Activate
	protected void activate() {
		_modelIndexerWriterContributor = new ModelIndexerWriterContributor<>(
			IndexerWriterMode.UPDATE,
			_commerceWishListLocalService::getIndexableActionableDynamicQuery);
	}

	@Reference
	private CommerceWishListLocalService _commerceWishListLocalService;

	private ModelIndexerWriterContributor<CommerceWishList>
		_modelIndexerWriterContributor;

}