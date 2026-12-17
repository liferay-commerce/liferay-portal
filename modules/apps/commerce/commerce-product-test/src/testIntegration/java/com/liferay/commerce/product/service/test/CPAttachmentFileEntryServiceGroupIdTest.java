/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.product.constants.CPActionKeys;
import com.liferay.commerce.product.constants.CPAttachmentFileEntryConstants;
import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.model.CPAttachmentFileEntry;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CPAttachmentFileEntryLocalService;
import com.liferay.commerce.product.service.CPAttachmentFileEntryService;
import com.liferay.commerce.product.service.CommerceCatalogLocalService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.document.library.kernel.model.DLFolderConstants;
import com.liferay.document.library.kernel.service.DLAppLocalService;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.service.ClassNameLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Federico Toldo
 */
@RunWith(Arquillian.class)
public class CPAttachmentFileEntryServiceGroupIdTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Test
	public void testAddCPAttachmentFileEntryWithDifferentGroupId()
		throws Exception {

		RoleTestUtil.addResourcePermission(
			"User", CPConstants.RESOURCE_NAME_PRODUCT,
			ResourceConstants.SCOPE_COMPANY,
			String.valueOf(TestPropsValues.getCompanyId()),
			CPActionKeys.MANAGE_COMMERCE_PRODUCT_ATTACHMENTS);

		User user = UserTestUtil.addUser();

		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext(
				TestPropsValues.getCompanyId(), TestPropsValues.getGroupId(),
				user.getUserId());

		CommerceCatalog commerceCatalog =
			_commerceCatalogLocalService.addCommerceCatalog(
				null, RandomTestUtil.randomString(),
				RandomTestUtil.randomString(),
				LocaleUtil.US.getDisplayLanguage(), serviceContext);

		CPDefinition cpDefinition = CPTestUtil.addCPDefinition(
			commerceCatalog.getGroupId(), "simple", true, false);

		ServiceContext fileEntryServiceContext =
			ServiceContextTestUtil.getServiceContext(
				TestPropsValues.getGroupId(), TestPropsValues.getUserId());

		FileEntry fileEntry = _dlAppLocalService.addFileEntry(
			RandomTestUtil.randomString(), TestPropsValues.getUserId(),
			TestPropsValues.getGroupId(),
			DLFolderConstants.DEFAULT_PARENT_FOLDER_ID,
			RandomTestUtil.randomString(), RandomTestUtil.randomString(), null,
			null, null, RandomTestUtil.nextDate(), fileEntryServiceContext);

		UserTestUtil.setUser(user);

		try {
			_cpAttachmentFileEntryService.addCPAttachmentFileEntry(
				TestPropsValues.getGroupId(),
				_classNameLocalService.getClassNameId(CPDefinition.class),
				cpDefinition.getCPDefinitionId(), fileEntry.getFileEntryId(),
				false, null, 1, 1, 2026, 0, 0, 0, 0, 0, 0, 0, true, false,
				RandomTestUtil.randomLocaleStringMap(), null, 0,
				CPAttachmentFileEntryConstants.TYPE_OTHER, serviceContext);

			Assert.fail();
		}
		catch (PrincipalException principalException) {
			Assert.assertNotNull(principalException);
		}
	}

	@Test
	public void testDeleteCPAttachmentFileEntryDeletesFileEntryOfSameUser()
		throws Exception {

		FileEntry fileEntry = _addFileEntry(TestPropsValues.getUserId());

		CPAttachmentFileEntry cpAttachmentFileEntry = _addCPAttachmentFileEntry(
			TestPropsValues.getUserId(), fileEntry.getFileEntryId());

		_cpAttachmentFileEntryLocalService.deleteCPAttachmentFileEntry(
			cpAttachmentFileEntry);

		Assert.assertNull(
			_dlAppLocalService.fetchFileEntry(fileEntry.getFileEntryId()));
	}

	@Test
	public void testDeleteCPAttachmentFileEntryKeepsFileEntryOfOtherUser()
		throws Exception {

		User user = UserTestUtil.addUser();

		FileEntry fileEntry = _addFileEntry(TestPropsValues.getUserId());

		CPAttachmentFileEntry cpAttachmentFileEntry = _addCPAttachmentFileEntry(
			user.getUserId(), fileEntry.getFileEntryId());

		_cpAttachmentFileEntryLocalService.deleteCPAttachmentFileEntry(
			cpAttachmentFileEntry);

		Assert.assertNotNull(
			_dlAppLocalService.fetchFileEntry(fileEntry.getFileEntryId()));
	}

	private CPAttachmentFileEntry _addCPAttachmentFileEntry(
			long userId, long fileEntryId)
		throws Exception {

		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext(
				TestPropsValues.getCompanyId(), TestPropsValues.getGroupId(),
				userId);

		CommerceCatalog commerceCatalog =
			_commerceCatalogLocalService.addCommerceCatalog(
				null, RandomTestUtil.randomString(),
				RandomTestUtil.randomString(),
				LocaleUtil.US.getDisplayLanguage(), serviceContext);

		CPDefinition cpDefinition = CPTestUtil.addCPDefinition(
			commerceCatalog.getGroupId(), "simple", true, false);

		return _cpAttachmentFileEntryLocalService.addCPAttachmentFileEntry(
			null, userId, TestPropsValues.getGroupId(),
			_classNameLocalService.getClassNameId(CPDefinition.class),
			cpDefinition.getCPDefinitionId(), fileEntryId, false, null, 1, 1,
			2026, 0, 0, 0, 0, 0, 0, 0, true, false,
			RandomTestUtil.randomLocaleStringMap(), null, 0,
			CPAttachmentFileEntryConstants.TYPE_OTHER, serviceContext);
	}

	private FileEntry _addFileEntry(long userId) throws Exception {
		return _dlAppLocalService.addFileEntry(
			RandomTestUtil.randomString(), userId, TestPropsValues.getGroupId(),
			DLFolderConstants.DEFAULT_PARENT_FOLDER_ID,
			RandomTestUtil.randomString(), RandomTestUtil.randomString(), null,
			null, null, RandomTestUtil.nextDate(),
			ServiceContextTestUtil.getServiceContext(
				TestPropsValues.getGroupId(), userId));
	}

	@Inject
	private ClassNameLocalService _classNameLocalService;

	@Inject
	private CommerceCatalogLocalService _commerceCatalogLocalService;

	@Inject
	private CPAttachmentFileEntryLocalService
		_cpAttachmentFileEntryLocalService;

	@Inject
	private CPAttachmentFileEntryService _cpAttachmentFileEntryService;

	@Inject
	private DLAppLocalService _dlAppLocalService;

}