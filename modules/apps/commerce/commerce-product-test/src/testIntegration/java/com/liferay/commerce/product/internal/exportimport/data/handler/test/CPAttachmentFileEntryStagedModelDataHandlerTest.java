/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.internal.exportimport.data.handler.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.product.constants.CPAttachmentFileEntryConstants;
import com.liferay.commerce.product.model.CPAttachmentFileEntry;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CPAttachmentFileEntryLocalService;
import com.liferay.commerce.product.service.CommerceCatalogLocalService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.exportimport.kernel.lar.ExportImportPathUtil;
import com.liferay.exportimport.kernel.lar.PortletDataException;
import com.liferay.exportimport.kernel.lar.StagedModelDataHandlerUtil;
import com.liferay.exportimport.test.util.lar.BaseStagedModelDataHandlerTestCase;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.StagedModel;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.ClassNameLocalService;
import com.liferay.portal.kernel.service.CompanyLocalServiceUtil;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.CalendarFactoryUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.xml.Element;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.util.Calendar;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Federico Toldo
 */
@RunWith(Arquillian.class)
public class CPAttachmentFileEntryStagedModelDataHandlerTest
	extends BaseStagedModelDataHandlerTestCase {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Test
	public void testImportAttachmentOfProductOutsideCatalogPermissions()
		throws Exception {

		CPAttachmentFileEntry cpAttachmentFileEntry =
			(CPAttachmentFileEntry)addStagedModel(
				stagingGroup, addDependentStagedModelsMap(stagingGroup));

		initExport();

		Element cpAttachmentFileEntryElement =
			portletDataContext.getExportDataElement(cpAttachmentFileEntry);

		cpAttachmentFileEntryElement.addAttribute(
			"resource-class-name", cpAttachmentFileEntry.getClassName());

		portletDataContext.addClassedModel(
			cpAttachmentFileEntryElement,
			ExportImportPathUtil.getModelPath(cpAttachmentFileEntry),
			cpAttachmentFileEntry);

		_cpAttachmentFileEntryLocalService.deleteCPAttachmentFileEntry(
			cpAttachmentFileEntry.getCPAttachmentFileEntryId());

		User user = UserTestUtil.addUser(
			CompanyLocalServiceUtil.getCompanyById(liveGroup.getCompanyId()));

		PermissionChecker originalPermissionChecker =
			PermissionThreadLocal.getPermissionChecker();

		try (SafeCloseable safeCloseable = initImportWithSafeCloseable()) {
			StagedModel exportedStagedModel = readExportedStagedModel(
				cpAttachmentFileEntry);

			PermissionThreadLocal.setPermissionChecker(
				PermissionCheckerFactoryUtil.create(user));

			try {
				StagedModelDataHandlerUtil.importStagedModel(
					portletDataContext, exportedStagedModel);

				Assert.fail(
					"Importing an attachment of a product whose catalog the " +
						"importer cannot manage must be refused");
			}
			catch (PortletDataException portletDataException) {
				Assert.assertTrue(
					portletDataException.getCause() instanceof
						PrincipalException);
			}
			finally {
				PermissionThreadLocal.setPermissionChecker(
					originalPermissionChecker);
			}
		}

		Assert.assertNull(
			_cpAttachmentFileEntryLocalService.
				fetchCPAttachmentFileEntryByUuidAndGroupId(
					cpAttachmentFileEntry.getUuid(), liveGroup.getGroupId()));
	}

	@Override
	protected StagedModel addStagedModel(
			Group group,
			Map<String, List<StagedModel>> dependentStagedModelsMap)
		throws Exception {

		return _addCPAttachmentFileEntry(RandomTestUtil.randomString(), group);
	}

	@Override
	protected StagedModel addStagedModelWithExternalReferenceCode(
			Group group, String externalReferenceCode,
			Map<String, List<StagedModel>> dependentStagedModelsMap)
		throws Exception {

		return _addCPAttachmentFileEntry(externalReferenceCode, group);
	}

	@Override
	protected StagedModel getStagedModel(String uuid, Group group)
		throws PortalException {

		return _cpAttachmentFileEntryLocalService.
			getCPAttachmentFileEntryByUuidAndGroupId(uuid, group.getGroupId());
	}

	@Override
	protected Class<? extends StagedModel> getStagedModelClass() {
		return CPAttachmentFileEntry.class;
	}

	private CPAttachmentFileEntry _addCPAttachmentFileEntry(
			String externalReferenceCode, Group group)
		throws Exception {

		CommerceCatalog commerceCatalog =
			_commerceCatalogLocalService.addCommerceCatalog(
				null, RandomTestUtil.randomString(),
				RandomTestUtil.randomString(),
				LocaleUtil.US.getDisplayLanguage(),
				ServiceContextTestUtil.getServiceContext(group.getGroupId()));

		CPDefinition cpDefinition = CPTestUtil.addCPDefinition(
			commerceCatalog.getGroupId(), "simple", true, false);

		Calendar displayDateCalendar = CalendarFactoryUtil.getCalendar();

		Calendar expirationDateCalendar = CalendarFactoryUtil.getCalendar();

		expirationDateCalendar.add(Calendar.YEAR, 1);

		return _cpAttachmentFileEntryLocalService.addCPAttachmentFileEntry(
			externalReferenceCode, TestPropsValues.getUserId(),
			group.getGroupId(),
			_classNameLocalService.getClassNameId(CPDefinition.class),
			cpDefinition.getCPDefinitionId(), 0, true,
			"http://localhost/" + RandomTestUtil.randomString() + ".png",
			displayDateCalendar.get(Calendar.MONTH),
			displayDateCalendar.get(Calendar.DAY_OF_MONTH),
			displayDateCalendar.get(Calendar.YEAR),
			displayDateCalendar.get(Calendar.HOUR),
			displayDateCalendar.get(Calendar.MINUTE),
			expirationDateCalendar.get(Calendar.MONTH),
			expirationDateCalendar.get(Calendar.DAY_OF_MONTH),
			expirationDateCalendar.get(Calendar.YEAR),
			expirationDateCalendar.get(Calendar.HOUR),
			expirationDateCalendar.get(Calendar.MINUTE), false, true,
			RandomTestUtil.randomLocaleStringMap(), null,
			RandomTestUtil.nextDouble(),
			CPAttachmentFileEntryConstants.TYPE_OTHER,
			ServiceContextTestUtil.getServiceContext(group.getGroupId()));
	}

	@Inject
	private ClassNameLocalService _classNameLocalService;

	@Inject
	private CommerceCatalogLocalService _commerceCatalogLocalService;

	@Inject
	private CPAttachmentFileEntryLocalService
		_cpAttachmentFileEntryLocalService;

}