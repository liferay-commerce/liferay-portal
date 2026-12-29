/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.resource.v1_0.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CommerceChannelLocalService;
import com.liferay.commerce.service.CommerceOrderTypeLocalService;
import com.liferay.commerce.term.constants.CommerceTermEntryConstants;
import com.liferay.commerce.term.model.CommerceTermEntry;
import com.liferay.commerce.term.service.CommerceTermEntryLocalService;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.exportimport.kernel.lar.ExportImportThreadLocal;
import com.liferay.exportimport.report.constants.ExportImportReportEntryConstants;
import com.liferay.exportimport.report.model.ExportImportReportEntry;
import com.liferay.exportimport.report.service.ExportImportReportEntryLocalService;
import com.liferay.headless.batch.engine.client.dto.v1_0.ExportTask;
import com.liferay.headless.batch.engine.client.dto.v1_0.ImportTask;
import com.liferay.headless.batch.engine.client.resource.v1_0.ExportTaskResource;
import com.liferay.headless.batch.engine.client.resource.v1_0.ImportTaskResource;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.PaymentMethodGroupRel;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.PaymentMethodGroupRelOrderType;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.PaymentMethodGroupRelTerm;
import com.liferay.headless.commerce.admin.channel.client.http.HttpInvoker;
import com.liferay.headless.commerce.admin.channel.client.pagination.Page;
import com.liferay.headless.commerce.admin.channel.client.pagination.Pagination;
import com.liferay.headless.commerce.admin.channel.client.problem.Problem;
import com.liferay.headless.commerce.admin.channel.client.resource.v1_0.PaymentMethodGroupRelResource;
import com.liferay.headless.commerce.core.util.LanguageUtils;
import com.liferay.petra.function.UnsafeRunnable;
import com.liferay.petra.io.unsync.UnsyncByteArrayInputStream;
import com.liferay.petra.lang.CentralizedThreadLocal;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.servlet.HttpHeaders;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.ContentTypes;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.PropsValues;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.rule.Inject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.zip.ZipInputStream;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Lianne Louie
 */
@RunWith(Arquillian.class)
public class PaymentMethodGroupRelResourceTest
	extends BasePaymentMethodGroupRelResourceTestCase {

	@Before
	@Override
	public void setUp() throws Exception {
		super.setUp();

		_commerceCurrency = CommerceCurrencyTestUtil.addCommerceCurrency(
			testGroup.getCompanyId());

		_commerceChannel = CommerceTestUtil.addCommerceChannel(
			testGroup.getGroupId(), _commerceCurrency.getCode());
	}

	@Override
	@Test
	public void testGetChannelByExternalReferenceCodePaymentMethodGroupRel()
		throws Exception {

		super.testGetChannelByExternalReferenceCodePaymentMethodGroupRel();

		_testGetChannelByExternalReferenceCodePaymentMethodGroupRelWithExportInProcess();
		_testGetChannelByExternalReferenceCodePaymentMethodGroupRelWithoutPermission();
	}

	@Override
	@Test
	public void testGetChannelPaymentMethodGroupRelsPage() throws Exception {
		super.testGetChannelPaymentMethodGroupRelsPage();

		_testGetChannelPaymentMethodGroupRelsPageWithExportTask();
	}

	@Override
	@Test
	public void testPatchChannelByExternalReferenceCodePaymentMethodGroupRel()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			_postChannelPaymentMethodGroupRel(
				_randomPaymentMethodGroupRelWithQualifiers());

		PaymentMethodGroupRel patchPaymentMethodGroupRel =
			new PaymentMethodGroupRel() {
				{
					priority = RandomTestUtil.randomDouble();
				}
			};

		paymentMethodGroupRelResource.
			patchChannelByExternalReferenceCodePaymentMethodGroupRel(
				_commerceChannel.getExternalReferenceCode(),
				postPaymentMethodGroupRel.getPaymentIntegrationKey(),
				patchPaymentMethodGroupRel);

		PaymentMethodGroupRel expectedPaymentMethodGroupRel =
			postPaymentMethodGroupRel.clone();

		expectedPaymentMethodGroupRel.setPriority(
			patchPaymentMethodGroupRel.getPriority());

		PaymentMethodGroupRel getPaymentMethodGroupRel =
			_getPaymentMethodGroupRel(postPaymentMethodGroupRel);

		assertEquals(expectedPaymentMethodGroupRel, getPaymentMethodGroupRel);
		assertValid(getPaymentMethodGroupRel);

		_assertQualifiers(postPaymentMethodGroupRel, getPaymentMethodGroupRel);

		_testPatchChannelByExternalReferenceCodePaymentMethodGroupRelWithEmptyQualifiers();
	}

	@Override
	@Test
	public void testPostChannelPaymentMethodGroupRel() throws Exception {
		super.testPostChannelPaymentMethodGroupRel();

		_testPostChannelPaymentMethodGroupRelWithBatch();
		_testPostChannelPaymentMethodGroupRelWithExistingPaymentIntegrationKey();
		_testPostChannelPaymentMethodGroupRelWithImportInProcess();
		_testPostChannelPaymentMethodGroupRelWithoutName();
		_testPostChannelPaymentMethodGroupRelWithoutPaymentIntegrationKey();
		_testPostChannelPaymentMethodGroupRelWithoutPermission();
	}

	@Override
	@Test
	public void testPutChannelByExternalReferenceCodePaymentMethodGroupRel()
		throws Exception {

		PaymentMethodGroupRel randomPaymentMethodGroupRel1 =
			randomPaymentMethodGroupRel();

		PaymentMethodGroupRel putPaymentMethodGroupRel1 =
			_putPaymentMethodGroupRel(
				randomPaymentMethodGroupRel1.getPaymentIntegrationKey(),
				randomPaymentMethodGroupRel1);

		assertEquals(randomPaymentMethodGroupRel1, putPaymentMethodGroupRel1);
		assertValid(putPaymentMethodGroupRel1);

		PaymentMethodGroupRel randomPaymentMethodGroupRel2 =
			randomPaymentMethodGroupRel();

		PaymentMethodGroupRel putPaymentMethodGroupRel2 =
			_putPaymentMethodGroupRel(
				randomPaymentMethodGroupRel1.getPaymentIntegrationKey(),
				randomPaymentMethodGroupRel2);

		Assert.assertEquals(
			putPaymentMethodGroupRel1.getId(),
			putPaymentMethodGroupRel2.getId());

		randomPaymentMethodGroupRel2.setPaymentIntegrationKey(
			randomPaymentMethodGroupRel1.getPaymentIntegrationKey());

		assertEquals(randomPaymentMethodGroupRel2, putPaymentMethodGroupRel2);
		assertValid(putPaymentMethodGroupRel2);

		_testPutChannelByExternalReferenceCodePaymentMethodGroupRelWithUnknownQualifiers();
		_testPutChannelByExternalReferenceCodePaymentMethodGroupRelWithoutName();
		_testPutChannelByExternalReferenceCodePaymentMethodGroupRelWithoutTypeSettings();
	}

	@Override
	protected String[] getAdditionalAssertFieldNames() {
		return new String[] {
			"active", "description", "name", "paymentIntegrationKey",
			"priority", "typeSettings"
		};
	}

	@Override
	protected PaymentMethodGroupRel randomPaymentMethodGroupRel()
		throws Exception {

		PaymentMethodGroupRel paymentMethodGroupRel =
			super.randomPaymentMethodGroupRel();

		paymentMethodGroupRel.setDescription(_randomLanguageIdMap());
		paymentMethodGroupRel.setName(_randomLanguageIdMap());
		paymentMethodGroupRel.setTypeSettings(
			HashMapBuilder.put(
				"a" + RandomTestUtil.randomString(),
				RandomTestUtil.randomString()
			).put(
				"b" + RandomTestUtil.randomString(),
				RandomTestUtil.randomString()
			).build());

		return paymentMethodGroupRel;
	}

	@Override
	protected PaymentMethodGroupRel
			testDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel()
		throws Exception {

		return _postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel());
	}

	@Override
	protected String
			testDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode()
		throws Exception {

		return _commerceChannel.getExternalReferenceCode();
	}

	@Override
	protected PaymentMethodGroupRel
			testGetChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel()
		throws Exception {

		return _postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel());
	}

	@Override
	protected String
			testGetChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode()
		throws Exception {

		return _commerceChannel.getExternalReferenceCode();
	}

	@Override
	protected PaymentMethodGroupRel
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				String externalReferenceCode,
				PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		return paymentMethodGroupRelResource.
			postChannelByExternalReferenceCodePaymentMethodGroupRel(
				externalReferenceCode, paymentMethodGroupRel);
	}

	@Override
	protected String
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_getExternalReferenceCode()
		throws Exception {

		return _commerceChannel.getExternalReferenceCode();
	}

	@Override
	protected Long testGetChannelPaymentMethodGroupRelsPage_getChannelId()
		throws Exception {

		return _commerceChannel.getCommerceChannelId();
	}

	@Override
	protected Long testGraphQLChannelPaymentMethodGroupRel_getChannelId()
		throws Exception {

		return _commerceChannel.getCommerceChannelId();
	}

	@Override
	protected String
			testGraphQLDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode()
		throws Exception {

		return _commerceChannel.getExternalReferenceCode();
	}

	@Override
	protected String
			testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode()
		throws Exception {

		return _commerceChannel.getExternalReferenceCode();
	}

	@Override
	protected PaymentMethodGroupRel
			testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRelsPageChannelPaymentMethodGroupRel_addPaymentMethodGroupRel(
				String externalReferenceCode,
				PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		return paymentMethodGroupRelResource.
			postChannelByExternalReferenceCodePaymentMethodGroupRel(
				externalReferenceCode, paymentMethodGroupRel);
	}

	@Override
	protected PaymentMethodGroupRel
			testGraphQLPaymentMethodGroupRel_addPaymentMethodGroupRel()
		throws Exception {

		return _postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel());
	}

	@Override
	protected Long
			testGraphQLPostChannelByExternalReferenceCodePaymentMethodGroupRel_getChannelId()
		throws Exception {

		return _commerceChannel.getCommerceChannelId();
	}

	@Override
	protected Long testGraphQLPostChannelPaymentMethodGroupRel_getChannelId()
		throws Exception {

		return _commerceChannel.getCommerceChannelId();
	}

	@Override
	protected PaymentMethodGroupRel
			testPostChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel(
				PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		return paymentMethodGroupRelResource.
			postChannelByExternalReferenceCodePaymentMethodGroupRel(
				_commerceChannel.getExternalReferenceCode(),
				paymentMethodGroupRel);
	}

	@Override
	protected PaymentMethodGroupRel
			testPutChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel()
		throws Exception {

		return _postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel());
	}

	@Override
	protected String
			testPutChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode()
		throws Exception {

		return _commerceChannel.getExternalReferenceCode();
	}

	private CommerceOrderType _addCommerceOrderType() throws Exception {
		CommerceOrderType commerceOrderType =
			_commerceOrderTypeLocalService.addCommerceOrderType(
				RandomTestUtil.randomString(), TestPropsValues.getUserId(),
				RandomTestUtil.randomLocaleStringMap(),
				RandomTestUtil.randomLocaleStringMap(), true, 1, 1, 2026, 0, 0,
				0, 0, 0, 0, 0, 0, true,
				ServiceContextTestUtil.getServiceContext(
					testGroup.getGroupId()));

		_commerceOrderTypes.add(commerceOrderType);

		return commerceOrderType;
	}

	private CommerceTermEntry _addCommerceTermEntry() throws Exception {
		CommerceTermEntry commerceTermEntry =
			_commerceTermEntryLocalService.addCommerceTermEntry(
				RandomTestUtil.randomString(), TestPropsValues.getUserId(),
				true, RandomTestUtil.randomLocaleStringMap(), 1, 1, 2026, 0, 0,
				0, 0, 0, 0, 0, true, RandomTestUtil.randomLocaleStringMap(),
				RandomTestUtil.randomString(), RandomTestUtil.randomDouble(),
				CommerceTermEntryConstants.TYPE_PAYMENT_TERMS, null,
				ServiceContextTestUtil.getServiceContext(
					testGroup.getGroupId()));

		_commerceTermEntries.add(commerceTermEntry);

		return commerceTermEntry;
	}

	private User _addUser(String... actionIds) throws Exception {
		User user = UserTestUtil.addUser(testCompany);

		_userLocalService.updatePassword(
			user.getUserId(), PropsValues.DEFAULT_ADMIN_PASSWORD,
			PropsValues.DEFAULT_ADMIN_PASSWORD, false, true);

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		_roles.add(role);

		_resourcePermissionLocalService.setResourcePermissions(
			testCompany.getCompanyId(), CommerceChannel.class.getName(),
			ResourceConstants.SCOPE_INDIVIDUAL,
			String.valueOf(_commerceChannel.getCommerceChannelId()),
			role.getRoleId(), actionIds);

		_userLocalService.addRoleUser(role.getRoleId(), user.getUserId());

		_users.add(user);

		return user;
	}

	private void _assertExportImportReportEntry(
		CommerceChannel commerceChannel,
		PaymentMethodGroupRel paymentMethodGroupRel, String typeSettingsKeys) {

		List<ExportImportReportEntry> exportImportReportEntries =
			ListUtil.filter(
				_exportImportReportEntryLocalService.
					getExportImportReportEntries(testCompany.getCompanyId(), 0),
				exportImportReportEntry -> Objects.equals(
					exportImportReportEntry.getClassExternalReferenceCode(),
					commerceChannel.getExternalReferenceCode() +
						StringPool.POUND +
							paymentMethodGroupRel.getPaymentIntegrationKey()));

		ExportImportReportEntry exportImportReportEntry =
			exportImportReportEntries.get(0);

		Assert.assertEquals(
			ExportImportReportEntryConstants.TYPE_WARNING,
			exportImportReportEntry.getType());

		String errorMessage = exportImportReportEntry.getErrorMessage();

		Assert.assertTrue(errorMessage.endsWith(": " + typeSettingsKeys + "."));

		_exportImportReportEntryLocalService.deleteExportImportReportEntry(
			exportImportReportEntry);

		Assert.assertEquals(
			exportImportReportEntries.toString(), 1,
			exportImportReportEntries.size());
	}

	private Problem _assertProblem(
		String status, UnsafeRunnable<Exception> unsafeRunnable) {

		Problem.ProblemException problemException = Assert.assertThrows(
			Problem.ProblemException.class, unsafeRunnable::run);

		Problem problem = problemException.getProblem();

		Assert.assertEquals(status, problem.getStatus());

		return problem;
	}

	private void _assertQualifiers(
		PaymentMethodGroupRel expectedPaymentMethodGroupRel,
		PaymentMethodGroupRel actualPaymentMethodGroupRel) {

		Assert.assertArrayEquals(
			expectedPaymentMethodGroupRel.getPaymentMethodGroupRelOrderTypes(),
			actualPaymentMethodGroupRel.getPaymentMethodGroupRelOrderTypes());
		Assert.assertArrayEquals(
			expectedPaymentMethodGroupRel.getPaymentMethodGroupRelTerms(),
			actualPaymentMethodGroupRel.getPaymentMethodGroupRelTerms());
	}

	private void _assertUnknownQualifiers(
			PaymentMethodGroupRel postPaymentMethodGroupRel,
			PaymentMethodGroupRel randomPaymentMethodGroupRel)
		throws Exception {

		assertHttpResponseStatusCode(
			404,
			paymentMethodGroupRelResource.
				putChannelByExternalReferenceCodePaymentMethodGroupRelHttpResponse(
					_commerceChannel.getExternalReferenceCode(),
					postPaymentMethodGroupRel.getPaymentIntegrationKey(),
					randomPaymentMethodGroupRel));

		PaymentMethodGroupRel getPaymentMethodGroupRel =
			_getPaymentMethodGroupRel(postPaymentMethodGroupRel);

		assertEquals(postPaymentMethodGroupRel, getPaymentMethodGroupRel);

		_assertQualifiers(postPaymentMethodGroupRel, getPaymentMethodGroupRel);
	}

	private Map<String, String> _getBlankTypeSettings(
		PaymentMethodGroupRel paymentMethodGroupRel) {

		Map<String, String> typeSettings = HashMapBuilder.putAll(
			paymentMethodGroupRel.getTypeSettings()
		).build();

		typeSettings.replaceAll((key, value) -> StringPool.BLANK);

		return typeSettings;
	}

	private PaymentMethodGroupRel _getPaymentMethodGroupRel(
			PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		return paymentMethodGroupRelResource.
			getChannelByExternalReferenceCodePaymentMethodGroupRel(
				_commerceChannel.getExternalReferenceCode(),
				paymentMethodGroupRel.getPaymentIntegrationKey());
	}

	private PaymentMethodGroupRelResource _getPaymentMethodGroupRelResource(
		User user) {

		return PaymentMethodGroupRelResource.builder(
		).authentication(
			user.getEmailAddress(), PropsValues.DEFAULT_ADMIN_PASSWORD
		).endpoint(
			testCompany.getVirtualHostname(),
			PortalUtil.getPortalServerPort(false), "http"
		).locale(
			LocaleUtil.getDefault()
		).build();
	}

	private PaymentMethodGroupRel _postChannelPaymentMethodGroupRel(
			PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		return paymentMethodGroupRelResource.postChannelPaymentMethodGroupRel(
			_commerceChannel.getCommerceChannelId(), paymentMethodGroupRel);
	}

	private PaymentMethodGroupRel _putPaymentMethodGroupRel(
			String paymentIntegrationKey,
			PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		return paymentMethodGroupRelResource.
			putChannelByExternalReferenceCodePaymentMethodGroupRel(
				_commerceChannel.getExternalReferenceCode(),
				paymentIntegrationKey, paymentMethodGroupRel);
	}

	private Map<String, String> _randomLanguageIdMap() {
		return LanguageUtils.getLanguageIdMap(
			Collections.singletonMap(
				LocaleUtil.US, RandomTestUtil.randomString()));
	}

	private PaymentMethodGroupRel _randomPaymentMethodGroupRelWithQualifiers()
		throws Exception {

		PaymentMethodGroupRel paymentMethodGroupRel =
			randomPaymentMethodGroupRel();

		CommerceOrderType commerceOrderType = _addCommerceOrderType();
		CommerceTermEntry commerceTermEntry = _addCommerceTermEntry();

		paymentMethodGroupRel.setPaymentMethodGroupRelOrderTypes(
			new PaymentMethodGroupRelOrderType[] {
				new PaymentMethodGroupRelOrderType() {
					{
						orderTypeExternalReferenceCode =
							commerceOrderType.getExternalReferenceCode();
					}
				}
			});
		paymentMethodGroupRel.setPaymentMethodGroupRelTerms(
			new PaymentMethodGroupRelTerm[] {
				new PaymentMethodGroupRelTerm() {
					{
						termExternalReferenceCode =
							commerceTermEntry.getExternalReferenceCode();
					}
				}
			});

		return paymentMethodGroupRel;
	}

	private SafeCloseable _setExportImportThreadLocalWithSafeCloseable(
		String fieldName) {

		CentralizedThreadLocal<Boolean> centralizedThreadLocal =
			ReflectionTestUtil.getFieldValue(
				ExportImportThreadLocal.class, fieldName);

		Boolean originalValue = centralizedThreadLocal.get();

		centralizedThreadLocal.set(true);

		Supplier<Boolean> originalSupplier =
			ReflectionTestUtil.getAndSetFieldValue(
				centralizedThreadLocal, "_supplier", () -> true);

		return () -> {
			centralizedThreadLocal.set(originalValue);

			ReflectionTestUtil.setFieldValue(
				centralizedThreadLocal, "_supplier", originalSupplier);
		};
	}

	private void _testGetChannelByExternalReferenceCodePaymentMethodGroupRelWithExportInProcess()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			_postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel());

		try (SafeCloseable safeCloseable =
				_setExportImportThreadLocalWithSafeCloseable(
					"_portletExportInProcess")) {

			PaymentMethodGroupRel getPaymentMethodGroupRel =
				_getPaymentMethodGroupRel(postPaymentMethodGroupRel);

			Assert.assertEquals(
				_getBlankTypeSettings(postPaymentMethodGroupRel),
				getPaymentMethodGroupRel.getTypeSettings());
		}
	}

	private void _testGetChannelByExternalReferenceCodePaymentMethodGroupRelWithoutPermission()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			_postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel());

		PaymentMethodGroupRelResource userPaymentMethodGroupRelResource1 =
			_getPaymentMethodGroupRelResource(_addUser(ActionKeys.VIEW));

		_assertProblem(
			"NOT_FOUND",
			() ->
				userPaymentMethodGroupRelResource1.
					getChannelByExternalReferenceCodePaymentMethodGroupRel(
						_commerceChannel.getExternalReferenceCode(),
						postPaymentMethodGroupRel.getPaymentIntegrationKey()));
		_assertProblem(
			"NOT_FOUND",
			() ->
				userPaymentMethodGroupRelResource1.
					getChannelPaymentMethodGroupRelsPage(
						_commerceChannel.getCommerceChannelId(),
						Pagination.of(1, 10)));

		PaymentMethodGroupRelResource userPaymentMethodGroupRelResource2 =
			_getPaymentMethodGroupRelResource(
				_addUser(ActionKeys.UPDATE, ActionKeys.VIEW));

		assertEquals(
			postPaymentMethodGroupRel,
			userPaymentMethodGroupRelResource2.
				getChannelByExternalReferenceCodePaymentMethodGroupRel(
					_commerceChannel.getExternalReferenceCode(),
					postPaymentMethodGroupRel.getPaymentIntegrationKey()));

		Page<PaymentMethodGroupRel> page =
			userPaymentMethodGroupRelResource2.
				getChannelPaymentMethodGroupRelsPage(
					_commerceChannel.getCommerceChannelId(),
					Pagination.of(1, 10));

		assertContains(
			postPaymentMethodGroupRel,
			(List<PaymentMethodGroupRel>)page.getItems());
	}

	private void _testGetChannelPaymentMethodGroupRelsPageWithExportTask()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			_postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel());

		ExportTaskResource exportTaskResource = ExportTaskResource.builder(
		).authentication(
			"test@liferay.com", PropsValues.DEFAULT_ADMIN_PASSWORD
		).header(
			HttpHeaders.ACCEPT, ContentTypes.APPLICATION_JSON
		).parameter(
			"channelId", String.valueOf(_commerceChannel.getCommerceChannelId())
		).build();

		ExportTask exportTask = exportTaskResource.postExportTask(
			com.liferay.headless.commerce.admin.channel.dto.v1_0.
				PaymentMethodGroupRel.class.getName(),
			"json", null, null, null, null, null);

		while (!Objects.equals(
					exportTask.getExecuteStatusAsString(), "COMPLETED")) {

			Assert.assertNotEquals(
				exportTask.getErrorMessage(), "FAILED",
				exportTask.getExecuteStatusAsString());

			Thread.sleep(100);

			exportTask = exportTaskResource.getExportTask(exportTask.getId());
		}

		ExportTaskResource contentExportTaskResource =
			ExportTaskResource.builder(
			).authentication(
				"test@liferay.com", PropsValues.DEFAULT_ADMIN_PASSWORD
			).header(
				HttpHeaders.ACCEPT, ContentTypes.APPLICATION_OCTET_STREAM
			).build();

		com.liferay.headless.batch.engine.client.http.HttpInvoker.HttpResponse
			batchEngineHttpResponse =
				contentExportTaskResource.getExportTaskContentHttpResponse(
					exportTask.getId());

		try (ZipInputStream zipInputStream = new ZipInputStream(
				new UnsyncByteArrayInputStream(
					batchEngineHttpResponse.getBinaryContent()))) {

			zipInputStream.getNextEntry();

			JSONArray jsonArray = JSONFactoryUtil.createJSONArray(
				StringUtil.read(zipInputStream));

			JSONObject typeSettingsJSONObject = null;

			for (int i = 0; i < jsonArray.length(); i++) {
				JSONObject jsonObject = jsonArray.getJSONObject(i);

				if (!Objects.equals(
						jsonObject.getString("paymentIntegrationKey"),
						postPaymentMethodGroupRel.getPaymentIntegrationKey())) {

					continue;
				}

				typeSettingsJSONObject = jsonObject.getJSONObject(
					"typeSettings");
			}

			Assert.assertEquals(
				_getBlankTypeSettings(postPaymentMethodGroupRel),
				typeSettingsJSONObject.toMap());
		}
	}

	private void _testPatchChannelByExternalReferenceCodePaymentMethodGroupRelWithEmptyQualifiers()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			_postChannelPaymentMethodGroupRel(
				_randomPaymentMethodGroupRelWithQualifiers());

		PaymentMethodGroupRel patchPaymentMethodGroupRel =
			paymentMethodGroupRelResource.
				patchChannelByExternalReferenceCodePaymentMethodGroupRel(
					_commerceChannel.getExternalReferenceCode(),
					postPaymentMethodGroupRel.getPaymentIntegrationKey(),
					new PaymentMethodGroupRel() {
						{
							paymentMethodGroupRelOrderTypes =
								new PaymentMethodGroupRelOrderType[0];
						}
					});

		PaymentMethodGroupRel expectedPaymentMethodGroupRel =
			postPaymentMethodGroupRel.clone();

		expectedPaymentMethodGroupRel.setPaymentMethodGroupRelOrderTypes(
			new PaymentMethodGroupRelOrderType[0]);

		_assertQualifiers(
			expectedPaymentMethodGroupRel, patchPaymentMethodGroupRel);
	}

	private void _testPostChannelPaymentMethodGroupRelWithBatch()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			_postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel());

		PaymentMethodGroupRel randomPaymentMethodGroupRel =
			postPaymentMethodGroupRel.clone();

		randomPaymentMethodGroupRel.setPriority(RandomTestUtil.randomDouble());
		randomPaymentMethodGroupRel.setTypeSettings(
			_getBlankTypeSettings(postPaymentMethodGroupRel));

		HttpInvoker.HttpResponse httpResponse =
			paymentMethodGroupRelResource.
				postChannelPaymentMethodGroupRelBatchHttpResponse(
					_commerceChannel.getCommerceChannelId(), null,
					JSONFactoryUtil.createJSONArray(
						"[" + randomPaymentMethodGroupRel + "]"));

		ImportTask importTask = ImportTask.toDTO(httpResponse.getContent());

		ImportTaskResource importTaskResource = ImportTaskResource.builder(
		).authentication(
			"test@liferay.com", PropsValues.DEFAULT_ADMIN_PASSWORD
		).header(
			HttpHeaders.ACCEPT, ContentTypes.APPLICATION_JSON
		).build();

		while (!Objects.equals(
					importTask.getExecuteStatusAsString(), "COMPLETED")) {

			Assert.assertNotEquals(
				importTask.getErrorMessage(), "FAILED",
				importTask.getExecuteStatusAsString());

			Thread.sleep(100);

			importTask = importTaskResource.getImportTask(importTask.getId());
		}

		randomPaymentMethodGroupRel.setTypeSettings(
			postPaymentMethodGroupRel.getTypeSettings());

		assertEquals(
			randomPaymentMethodGroupRel,
			_getPaymentMethodGroupRel(postPaymentMethodGroupRel));
	}

	private void _testPostChannelPaymentMethodGroupRelWithExistingPaymentIntegrationKey()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel1 =
			_postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel());

		PaymentMethodGroupRel randomPaymentMethodGroupRel =
			randomPaymentMethodGroupRel();

		randomPaymentMethodGroupRel.setPaymentIntegrationKey(
			postPaymentMethodGroupRel1.getPaymentIntegrationKey());

		PaymentMethodGroupRel postPaymentMethodGroupRel2 =
			_postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel);

		Assert.assertEquals(
			postPaymentMethodGroupRel1.getId(),
			postPaymentMethodGroupRel2.getId());
		assertEquals(randomPaymentMethodGroupRel, postPaymentMethodGroupRel2);
	}

	private void _testPostChannelPaymentMethodGroupRelWithImportInProcess()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			_postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel());

		PaymentMethodGroupRel randomPaymentMethodGroupRel =
			postPaymentMethodGroupRel.clone();

		String typeSettingsKey = RandomTestUtil.randomString();

		randomPaymentMethodGroupRel.setTypeSettings(
			HashMapBuilder.putAll(
				_getBlankTypeSettings(postPaymentMethodGroupRel)
			).put(
				typeSettingsKey, StringPool.BLANK
			).build());

		CommerceChannel commerceChannel = CommerceTestUtil.addCommerceChannel(
			testGroup.getGroupId(), _commerceCurrency.getCode());

		try (SafeCloseable safeCloseable =
				_setExportImportThreadLocalWithSafeCloseable(
					"_portletImportInProcess")) {

			assertEquals(
				postPaymentMethodGroupRel,
				_postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel));

			paymentMethodGroupRelResource.postChannelPaymentMethodGroupRel(
				commerceChannel.getCommerceChannelId(),
				randomPaymentMethodGroupRel);
		}

		_assertExportImportReportEntry(
			_commerceChannel, postPaymentMethodGroupRel, typeSettingsKey);

		Map<String, String> typeSettings =
			randomPaymentMethodGroupRel.getTypeSettings();

		_assertExportImportReportEntry(
			commerceChannel, postPaymentMethodGroupRel,
			StringUtil.merge(
				ListUtil.sort(new ArrayList<>(typeSettings.keySet())),
				StringPool.COMMA_AND_SPACE));

		_commerceChannelLocalService.deleteCommerceChannel(commerceChannel);
	}

	private void _testPostChannelPaymentMethodGroupRelWithoutName()
		throws Exception {

		PaymentMethodGroupRel randomPaymentMethodGroupRel =
			randomPaymentMethodGroupRel();

		randomPaymentMethodGroupRel.setName((Map<String, String>)null);

		Problem problem = _assertProblem(
			"BAD_REQUEST",
			() -> _postChannelPaymentMethodGroupRel(
				randomPaymentMethodGroupRel));

		Assert.assertEquals(
			"The payment method name is invalid.", problem.getTitle());
	}

	private void _testPostChannelPaymentMethodGroupRelWithoutPaymentIntegrationKey()
		throws Exception {

		PaymentMethodGroupRel randomPaymentMethodGroupRel =
			randomPaymentMethodGroupRel();

		randomPaymentMethodGroupRel.setPaymentIntegrationKey((String)null);

		Problem problem = _assertProblem(
			"BAD_REQUEST",
			() -> _postChannelPaymentMethodGroupRel(
				randomPaymentMethodGroupRel));

		Assert.assertEquals(
			"The payment integration key is invalid.", problem.getTitle());
	}

	private void _testPostChannelPaymentMethodGroupRelWithoutPermission()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			_postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel());

		PaymentMethodGroupRelResource userPaymentMethodGroupRelResource =
			_getPaymentMethodGroupRelResource(_addUser(ActionKeys.VIEW));

		_assertProblem(
			"FORBIDDEN",
			() ->
				userPaymentMethodGroupRelResource.
					postChannelPaymentMethodGroupRel(
						_commerceChannel.getCommerceChannelId(),
						randomPaymentMethodGroupRel()));
		_assertProblem(
			"FORBIDDEN",
			() ->
				userPaymentMethodGroupRelResource.
					putChannelByExternalReferenceCodePaymentMethodGroupRel(
						_commerceChannel.getExternalReferenceCode(),
						postPaymentMethodGroupRel.getPaymentIntegrationKey(),
						randomPaymentMethodGroupRel()));

		assertEquals(
			postPaymentMethodGroupRel,
			_getPaymentMethodGroupRel(postPaymentMethodGroupRel));
	}

	private void _testPutChannelByExternalReferenceCodePaymentMethodGroupRelWithUnknownQualifiers()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			_postChannelPaymentMethodGroupRel(
				_randomPaymentMethodGroupRelWithQualifiers());

		PaymentMethodGroupRel randomPaymentMethodGroupRel1 =
			randomPaymentMethodGroupRel();

		randomPaymentMethodGroupRel1.setPaymentMethodGroupRelOrderTypes(
			new PaymentMethodGroupRelOrderType[] {
				new PaymentMethodGroupRelOrderType() {
					{
						orderTypeExternalReferenceCode =
							RandomTestUtil.randomString();
					}
				}
			});

		PaymentMethodGroupRel randomPaymentMethodGroupRel2 =
			randomPaymentMethodGroupRel();

		randomPaymentMethodGroupRel2.setPaymentMethodGroupRelTerms(
			new PaymentMethodGroupRelTerm[] {
				new PaymentMethodGroupRelTerm() {
					{
						termExternalReferenceCode =
							RandomTestUtil.randomString();
					}
				}
			});

		_assertUnknownQualifiers(
			postPaymentMethodGroupRel, randomPaymentMethodGroupRel1);
		_assertUnknownQualifiers(
			postPaymentMethodGroupRel, randomPaymentMethodGroupRel2);
	}

	private void _testPutChannelByExternalReferenceCodePaymentMethodGroupRelWithoutName()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			_postChannelPaymentMethodGroupRel(randomPaymentMethodGroupRel());

		Problem problem = _assertProblem(
			"BAD_REQUEST",
			() -> _putPaymentMethodGroupRel(
				postPaymentMethodGroupRel.getPaymentIntegrationKey(),
				new PaymentMethodGroupRel()));

		Assert.assertEquals(
			"The payment method name is invalid.", problem.getTitle());

		assertEquals(
			postPaymentMethodGroupRel,
			_getPaymentMethodGroupRel(postPaymentMethodGroupRel));
	}

	private void _testPutChannelByExternalReferenceCodePaymentMethodGroupRelWithoutTypeSettings()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			_postChannelPaymentMethodGroupRel(
				_randomPaymentMethodGroupRelWithQualifiers());

		PaymentMethodGroupRel putPaymentMethodGroupRel =
			_putPaymentMethodGroupRel(
				postPaymentMethodGroupRel.getPaymentIntegrationKey(),
				new PaymentMethodGroupRel() {
					{
						name = _randomLanguageIdMap();
					}
				});

		Assert.assertEquals(
			Collections.emptyMap(), putPaymentMethodGroupRel.getDescription());
		Assert.assertEquals(
			postPaymentMethodGroupRel.getTypeSettings(),
			putPaymentMethodGroupRel.getTypeSettings());

		_assertQualifiers(postPaymentMethodGroupRel, putPaymentMethodGroupRel);
	}

	@DeleteAfterTestRun
	private CommerceChannel _commerceChannel;

	@Inject
	private CommerceChannelLocalService _commerceChannelLocalService;

	@DeleteAfterTestRun
	private CommerceCurrency _commerceCurrency;

	@Inject
	private CommerceOrderTypeLocalService _commerceOrderTypeLocalService;

	@DeleteAfterTestRun
	private List<CommerceOrderType> _commerceOrderTypes = new ArrayList<>();

	@DeleteAfterTestRun
	private List<CommerceTermEntry> _commerceTermEntries = new ArrayList<>();

	@Inject
	private CommerceTermEntryLocalService _commerceTermEntryLocalService;

	@Inject
	private ExportImportReportEntryLocalService
		_exportImportReportEntryLocalService;

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	@DeleteAfterTestRun
	private List<Role> _roles = new ArrayList<>();

	@Inject
	private UserLocalService _userLocalService;

	@DeleteAfterTestRun
	private List<User> _users = new ArrayList<>();

}