/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.digital.sales.room.rest.internal.resource.v1_0;

import com.liferay.digital.sales.room.rest.dto.v1_0.Room;
import com.liferay.digital.sales.room.rest.resource.v1_0.RoomResource;
import com.liferay.digital.sales.room.thread.local.DSRRoomThreadLocal;
import com.liferay.digital.sales.room.util.DSRRoomUtil;
import com.liferay.document.library.kernel.service.DLAppService;
import com.liferay.object.constants.ObjectActionKeys;
import com.liferay.object.definition.security.permission.resource.ObjectDefinitionPortletResourcePermissionRegistryUtil;
import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.model.ObjectEntry;
import com.liferay.object.service.ObjectEntryLocalService;
import com.liferay.object.service.ObjectEntryService;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.exception.NoSuchGroupException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.security.permission.resource.PortletResourcePermission;
import com.liferay.portal.kernel.service.ClassNameLocalService;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.MapUtil;

import jakarta.ws.rs.BadRequestException;

import java.io.Serializable;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ServiceScope;

/**
 * @author Stefano Motta
 */
@Component(
	properties = "OSGI-INF/liferay/rest/v1_0/room.properties",
	scope = ServiceScope.PROTOTYPE, service = RoomResource.class
)
public class RoomResourceImpl extends BaseRoomResourceImpl {

	@Override
	public Room postRoomDuplicate(Long roomId, Room room) throws Exception {
		ObjectEntry objectEntry = _objectEntryService.getObjectEntry(roomId);

		_checkPermission(objectEntry);

		Group group = _fetchGroup(objectEntry);

		if (group == null) {
			throw new NoSuchGroupException(
				StringBundler.concat(
					"Unable to duplicate room ", roomId,
					" because its site does not exist"));
		}

		long[] fileEntryIds = GetterUtil.getLongValues(room.getFileEntryIds());

		for (long fileEntryId : fileEntryIds) {
			FileEntry fileEntry = _dlAppService.getFileEntry(fileEntryId);

			if (fileEntry.getGroupId() != group.getGroupId()) {
				throw new BadRequestException(
					StringBundler.concat(
						"File entry ", fileEntryId, " does not belong to room ",
						roomId));
			}
		}

		DSRRoomThreadLocal.setFileEntryIds(fileEntryIds);
		DSRRoomThreadLocal.setObjectEntryId(objectEntry.getObjectEntryId());

		try {
			ServiceContext serviceContext = new ServiceContext();

			serviceContext.setCompanyId(contextCompany.getCompanyId());
			serviceContext.setUserId(contextUser.getUserId());

			return _toRoom(
				_objectEntryLocalService.addObjectEntry(
					0, contextUser.getUserId(),
					objectEntry.getObjectDefinitionId(), 0, null,
					HashMapBuilder.<String, Serializable>put(
						"description",
						MapUtil.getString(
							objectEntry.getValues(), "description")
					).put(
						"name",
						GetterUtil.getString(
							room.getName(),
							MapUtil.getString(objectEntry.getValues(), "name"))
					).put(
						"r_accountToDSRRooms_accountEntryId",
						MapUtil.getLong(
							objectEntry.getValues(),
							"r_accountToDSRRooms_accountEntryId")
					).build(),
					serviceContext));
		}
		finally {
			DSRRoomThreadLocal.setFileEntryIds(new long[0]);
			DSRRoomThreadLocal.setObjectEntryId(0);
		}
	}

	private void _checkPermission(ObjectEntry objectEntry) throws Exception {
		PermissionChecker permissionChecker =
			PermissionThreadLocal.getPermissionChecker();

		if (permissionChecker.isCompanyAdmin()) {
			return;
		}

		DSRRoomUtil.checkPermission(
			objectEntry, permissionChecker, ActionKeys.UPDATE);

		ObjectDefinition objectDefinition = objectEntry.getObjectDefinition();

		PortletResourcePermission portletResourcePermission =
			ObjectDefinitionPortletResourcePermissionRegistryUtil.getService(
				objectDefinition.getResourceName());

		if ((objectEntry.getUserId() == permissionChecker.getUserId()) &&
			portletResourcePermission.contains(
				permissionChecker, objectEntry.getGroupId(),
				ObjectActionKeys.ADD_OBJECT_ENTRY)) {

			return;
		}

		throw new PrincipalException.MustHavePermission(
			permissionChecker, objectDefinition.getResourceName(),
			objectEntry.getGroupId(), ObjectActionKeys.ADD_OBJECT_ENTRY);
	}

	private Group _fetchGroup(ObjectEntry objectEntry) throws Exception {
		ObjectDefinition objectDefinition = objectEntry.getObjectDefinition();

		return _groupLocalService.fetchGroup(
			objectEntry.getCompanyId(),
			_classNameLocalService.getClassNameId(
				objectDefinition.getClassName()),
			objectEntry.getObjectEntryId());
	}

	private Room _toRoom(ObjectEntry objectEntry) throws Exception {
		Group group = _fetchGroup(objectEntry);

		return new Room() {
			{
				setFriendlyURL(group::getFriendlyURL);
				setGroupId(group::getGroupId);
				setId(objectEntry::getObjectEntryId);
				setName(
					() -> MapUtil.getString(objectEntry.getValues(), "name"));
			}
		};
	}

	@Reference
	private ClassNameLocalService _classNameLocalService;

	@Reference
	private DLAppService _dlAppService;

	@Reference
	private GroupLocalService _groupLocalService;

	@Reference
	private ObjectEntryLocalService _objectEntryLocalService;

	@Reference
	private ObjectEntryService _objectEntryService;

}