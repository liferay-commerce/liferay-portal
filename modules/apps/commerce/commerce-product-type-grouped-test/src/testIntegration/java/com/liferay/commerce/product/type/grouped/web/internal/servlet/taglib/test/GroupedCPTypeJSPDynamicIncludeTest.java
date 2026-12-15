/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.type.grouped.web.internal.servlet.taglib.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.constants.CommerceWebKeys;
import com.liferay.commerce.context.CommerceContextFactory;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.product.constants.CPWebKeys;
import com.liferay.commerce.product.content.constants.CPContentWebKeys;
import com.liferay.commerce.product.content.helper.CPContentHelper;
import com.liferay.commerce.product.helper.CPDefinitionHelper;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.product.type.grouped.constants.GroupedCPTypeConstants;
import com.liferay.commerce.product.type.grouped.test.util.GroupedCPTypeTestUtil;
import com.liferay.commerce.product.type.simple.constants.SimpleCPTypeConstants;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.layout.test.util.ContentLayoutTestUtil;
import com.liferay.layout.test.util.LayoutTestUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.servlet.HttpMethods;
import com.liferay.portal.kernel.servlet.taglib.DynamicInclude;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import jakarta.portlet.PortletRequest;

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
public class GroupedCPTypeJSPDynamicIncludeTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_commerceCurrency = CommerceCurrencyTestUtil.addCommerceCurrency(
			TestPropsValues.getCompanyId());

		_commerceCatalog = CommerceTestUtil.addCommerceCatalog(
			TestPropsValues.getCompanyId(), TestPropsValues.getGroupId(),
			TestPropsValues.getUserId(), _commerceCurrency.getCode());

		_group = GroupTestUtil.addGroup();

		_commerceChannel = CommerceTestUtil.addCommerceChannel(
			_group.getGroupId(), _commerceCurrency.getCode());

		_layout = LayoutTestUtil.addTypeContentLayout(_group);
	}

	@Test
	public void testIncludeWithCDNImage() throws Exception {
		frutillaRule.scenario(
			"Render the grouped products of a grouped product"
		).given(
			"A grouped product whose child product has a CDN image with a " +
				"URL that contains a double quote"
		).when(
			"The grouped product type is included in the product page"
		).then(
			"The URL is escaped in the src attribute of the image"
		);

		CPDefinition cpDefinition = CPTestUtil.addCPDefinitionFromCatalog(
			_commerceCatalog.getGroupId(), GroupedCPTypeConstants.NAME, true,
			true);

		CPDefinition entryCPDefinition = CPTestUtil.addCPDefinitionFromCatalog(
			_commerceCatalog.getGroupId(), SimpleCPTypeConstants.NAME, true,
			true);

		GroupedCPTypeTestUtil.addCPDefinitionGroupedEntry(
			_commerceCatalog.getGroupId(), cpDefinition.getCPDefinitionId(),
			entryCPDefinition.getCPDefinitionId());

		String cdnURL = CPTestUtil.getCDNURLWithDoubleQuote();

		CPTestUtil.addCDNCPAttachmentFileEntry(
			cdnURL, entryCPDefinition.getCPDefinitionId(),
			_commerceCatalog.getGroupId(), TestPropsValues.getUserId());

		String content = _include(cpDefinition);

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
			CPContentWebKeys.CP_CONTENT_HELPER, _cpContentHelper);
		mockHttpServletRequest.setAttribute(
			CPWebKeys.CP_CATALOG_ENTRY,
			_cpDefinitionHelper.getCPCatalogEntry(
				0, _group.getGroupId(), cpDefinition.getCPDefinitionId(),
				LocaleUtil.US, false));
		mockHttpServletRequest.setAttribute(
			PortletRequest.LIFECYCLE_PHASE, PortletRequest.RENDER_PHASE);
		mockHttpServletRequest.setMethod(HttpMethods.GET);

		MockHttpServletResponse mockHttpServletResponse =
			new MockHttpServletResponse();

		_dynamicInclude.include(
			mockHttpServletRequest, mockHttpServletResponse,
			"com.liferay.commerce.product.type.grouped.web#" +
				"/grouped_product_type.jsp#");

		return mockHttpServletResponse.getContentAsString();
	}

	private CommerceCatalog _commerceCatalog;
	private CommerceChannel _commerceChannel;

	@Inject
	private CommerceContextFactory _commerceContextFactory;

	private CommerceCurrency _commerceCurrency;

	@Inject
	private CompanyLocalService _companyLocalService;

	@Inject
	private CPContentHelper _cpContentHelper;

	@Inject
	private CPDefinitionHelper _cpDefinitionHelper;

	@Inject(
		filter = "component.name=com.liferay.commerce.product.type.grouped.web.internal.servlet.taglib.GroupedCPTypeJSPDynamicInclude"
	)
	private DynamicInclude _dynamicInclude;

	private Group _group;
	private Layout _layout;

}