/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.theme.speedwell.site.initializer.internal.upgrade.registry;

import com.liferay.commerce.theme.speedwell.site.initializer.internal.upgrade.v1_0_1.SpeedwellCategoryNavigationDDMTemplateUpgradeProcess;
import com.liferay.portal.upgrade.registry.UpgradeStepRegistrator;

import org.osgi.service.component.annotations.Component;

/**
 * @author Federico Toldo
 */
@Component(service = UpgradeStepRegistrator.class)
public class SpeedwellSiteInitializerUpgradeStepRegistrator
	implements UpgradeStepRegistrator {

	@Override
	public void register(Registry registry) {
		registry.registerInitialization();

		registry.register(
			"1.0.0", "1.0.1",
			new SpeedwellCategoryNavigationDDMTemplateUpgradeProcess());
	}

}