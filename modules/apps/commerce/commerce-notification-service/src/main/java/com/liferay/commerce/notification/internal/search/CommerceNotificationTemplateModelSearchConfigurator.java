/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.notification.internal.search;

import com.liferay.commerce.notification.model.CommerceNotificationTemplate;
import com.liferay.commerce.notification.service.CommerceNotificationTemplateLocalService;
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
public class CommerceNotificationTemplateModelSearchConfigurator
	implements ModelSearchConfigurator<CommerceNotificationTemplate> {

	@Override
	public String getClassName() {
		return CommerceNotificationTemplate.class.getName();
	}

	@Override
	public ModelIndexerWriterContributor<CommerceNotificationTemplate>
		getModelIndexerWriterContributor() {

		return _modelIndexerWriterContributor;
	}

	@Activate
	protected void activate() {
		_modelIndexerWriterContributor = new ModelIndexerWriterContributor<>(
			IndexerWriterMode.UPDATE,
			_commerceNotificationTemplateLocalService::
				getIndexableActionableDynamicQuery);
	}

	@Reference
	private CommerceNotificationTemplateLocalService
		_commerceNotificationTemplateLocalService;

	private ModelIndexerWriterContributor<CommerceNotificationTemplate>
		_modelIndexerWriterContributor;

}