/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {AvailableField, DefaultValue} from '../types/EditFolder';
import {getDefaultValueKey} from './getUnsavedChanges';

const NUMERIC_TYPES = ['Decimal', 'Integer', 'LongInteger', 'PrecisionDecimal'];

export function getAvailableField(
	availableFields: AvailableField[],
	defaultValue: Pick<DefaultValue, 'listTypeDefinitionERC' | 'name' | 'type'>
): AvailableField | undefined {
	const key = getDefaultValueKey(defaultValue);

	return availableFields.find(
		(availableField) => getDefaultValueKey(availableField) === key
	);
}

export function getDefaultValueFieldLabel(
	availableFields: AvailableField[],
	defaultValue: Pick<DefaultValue, 'listTypeDefinitionERC' | 'name' | 'type'>
): string {
	return (
		getAvailableField(availableFields, defaultValue)?.label ??
		defaultValue.name
	);
}

export function getStoredValue(type: string, value: unknown): unknown {
	if (
		NUMERIC_TYPES.includes(type) &&
		typeof value === 'string' &&
		value.trim() !== '' &&
		!isNaN(Number(value))
	) {
		return Number(value);
	}

	return value;
}
