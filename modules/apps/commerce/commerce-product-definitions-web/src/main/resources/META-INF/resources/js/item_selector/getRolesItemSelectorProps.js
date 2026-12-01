/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {EConfigInURLBehavior} from '@liferay/frontend-data-set-web';

function buildAPIURL({cpDefinitionId, dataProviderKey, roleType}) {
	const url = new URL(
		`/o/frontend-data-set-taglib/app/data-set/${dataProviderKey}/${dataProviderKey}`,
		window.location.origin
	);

	url.searchParams.set('cpDefinitionId', cpDefinitionId);
	url.searchParams.set('roleType', roleType);

	return url.toString();
}

export default function getRolesItemSelectorProps({
	cpDefinitionId,
	dataProviderKey,
	portletNamespace,
	roleType,
}) {
	const fields = [
		{
			fieldName: 'name',
			label: Liferay.Language.get('name'),
		},
	];

	if (roleType === 'account') {
		fields.push({
			fieldName: 'scope',
			label: Liferay.Language.get('scope'),
		});
	}

	return {
		apiURL: buildAPIURL({cpDefinitionId, dataProviderKey, roleType}),
		confirmButtonLabel: Liferay.Language.get('add-roles'),
		fdsProps: {
			configInURLBehavior: EConfigInURLBehavior.OFF,
			id: `${portletNamespace}${roleType}RolesItemSelector`,
			pagination: {
				deltas: [{label: 20}, {label: 40}, {label: 60}],
				initialDelta: 20,
			},
			views: [
				{
					contentRenderer: 'table',
					label: '',
					name: 'table',
					schema: {
						fields,
					},
				},
			],
		},
		locator: {
			id: 'externalReferenceCode',
			label: 'name',
			value: 'externalReferenceCode',
		},
		multiSelect: true,
		size: 'lg',
		title:
			roleType === 'account'
				? Liferay.Language.get('account-roles')
				: Liferay.Language.get('regular-roles'),
	};
}
