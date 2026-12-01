/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.model;

import java.util.List;

/**
 * @author Fabio Monaco
 */
public class Account {

	public Account(
		List<AccountGroupBrief> accountGroupBriefs,
		String externalReferenceCode, long id, String name, String type) {

		_accountGroupBriefs = accountGroupBriefs;
		_externalReferenceCode = externalReferenceCode;
		_id = id;
		_name = name;
		_type = type;
	}

	public List<AccountGroupBrief> getAccountGroupBriefs() {
		return _accountGroupBriefs;
	}

	public String getExternalReferenceCode() {
		return _externalReferenceCode;
	}

	public long getId() {
		return _id;
	}

	public String getName() {
		return _name;
	}

	public String getType() {
		return _type;
	}

	private final List<AccountGroupBrief> _accountGroupBriefs;
	private final String _externalReferenceCode;
	private final long _id;
	private final String _name;
	private final String _type;

}