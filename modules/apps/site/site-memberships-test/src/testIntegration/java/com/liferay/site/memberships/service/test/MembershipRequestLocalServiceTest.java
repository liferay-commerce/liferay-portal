/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.memberships.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.lock.LockManagerUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupConstants;
import com.liferay.portal.kernel.model.MembershipRequest;
import com.liferay.portal.kernel.model.MembershipRequestConstants;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.MembershipRequestLocalService;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.uuid.PortalUUIDUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Balazs Breier
 */
@RunWith(Arquillian.class)
public class MembershipRequestLocalServiceTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Test
	public void testAddMembershipRequest() throws Exception {
		_testAddMembershipRequestWithLock();
		_testAddMembershipRequestWithPendingMembershipRequest();
	}

	private void _testAddMembershipRequestWithLock() throws Exception {
		Group group = GroupTestUtil.addGroupWithType(
			GroupConstants.TYPE_SITE_RESTRICTED);
		User user = UserTestUtil.addUser();

		String key =
			user.getUserId() + StringPool.UNDERLINE + group.getGroupId();

		String owner = PortalUUIDUtil.generate();

		LockManagerUtil.lock(MembershipRequest.class.getName(), key, owner);

		try {
			_membershipRequestLocalService.addMembershipRequest(
				user.getUserId(), group.getGroupId(),
				RandomTestUtil.randomString(),
				ServiceContextTestUtil.getServiceContext(group.getGroupId()));

			Assert.fail();
		}
		catch (PortalException portalException) {
			String message = portalException.getMessage();

			Assert.assertTrue(
				message.contains("Pending membership request already exists"));
		}
		finally {
			LockManagerUtil.unlock(
				MembershipRequest.class.getName(), key, owner);
		}
	}

	private void _testAddMembershipRequestWithPendingMembershipRequest()
		throws Exception {

		Group group = GroupTestUtil.addGroupWithType(
			GroupConstants.TYPE_SITE_RESTRICTED);
		User user = UserTestUtil.addUser();

		MembershipRequest membershipRequest =
			_membershipRequestLocalService.addMembershipRequest(
				user.getUserId(), group.getGroupId(),
				RandomTestUtil.randomString(),
				ServiceContextTestUtil.getServiceContext(group.getGroupId()));

		try {
			_membershipRequestLocalService.addMembershipRequest(
				user.getUserId(), group.getGroupId(),
				RandomTestUtil.randomString(),
				ServiceContextTestUtil.getServiceContext(group.getGroupId()));

			Assert.fail();
		}
		catch (PortalException portalException) {
			String message = portalException.getMessage();

			Assert.assertTrue(
				message.contains("Pending membership request already exists"));
		}

		membershipRequest.setStatusId(MembershipRequestConstants.STATUS_DENIED);

		_membershipRequestLocalService.updateMembershipRequest(
			membershipRequest);

		membershipRequest = _membershipRequestLocalService.addMembershipRequest(
			user.getUserId(), group.getGroupId(), RandomTestUtil.randomString(),
			ServiceContextTestUtil.getServiceContext(group.getGroupId()));

		Assert.assertEquals(
			MembershipRequestConstants.STATUS_PENDING,
			membershipRequest.getStatusId());
	}

	@Inject
	private MembershipRequestLocalService _membershipRequestLocalService;

}