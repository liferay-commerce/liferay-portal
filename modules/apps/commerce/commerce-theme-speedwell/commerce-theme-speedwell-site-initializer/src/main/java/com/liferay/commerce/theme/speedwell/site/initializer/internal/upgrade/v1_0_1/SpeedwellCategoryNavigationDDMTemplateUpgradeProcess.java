/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.theme.speedwell.site.initializer.internal.upgrade.v1_0_1;

import com.liferay.portal.kernel.dao.jdbc.AutoBatchPreparedStatementUtil;
import com.liferay.portal.kernel.upgrade.UpgradeProcess;
import com.liferay.portal.kernel.util.StringUtil;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * @author Federico Toldo
 */
public class SpeedwellCategoryNavigationDDMTemplateUpgradeProcess
	extends UpgradeProcess {

	@Override
	protected void doUpgrade() throws Exception {
		_upgradeDDMTemplate();
		_upgradeDDMTemplateVersion();
	}

	private void _upgradeDDMTemplate() throws Exception {
		try (PreparedStatement preparedStatement1 = connection.prepareStatement(
				"select ctCollectionId, templateId, script from DDMTemplate " +
					"where templateKey = ?");
			PreparedStatement preparedStatement2 =
				AutoBatchPreparedStatementUtil.concurrentAutoBatch(
					connection,
					"update DDMTemplate set script = ? where ctCollectionId " +
						"= ? and templateId = ?")) {

			preparedStatement1.setString(1, _TEMPLATE_KEY);

			try (ResultSet resultSet = preparedStatement1.executeQuery()) {
				while (resultSet.next()) {
					String script = resultSet.getString("script");

					String newScript = _replaceScript(script);

					if (newScript.equals(script)) {
						continue;
					}

					preparedStatement2.setString(1, newScript);
					preparedStatement2.setLong(
						2, resultSet.getLong("ctCollectionId"));
					preparedStatement2.setLong(
						3, resultSet.getLong("templateId"));

					preparedStatement2.addBatch();
				}

				preparedStatement2.executeBatch();
			}
		}
	}

	private void _upgradeDDMTemplateVersion() throws Exception {
		try (PreparedStatement preparedStatement1 = connection.prepareStatement(
				"select ctCollectionId, templateVersionId, script from " +
					"DDMTemplateVersion where templateId in (select " +
						"templateId from DDMTemplate where templateKey = ?)");
			PreparedStatement preparedStatement2 =
				AutoBatchPreparedStatementUtil.concurrentAutoBatch(
					connection,
					"update DDMTemplateVersion set script = ? where " +
						"ctCollectionId = ? and templateVersionId = ?")) {

			preparedStatement1.setString(1, _TEMPLATE_KEY);

			try (ResultSet resultSet = preparedStatement1.executeQuery()) {
				while (resultSet.next()) {
					String script = resultSet.getString("script");

					String newScript = _replaceScript(script);

					if (newScript.equals(script)) {
						continue;
					}

					preparedStatement2.setString(1, newScript);
					preparedStatement2.setLong(
						2, resultSet.getLong("ctCollectionId"));
					preparedStatement2.setLong(
						3, resultSet.getLong("templateVersionId"));

					preparedStatement2.addBatch();
				}

				preparedStatement2.executeBatch();
			}
		}
	}

	private String _replaceScript(String script) {
		return StringUtil.replace(
			script,
			new String[] {
				"\">${categoryName}</h3>", "\">${subcategoryName}</a>"
			},
			new String[] {
				"\">${htmlUtil.escape(categoryName)}</h3>",
				"\">${htmlUtil.escape(subcategoryName)}</a>"
			});
	}

	private static final String _TEMPLATE_KEY = "SPEEDWELL-CATEGORY-NAVIGATION";

}
