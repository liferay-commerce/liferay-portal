/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.asset.kernel.model.AssetCategory;
import com.liferay.asset.kernel.model.AssetVocabulary;
import com.liferay.asset.kernel.service.AssetCategoryLocalService;
import com.liferay.asset.kernel.service.AssetVocabularyLocalService;
import com.liferay.commerce.product.constants.CPActionKeys;
import com.liferay.commerce.product.constants.CPAttachmentFileEntryConstants;
import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.exception.NoSuchCPDefinitionException;
import com.liferay.commerce.product.model.CPAttachmentFileEntry;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CPAttachmentFileEntryLocalService;
import com.liferay.commerce.product.service.CPAttachmentFileEntryService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.document.library.kernel.model.DLFileEntry;
import com.liferay.document.library.kernel.model.DLFolderConstants;
import com.liferay.document.library.kernel.service.DLAppLocalService;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.ClassNameLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.AssertUtils;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.ContentTypes;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.util.Calendar;

import org.frutilla.FrutillaRule;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Michele Vigilante
 */
@RunWith(Arquillian.class)
public class CPAttachmentFileEntryServiceTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_cpDefinition = CPTestUtil.addCPDefinition(
			TestPropsValues.getGroupId(), true, true,
			WorkflowConstants.ACTION_SAVE_DRAFT);

		String companyId = String.valueOf(TestPropsValues.getCompanyId());

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		RoleTestUtil.addResourcePermission(
			role, CPConstants.RESOURCE_NAME_PRODUCT,
			ResourceConstants.SCOPE_COMPANY, companyId,
			CPActionKeys.MANAGE_COMMERCE_PRODUCT_ATTACHMENTS);
		RoleTestUtil.addResourcePermission(
			role, CommerceCatalog.class.getName(),
			ResourceConstants.SCOPE_COMPANY, companyId, ActionKeys.UPDATE);

		_user = UserTestUtil.addUser();

		_roleLocalService.addUserRole(_user.getUserId(), role);
	}

	@Test
	@TestInfo({"LPD-119906", "LPD-119952"})
	public void testAddCPAttachmentFileEntry() throws Exception {
		frutillaRule.scenario(
			"Add a product attachment"
		).given(
			"A user who can manage the attachments of a product"
		).when(
			"The user adds an attachment"
		).then(
			"The attachment must belong to a product or a category the user " +
				"can update"
		).and(
			"The attachment must belong to the group of its product"
		).and(
			"The user must be able to view the file of the attachment"
		);

		FileEntry fileEntry1 = _addFileEntry(true);

		long userClassNameId = _classNameLocalService.getClassNameId(
			User.class);

		AssertUtils.assertFailure(
			PrincipalException.class,
			"Class name ID " + userClassNameId + " is not supported",
			() -> _addCPAttachmentFileEntry(
				userClassNameId, _user.getUserId(), fileEntry1.getFileEntryId(),
				_cpDefinition.getGroupId()));

		AssetVocabulary assetVocabulary =
			_assetVocabularyLocalService.addVocabulary(
				TestPropsValues.getUserId(), TestPropsValues.getGroupId(),
				RandomTestUtil.randomString(),
				RandomTestUtil.randomLocaleStringMap(), null, null,
				ServiceContextTestUtil.getServiceContext(
					TestPropsValues.getGroupId()));

		AssetCategory assetCategory = _assetCategoryLocalService.addCategory(
			TestPropsValues.getUserId(), TestPropsValues.getGroupId(),
			RandomTestUtil.randomString(), assetVocabulary.getVocabularyId(),
			ServiceContextTestUtil.getServiceContext(
				TestPropsValues.getGroupId()));

		AssertUtils.assertFailure(
			PrincipalException.MustHavePermission.class,
			StringBundler.concat(
				"User ", _user.getUserId(), " must have UPDATE permission for ",
				AssetCategory.class.getName(), StringPool.SPACE,
				assetCategory.getCategoryId()),
			() -> _addCPAttachmentFileEntry(
				_classNameLocalService.getClassNameId(AssetCategory.class),
				assetCategory.getCategoryId(), fileEntry1.getFileEntryId(),
				assetCategory.getGroupId()));

		long cpDefinitionClassNameId = _classNameLocalService.getClassNameId(
			CPDefinition.class);

		AssertUtils.assertFailure(
			NoSuchCPDefinitionException.class,
			StringBundler.concat(
				"No commerce product definition exists with the primary key ",
				_cpDefinition.getCPDefinitionId(), " and group ID ",
				TestPropsValues.getGroupId()),
			() -> _addCPAttachmentFileEntry(
				cpDefinitionClassNameId, _cpDefinition.getCPDefinitionId(),
				fileEntry1.getFileEntryId(), TestPropsValues.getGroupId()));
		AssertUtils.assertFailure(
			NoSuchCPDefinitionException.class,
			StringBundler.concat(
				"No commerce product definition exists with the primary key ",
				_cpDefinition.getCPDefinitionId(), " and group ID 0"),
			() -> _addCPAttachmentFileEntry(
				cpDefinitionClassNameId, _cpDefinition.getCPDefinitionId(),
				fileEntry1.getFileEntryId(), 0));

		FileEntry fileEntry2 = _addFileEntry(false);

		AssertUtils.assertFailure(
			PrincipalException.MustHavePermission.class,
			StringBundler.concat(
				"User ", _user.getUserId(), " must have VIEW permission for ",
				DLFileEntry.class.getName(), StringPool.SPACE,
				fileEntry2.getFileEntryId()),
			() -> _addCPAttachmentFileEntry(
				cpDefinitionClassNameId, _cpDefinition.getCPDefinitionId(),
				fileEntry2.getFileEntryId(), _cpDefinition.getGroupId()));

		CPAttachmentFileEntry cpAttachmentFileEntry = _addCPAttachmentFileEntry(
			cpDefinitionClassNameId, _cpDefinition.getCPDefinitionId(),
			fileEntry1.getFileEntryId(), _cpDefinition.getGroupId());

		Assert.assertEquals(
			fileEntry1.getFileEntryId(),
			cpAttachmentFileEntry.getFileEntryId());
		Assert.assertEquals(
			_cpDefinition.getGroupId(), cpAttachmentFileEntry.getGroupId());
	}

	@Test
	@TestInfo({"LPD-119906", "LPD-119952"})
	public void testUpdateCPAttachmentFileEntry() throws Exception {
		frutillaRule.scenario(
			"Update a product attachment"
		).given(
			"A user who can manage the attachments of a product"
		).when(
			"The user replaces the file of an attachment"
		).then(
			"The user must be able to view the new file"
		).and(
			"An attachment that keeps its file is updated without that check"
		);

		FileEntry fileEntry1 = _addFileEntry(true);

		Calendar calendar = Calendar.getInstance();

		CPAttachmentFileEntry cpAttachmentFileEntry =
			_cpAttachmentFileEntryLocalService.addCPAttachmentFileEntry(
				RandomTestUtil.randomString(), TestPropsValues.getUserId(),
				_cpDefinition.getGroupId(),
				_classNameLocalService.getClassNameId(CPDefinition.class),
				_cpDefinition.getCPDefinitionId(), fileEntry1.getFileEntryId(),
				false, null, calendar.get(Calendar.MONTH),
				calendar.get(Calendar.DAY_OF_MONTH),
				calendar.get(Calendar.YEAR), calendar.get(Calendar.HOUR_OF_DAY),
				calendar.get(Calendar.MINUTE), 0, 0, 0, 0, 0, true, false,
				RandomTestUtil.randomLocaleStringMap(), null, 0,
				CPAttachmentFileEntryConstants.TYPE_OTHER,
				ServiceContextTestUtil.getServiceContext(
					_cpDefinition.getGroupId()));

		FileEntry fileEntry2 = _addFileEntry(false);

		String message = StringBundler.concat(
			"User ", _user.getUserId(), " must have VIEW permission for ",
			DLFileEntry.class.getName(), StringPool.SPACE,
			fileEntry2.getFileEntryId());

		AssertUtils.assertFailure(
			PrincipalException.MustHavePermission.class, message,
			() -> _updateCPAttachmentFileEntry(
				cpAttachmentFileEntry.getCPAttachmentFileEntryId(),
				fileEntry2.getFileEntryId()));

		AssertUtils.assertFailure(
			PrincipalException.MustHavePermission.class, message,
			() -> {
				try (ContextUserReplace contextUserReplace =
						new ContextUserReplace(_user)) {

					_cpAttachmentFileEntryService.
						addOrUpdateCPAttachmentFileEntry(
							cpAttachmentFileEntry.getExternalReferenceCode(),
							_cpDefinition.getGroupId(),
							_classNameLocalService.getClassNameId(
								CPDefinition.class),
							_cpDefinition.getCPDefinitionId(), 0,
							fileEntry2.getFileEntryId(), false, null,
							calendar.get(Calendar.MONTH),
							calendar.get(Calendar.DAY_OF_MONTH),
							calendar.get(Calendar.YEAR),
							calendar.get(Calendar.HOUR_OF_DAY),
							calendar.get(Calendar.MINUTE), 0, 0, 0, 0, 0, true,
							false, RandomTestUtil.randomLocaleStringMap(), null,
							0, CPAttachmentFileEntryConstants.TYPE_OTHER,
							ServiceContextTestUtil.getServiceContext(
								_cpDefinition.getGroupId()));
				}
			});

		CPAttachmentFileEntry updatedCPAttachmentFileEntry =
			_updateCPAttachmentFileEntry(
				cpAttachmentFileEntry.getCPAttachmentFileEntryId(),
				fileEntry1.getFileEntryId());

		Assert.assertEquals(
			fileEntry1.getFileEntryId(),
			updatedCPAttachmentFileEntry.getFileEntryId());
	}

	@Rule
	public final FrutillaRule frutillaRule = new FrutillaRule();

	private CPAttachmentFileEntry _addCPAttachmentFileEntry(
			long classNameId, long classPK, long fileEntryId, long groupId)
		throws Exception {

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			Calendar calendar = Calendar.getInstance();

			return _cpAttachmentFileEntryService.addCPAttachmentFileEntry(
				groupId, classNameId, classPK, fileEntryId, false, null,
				calendar.get(Calendar.MONTH),
				calendar.get(Calendar.DAY_OF_MONTH),
				calendar.get(Calendar.YEAR), calendar.get(Calendar.HOUR_OF_DAY),
				calendar.get(Calendar.MINUTE), 0, 0, 0, 0, 0, true, false,
				RandomTestUtil.randomLocaleStringMap(), null, 0,
				CPAttachmentFileEntryConstants.TYPE_OTHER,
				ServiceContextTestUtil.getServiceContext(
					_cpDefinition.getGroupId()));
		}
	}

	private FileEntry _addFileEntry(boolean addPermissions) throws Exception {
		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext(
				_cpDefinition.getGroupId(), TestPropsValues.getUserId());

		serviceContext.setAddGroupPermissions(addPermissions);
		serviceContext.setAddGuestPermissions(addPermissions);

		return _dlAppLocalService.addFileEntry(
			null, TestPropsValues.getUserId(), _cpDefinition.getGroupId(),
			DLFolderConstants.DEFAULT_PARENT_FOLDER_ID,
			RandomTestUtil.randomString(), ContentTypes.TEXT_PLAIN,
			RandomTestUtil.randomString(), StringPool.BLANK, StringPool.BLANK,
			StringPool.BLANK, RandomTestUtil.randomBytes(), null, null, null,
			serviceContext);
	}

	private CPAttachmentFileEntry _updateCPAttachmentFileEntry(
			long cpAttachmentFileEntryId, long fileEntryId)
		throws Exception {

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				_user)) {

			Calendar calendar = Calendar.getInstance();

			return _cpAttachmentFileEntryService.updateCPAttachmentFileEntry(
				cpAttachmentFileEntryId, fileEntryId, false, null,
				calendar.get(Calendar.MONTH),
				calendar.get(Calendar.DAY_OF_MONTH),
				calendar.get(Calendar.YEAR), calendar.get(Calendar.HOUR_OF_DAY),
				calendar.get(Calendar.MINUTE), 0, 0, 0, 0, 0, true, false,
				RandomTestUtil.randomLocaleStringMap(), null, 0,
				CPAttachmentFileEntryConstants.TYPE_OTHER,
				ServiceContextTestUtil.getServiceContext(
					_cpDefinition.getGroupId()));
		}
	}

	@Inject
	private AssetCategoryLocalService _assetCategoryLocalService;

	@Inject
	private AssetVocabularyLocalService _assetVocabularyLocalService;

	@Inject
	private ClassNameLocalService _classNameLocalService;

	@Inject
	private CPAttachmentFileEntryLocalService
		_cpAttachmentFileEntryLocalService;

	@Inject
	private CPAttachmentFileEntryService _cpAttachmentFileEntryService;

	private CPDefinition _cpDefinition;

	@Inject
	private DLAppLocalService _dlAppLocalService;

	@Inject
	private RoleLocalService _roleLocalService;

	private User _user;

}