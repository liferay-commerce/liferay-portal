/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.notification.internal.search.spi.model.index.contributor;

import com.liferay.commerce.notification.model.CommerceNotificationQueueEntry;
import com.liferay.commerce.product.constants.CPField;
import com.liferay.portal.kernel.search.Document;
import com.liferay.portal.search.spi.model.index.contributor.ModelDocumentContributor;

import org.osgi.service.component.annotations.Component;

/**
 * @author Matyas Wollner
 */
@Component(
	property = "indexer.class.name=com.liferay.commerce.notification.model.CommerceNotificationQueueEntry",
	service = ModelDocumentContributor.class
)
public class CommerceNotificationQueueEntryModelDocumentContributor
	implements ModelDocumentContributor<CommerceNotificationQueueEntry> {

	@Override
	public void contribute(
		Document document,
		CommerceNotificationQueueEntry commerceNotificationQueueEntry) {

		document.addKeyword(
			CPField.EXTERNAL_REFERENCE_CODE,
			commerceNotificationQueueEntry.getExternalReferenceCode(), true);
	}

}