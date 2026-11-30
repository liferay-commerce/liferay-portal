/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {
	getAccountsAPIURL,
	getConfirmButtonLabel,
	getCoveredMessages,
} from '../../src/main/resources/META-INF/resources/js/AccountsSelectorModal';

const languageGet = Liferay.Language.get.getMockImplementation();

describe('AccountsSelectorModal', () => {
	beforeEach(() => {
		Liferay.Language.get.mockImplementation(
			(key) =>
				({
					'add-x-accounts': 'Add {0} Accounts',
					'x-is-already-covered-by-the-x-group':
						'{0} is already covered by the {1} group.',
				})[key] ?? key
		);
	});

	afterEach(() => {
		Liferay.Language.get.mockImplementation(languageGet);
	});

	it('lists the accounts the product can still get', () => {
		const url = new URL(
			getAccountsAPIURL({
				cpDefinitionId: 100,
				dataProviderKey: 'productAccountsItemSelector',
			})
		);

		expect(url.pathname).toBe(
			'/o/frontend-data-set-taglib/app/data-set/productAccountsItemSelector/productAccountsItemSelector'
		);
		expect(url.searchParams.get('cpDefinitionId')).toBe('100');
	});

	it('counts the selected accounts in the confirm button', () => {
		expect(getConfirmButtonLabel(0)).toBe('add-accounts');
		expect(getConfirmButtonLabel(1)).toBe('add-account');
		expect(getConfirmButtonLabel(3)).toBe('Add 3 Accounts');
	});

	it('notes the selected accounts already covered by a listed group', () => {
		expect(
			getCoveredMessages(
				[10],
				[
					{
						accountGroupBriefs: [
							{id: 10, name: 'Gold'},
							{id: 20, name: 'Silver'},
						],
						name: 'Beta',
					},
					{
						accountGroupBriefs: [{id: 20, name: 'Silver'}],
						name: 'Gamma',
					},
					{name: 'Delta'},
				]
			)
		).toEqual(['Beta is already covered by the Gold group.']);
	});
});
