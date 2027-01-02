/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.resource.v1_0.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.constants.CommerceOrderConstants;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.notification.model.CommerceNotificationTemplate;
import com.liferay.commerce.notification.service.CommerceNotificationTemplateLocalService;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.NotificationQueueEntry;
import com.liferay.headless.commerce.admin.channel.client.pagination.Page;
import com.liferay.headless.commerce.admin.channel.client.pagination.Pagination;
import com.liferay.headless.commerce.admin.channel.client.problem.Problem;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Time;
import com.liferay.portal.test.rule.Inject;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Matyas Wollner
 */
@RunWith(Arquillian.class)
public class NotificationQueueEntryResourceTest
	extends BaseNotificationQueueEntryResourceTestCase {

	@Before
	@Override
	public void setUp() throws Exception {
		super.setUp();

		_commerceCurrency = CommerceCurrencyTestUtil.addCommerceCurrency(
			testGroup.getCompanyId());

		_commerceChannel = CommerceTestUtil.addCommerceChannel(
			testGroup.getGroupId(), _commerceCurrency.getCode());

		_commerceNotificationTemplate =
			_commerceNotificationTemplateLocalService.
				addCommerceNotificationTemplate(
					StringUtil.toLowerCase(RandomTestUtil.randomString()),
					TestPropsValues.getUserId(), _commerceChannel.getGroupId(),
					RandomTestUtil.randomString(),
					RandomTestUtil.randomString(),
					RandomTestUtil.randomString() + "@liferay.com",
					RandomTestUtil.randomLocaleStringMap(),
					RandomTestUtil.randomString(), null, null,
					CommerceOrderConstants.ORDER_NOTIFICATION_PLACED, false,
					RandomTestUtil.randomLocaleStringMap(),
					RandomTestUtil.randomLocaleStringMap(),
					ServiceContextTestUtil.getServiceContext(
						_commerceChannel.getGroupId()));
	}

	@Override
	@Test
	public void testGetNotificationQueueEntriesPage() throws Exception {
		super.testGetNotificationQueueEntriesPage();

		_testGetNotificationQueueEntriesPageWithFilter();
	}

	@Ignore
	@Override
	@Test
	public void testGetNotificationQueueEntriesPageWithFilterDateTimeEquals()
		throws Exception {
	}

	@Ignore
	@Override
	@Test
	public void testGraphQLGetNotificationQueueEntriesPage() throws Exception {
		super.testGraphQLGetNotificationQueueEntriesPage();
	}

	@Override
	@Test
	public void testPostNotificationQueueEntry() throws Exception {
		super.testPostNotificationQueueEntry();

		_testPostNotificationQueueEntryUpsertsByExternalReferenceCode();
		_testPostNotificationQueueEntryWithOrder();
		_testPostNotificationQueueEntryWithSentDate();
		_testPostNotificationQueueEntryWithUnsupportedClassName();
	}

	@Override
	protected String[] getAdditionalAssertFieldNames() {
		return new String[] {
			"bcc", "body", "cc", "channelExternalReferenceCode", "from",
			"fromName", "notificationTemplateExternalReferenceCode", "priority",
			"sent", "subject", "to", "toName"
		};
	}

	@Override
	protected NotificationQueueEntry randomNotificationQueueEntry()
		throws Exception {

		NotificationQueueEntry notificationQueueEntry =
			super.randomNotificationQueueEntry();

		notificationQueueEntry.setChannelExternalReferenceCode(
			_commerceChannel.getExternalReferenceCode());
		notificationQueueEntry.setChannelId((Long)null);
		notificationQueueEntry.setClassExternalReferenceCode((String)null);
		notificationQueueEntry.setClassName((String)null);
		notificationQueueEntry.setNotificationTemplateExternalReferenceCode(
			_commerceNotificationTemplate.getExternalReferenceCode());
		notificationQueueEntry.setNotificationTemplateId((Long)null);
		notificationQueueEntry.setSent(true);

		return notificationQueueEntry;
	}

	@Override
	protected NotificationQueueEntry
			testBatchEngineDeleteImportTask_addNotificationQueueEntry()
		throws Exception {

		return _postNotificationQueueEntry();
	}

	@Override
	protected NotificationQueueEntry
			testDeleteNotificationQueueEntry_addNotificationQueueEntry()
		throws Exception {

		return _postNotificationQueueEntry();
	}

	@Override
	protected NotificationQueueEntry
			testDeleteNotificationQueueEntryBatch_addNotificationQueueEntry()
		throws Exception {

		return _postNotificationQueueEntry();
	}

	@Override
	protected NotificationQueueEntry
			testDeleteNotificationQueueEntryByExternalReferenceCode_addNotificationQueueEntry()
		throws Exception {

		return _postNotificationQueueEntry();
	}

	@Override
	protected NotificationQueueEntry
			testGetNotificationQueueEntriesPage_addNotificationQueueEntry(
				NotificationQueueEntry notificationQueueEntry)
		throws Exception {

		return notificationQueueEntryResource.postNotificationQueueEntry(
			notificationQueueEntry);
	}

	@Override
	protected NotificationQueueEntry
			testGetNotificationQueueEntry_addNotificationQueueEntry()
		throws Exception {

		return _postNotificationQueueEntry();
	}

	@Override
	protected NotificationQueueEntry
			testGetNotificationQueueEntryByExternalReferenceCode_addNotificationQueueEntry()
		throws Exception {

		return _postNotificationQueueEntry();
	}

	@Override
	protected NotificationQueueEntry
			testPostNotificationQueueEntry_addNotificationQueueEntry(
				NotificationQueueEntry notificationQueueEntry)
		throws Exception {

		return notificationQueueEntryResource.postNotificationQueueEntry(
			notificationQueueEntry);
	}

	@Override
	protected NotificationQueueEntry
			testPutNotificationQueueEntryByExternalReferenceCode_addNotificationQueueEntry()
		throws Exception {

		return _postNotificationQueueEntry();
	}

	private NotificationQueueEntry _postNotificationQueueEntry()
		throws Exception {

		return notificationQueueEntryResource.postNotificationQueueEntry(
			randomNotificationQueueEntry());
	}

	private void _testGetNotificationQueueEntriesPageWithFilter()
		throws Exception {

		NotificationQueueEntry notificationQueueEntry =
			_postNotificationQueueEntry();

		Page<NotificationQueueEntry> notificationQueueEntriesPage =
			notificationQueueEntryResource.getNotificationQueueEntriesPage(
				null,
				"externalReferenceCode eq '" +
					notificationQueueEntry.getExternalReferenceCode() + "'",
				Pagination.of(1, 10), null);

		Assert.assertEquals(1, notificationQueueEntriesPage.getTotalCount());

		assertEquals(
			Collections.singletonList(notificationQueueEntry),
			(List<NotificationQueueEntry>)
				notificationQueueEntriesPage.getItems());
	}

	private void _testPostNotificationQueueEntryUpsertsByExternalReferenceCode()
		throws Exception {

		NotificationQueueEntry randomNotificationQueueEntry =
			randomNotificationQueueEntry();

		NotificationQueueEntry postNotificationQueueEntry =
			notificationQueueEntryResource.postNotificationQueueEntry(
				randomNotificationQueueEntry);

		randomNotificationQueueEntry.setSubject(RandomTestUtil.randomString());

		NotificationQueueEntry upsertNotificationQueueEntry =
			notificationQueueEntryResource.postNotificationQueueEntry(
				randomNotificationQueueEntry);

		Assert.assertEquals(
			postNotificationQueueEntry.getId(),
			upsertNotificationQueueEntry.getId());
		Assert.assertEquals(
			randomNotificationQueueEntry.getSubject(),
			upsertNotificationQueueEntry.getSubject());
	}

	private void _testPostNotificationQueueEntryWithOrder() throws Exception {
		CommerceOrder commerceOrder = CommerceTestUtil.addB2CCommerceOrder(
			TestPropsValues.getUserId(), _commerceChannel.getGroupId(),
			_commerceCurrency);

		NotificationQueueEntry notificationQueueEntry =
			randomNotificationQueueEntry();

		notificationQueueEntry.setClassExternalReferenceCode(
			commerceOrder.getExternalReferenceCode());
		notificationQueueEntry.setClassName(CommerceOrder.class.getName());

		notificationQueueEntryResource.postNotificationQueueEntry(
			notificationQueueEntry);

		NotificationQueueEntry getNotificationQueueEntry =
			notificationQueueEntryResource.
				getNotificationQueueEntryByExternalReferenceCode(
					notificationQueueEntry.getExternalReferenceCode());

		Assert.assertEquals(
			commerceOrder.getExternalReferenceCode(),
			getNotificationQueueEntry.getClassExternalReferenceCode());
		Assert.assertEquals(
			CommerceOrder.class.getName(),
			getNotificationQueueEntry.getClassName());

		notificationQueueEntry.setClassExternalReferenceCode(
			StringUtil.toLowerCase(RandomTestUtil.randomString()));
		notificationQueueEntry.setExternalReferenceCode(
			StringUtil.toLowerCase(RandomTestUtil.randomString()));

		try {
			notificationQueueEntryResource.postNotificationQueueEntry(
				notificationQueueEntry);

			Assert.fail();
		}
		catch (Problem.ProblemException problemException) {
			Problem problem = problemException.getProblem();

			Assert.assertEquals("NOT_FOUND", problem.getStatus());
		}
	}

	private void _testPostNotificationQueueEntryWithSentDate()
		throws Exception {

		NotificationQueueEntry notificationQueueEntry =
			randomNotificationQueueEntry();

		Date sentDate = new Date(
			(System.currentTimeMillis() / Time.SECOND) * Time.SECOND);

		notificationQueueEntry.setSentDate(sentDate);

		NotificationQueueEntry postNotificationQueueEntry =
			notificationQueueEntryResource.postNotificationQueueEntry(
				notificationQueueEntry);

		Assert.assertEquals(sentDate, postNotificationQueueEntry.getSentDate());
	}

	private void _testPostNotificationQueueEntryWithUnsupportedClassName()
		throws Exception {

		NotificationQueueEntry notificationQueueEntry =
			randomNotificationQueueEntry();

		notificationQueueEntry.setClassExternalReferenceCode(
			StringUtil.toLowerCase(RandomTestUtil.randomString()));
		notificationQueueEntry.setClassName(RandomTestUtil.randomString());

		try {
			notificationQueueEntryResource.postNotificationQueueEntry(
				notificationQueueEntry);

			Assert.fail();
		}
		catch (Problem.ProblemException problemException) {
			Problem problem = problemException.getProblem();

			Assert.assertEquals("BAD_REQUEST", problem.getStatus());
		}
	}

	private CommerceChannel _commerceChannel;
	private CommerceCurrency _commerceCurrency;
	private CommerceNotificationTemplate _commerceNotificationTemplate;

	@Inject
	private CommerceNotificationTemplateLocalService
		_commerceNotificationTemplateLocalService;

}