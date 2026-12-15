/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.theme.speedwell.site.initializer.internal.upgrade.v1_0_1.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.dynamic.data.mapping.model.DDMTemplate;
import com.liferay.dynamic.data.mapping.test.util.DDMTemplateTestUtil;
import com.liferay.portal.kernel.dao.jdbc.DataAccess;
import com.liferay.portal.kernel.service.ClassNameLocalService;
import com.liferay.portal.kernel.template.TemplateConstants;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.upgrade.UpgradeProcess;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.upgrade.registry.UpgradeStepRegistrator;
import com.liferay.portal.upgrade.test.util.UpgradeTestUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Federico Toldo
 */
@RunWith(Arquillian.class)
public class SpeedwellCategoryNavigationDDMTemplateUpgradeProcessTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Before
	public void setUp() throws Exception {
		_classNameId = _classNameLocalService.getClassNameId(
			"com.liferay.commerce.product.asset.categories.navigation.web." +
				"internal.portlet.CPAssetCategoriesNavigationPortlet");
		_resourceClassNameId = _classNameLocalService.getClassNameId(
			"com.liferay.portlet.display.template.PortletDisplayTemplate");
	}

	@Test
	public void testUpgrade() throws Exception {
		DDMTemplate customDDMTemplate = _addDDMTemplate(
			RandomTestUtil.randomString());
		DDMTemplate speedwellDDMTemplate = _addDDMTemplate(
			"SPEEDWELL-CATEGORY-NAVIGATION");

		UpgradeProcess upgradeProcess = UpgradeTestUtil.getUpgradeStep(
			_upgradeStepRegistrator,
			"com.liferay.commerce.theme.speedwell.site.initializer.internal." +
				"upgrade.v1_0_1." +
					"SpeedwellCategoryNavigationDDMTemplateUpgradeProcess");

		upgradeProcess.upgrade();

		String expectedScript = StringUtil.replace(
			_SCRIPT, new String[] {"${categoryName}", "${subcategoryName}"},
			new String[] {
				"${htmlUtil.escape(categoryName)}",
				"${htmlUtil.escape(subcategoryName)}"
			});

		Assert.assertEquals(
			expectedScript,
			_getScript(
				speedwellDDMTemplate,
				"select script from DDMTemplate where templateId = "));
		Assert.assertEquals(
			expectedScript,
			_getScript(
				speedwellDDMTemplate,
				"select script from DDMTemplateVersion where templateId = "));

		Assert.assertEquals(
			_SCRIPT,
			_getScript(
				customDDMTemplate,
				"select script from DDMTemplate where templateId = "));
	}

	private DDMTemplate _addDDMTemplate(String templateKey) throws Exception {
		return DDMTemplateTestUtil.addTemplate(
			TestPropsValues.getGroupId(), _classNameId, 0, _resourceClassNameId,
			templateKey, TemplateConstants.LANG_TYPE_FTL, _SCRIPT,
			LocaleUtil.getSiteDefault());
	}

	private String _getScript(DDMTemplate ddmTemplate, String sql)
		throws Exception {

		try (Connection connection = DataAccess.getConnection();

			PreparedStatement preparedStatement = connection.prepareStatement(
				sql + ddmTemplate.getTemplateId());

			ResultSet resultSet = preparedStatement.executeQuery()) {

			resultSet.next();

			return resultSet.getString("script");
		}
	}

	private static final String _SCRIPT =
		"<h3><a href=\"${categoryHref}\">${categoryName}</h3>" +
			"<a class=\"product-item\" href=\"${subcategoryHref}\">" +
				"${subcategoryName}</a>";

	private long _classNameId;

	@Inject
	private ClassNameLocalService _classNameLocalService;

	private long _resourceClassNameId;

	@Inject(
		filter = "component.name=com.liferay.commerce.theme.speedwell.site.initializer.internal.upgrade.registry.SpeedwellSiteInitializerUpgradeStepRegistrator"
	)
	private UpgradeStepRegistrator _upgradeStepRegistrator;

}