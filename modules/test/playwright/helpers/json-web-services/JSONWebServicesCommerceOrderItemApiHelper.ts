/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import {liferayConfig} from '../../liferay.config';
import {ApiHelpers} from '../ApiHelpers';

type CommerceOrderItem = {
	commerceOrderItemId: number;
	cpMeasurementUnitId: number;
};

export class JSONWebServicesCommerceOrderItemApiHelper {
	readonly apiHelpers: ApiHelpers;
	readonly basePath: string;

	constructor(apiHelpers: ApiHelpers) {
		this.apiHelpers = apiHelpers;
		this.basePath = '/api/jsonws/commerce.commerceorderitem';
	}

	async updateCommerceOrderItem(
		commerceOrderItemId: number,
		cpMeasurementUnitId: number,
		quantity: number
	): Promise<CommerceOrderItem> {
		const urlSearchParams = new URLSearchParams();

		urlSearchParams.append(
			'commerceOrderItemId',
			String(commerceOrderItemId)
		);
		urlSearchParams.append(
			'cpMeasurementUnitId',
			String(cpMeasurementUnitId)
		);
		urlSearchParams.append('quantity', String(quantity));

		return this.apiHelpers.post(
			`${liferayConfig.environment.baseUrl}${this.basePath}/update-commerce-order-item`,
			{
				data: urlSearchParams.toString(),
				failOnStatusCode: true,
				headers: await this.apiHelpers.getJSONWebServicesHeaders(),
			}
		);
	}
}
