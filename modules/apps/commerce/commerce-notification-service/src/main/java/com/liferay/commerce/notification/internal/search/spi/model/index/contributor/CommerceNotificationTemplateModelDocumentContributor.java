/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.notification.internal.search.spi.model.index.contributor;

import com.liferay.commerce.notification.model.CommerceNotificationTemplate;
import com.liferay.commerce.product.constants.CPField;
import com.liferay.portal.kernel.search.Document;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.search.spi.model.index.contributor.ModelDocumentContributor;

import org.osgi.service.component.annotations.Component;

/**
 * @author Matyas Wollner
 */
@Component(
	property = "indexer.class.name=com.liferay.commerce.notification.model.CommerceNotificationTemplate",
	service = ModelDocumentContributor.class
)
public class CommerceNotificationTemplateModelDocumentContributor
	implements ModelDocumentContributor<CommerceNotificationTemplate> {

	@Override
	public void contribute(
		Document document,
		CommerceNotificationTemplate commerceNotificationTemplate) {

		document.addKeyword(
			CPField.EXTERNAL_REFERENCE_CODE,
			commerceNotificationTemplate.getExternalReferenceCode(), true);
		document.addText(Field.NAME, commerceNotificationTemplate.getName());
	}

}