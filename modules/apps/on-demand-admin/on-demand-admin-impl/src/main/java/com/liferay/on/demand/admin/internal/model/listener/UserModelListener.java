/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.on.demand.admin.internal.model.listener;

import com.liferay.on.demand.admin.manager.OnDemandAdminManager;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.model.User;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Pei-Jung Lan
 */
@Component(service = ModelListener.class)
public class UserModelListener extends BaseModelListener<User> {

	@Override
	public void onBeforeUpdate(User originalUser, User user)
		throws ModelListenerException {

		if (!_onDemandAdminManager.isOnDemandAdminUser(originalUser) &&
			_onDemandAdminManager.isOnDemandAdminUser(user)) {

			throw new ModelListenerException(
				"Screen name must not start with a reserved prefix");
		}
	}

	@Reference
	private OnDemandAdminManager _onDemandAdminManager;

}