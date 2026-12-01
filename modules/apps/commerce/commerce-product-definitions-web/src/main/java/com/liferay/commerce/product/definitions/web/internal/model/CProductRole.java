/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.model;

/**
 * @author Fabio Monaco
 */
public class CProductRole {

	public CProductRole(
		long cpDefinitionVisibilityRelId, String externalReferenceCode,
		String name, String scope) {

		_cpDefinitionVisibilityRelId = cpDefinitionVisibilityRelId;
		_externalReferenceCode = externalReferenceCode;
		_name = name;
		_scope = scope;
	}

	public long getCPDefinitionVisibilityRelId() {
		return _cpDefinitionVisibilityRelId;
	}

	public String getExternalReferenceCode() {
		return _externalReferenceCode;
	}

	public String getName() {
		return _name;
	}

	public String getScope() {
		return _scope;
	}

	private final long _cpDefinitionVisibilityRelId;
	private final String _externalReferenceCode;
	private final String _name;
	private final String _scope;

}