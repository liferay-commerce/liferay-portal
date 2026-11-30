/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import getRolesItemSelectorProps from '../../../src/main/resources/META-INF/resources/js/item_selector/getRolesItemSelectorProps';

function getProps(roleType) {
	return getRolesItemSelectorProps({
		cpDefinitionId: 100,
		dataProviderKey: 'productRolesItemSelector',
		portletNamespace: 'ns',
		roleType,
	});
}

function getFieldNames(roleType) {
	const {fdsProps} = getProps(roleType);

	return fdsProps.views[0].schema.fields.map(({fieldName}) => fieldName);
}

describe('getRolesItemSelectorProps', () => {
	it('lists the roles of the type the product can still get', () => {
		const url = new URL(getProps('account').apiURL);

		expect(url.pathname).toBe(
			'/o/frontend-data-set-taglib/app/data-set/productRolesItemSelector/productRolesItemSelector'
		);
		expect(url.searchParams.get('cpDefinitionId')).toBe('100');
		expect(url.searchParams.get('roleType')).toBe('account');
	});

	it('shows the scope of account roles only', () => {
		expect(getFieldNames('account')).toEqual(['name', 'scope']);
		expect(getFieldNames('regular')).toEqual(['name']);
	});

	it('selects several roles by their external reference code', () => {
		const {locator, multiSelect} = getProps('regular');

		expect(multiSelect).toBe(true);
		expect(locator.id).toBe('externalReferenceCode');
		expect(locator.value).toBe('externalReferenceCode');
	});
});
