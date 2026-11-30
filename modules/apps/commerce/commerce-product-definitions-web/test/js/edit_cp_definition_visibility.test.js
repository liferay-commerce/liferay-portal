/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {FDS_EVENT} from '@liferay/frontend-data-set-web';
import {openItemSelectorModal} from '@liferay/frontend-js-item-selector-web';
import {render} from '@liferay/frontend-js-react-web';
import {screen, waitFor} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import {CommerceServiceProvider} from 'commerce-frontend-js';
import {openToast} from 'frontend-js-components-web';

import editCPDefinitionVisibility from '../../src/main/resources/META-INF/resources/js/edit_cp_definition_visibility';

jest.mock('@liferay/frontend-js-item-selector-web', () => ({
	openItemSelectorModal: jest.fn(),
}));

jest.mock('@liferay/frontend-js-react-web', () => ({
	render: jest.fn(),
}));

jest.mock('commerce-frontend-js', () => ({
	CommerceServiceProvider: {
		AdminCatalogAPI: jest.fn(),
	},
}));

jest.mock('frontend-js-components-web', () => ({
	openToast: jest.fn(),
}));

const PRODUCT_ROLES_URL =
	'/o/headless-commerce-admin-catalog/v1.0/products/1/product-roles';

const updateProduct = jest.fn();

const eventHandlers = {};

function getFilter(apiURL) {
	const url = new URL(apiURL);

	return url.searchParams.get('filter');
}

async function select(eventName, items) {
	eventHandlers[`ns${eventName}`]();

	const {apiURL, onItemsChange} = openItemSelectorModal.mock.lastCall[0];

	await onItemsChange(items);

	return getFilter(apiURL);
}

describe('edit_cp_definition_visibility', () => {
	beforeEach(() => {
		CommerceServiceProvider.AdminCatalogAPI.mockReturnValue({
			updateProduct,
		});

		Liferay.on.mockImplementation((eventName, eventHandler) => {
			eventHandlers[eventName] = eventHandler;

			return {detach: jest.fn()};
		});

		editCPDefinitionVisibility({
			accountGroupDataSetId: 'accountGroupDataSetId',
			accountGroupIds: [10],
			channelDataSetId: 'channelDataSetId',
			commerceChannelIds: [50],
			namespace: 'ns',
			productId: 1,
		});
	});

	afterEach(() => {
		Liferay.on.mockReset();
		jest.clearAllMocks();
	});

	it('keeps the account groups added before when adding more', async () => {
		updateProduct.mockResolvedValue({});

		expect(await select('selectCommerceAccountGroup', [{id: 20}])).toBe(
			'not (id in (10))'
		);

		expect(updateProduct).toHaveBeenLastCalledWith(1, {
			productAccountGroupFilter: true,
			productAccountGroups: [{accountGroupId: 10}, {accountGroupId: 20}],
		});

		expect(await select('selectCommerceAccountGroup', [{id: 30}])).toBe(
			'not (id in (10,20))'
		);

		expect(updateProduct).toHaveBeenLastCalledWith(1, {
			productAccountGroupFilter: true,
			productAccountGroups: [
				{accountGroupId: 10},
				{accountGroupId: 20},
				{accountGroupId: 30},
			],
		});
	});

	it('keeps the channels added before when adding more', async () => {
		updateProduct.mockResolvedValue({});

		await select('selectCommerceChannel', [{id: 60}]);

		expect(await select('selectCommerceChannel', [{id: 70}])).toBe(
			'not (id in (50,60))'
		);

		expect(updateProduct).toHaveBeenLastCalledWith(1, {
			productChannelFilter: true,
			productChannels: [
				{channelId: 50},
				{channelId: 60},
				{channelId: 70},
			],
		});
	});

	it('does not keep the account groups of a failed update', async () => {
		updateProduct.mockRejectedValue(new Error());

		await select('selectCommerceAccountGroup', [{id: 20}]);

		expect(openToast).toHaveBeenCalledWith(
			expect.objectContaining({type: 'danger'})
		);

		updateProduct.mockResolvedValue({});

		expect(await select('selectCommerceAccountGroup', [{id: 30}])).toBe(
			'not (id in (10))'
		);

		expect(updateProduct).toHaveBeenLastCalledWith(1, {
			productAccountGroupFilter: true,
			productAccountGroups: [{accountGroupId: 10}, {accountGroupId: 30}],
		});
	});

	it('does not update the product when nothing is selected', async () => {
		await select('selectCommerceAccountGroup', []);

		expect(updateProduct).not.toHaveBeenCalled();
	});

	it('does not offer accounts and roles without the feature flag', () => {
		expect(eventHandlers.nsselectAccountRoles).toBeUndefined();
		expect(eventHandlers.nsselectAccounts).toBeUndefined();
		expect(eventHandlers.nsselectRegularRoles).toBeUndefined();
	});
});

describe('edit_cp_definition_visibility with the feature flag', () => {
	const PROPS = {
		accountGroupDataSetId: 'accountGroupDataSetId',
		accountGroupIds: [10],
		channelDataSetId: 'channelDataSetId',
		commerceChannelIds: [],
		cpDefinitionId: 100,
		namespace: 'ns',
		productAccountDataSetId: 'productAccountDataSetId',
		productAccountRoleDataSetId: 'productAccountRoleDataSetId',
		productAccountsItemSelectorDataProviderKey:
			'productAccountsItemSelector',
		productId: 1,
		productRegularRoleDataSetId: 'productRegularRoleDataSetId',
		productRolesItemSelectorDataProviderKey: 'productRolesItemSelector',
		visibilityFeatureFlagEnabled: true,
	};

	let roleFilterToggle;

	function getFetchedURLs() {
		return fetch.mock.calls.map(([url]) => url);
	}

	function mockPage(items, lastPage = 1) {
		fetch.mockResponseOnce(JSON.stringify({items, lastPage}));
	}

	beforeEach(() => {
		CommerceServiceProvider.AdminCatalogAPI.mockReturnValue({
			updateProduct,
		});

		Liferay.on.mockImplementation((eventName, eventHandler) => {
			eventHandlers[eventName] = eventHandler;

			return {detach: jest.fn()};
		});

		document.body.innerHTML = `
			<button role="tab">account-groups (1)</button>
			<button role="tab">specific-accounts (1)</button>
			<input checked data-target="#ns_collapse" id="nsroleFilterEnabled" type="checkbox" />
			<div class="collapse" id="ns_collapse"></div>
		`;

		roleFilterToggle = document.getElementById('nsroleFilterEnabled');

		editCPDefinitionVisibility(PROPS);
	});

	afterEach(() => {
		document.body.innerHTML = '';
		Liferay.on.mockReset();
		jest.clearAllMocks();
	});

	it('counts the rows the user can see in the list that was updated', async () => {
		fetch.mockResponseOnce(JSON.stringify({totalCount: 3}));

		await eventHandlers[FDS_EVENT.DISPLAY_UPDATED]({
			id: 'productAccountDataSetId',
		});

		const url = new URL(getFetchedURLs()[0]);

		expect(url.pathname).toBe(
			'/o/frontend-data-set-taglib/app/data-set/productAccountDataSetId/productAccountDataSetId'
		);
		expect(url.searchParams.get('cpDefinitionId')).toBe('100');
		expect(screen.getByText('account-groups (1)')).toBeInTheDocument();
		expect(screen.getByText('specific-accounts (3)')).toBeInTheDocument();
	});

	it('adds roles to the ones of both tabs, sending guests by their external reference code', async () => {
		updateProduct.mockResolvedValue({});

		mockPage([
			{externalReferenceCode: 'L_GUESTS'},
			{externalReferenceCode: 'clothing-buyer'},
		]);

		await select('selectRegularRoles', [{externalReferenceCode: 'staff'}]);

		expect(getFetchedURLs()).toContain(
			`${PRODUCT_ROLES_URL}?page=1&pageSize=100`
		);
		expect(updateProduct).toHaveBeenLastCalledWith(1, {
			productRoleFilter: true,
			productRoles: [
				{externalReferenceCode: 'L_GUESTS'},
				{externalReferenceCode: 'clothing-buyer'},
				{externalReferenceCode: 'staff'},
			],
		});
	});

	it('reads every page of the product roles before adding roles', async () => {
		updateProduct.mockResolvedValue({});

		mockPage([{externalReferenceCode: 'clothing-buyer'}], 2);
		mockPage([{externalReferenceCode: 'glasses-buyer'}], 2);

		await select('selectAccountRoles', [{externalReferenceCode: 'buyer'}]);

		expect(updateProduct).toHaveBeenLastCalledWith(1, {
			productRoleFilter: true,
			productRoles: [
				{externalReferenceCode: 'clothing-buyer'},
				{externalReferenceCode: 'glasses-buyer'},
				{externalReferenceCode: 'buyer'},
			],
		});
	});

	it('adds accounts to the ones on the product', async () => {
		updateProduct.mockResolvedValue({});

		eventHandlers.nsselectAccounts();

		const [, {accountGroupIds, cpDefinitionId, dataProviderKey, onSelect}] =
			render.mock.lastCall;

		expect(accountGroupIds).toEqual([10]);
		expect(cpDefinitionId).toBe(100);
		expect(dataProviderKey).toBe('productAccountsItemSelector');

		mockPage([{accountId: 7}]);

		await onSelect([{id: 8}]);

		expect(updateProduct).toHaveBeenLastCalledWith(1, {
			productAccountGroupFilter: true,
			productAccounts: [{accountId: 7}, {accountId: 8}],
		});
	});

	it('keeps the tab counters when they cannot be read', async () => {
		fetch.mockResponseOnce(JSON.stringify({status: 'FORBIDDEN'}), {
			status: 403,
		});

		await eventHandlers[FDS_EVENT.DISPLAY_UPDATED]({
			id: 'accountGroupDataSetId',
		});

		expect(screen.getByText('account-groups (1)')).toBeInTheDocument();
		expect(openToast).toHaveBeenCalledWith(
			expect.objectContaining({type: 'danger'})
		);
	});

	it('turns the Roles filter off without a success message', async () => {
		updateProduct.mockResolvedValue({});

		await userEvent.click(roleFilterToggle);

		await waitFor(() =>
			expect(updateProduct).toHaveBeenLastCalledWith(1, {
				productRoleFilter: false,
			})
		);

		expect(openToast).not.toHaveBeenCalled();
	});

	it('turns the Roles filter on when the product has roles', async () => {
		updateProduct.mockResolvedValue({});

		roleFilterToggle.checked = false;

		editCPDefinitionVisibility(PROPS);

		mockPage([{externalReferenceCode: 'clothing-buyer'}]);

		await userEvent.click(roleFilterToggle);

		await waitFor(() =>
			expect(updateProduct).toHaveBeenLastCalledWith(1, {
				productRoleFilter: true,
			})
		);
	});

	it('keeps the Roles filter off until a role is added when the product has no roles', async () => {
		roleFilterToggle.checked = false;

		editCPDefinitionVisibility(PROPS);

		mockPage([]);

		await userEvent.click(roleFilterToggle);

		await waitFor(() =>
			expect(getFetchedURLs()).toContain(
				`${PRODUCT_ROLES_URL}?page=1&pageSize=100`
			)
		);

		expect(updateProduct).not.toHaveBeenCalled();
	});

	it('switches the Roles filter back when the update fails', async () => {
		updateProduct.mockRejectedValue(new Error());

		await userEvent.click(roleFilterToggle);

		await waitFor(() => expect(roleFilterToggle.checked).toBe(true));

		expect(document.getElementById('ns_collapse')).toHaveClass('show');
		expect(openToast).toHaveBeenCalledWith(
			expect.objectContaining({type: 'danger'})
		);
		expect(roleFilterToggle).toHaveAttribute('aria-expanded', 'true');
	});
});
