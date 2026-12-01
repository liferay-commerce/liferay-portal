/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {FDS_EVENT} from '@liferay/frontend-data-set-web';
import {openItemSelectorModal} from '@liferay/frontend-js-item-selector-web';
import {render} from '@liferay/frontend-js-react-web';
import {CommerceServiceProvider} from 'commerce-frontend-js';
import {openToast} from 'frontend-js-components-web';
import {fetch} from 'frontend-js-web';

import AccountsSelectorModal from './AccountsSelectorModal';
import getAccountGroupsItemSelectorProps from './item_selector/getAccountGroupsItemSelectorProps';
import getChannelsItemSelectorProps from './item_selector/getChannelsItemSelectorProps';
import getRolesItemSelectorProps from './item_selector/getRolesItemSelectorProps';

const PRODUCTS_API_URL = '/o/headless-commerce-admin-catalog/v1.0/products';

async function fetchAllItems(url) {
	const items = [];

	let lastPage = 1;
	let page = 1;

	do {
		const response = await fetch(`${url}?page=${page}&pageSize=100`);

		if (!response.ok) {
			throw new Error(response.statusText);
		}

		const data = await response.json();

		items.push(...data.items);

		lastPage = data.lastPage;
		page++;
	} while (page <= lastPage);

	return items;
}

async function getTotalCount({cpDefinitionId, dataSetId}) {
	const url = new URL(
		`/o/frontend-data-set-taglib/app/data-set/${dataSetId}/${dataSetId}`,
		window.location.origin
	);

	url.searchParams.set('cpDefinitionId', cpDefinitionId);
	url.searchParams.set('pageSize', 1);

	const response = await fetch(url.toString());

	if (!response.ok) {
		throw new Error(response.statusText);
	}

	const data = await response.json();

	return data.totalCount;
}

function showErrorToast() {
	openToast({
		message: Liferay.Language.get('an-unexpected-error-occurred'),
		title: Liferay.Language.get('error'),
		type: 'danger',
	});
}

async function updateProduct({
	dataSetId,
	productId,
	showSuccessToast = true,
	values,
}) {
	const AdminCatalogResource = CommerceServiceProvider.AdminCatalogAPI('v1');

	try {
		await AdminCatalogResource.updateProduct(productId, values);
	}
	catch (error) {
		showErrorToast();

		return false;
	}

	if (showSuccessToast) {
		openToast({
			message: Liferay.Language.get(
				'your-request-completed-successfully'
			),
			type: 'success',
		});
	}

	if (dataSetId) {
		Liferay.fire(FDS_EVENT.UPDATE_DISPLAY, {id: dataSetId});
	}

	return true;
}

function updateTabCounter(label, count) {
	document.querySelectorAll('[role="tab"]').forEach((tab) => {
		const text = tab.textContent.trim();

		if (text.startsWith(`${label} (`)) {
			tab.textContent = `${label} (${count})`;
		}
	});
}

export default function ({
	accountGroupDataSetId,
	accountGroupIds,
	channelDataSetId,
	commerceChannelIds,
	cpDefinitionId,
	namespace,
	productAccountDataSetId,
	productAccountRoleDataSetId,
	productAccountsItemSelectorDataProviderKey,
	productId,
	productRegularRoleDataSetId,
	productRolesItemSelectorDataProviderKey,
	visibilityFeatureFlagEnabled,
}) {
	let assignedAccountGroupIds = accountGroupIds;
	let assignedChannelIds = commerceChannelIds;

	const eventHandlers = [
		Liferay.on(`${namespace}selectCommerceAccountGroup`, () => {
			openItemSelectorModal({
				...getAccountGroupsItemSelectorProps({
					excludedAccountGroupIds: assignedAccountGroupIds,
					portletNamespace: namespace,
				}),
				items: [],
				onItemsChange: async (accountGroups) => {
					if (!accountGroups.length) {
						return;
					}

					const ids = [
						...assignedAccountGroupIds,
						...accountGroups.map((accountGroup) => accountGroup.id),
					];

					const updated = await updateProduct({
						dataSetId: accountGroupDataSetId,
						productId,
						values: {
							productAccountGroupFilter: true,
							productAccountGroups: ids.map((id) => ({
								accountGroupId: id,
							})),
						},
					});

					if (updated) {
						assignedAccountGroupIds = ids;
					}
				},
			});
		}),
		Liferay.on(`${namespace}selectCommerceChannel`, () => {
			openItemSelectorModal({
				...getChannelsItemSelectorProps({
					excludedChannelIds: assignedChannelIds,
					portletNamespace: namespace,
				}),
				items: [],
				onItemsChange: async (channels) => {
					if (!channels.length) {
						return;
					}

					const ids = [
						...assignedChannelIds,
						...channels.map((channel) => channel.id),
					];

					const updated = await updateProduct({
						dataSetId: channelDataSetId,
						productId,
						values: {
							productChannelFilter: true,
							productChannels: ids.map((id) => ({
								channelId: id,
							})),
						},
					});

					if (updated) {
						assignedChannelIds = ids;
					}
				},
			});
		}),
	];

	if (visibilityFeatureFlagEnabled) {
		const productAccountsURL = `${PRODUCTS_API_URL}/${productId}/product-accounts`;
		const productRolesURL = `${PRODUCTS_API_URL}/${productId}/product-roles`;

		const selectRoles = (dataSetId, roleType) => {
			openItemSelectorModal({
				...getRolesItemSelectorProps({
					cpDefinitionId,
					dataProviderKey: productRolesItemSelectorDataProviderKey,
					portletNamespace: namespace,
					roleType,
				}),
				items: [],
				onItemsChange: async (roles) => {
					if (!roles.length) {
						return;
					}

					let productRoles;

					try {
						productRoles = await fetchAllItems(productRolesURL);
					}
					catch (error) {
						showErrorToast();

						return;
					}

					const externalReferenceCodes = new Set([
						...productRoles.map(
							(productRole) => productRole.externalReferenceCode
						),
						...roles.map((role) => role.externalReferenceCode),
					]);

					await updateProduct({
						dataSetId,
						productId,
						values: {
							productRoleFilter: true,
							productRoles: [...externalReferenceCodes].map(
								(externalReferenceCode) => ({
									externalReferenceCode,
								})
							),
						},
					});
				},
			});
		};

		const updateCounter = async (dataSetId) => {
			let label;

			if (dataSetId === accountGroupDataSetId) {
				label = Liferay.Language.get('account-groups');
			}
			else if (dataSetId === productAccountDataSetId) {
				label = Liferay.Language.get('specific-accounts');
			}
			else {
				return;
			}

			try {
				updateTabCounter(
					label,
					await getTotalCount({cpDefinitionId, dataSetId})
				);
			}
			catch (error) {
				showErrorToast();
			}
		};

		eventHandlers.push(
			Liferay.on(FDS_EVENT.DISPLAY_UPDATED, ({id}) => updateCounter(id)),
			Liferay.on(`${namespace}selectAccountRoles`, () =>
				selectRoles(productAccountRoleDataSetId, 'account')
			),
			Liferay.on(`${namespace}selectAccounts`, () => {
				render(
					AccountsSelectorModal,
					{
						accountGroupIds: assignedAccountGroupIds,
						cpDefinitionId,
						dataProviderKey:
							productAccountsItemSelectorDataProviderKey,
						namespace,
						onSelect: async (accounts) => {
							let productAccounts;

							try {
								productAccounts =
									await fetchAllItems(productAccountsURL);
							}
							catch (error) {
								showErrorToast();

								return;
							}

							const accountIds = new Set([
								...productAccounts.map(
									(productAccount) => productAccount.accountId
								),
								...accounts.map((account) => account.id),
							]);

							await updateProduct({
								dataSetId: productAccountDataSetId,
								productId,
								values: {
									productAccountGroupFilter: true,
									productAccounts: [...accountIds].map(
										(accountId) => ({accountId})
									),
								},
							});
						},
					},
					document.createElement('div')
				);
			}),
			Liferay.on(`${namespace}selectRegularRoles`, () =>
				selectRoles(productRegularRoleDataSetId, 'regular')
			)
		);

		const roleFilterToggle = document.getElementById(
			`${namespace}roleFilterEnabled`
		);

		if (roleFilterToggle) {
			let roleFilterEnabled = roleFilterToggle.checked;

			const updateRoleFilter = async () => {
				const enabled = roleFilterToggle.checked;

				if (enabled === roleFilterEnabled) {
					return;
				}

				roleFilterEnabled = enabled;

				let updated = false;

				try {
					if (
						enabled &&
						!(await fetchAllItems(productRolesURL)).length
					) {
						return;
					}

					updated = await updateProduct({
						productId,
						showSuccessToast: false,
						values: {productRoleFilter: enabled},
					});
				}
				catch (error) {
					showErrorToast();
				}

				if (!updated) {
					roleFilterEnabled = !enabled;

					roleFilterToggle.checked = roleFilterEnabled;

					roleFilterToggle.setAttribute(
						'aria-expanded',
						roleFilterEnabled
					);

					document
						.querySelector(roleFilterToggle.dataset.target)
						.classList.toggle('show', roleFilterEnabled);
				}
			};

			roleFilterToggle.addEventListener('click', () =>
				setTimeout(updateRoleFilter)
			);
		}
	}

	Liferay.on('destroyPortlet', () => {
		eventHandlers.forEach((eventHandler) => {
			eventHandler.detach();
		});
	});
}
