/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.digital.sales.room.rest.resource.v1_0.test;

import com.liferay.account.model.AccountEntry;
import com.liferay.account.service.AccountEntryLocalService;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.digital.sales.room.constants.DSRFolderConstants;
import com.liferay.digital.sales.room.constants.DSRRoleConstants;
import com.liferay.digital.sales.room.rest.client.dto.v1_0.Room;
import com.liferay.digital.sales.room.rest.client.problem.Problem;
import com.liferay.digital.sales.room.rest.client.resource.v1_0.RoomResource;
import com.liferay.digital.sales.room.test.util.DSRTestUtil;
import com.liferay.document.library.kernel.model.DLFolder;
import com.liferay.document.library.kernel.model.DLFolderConstants;
import com.liferay.document.library.kernel.service.DLAppLocalService;
import com.liferay.document.library.kernel.service.DLFileEntryLocalService;
import com.liferay.document.library.kernel.service.DLFolderLocalService;
import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.model.ObjectEntry;
import com.liferay.object.service.ObjectDefinitionLocalService;
import com.liferay.object.service.ObjectEntryLocalService;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.service.ClassNameLocalService;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.test.constants.TestDataConstants;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.ContentTypes;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.Inject;

import java.io.Serializable;

import java.util.Objects;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Stefano Motta
 */
@RunWith(Arquillian.class)
public class RoomResourceTest extends BaseRoomResourceTestCase {

	@Before
	@Override
	public void setUp() throws Exception {
		super.setUp();

		DSRTestUtil.getOrAddGroup();

		_accountEntry = _accountEntryLocalService.addAccountEntry(
			StringPool.BLANK, TestPropsValues.getUserId(), 0,
			RandomTestUtil.randomString(), RandomTestUtil.randomString(), null,
			RandomTestUtil.randomString() + "@liferay.com", null, null,
			"business", 1, ServiceContextTestUtil.getServiceContext());
		_objectDefinition =
			_objectDefinitionLocalService.
				getObjectDefinitionByExternalReferenceCode(
					"L_DSR_ROOM", TestPropsValues.getCompanyId());
	}

	@Override
	@Test
	public void testPostRoomDuplicate() throws Exception {
		super.testPostRoomDuplicate();

		_testPostRoomDuplicate();
		_testPostRoomDuplicateWithFileEntryFromAnotherGroup();
		_testPostRoomDuplicateWithoutPermission();
		_testPostRoomDuplicateWithoutSite();
	}

	@Override
	protected Room testPostRoomDuplicate_addRoom(Room room) throws Exception {
		ObjectEntry objectEntry = _addObjectEntry(TestPropsValues.getUserId());

		return roomResource.postRoomDuplicate(
			objectEntry.getObjectEntryId(), room);
	}

	private FileEntry _addFileEntry(
			boolean addGroupPermissions, long folderId, Group group)
		throws Exception {

		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext(group.getGroupId());

		serviceContext.setAddGroupPermissions(addGroupPermissions);
		serviceContext.setAddGuestPermissions(false);

		return _dlAppLocalService.addFileEntry(
			null, TestPropsValues.getUserId(), group.getGroupId(), folderId,
			RandomTestUtil.randomString() + ".txt", ContentTypes.TEXT_PLAIN,
			TestDataConstants.TEST_BYTE_ARRAY, null, null, null,
			serviceContext);
	}

	private ObjectEntry _addObjectEntry(long userId) throws Exception {
		ObjectEntry objectEntry = _objectEntryLocalService.addObjectEntry(
			0, TestPropsValues.getUserId(),
			_objectDefinition.getObjectDefinitionId(), 0, null,
			HashMapBuilder.<String, Serializable>put(
				"name",
				StringUtil.toLowerCase("A" + RandomTestUtil.randomString())
			).put(
				"r_accountToDSRRooms_accountEntryId",
				_accountEntry.getAccountEntryId()
			).build(),
			ServiceContextTestUtil.getServiceContext());

		objectEntry = _objectEntryLocalService.getObjectEntry(
			objectEntry.getObjectEntryId());

		if (userId == objectEntry.getUserId()) {
			return objectEntry;
		}

		objectEntry.setUserId(userId);

		return _objectEntryLocalService.updateObjectEntry(objectEntry);
	}

	private User _addUser(String password, boolean seller) throws Exception {
		User user = UserTestUtil.addUser(
			TestPropsValues.getCompanyId(), TestPropsValues.getUserId(),
			password, RandomTestUtil.randomString() + "@liferay.com",
			RandomTestUtil.randomString(), LocaleUtil.getDefault(),
			RandomTestUtil.randomString(), RandomTestUtil.randomString(),
			new long[0], ServiceContextTestUtil.getServiceContext());

		if (seller) {
			Role role = _roleLocalService.getRole(
				TestPropsValues.getCompanyId(),
				DSRRoleConstants.NAME_DSR_SELLER);

			_userLocalService.addRoleUsers(
				role.getRoleId(), new long[] {user.getUserId()});
		}

		return user;
	}

	private Group _fetchGroup(ObjectEntry objectEntry) throws Exception {
		return _groupLocalService.fetchGroup(
			TestPropsValues.getCompanyId(),
			_classNameLocalService.getClassNameId(
				_objectDefinition.getClassName()),
			objectEntry.getObjectEntryId());
	}

	private RoomResource _getRoomResource(String password, User user) {
		return RoomResource.builder(
		).authentication(
			user.getEmailAddress(), password
		).endpoint(
			testCompany.getVirtualHostname(),
			PortalUtil.getPortalServerPort(false), "http"
		).locale(
			LocaleUtil.getDefault()
		).build();
	}

	private void _testPostRoomDuplicate() throws Exception {
		ObjectEntry objectEntry = _addObjectEntry(TestPropsValues.getUserId());

		Group group = _fetchGroup(objectEntry);

		DLFolder dlFolder =
			_dlFolderLocalService.getDLFolderByExternalReferenceCode(
				DSRFolderConstants.EXTERNAL_REFERENCE_CODE_DSR_DOCUMENTS,
				group.getGroupId());

		FileEntry fileEntry = _addFileEntry(
			false, dlFolder.getFolderId(), group);

		Room room = roomResource.postRoomDuplicate(
			objectEntry.getObjectEntryId(),
			new Room() {
				{
					setFileEntryIds(new Long[] {fileEntry.getFileEntryId()});
					setName(
						StringUtil.toLowerCase(
							"A" + RandomTestUtil.randomString()));
				}
			});

		Assert.assertTrue(room.getGroupId() > 0);
		Assert.assertTrue(room.getId() != objectEntry.getObjectEntryId());

		DLFolder roomDLFolder =
			_dlFolderLocalService.getDLFolderByExternalReferenceCode(
				DSRFolderConstants.EXTERNAL_REFERENCE_CODE_DSR_DOCUMENTS,
				room.getGroupId());

		Assert.assertTrue(
			ListUtil.exists(
				_dlFileEntryLocalService.getFileEntries(
					room.getGroupId(), roomDLFolder.getFolderId()),
				dlFileEntry -> Objects.equals(
					dlFileEntry.getTitle(), fileEntry.getTitle())));

		String password = RandomTestUtil.randomString();

		User user = _addUser(password, true);

		RoomResource roomResource = _getRoomResource(password, user);

		ObjectEntry userObjectEntry = _addObjectEntry(user.getUserId());

		room = roomResource.postRoomDuplicate(
			userObjectEntry.getObjectEntryId(),
			new Room() {
				{
					setName(
						StringUtil.toLowerCase(
							"A" + RandomTestUtil.randomString()));
				}
			});

		Assert.assertTrue(room.getGroupId() > 0);
		Assert.assertTrue(room.getId() != userObjectEntry.getObjectEntryId());
	}

	private void _testPostRoomDuplicateWithFileEntryFromAnotherGroup()
		throws Exception {

		ObjectEntry objectEntry = _addObjectEntry(TestPropsValues.getUserId());

		FileEntry fileEntry = _addFileEntry(
			false, DLFolderConstants.DEFAULT_PARENT_FOLDER_ID, testGroup);

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				"com.liferay.portal.vulcan.internal.jaxrs.exception.mapper." +
					"WebApplicationExceptionMapper",
				LoggerTestUtil.ERROR)) {

			roomResource.postRoomDuplicate(
				objectEntry.getObjectEntryId(),
				new Room() {
					{
						setFileEntryIds(
							new Long[] {fileEntry.getFileEntryId()});
						setName(
							StringUtil.toLowerCase(
								"A" + RandomTestUtil.randomString()));
					}
				});

			Assert.fail();
		}
		catch (Problem.ProblemException problemException) {
			Problem problem = problemException.getProblem();

			Assert.assertEquals("BAD_REQUEST", problem.getStatus());
			Assert.assertEquals(
				StringBundler.concat(
					"File entry ", fileEntry.getFileEntryId(),
					" does not belong to room ",
					objectEntry.getObjectEntryId()),
				problem.getTitle());
		}

		String password = RandomTestUtil.randomString();

		User user = _addUser(password, true);

		RoomResource roomResource = _getRoomResource(password, user);

		ObjectEntry userObjectEntry = _addObjectEntry(user.getUserId());

		assertHttpResponseStatusCode(
			404,
			roomResource.postRoomDuplicateHttpResponse(
				userObjectEntry.getObjectEntryId(),
				new Room() {
					{
						setFileEntryIds(
							new Long[] {fileEntry.getFileEntryId()});
						setName(
							StringUtil.toLowerCase(
								"A" + RandomTestUtil.randomString()));
					}
				}));

		_userLocalService.addGroupUser(
			testGroup.getGroupId(), user.getUserId());

		FileEntry viewableFileEntry = _addFileEntry(
			true, DLFolderConstants.DEFAULT_PARENT_FOLDER_ID, testGroup);

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				"com.liferay.portal.vulcan.internal.jaxrs.exception.mapper." +
					"WebApplicationExceptionMapper",
				LoggerTestUtil.ERROR)) {

			roomResource.postRoomDuplicate(
				userObjectEntry.getObjectEntryId(),
				new Room() {
					{
						setFileEntryIds(
							new Long[] {viewableFileEntry.getFileEntryId()});
						setName(
							StringUtil.toLowerCase(
								"A" + RandomTestUtil.randomString()));
					}
				});

			Assert.fail();
		}
		catch (Problem.ProblemException problemException) {
			Problem problem = problemException.getProblem();

			Assert.assertEquals("BAD_REQUEST", problem.getStatus());
			Assert.assertEquals(
				StringBundler.concat(
					"File entry ", viewableFileEntry.getFileEntryId(),
					" does not belong to room ",
					userObjectEntry.getObjectEntryId()),
				problem.getTitle());
		}
	}

	private void _testPostRoomDuplicateWithoutPermission() throws Exception {
		String password = RandomTestUtil.randomString();

		User user = _addUser(password, false);

		RoomResource roomResource = _getRoomResource(password, user);

		ObjectEntry objectEntry = _addObjectEntry(user.getUserId());

		assertHttpResponseStatusCode(
			403,
			roomResource.postRoomDuplicateHttpResponse(
				objectEntry.getObjectEntryId(),
				new Room() {
					{
						setName(
							StringUtil.toLowerCase(
								"A" + RandomTestUtil.randomString()));
					}
				}));
	}

	private void _testPostRoomDuplicateWithoutSite() throws Exception {
		ObjectEntry objectEntry = _addObjectEntry(TestPropsValues.getUserId());

		_groupLocalService.deleteGroup(_fetchGroup(objectEntry));

		assertHttpResponseStatusCode(
			404,
			roomResource.postRoomDuplicateHttpResponse(
				objectEntry.getObjectEntryId(),
				new Room() {
					{
						setName(
							StringUtil.toLowerCase(
								"A" + RandomTestUtil.randomString()));
					}
				}));
	}

	private AccountEntry _accountEntry;

	@Inject
	private AccountEntryLocalService _accountEntryLocalService;

	@Inject
	private ClassNameLocalService _classNameLocalService;

	@Inject
	private DLAppLocalService _dlAppLocalService;

	@Inject
	private DLFileEntryLocalService _dlFileEntryLocalService;

	@Inject
	private DLFolderLocalService _dlFolderLocalService;

	@Inject
	private GroupLocalService _groupLocalService;

	private ObjectDefinition _objectDefinition;

	@Inject
	private ObjectDefinitionLocalService _objectDefinitionLocalService;

	@Inject
	private ObjectEntryLocalService _objectEntryLocalService;

	@Inject
	private RoleLocalService _roleLocalService;

	@Inject
	private UserLocalService _userLocalService;

}