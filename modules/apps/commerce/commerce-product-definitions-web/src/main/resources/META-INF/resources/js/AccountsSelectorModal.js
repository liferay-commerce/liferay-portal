/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import ClayButton from '@clayui/button';
import ClayLabel from '@clayui/label';
import ClayModal, {useModal} from '@clayui/modal';
import {
	EConfigInURLBehavior,
	FrontendDataSet,
} from '@liferay/frontend-data-set-web';
import {sub} from 'frontend-js-web';
import React, {useEffect, useState} from 'react';

function AccountGroupsCell({value}) {
	if (!value?.length) {
		return Liferay.Language.get('none');
	}

	return value.map((accountGroupBrief) => (
		<ClayLabel displayType="secondary" key={accountGroupBrief.id}>
			{accountGroupBrief.name}
		</ClayLabel>
	));
}

export function getAccountsAPIURL({cpDefinitionId, dataProviderKey}) {
	const url = new URL(
		`/o/frontend-data-set-taglib/app/data-set/${dataProviderKey}/${dataProviderKey}`,
		window.location.origin
	);

	url.searchParams.set('cpDefinitionId', cpDefinitionId);

	return url.toString();
}

export function getConfirmButtonLabel(selectedAccountsCount) {
	if (selectedAccountsCount === 1) {
		return Liferay.Language.get('add-account');
	}

	if (selectedAccountsCount > 1) {
		return sub(
			Liferay.Language.get('add-x-accounts'),
			selectedAccountsCount
		);
	}

	return Liferay.Language.get('add-accounts');
}

export function getCoveredMessages(accountGroupIds, selectedAccounts) {
	return selectedAccounts
		.map((account) => {
			const accountGroupNames = (account.accountGroupBriefs || [])
				.filter((accountGroupBrief) =>
					accountGroupIds.includes(accountGroupBrief.id)
				)
				.map((accountGroupBrief) => accountGroupBrief.name);

			if (!accountGroupNames.length) {
				return null;
			}

			return sub(
				Liferay.Language.get('x-is-already-covered-by-the-x-group'),
				account.name,
				accountGroupNames.join(', ')
			);
		})
		.filter(Boolean);
}

export default function AccountsSelectorModal({
	accountGroupIds,
	cpDefinitionId,
	dataProviderKey,
	namespace,
	onSelect,
}) {
	const {observer, onOpenChange, open} = useModal();
	const [selectedAccounts, setSelectedAccounts] = useState([]);

	useEffect(() => {
		onOpenChange(true);
	}, [onOpenChange]);

	if (!open) {
		return null;
	}

	const coveredMessages = getCoveredMessages(
		accountGroupIds,
		selectedAccounts
	);

	return (
		<ClayModal observer={observer} size="lg">
			<ClayModal.Header
				closeButtonAriaLabel={Liferay.Language.get('close')}
			>
				{Liferay.Language.get('add-specific-accounts')}
			</ClayModal.Header>

			<ClayModal.Body className="p-0">
				<FrontendDataSet
					apiURL={getAccountsAPIURL({
						cpDefinitionId,
						dataProviderKey,
					})}
					configInURLBehavior={EConfigInURLBehavior.OFF}
					customRenderers={{
						tableCell: [
							{
								component: AccountGroupsCell,
								name: 'accountGroupsCell',
								type: 'internal',
							},
						],
					}}
					id={`${namespace}accountsSelector`}
					onSelectedItemsChange={setSelectedAccounts}
					pagination={{
						deltas: [{label: 20}, {label: 40}, {label: 60}],
						initialDelta: 20,
					}}
					selectedItems={selectedAccounts}
					selectionType="multiple"
					showNavBarWhenSelected={true}
					style="fluid"
					views={[
						{
							contentRenderer: 'table',
							label: '',
							name: 'table',
							schema: {
								fields: [
									{
										fieldName: 'name',
										label: Liferay.Language.get('name'),
									},
									{
										fieldName: 'externalReferenceCode',
										label: Liferay.Language.get('erc'),
									},
									{
										fieldName: 'type',
										label: Liferay.Language.get('type'),
									},
									{
										contentRenderer: 'accountGroupsCell',
										fieldName: 'accountGroupBriefs',
										label: Liferay.Language.get(
											'account-groups'
										),
									},
								],
							},
						},
					]}
				/>

				{coveredMessages.map((coveredMessage) => (
					<p
						className="mb-0 px-4 py-2 text-secondary"
						key={coveredMessage}
					>
						{coveredMessage}
					</p>
				))}
			</ClayModal.Body>

			<ClayModal.Footer
				last={
					<ClayButton.Group spaced>
						<ClayButton
							displayType="secondary"
							onClick={() => onOpenChange(false)}
						>
							{Liferay.Language.get('cancel')}
						</ClayButton>

						<ClayButton
							disabled={!selectedAccounts.length}
							onClick={() => {
								onSelect(selectedAccounts);

								onOpenChange(false);
							}}
						>
							{getConfirmButtonLabel(selectedAccounts.length)}
						</ClayButton>
					</ClayButton.Group>
				}
			/>
		</ClayModal>
	);
}
