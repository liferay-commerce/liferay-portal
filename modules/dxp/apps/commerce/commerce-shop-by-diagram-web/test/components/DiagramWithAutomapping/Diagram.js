/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import Diagram from '../../../src/main/resources/META-INF/resources/js/DiagramWithAutomapping/Diagram';

import '@testing-library/jest-dom';
import {act, fireEvent, render, waitFor} from '@testing-library/react';
import fetchMock from 'fetch-mock';
import React from 'react';

import {
	adminMappedProducts,
	defaultDiagramProps,
	frontStoreMappedProducts,
	mockCommonEndpoints,
} from '../../utilities';

import '../../static-env-utils';

const svgContent = `
    <svg>
        <g class="sequences">
            <text>first</text>
            <text>second</text>
            <text>third</text>
            <text>fourth</text>
        </g>
    </svg>
`;

const svgContentWithUnsupportedMarkup = `
    <svg xmlns="http://www.w3.org/2000/svg">
        <rect onclick="handle()" width="10" />
        <rect onclick='handle()' width="10" />
        <rect onclick=handle() width="10" />
        <rect
            ONMOUSEOVER='handle()' width="10" />
        <animate attributeName='x' dur='1s' onbegin='handle()' />
        <a href="javascript:handle()"><circle r="1" /></a>
        <a xlink:href='javascript:handle()'><circle r="1" /></a>
        <foreignObject><div>unsupported</div></foreignObject>
        <defs><circle id="shape" r="1" /></defs>
        <use href="#shape" />
        <use href="javascript:handle()" />
        <script>handle();</script>
        <g class="sequences">
            <text>first</text>
            <text>second</text>
        </g>
        <g id="Livello_Testi">
            <text>third</text>
        </g>
        <g id="MTEXT_1">
            <text>fourth</text>
        </g>
    </svg>
`;

describe('Diagram', () => {
	let imageContent;

	beforeEach(() => {
		imageContent = svgContent;

		fetchMock.mockGlobal();

		mockCommonEndpoints();

		fetchMock.route(defaultDiagramProps.imageURL, () => {
			return {
				body: imageContent,
				headers: new Headers({'Content-Type': 'text/html'}),
			};
		});
	});

	afterEach(() => {
		fetchMock.hardReset();
	});

	describe('SVG Renderer Admin', () => {
		let diagram;
		let pinsNodes;

		beforeEach(async () => {
			window.Liferay.ThemeDisplay = {
				...window.Liferay.ThemeDisplay,
				getPathContext: () => '',
			};

			await act(async () => {
				diagram = await render(
					<Diagram {...defaultDiagramProps} isAdmin={true} />
				);
			});

			await waitFor(async () =>
				diagram.container.querySelector('.sequences')
			);

			pinsNodes = diagram.container.querySelectorAll(
				defaultDiagramProps.pinsCSSSelectors
			);
		});

		afterEach(() => {
			diagram?.unmount();
		});

		it('must render a Diagram', () => {
			expect(diagram.container).toBeInTheDocument();
		});

		it('must not show a pin size button when on admin', () => {
			expect(diagram.container).not.toHaveTextContent('pin-size');
		});

		it('must render a SVG image within a component', () => {
			const svg = diagram.container.querySelector('svg .sequences');

			expect(svg).toBeInTheDocument();
		});

		it('must show the pins', () => {
			expect(pinsNodes.length).toBeGreaterThan(0);
		});

		it('must show a tooltip when a pin is clicked', () => {
			fireEvent.click(pinsNodes[0]);

			const tooltip = document.querySelector('.diagram-tooltip');

			expect(tooltip).toBeInTheDocument();
		});

		it('must handle linked skus', () => {
			const skuNode = pinsNodes[0];
			const skuMappedProduct = adminMappedProducts[0];

			fireEvent.click(skuNode);

			const tooltip = document.querySelector('.diagram-admin-tooltip');

			expect(tooltip).toBeInTheDocument();

			const sequenceInput = document.getElementById('sequenceInput');
			const typeInput = document.getElementById('typeInput');
			const quantityInput = document.getElementById('quantityInput');

			expect(sequenceInput.value).toBe(skuNode.textContent);

			expect(typeInput.value).toBe(skuMappedProduct.type);

			expect(Number(quantityInput.value)).toBe(
				Number(skuMappedProduct.quantity)
			);
		});

		it('must handle linked diagrams', () => {
			const diagramNode = pinsNodes[1];
			const skuMappedProduct = adminMappedProducts[1];

			fireEvent.click(diagramNode);

			const tooltip = document.querySelector('.diagram-admin-tooltip');

			expect(tooltip).toBeInTheDocument();

			const sequenceInput = document.getElementById('sequenceInput');
			const typeInput = document.getElementById('typeInput');
			const quantityInput = document.getElementById('quantityInput');

			expect(sequenceInput.value).toBe(diagramNode.textContent);

			expect(typeInput.value).toBe(skuMappedProduct.type);

			expect(quantityInput).not.toBeInTheDocument();
		});
	});

	describe('SVG Renderer with unsupported markup', () => {
		let diagram;

		beforeEach(async () => {
			imageContent = svgContentWithUnsupportedMarkup;

			await act(async () => {
				diagram = await render(
					<Diagram {...defaultDiagramProps} isAdmin={true} />
				);
			});

			await waitFor(async () =>
				diagram.container.querySelector('.sequences')
			);
		});

		afterEach(() => {
			diagram?.unmount();
		});

		it('must remove event handler attributes regardless of quoting and case', () => {
			const elements = diagram.container.querySelectorAll('svg, svg *');

			expect(elements.length).toBeGreaterThan(0);

			elements.forEach((element) => {
				Array.from(element.attributes).forEach((attribute) => {
					expect(attribute.name.toLowerCase()).not.toMatch(/^on/);
				});
			});
		});

		it('must remove unsupported elements and URLs', () => {
			const svg = diagram.container.querySelector('svg');

			expect(svg.querySelector('foreignObject, script')).toBeNull();

			const links = svg.querySelectorAll('a');

			expect(links.length).toBe(2);

			links.forEach((link) => {
				expect(link.getAttribute('href')).toBeNull();
				expect(link.getAttribute('xlink:href')).toBeNull();
			});

			expect(svg.innerHTML).not.toContain('handle()');
		});

		it('must keep the use elements that reference an internal shape', () => {
			const uses = diagram.container.querySelectorAll('.svg-wrapper use');

			expect(uses.length).toBe(2);
			expect(uses[0].getAttribute('href')).toBe('#shape');
			expect(uses[1].getAttribute('href')).toBeNull();
		});

		it('must keep the pins', () => {
			expect(
				diagram.container.querySelectorAll(
					defaultDiagramProps.pinsCSSSelectors
				).length
			).toBe(2);
			expect(
				diagram.container.querySelectorAll(
					'#Livello_Testi > text,[id*=MTEXT] > text'
				).length
			).toBe(2);
		});
	});

	describe('SVG Renderer Frontstore', () => {
		let diagram;

		beforeEach(async () => {
			await act(async () => {
				diagram = await render(
					<Diagram {...defaultDiagramProps} isAdmin={false} />
				);
			});

			await waitFor(async () =>
				diagram.container.querySelector('.sequences')
			);
		});

		afterEach(() => {
			diagram?.unmount();
		});

		it('must not show a pin size button when on the frontStore', async () => {
			expect(diagram.container).not.toHaveTextContent('pin-size');
		});

		it('must show the pins', async () => {
			const pinsNodes = diagram.container.querySelectorAll(
				defaultDiagramProps.pinsCSSSelectors
			);

			expect(pinsNodes.length).toBeGreaterThan(0);
		});

		it('must do nothing when an unmapped pin is clicked', () => {
			const unselectablePins = diagram.container.querySelectorAll(
				defaultDiagramProps.pinsCSSSelectors + `:not(.pin)`
			);

			unselectablePins.forEach((unselectablePin) => {
				fireEvent.click(unselectablePin);

				const tooltip = document.querySelector(
					'.diagram-storefront-tooltip'
				);

				expect(tooltip).not.toBeInTheDocument();
			});
		});

		it('must show consistent data within the tooltip', async () => {
			const pinNodes = diagram.container.querySelectorAll('.pin');

			expect(pinNodes.length).toBe(3);

			fireEvent.click(pinNodes[0]);

			const tooltip = document.querySelector(
				'.diagram-storefront-tooltip'
			);

			const image = tooltip.querySelector('.sticker-img');
			const link = tooltip.querySelector('a');
			const title = tooltip.querySelector('.component-subtitle');

			const productName =
				frontStoreMappedProducts[0].productName[
					Liferay.ThemeDisplay.getLanguageId()
				];

			expect(image.alt).toBe(productName);
			expect(image.src).toContain(frontStoreMappedProducts[0].thumbnail);
			expect(link.href).toContain(
				frontStoreMappedProducts[0].urls[
					Liferay.ThemeDisplay.getLanguageId()
				]
			);
			expect(title.textContent).toBe(productName);
		});
	});
});
