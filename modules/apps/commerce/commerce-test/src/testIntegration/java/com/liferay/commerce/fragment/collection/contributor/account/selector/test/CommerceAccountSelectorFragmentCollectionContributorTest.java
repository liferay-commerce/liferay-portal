/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.fragment.collection.contributor.account.selector.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.fragment.constants.FragmentEntryLinkConstants;
import com.liferay.fragment.contributor.FragmentCollectionContributorRegistry;
import com.liferay.fragment.entry.processor.constants.FragmentEntryProcessorConstants;
import com.liferay.fragment.model.FragmentEntry;
import com.liferay.fragment.model.FragmentEntryLink;
import com.liferay.fragment.processor.DefaultFragmentEntryProcessorContext;
import com.liferay.fragment.processor.FragmentEntryProcessorRegistry;
import com.liferay.fragment.service.FragmentEntryLinkLocalService;
import com.liferay.layout.test.util.ContentLayoutTestUtil;
import com.liferay.layout.test.util.LayoutTestUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.HtmlUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import org.junit.Assert;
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
public class CommerceAccountSelectorFragmentCollectionContributorTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Before
	public void setUp() throws Exception {
		_group = GroupTestUtil.addGroup();
	}

	@Test
	public void testProcessFragmentEntryLinkHTML() throws Exception {

		// Account selector fragment

		String html = _processFragmentEntryLinkHTML(
			"COMMERCE_ACCOUNT_SELECTOR_FRAGMENTS-account-selector-fragment",
			JSONUtil.put("defaultPanelKey", _VALUE));

		Assert.assertTrue(
			html.contains(
				"data-active-panel-key=\"" + HtmlUtil.escapeAttribute(_VALUE) +
					"\""));
		Assert.assertFalse(html.contains(_VALUE));

		// Account selector panel

		html = _processFragmentEntryLinkHTML(
			"COMMERCE_ACCOUNT_SELECTOR_FRAGMENTS-account-selector-panel",
			JSONUtil.put(
				"key", _VALUE
			).put(
				"title", _VALUE
			));

		Assert.assertTrue(
			html.contains(
				"data-panel-key=\"" + HtmlUtil.escapeAttribute(_VALUE) + "\""));
		Assert.assertTrue(
			html.contains(
				"data-panel-title=\"" + HtmlUtil.escapeAttribute(_VALUE) +
					"\""));
		Assert.assertFalse(html.contains(_VALUE));
	}

	private String _processFragmentEntryLinkHTML(
			String fragmentEntryKey, JSONObject jsonObject)
		throws Exception {

		FragmentEntry fragmentEntry =
			_fragmentCollectionContributorRegistry.getFragmentEntry(
				fragmentEntryKey);

		FragmentEntryLink fragmentEntryLink =
			_fragmentEntryLinkLocalService.createFragmentEntryLink(0);

		fragmentEntryLink.setGroupId(_group.getGroupId());
		fragmentEntryLink.setHtml(fragmentEntry.getHtml());
		fragmentEntryLink.setConfiguration(fragmentEntry.getConfiguration());
		fragmentEntryLink.setEditableValues(
			JSONUtil.put(
				FragmentEntryProcessorConstants.
					KEY_FREEMARKER_FRAGMENT_ENTRY_PROCESSOR,
				jsonObject
			).toString());

		MockHttpServletRequest mockHttpServletRequest =
			ContentLayoutTestUtil.getMockHttpServletRequest(
				_companyLocalService.getCompany(_group.getCompanyId()), _group,
				LayoutTestUtil.addTypeContentLayout(_group));

		ThemeDisplay themeDisplay =
			(ThemeDisplay)mockHttpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		themeDisplay.setRequest(mockHttpServletRequest);
		themeDisplay.setSignedIn(true);

		return _fragmentEntryProcessorRegistry.processFragmentEntryLinkHTML(
			fragmentEntryLink,
			new DefaultFragmentEntryProcessorContext(
				_group.getCompanyId(), mockHttpServletRequest,
				new MockHttpServletResponse(), LocaleUtil.getDefault(),
				FragmentEntryLinkConstants.VIEW, _group.getGroupId()));
	}

	private static final String _VALUE = "\"><b id=\"value\">";

	@Inject
	private CompanyLocalService _companyLocalService;

	@Inject
	private FragmentCollectionContributorRegistry
		_fragmentCollectionContributorRegistry;

	@Inject
	private FragmentEntryLinkLocalService _fragmentEntryLinkLocalService;

	@Inject
	private FragmentEntryProcessorRegistry _fragmentEntryProcessorRegistry;

	private Group _group;

}