/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.content.web.internal.info.item.renderer.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.product.constants.CPWebKeys;
import com.liferay.commerce.product.content.constants.CPContentWebKeys;
import com.liferay.commerce.product.content.helper.CPContentHelper;
import com.liferay.commerce.product.content.info.item.renderer.CPContentInfoItemRenderer;
import com.liferay.commerce.product.content.info.item.renderer.CPContentInfoItemRendererRegistry;
import com.liferay.commerce.product.helper.CPDefinitionHelper;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.product.type.simple.constants.SimpleCPTypeConstants;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.layout.test.util.ContentLayoutTestUtil;
import com.liferay.layout.test.util.LayoutTestUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.servlet.HttpMethods;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import org.frutilla.FrutillaRule;

import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * @author Federico Toldo
 */
@RunWith(Arquillian.class)
public class SimpleCPContentInfoItemRendererTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Before
	public void setUp() throws Exception {
		CommerceCurrency commerceCurrency =
			CommerceCurrencyTestUtil.addCommerceCurrency(
				TestPropsValues.getCompanyId());

		_commerceCatalog = CommerceTestUtil.addCommerceCatalog(
			TestPropsValues.getCompanyId(), TestPropsValues.getGroupId(),
			TestPropsValues.getUserId(), commerceCurrency.getCode());

		_cpDefinition = CPTestUtil.addCPDefinitionFromCatalog(
			_commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, true,
			true);

		_group = GroupTestUtil.addGroup();

		CommerceTestUtil.addCommerceChannel(
			_group.getGroupId(), commerceCurrency.getCode());

		_layout = LayoutTestUtil.addTypeContentLayout(_group);
	}

	@Test
	public void testRenderWithCDNImage() throws Exception {
		frutillaRule.scenario(
			"Render the product card"
		).given(
			"A product whose first image is a CDN image with a URL that " +
				"contains a double quote"
		).when(
			"The product card is rendered"
		).then(
			"The URL is escaped in the src attribute of the image"
		);

		String cdnURL = CPTestUtil.getCDNURLWithDoubleQuote();

		CPTestUtil.addCDNCPAttachmentFileEntry(
			cdnURL, _cpDefinition.getCPDefinitionId(),
			_commerceCatalog.getGroupId(), TestPropsValues.getUserId());

		String content = _render(_cpDefinition);

		CPTestUtil.assertImageSourceEscaped(content, cdnURL);
	}

	@Rule
	public final FrutillaRule frutillaRule = new FrutillaRule();

	private String _render(CPDefinition cpDefinition) throws Exception {
		MockHttpServletRequest mockHttpServletRequest =
			ContentLayoutTestUtil.getMockHttpServletRequest(
				_companyLocalService.getCompany(TestPropsValues.getCompanyId()),
				_group, _layout);

		mockHttpServletRequest.setAttribute(
			CPContentWebKeys.CP_CONTENT_HELPER, _cpContentHelper);
		mockHttpServletRequest.setAttribute(
			CPWebKeys.CP_CATALOG_ENTRY,
			_cpDefinitionHelper.getCPCatalogEntry(
				0, _group.getGroupId(), cpDefinition.getCPDefinitionId(),
				LocaleUtil.US, false));

		mockHttpServletRequest.setAttribute(
			"liferay-commerce:product-card:showAddToCartButton", Boolean.FALSE);
		mockHttpServletRequest.setAttribute(
			"liferay-commerce:product-card:showAddToWishListButton",
			Boolean.FALSE);
		mockHttpServletRequest.setAttribute(
			"liferay-commerce:product-card:showAvailabilityLabel",
			Boolean.FALSE);
		mockHttpServletRequest.setAttribute(
			"liferay-commerce:product-card:showCompareCheckbox", Boolean.FALSE);
		mockHttpServletRequest.setAttribute(
			"liferay-commerce:product-card:showDiscontinuedLabel",
			Boolean.FALSE);
		mockHttpServletRequest.setAttribute(
			"liferay-commerce:product-card:showImage", Boolean.TRUE);
		mockHttpServletRequest.setAttribute(
			"liferay-commerce:product-card:showName", Boolean.FALSE);
		mockHttpServletRequest.setAttribute(
			"liferay-commerce:product-card:showPrice", Boolean.FALSE);
		mockHttpServletRequest.setAttribute(
			"liferay-commerce:product-card:showSku", Boolean.FALSE);
		mockHttpServletRequest.setMethod(HttpMethods.GET);

		MockHttpServletResponse mockHttpServletResponse =
			new MockHttpServletResponse();

		CPContentInfoItemRenderer cpContentInfoItemRenderer =
			_cpContentInfoItemRendererRegistry.getCPContentInfoItemRenderer(
				SimpleCPTypeConstants.NAME);

		cpContentInfoItemRenderer.render(
			mockHttpServletRequest, mockHttpServletResponse);

		return mockHttpServletResponse.getContentAsString();
	}

	private CommerceCatalog _commerceCatalog;

	@Inject
	private CompanyLocalService _companyLocalService;

	@Inject
	private CPContentHelper _cpContentHelper;

	@Inject
	private CPContentInfoItemRendererRegistry
		_cpContentInfoItemRendererRegistry;

	private CPDefinition _cpDefinition;

	@Inject
	private CPDefinitionHelper _cpDefinitionHelper;

	private Group _group;
	private Layout _layout;

}