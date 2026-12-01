/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.model;

/**
 * @author Fabio Monaco
 */
public class CProductAccount {

	public CProductAccount(long cpDefinitionVisibilityRelId, String name) {
		_cpDefinitionVisibilityRelId = cpDefinitionVisibilityRelId;
		_name = name;
	}

	public long getCPDefinitionVisibilityRelId() {
		return _cpDefinitionVisibilityRelId;
	}

	public String getName() {
		return _name;
	}

	private final long _cpDefinitionVisibilityRelId;
	private final String _name;

}