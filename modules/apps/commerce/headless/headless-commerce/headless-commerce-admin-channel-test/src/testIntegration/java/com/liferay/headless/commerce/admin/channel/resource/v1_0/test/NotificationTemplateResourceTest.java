/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.resource.v1_0.test;

import com.liferay.account.model.AccountGroup;
import com.liferay.account.service.AccountGroupLocalService;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.constants.CommerceOrderConstants;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.notification.model.CommerceNotificationTemplate;
import com.liferay.commerce.notification.service.CommerceNotificationTemplateLocalService;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.NotificationTemplate;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.NotificationTemplateAccountGroup;
import com.liferay.headless.commerce.admin.channel.client.pagination.Page;
import com.liferay.headless.commerce.admin.channel.client.pagination.Pagination;
import com.liferay.headless.commerce.admin.channel.client.problem.Problem;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.lazy.referencing.LazyReferencingThreadLocal;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.rule.Inject;

import java.util.Arrays;
import java.util.Collections;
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
public class NotificationTemplateResourceTest
	extends BaseNotificationTemplateResourceTestCase {

	@Before
	@Override
	public void setUp() throws Exception {
		super.setUp();

		CommerceCurrency commerceCurrency =
			CommerceCurrencyTestUtil.addCommerceCurrency(
				testGroup.getCompanyId());

		_commerceChannel = CommerceTestUtil.addCommerceChannel(
			testGroup.getGroupId(), commerceCurrency.getCode());
	}

	@Override
	@Test
	public void testGetNotificationTemplatesPage() throws Exception {
		super.testGetNotificationTemplatesPage();

		_testGetNotificationTemplatesPageWithFilter();
	}

	@Ignore
	@Override
	@Test
	public void testGetNotificationTemplatesPageWithFilterDateTimeEquals()
		throws Exception {
	}

	@Ignore
	@Override
	@Test
	public void testGraphQLGetNotificationTemplatesPage() throws Exception {
		super.testGraphQLGetNotificationTemplatesPage();
	}

	@Override
	@Test
	public void testPostNotificationTemplate() throws Exception {
		super.testPostNotificationTemplate();

		_testPostNotificationTemplateCompletesEmptyTemplate();
		_testPostNotificationTemplateUpsertsByExternalReferenceCode();
		_testPostNotificationTemplateWithAccountGroups();
	}

	@Override
	protected String[] getAdditionalAssertFieldNames() {
		return new String[] {
			"bcc", "cc", "channelExternalReferenceCode", "description",
			"enabled", "from", "name", "to", "type"
		};
	}

	@Override
	protected NotificationTemplate randomNotificationTemplate()
		throws Exception {

		NotificationTemplate notificationTemplate =
			super.randomNotificationTemplate();

		notificationTemplate.setChannelExternalReferenceCode(
			_commerceChannel.getExternalReferenceCode());
		notificationTemplate.setChannelId((Long)null);
		notificationTemplate.setType(
			CommerceOrderConstants.ORDER_NOTIFICATION_PLACED);

		return notificationTemplate;
	}

	@Override
	protected NotificationTemplate
			testBatchEngineDeleteImportTask_addNotificationTemplate()
		throws Exception {

		return _postNotificationTemplate();
	}

	@Override
	protected NotificationTemplate
			testDeleteNotificationTemplate_addNotificationTemplate()
		throws Exception {

		return _postNotificationTemplate();
	}

	@Override
	protected NotificationTemplate
			testDeleteNotificationTemplateBatch_addNotificationTemplate()
		throws Exception {

		return _postNotificationTemplate();
	}

	@Override
	protected NotificationTemplate
			testDeleteNotificationTemplateByExternalReferenceCode_addNotificationTemplate()
		throws Exception {

		return _postNotificationTemplate();
	}

	@Override
	protected NotificationTemplate
			testGetNotificationTemplate_addNotificationTemplate()
		throws Exception {

		return _postNotificationTemplate();
	}

	@Override
	protected NotificationTemplate
			testGetNotificationTemplateByExternalReferenceCode_addNotificationTemplate()
		throws Exception {

		return _postNotificationTemplate();
	}

	@Override
	protected NotificationTemplate
			testGetNotificationTemplatePermissionsPage_addNotificationTemplate()
		throws Exception {

		return _postNotificationTemplate();
	}

	@Override
	protected NotificationTemplate
			testGetNotificationTemplatesPage_addNotificationTemplate(
				NotificationTemplate notificationTemplate)
		throws Exception {

		return notificationTemplateResource.postNotificationTemplate(
			notificationTemplate);
	}

	@Override
	protected NotificationTemplate
			testPostNotificationTemplate_addNotificationTemplate(
				NotificationTemplate notificationTemplate)
		throws Exception {

		return notificationTemplateResource.postNotificationTemplate(
			notificationTemplate);
	}

	@Override
	protected NotificationTemplate
			testPostNotificationTemplate_addPermissionsNotificationTemplate(
				NotificationTemplate notificationTemplate)
		throws Exception {

		return permissionsNotificationTemplateResource.postNotificationTemplate(
			notificationTemplate);
	}

	@Override
	protected NotificationTemplate
			testPutNotificationTemplateByExternalReferenceCode_addNotificationTemplate()
		throws Exception {

		return _postNotificationTemplate();
	}

	@Override
	protected NotificationTemplate
			testPutNotificationTemplatePermissionsPage_addNotificationTemplate()
		throws Exception {

		return _postNotificationTemplate();
	}

	private NotificationTemplate _postNotificationTemplate() throws Exception {
		return notificationTemplateResource.postNotificationTemplate(
			randomNotificationTemplate());
	}

	private void _testGetNotificationTemplatesPageWithFilter()
		throws Exception {

		NotificationTemplate notificationTemplate = _postNotificationTemplate();

		Page<NotificationTemplate> notificationTemplatesPage =
			notificationTemplateResource.getNotificationTemplatesPage(
				null,
				"externalReferenceCode eq '" +
					notificationTemplate.getExternalReferenceCode() + "'",
				Pagination.of(1, 10), null);

		Assert.assertEquals(1, notificationTemplatesPage.getTotalCount());

		assertEquals(
			Collections.singletonList(notificationTemplate),
			(List<NotificationTemplate>)notificationTemplatesPage.getItems());
	}

	private void _testPostNotificationTemplateCompletesEmptyTemplate()
		throws Exception {

		CommerceNotificationTemplate commerceNotificationTemplate = null;

		String externalReferenceCode = StringUtil.toLowerCase(
			RandomTestUtil.randomString());

		try (SafeCloseable safeCloseable =
				LazyReferencingThreadLocal.setEnabledWithSafeCloseable(true)) {

			commerceNotificationTemplate =
				_commerceNotificationTemplateLocalService.
					getOrAddEmptyCommerceNotificationTemplate(
						externalReferenceCode, _commerceChannel.getGroupId(),
						testCompany.getCompanyId(),
						TestPropsValues.getUserId());
		}

		Assert.assertEquals(
			WorkflowConstants.STATUS_EMPTY,
			commerceNotificationTemplate.getStatus());

		NotificationTemplate notificationTemplate =
			randomNotificationTemplate();

		notificationTemplate.setExternalReferenceCode(externalReferenceCode);

		NotificationTemplate postNotificationTemplate =
			notificationTemplateResource.postNotificationTemplate(
				notificationTemplate);

		Assert.assertEquals(
			Long.valueOf(
				commerceNotificationTemplate.
					getCommerceNotificationTemplateId()),
			postNotificationTemplate.getId());

		commerceNotificationTemplate =
			_commerceNotificationTemplateLocalService.
				getCommerceNotificationTemplate(
					commerceNotificationTemplate.
						getCommerceNotificationTemplateId());

		Assert.assertEquals(
			WorkflowConstants.STATUS_APPROVED,
			commerceNotificationTemplate.getStatus());
	}

	private void _testPostNotificationTemplateUpsertsByExternalReferenceCode()
		throws Exception {

		NotificationTemplate randomNotificationTemplate =
			randomNotificationTemplate();

		NotificationTemplate postNotificationTemplate =
			notificationTemplateResource.postNotificationTemplate(
				randomNotificationTemplate);

		randomNotificationTemplate.setName(RandomTestUtil.randomString());

		NotificationTemplate upsertNotificationTemplate =
			notificationTemplateResource.postNotificationTemplate(
				randomNotificationTemplate);

		Assert.assertEquals(
			postNotificationTemplate.getId(),
			upsertNotificationTemplate.getId());
		Assert.assertEquals(
			randomNotificationTemplate.getName(),
			upsertNotificationTemplate.getName());
	}

	private void _testPostNotificationTemplateWithAccountGroups()
		throws Exception {

		AccountGroup accountGroup = _accountGroupLocalService.addAccountGroup(
			null, TestPropsValues.getUserId(), RandomTestUtil.randomString(),
			RandomTestUtil.randomString(),
			ServiceContextTestUtil.getServiceContext(testGroup.getGroupId()));

		NotificationTemplate notificationTemplate =
			randomNotificationTemplate();

		notificationTemplate.setNotificationTemplateAccountGroups(
			new NotificationTemplateAccountGroup[] {
				new NotificationTemplateAccountGroup() {
					{
						accountGroupExternalReferenceCode =
							accountGroup.getExternalReferenceCode();
					}
				}
			});

		notificationTemplateResource.postNotificationTemplate(
			notificationTemplate);

		NotificationTemplate getNotificationTemplate =
			notificationTemplateResource.
				getNotificationTemplateByExternalReferenceCode(
					notificationTemplate.getExternalReferenceCode());

		NotificationTemplateAccountGroup[] notificationTemplateAccountGroups =
			getNotificationTemplate.getNotificationTemplateAccountGroups();

		Assert.assertEquals(
			Long.valueOf(accountGroup.getAccountGroupId()),
			notificationTemplateAccountGroups[0].getAccountGroupId());
		Assert.assertEquals(
			Arrays.toString(notificationTemplateAccountGroups), 1,
			notificationTemplateAccountGroups.length);

		notificationTemplateResource.postNotificationTemplate(
			notificationTemplate);

		getNotificationTemplate =
			notificationTemplateResource.
				getNotificationTemplateByExternalReferenceCode(
					notificationTemplate.getExternalReferenceCode());

		notificationTemplateAccountGroups =
			getNotificationTemplate.getNotificationTemplateAccountGroups();

		Assert.assertEquals(
			Arrays.toString(notificationTemplateAccountGroups), 1,
			notificationTemplateAccountGroups.length);

		notificationTemplate.setNotificationTemplateAccountGroups(
			new NotificationTemplateAccountGroup[] {
				new NotificationTemplateAccountGroup() {
					{
						accountGroupExternalReferenceCode =
							StringUtil.toLowerCase(
								RandomTestUtil.randomString());
					}
				}
			});

		try {
			notificationTemplateResource.postNotificationTemplate(
				notificationTemplate);

			Assert.fail();
		}
		catch (Problem.ProblemException problemException) {
			Problem problem = problemException.getProblem();

			Assert.assertEquals("NOT_FOUND", problem.getStatus());
		}
	}

	@Inject
	private AccountGroupLocalService _accountGroupLocalService;

	private CommerceChannel _commerceChannel;

	@Inject
	private CommerceNotificationTemplateLocalService
		_commerceNotificationTemplateLocalService;

}