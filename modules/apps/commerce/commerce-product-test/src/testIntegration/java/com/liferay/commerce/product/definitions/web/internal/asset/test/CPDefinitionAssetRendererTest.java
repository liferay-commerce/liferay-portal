/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.asset.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.asset.kernel.AssetRendererFactoryRegistryUtil;
import com.liferay.asset.kernel.model.AssetRenderer;
import com.liferay.asset.kernel.model.AssetRendererFactory;
import com.liferay.commerce.constants.CommerceWebKeys;
import com.liferay.commerce.context.CommerceContextFactory;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.product.type.simple.constants.SimpleCPTypeConstants;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.layout.test.util.ContentLayoutTestUtil;
import com.liferay.layout.test.util.LayoutTestUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.servlet.HttpMethods;
import com.liferay.portal.kernel.servlet.ServletContextPool;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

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
public class CPDefinitionAssetRendererTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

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

		_commerceChannel = CommerceTestUtil.addCommerceChannel(
			_group.getGroupId(), commerceCurrency.getCode());

		_layout = LayoutTestUtil.addTypeContentLayout(_group);
	}

	@Test
	public void testIncludeFullContentWithCDNImage() throws Exception {
		frutillaRule.scenario(
			"Render the full content of a product"
		).given(
			"A product whose default image is a CDN image with a URL that " +
				"contains a double quote"
		).when(
			"The full content of the product is rendered"
		).then(
			"The URL is escaped in the src attribute of the image"
		);

		String cdnURL = CPTestUtil.getCDNURLWithDoubleQuote();

		CPTestUtil.addCDNCPAttachmentFileEntry(
			cdnURL, _cpDefinition.getCPDefinitionId(),
			_commerceCatalog.getGroupId(), TestPropsValues.getUserId());

		String content = _include(_cpDefinition);

		CPTestUtil.assertImageSourceEscaped(content, cdnURL);
	}

	@Rule
	public final FrutillaRule frutillaRule = new FrutillaRule();

	private String _include(CPDefinition cpDefinition) throws Exception {
		MockHttpServletRequest mockHttpServletRequest =
			ContentLayoutTestUtil.getMockHttpServletRequest(
				_companyLocalService.getCompany(TestPropsValues.getCompanyId()),
				_group, _layout);

		mockHttpServletRequest.setAttribute(
			CommerceWebKeys.COMMERCE_CONTEXT,
			_commerceContextFactory.create(
				0, _commerceChannel.getGroupId(), null, 0,
				TestPropsValues.getCompanyId()));
		mockHttpServletRequest.setAttribute(
			WebKeys.CTX,
			ServletContextPool.get(_portal.getServletContextName()));
		mockHttpServletRequest.setAttribute(
			WebKeys.CURRENT_URL, StringPool.SLASH);
		mockHttpServletRequest.setMethod(HttpMethods.GET);

		MockHttpServletResponse mockHttpServletResponse =
			new MockHttpServletResponse();

		AssetRendererFactory<?> assetRendererFactory =
			AssetRendererFactoryRegistryUtil.getAssetRendererFactoryByClassName(
				CPDefinition.class.getName());

		AssetRenderer<?> assetRenderer = assetRendererFactory.getAssetRenderer(
			cpDefinition.getCPDefinitionId());

		assetRenderer.include(
			mockHttpServletRequest, mockHttpServletResponse,
			AssetRenderer.TEMPLATE_FULL_CONTENT);

		return mockHttpServletResponse.getContentAsString();
	}

	private CommerceCatalog _commerceCatalog;
	private CommerceChannel _commerceChannel;

	@Inject
	private CommerceContextFactory _commerceContextFactory;

	@Inject
	private CompanyLocalService _companyLocalService;

	private CPDefinition _cpDefinition;
	private Group _group;
	private Layout _layout;

	@Inject
	private Portal _portal;

}