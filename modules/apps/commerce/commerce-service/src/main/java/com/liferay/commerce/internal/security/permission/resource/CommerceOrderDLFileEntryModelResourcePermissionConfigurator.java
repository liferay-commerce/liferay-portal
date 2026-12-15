/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.security.permission.resource;

import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.model.CommerceOrderAttachment;
import com.liferay.commerce.service.CommerceOrderAttachmentLocalService;
import com.liferay.document.library.kernel.model.DLFileEntry;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermissionFactory;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermissionLogic;

import java.util.Objects;
import java.util.function.Consumer;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Tancredi Covioli
 */
@Component(
	property = "model.class.name=com.liferay.document.library.kernel.model.DLFileEntry",
	service = ModelResourcePermissionFactory.ModelResourcePermissionConfigurator.class
)
public class CommerceOrderDLFileEntryModelResourcePermissionConfigurator
	implements ModelResourcePermissionFactory.
				   ModelResourcePermissionConfigurator<DLFileEntry> {

	@Override
	public void configureModelResourcePermissionLogics(
		ModelResourcePermission<DLFileEntry> modelResourcePermission,
		Consumer<ModelResourcePermissionLogic<DLFileEntry>> consumer) {

		consumer.accept(
			(permissionChecker, name, dlFileEntry, actionId) -> {
				if (!Objects.equals(
						dlFileEntry.getClassName(),
						CommerceOrder.class.getName())) {

					return null;
				}

				for (CommerceOrderAttachment commerceOrderAttachment :
						_commerceOrderAttachmentLocalService.
							getCommerceOrderAttachments(
								dlFileEntry.getClassPK(), QueryUtil.ALL_POS,
								QueryUtil.ALL_POS, null)) {

					if (commerceOrderAttachment.getFileEntryId() !=
							dlFileEntry.getFileEntryId()) {

						continue;
					}

					if (!commerceOrderAttachment.isRestricted()) {
						return null;
					}

					if (actionId.equals(ActionKeys.DOWNLOAD)) {
						actionId = ActionKeys.VIEW;
					}

					if (_commerceOrderAttachmentModelResourcePermission.
							contains(
								permissionChecker, commerceOrderAttachment,
								actionId)) {

						return null;
					}

					return false;
				}

				return null;
			});
	}

	@Reference
	private CommerceOrderAttachmentLocalService
		_commerceOrderAttachmentLocalService;

	@Reference(
		target = "(model.class.name=com.liferay.commerce.model.CommerceOrderAttachment)"
	)
	private ModelResourcePermission<CommerceOrderAttachment>
		_commerceOrderAttachmentModelResourcePermission;

}