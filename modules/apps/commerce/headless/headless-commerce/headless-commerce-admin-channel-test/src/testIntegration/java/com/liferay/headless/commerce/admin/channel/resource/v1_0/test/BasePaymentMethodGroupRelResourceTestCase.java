/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.resource.v1_0.test;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.util.ISO8601DateFormat;

import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.PaymentMethodGroupRel;
import com.liferay.headless.commerce.admin.channel.client.http.HttpInvoker;
import com.liferay.headless.commerce.admin.channel.client.pagination.Page;
import com.liferay.headless.commerce.admin.channel.client.pagination.Pagination;
import com.liferay.headless.commerce.admin.channel.client.resource.v1_0.PaymentMethodGroupRelResource;
import com.liferay.headless.commerce.admin.channel.client.serdes.v1_0.PaymentMethodGroupRelSerDes;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.reflect.ReflectionUtil;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONDeserializer;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.service.CompanyLocalServiceUtil;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.JAXRSWhiteboardTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.DateUtil;
import com.liferay.portal.kernel.util.FastDateFormatFactoryUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.PropsValues;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.odata.entity.EntityField;
import com.liferay.portal.odata.entity.EntityModel;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.vulcan.resource.EntityModelResource;

import jakarta.annotation.Generated;

import jakarta.ws.rs.core.MultivaluedHashMap;

import java.lang.reflect.Method;

import java.text.Format;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TimeZone;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Andrea Sbarra
 * @generated
 */
@Generated("")
public abstract class BasePaymentMethodGroupRelResourceTestCase {

	@ClassRule
	@Rule
	public static final LiferayIntegrationTestRule liferayIntegrationTestRule =
		new LiferayIntegrationTestRule();

	@BeforeClass
	public static void setUpClass() throws Exception {
		_format = FastDateFormatFactoryUtil.getSimpleDateFormat(
			"yyyy-MM-dd'T'HH:mm:ss'Z'");

		JAXRSWhiteboardTestUtil.ensureReady();
	}

	@Before
	public void setUp() throws Exception {
		irrelevantGroup = GroupTestUtil.addGroup();
		testGroup = GroupTestUtil.addGroup();

		testCompany = CompanyLocalServiceUtil.getCompany(
			testGroup.getCompanyId());

		_paymentMethodGroupRelResource.setContextCompany(testCompany);

		_testCompanyAdminUser = UserTestUtil.getAdminUser(
			testCompany.getCompanyId());

		paymentMethodGroupRelResource = PaymentMethodGroupRelResource.builder(
		).authentication(
			_testCompanyAdminUser.getEmailAddress(),
			PropsValues.DEFAULT_ADMIN_PASSWORD
		).endpoint(
			testCompany.getVirtualHostname(),
			PortalUtil.getPortalServerPort(false), "http"
		).locale(
			LocaleUtil.getDefault()
		).build();
	}

	@After
	public void tearDown() throws Exception {
		GroupTestUtil.deleteGroup(irrelevantGroup);
		GroupTestUtil.deleteGroup(testGroup);
	}

	@Test
	public void testClientSerDesToDTO() throws Exception {
		ObjectMapper objectMapper = getClientSerDesObjectMapper();

		PaymentMethodGroupRel paymentMethodGroupRel1 =
			randomPaymentMethodGroupRel();

		String json = objectMapper.writeValueAsString(paymentMethodGroupRel1);

		PaymentMethodGroupRel paymentMethodGroupRel2 =
			PaymentMethodGroupRelSerDes.toDTO(json);

		Assert.assertTrue(
			equals(paymentMethodGroupRel1, paymentMethodGroupRel2));
	}

	@Test
	public void testClientSerDesToJSON() throws Exception {
		ObjectMapper objectMapper = getClientSerDesObjectMapper();

		PaymentMethodGroupRel paymentMethodGroupRel =
			randomPaymentMethodGroupRel();

		String json1 = objectMapper.writeValueAsString(paymentMethodGroupRel);
		String json2 = PaymentMethodGroupRelSerDes.toJSON(
			paymentMethodGroupRel);

		Assert.assertEquals(
			objectMapper.readTree(json1), objectMapper.readTree(json2));
	}

	protected ObjectMapper getClientSerDesObjectMapper() {
		return new ObjectMapper() {
			{
				configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);
				configure(
					SerializationFeature.WRITE_ENUMS_USING_TO_STRING, true);
				enable(SerializationFeature.INDENT_OUTPUT);
				setDateFormat(new ISO8601DateFormat());
				setSerializationInclusion(JsonInclude.Include.NON_EMPTY);
				setSerializationInclusion(JsonInclude.Include.NON_NULL);
				setVisibility(
					PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
				setVisibility(
					PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE);
			}
		};
	}

	@Test
	public void testEscapeRegexInStringFields() throws Exception {
		String regex = "^[0-9]+(\\.[0-9]{1,2})\"?";

		PaymentMethodGroupRel paymentMethodGroupRel =
			randomPaymentMethodGroupRel();

		paymentMethodGroupRel.setPaymentIntegrationKey(regex);

		String json = PaymentMethodGroupRelSerDes.toJSON(paymentMethodGroupRel);

		Assert.assertFalse(json.contains(regex));

		paymentMethodGroupRel = PaymentMethodGroupRelSerDes.toDTO(json);

		Assert.assertEquals(
			regex, paymentMethodGroupRel.getPaymentIntegrationKey());
	}

	@Test
	public void testDeleteChannelByExternalReferenceCodePaymentMethodGroupRel()
		throws Exception {

		@SuppressWarnings("PMD.UnusedLocalVariable")
		PaymentMethodGroupRel paymentMethodGroupRel =
			testDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel();

		assertHttpResponseStatusCode(
			204,
			paymentMethodGroupRelResource.
				deleteChannelByExternalReferenceCodePaymentMethodGroupRelHttpResponse(
					testDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode(),
					paymentMethodGroupRel.getPaymentIntegrationKey()));

		assertHttpResponseStatusCode(
			404,
			paymentMethodGroupRelResource.
				getChannelByExternalReferenceCodePaymentMethodGroupRelHttpResponse(
					testDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode(),
					paymentMethodGroupRel.getPaymentIntegrationKey()));
		assertHttpResponseStatusCode(
			404,
			paymentMethodGroupRelResource.
				getChannelByExternalReferenceCodePaymentMethodGroupRelHttpResponse(
					testDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode(),
					paymentMethodGroupRel.getPaymentIntegrationKey()));
	}

	protected PaymentMethodGroupRel
			testDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	protected String
			testDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testGraphQLDeleteChannelByExternalReferenceCodePaymentMethodGroupRel()
		throws Exception {

		// No namespace

		@SuppressWarnings("PMD.UnusedLocalVariable")
		PaymentMethodGroupRel paymentMethodGroupRel1 =
			testGraphQLDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel();

		Assert.assertTrue(
			JSONUtil.getValueAsBoolean(
				invokeGraphQLMutation(
					new GraphQLField(
						"deleteChannelByExternalReferenceCodePaymentMethodGroupRel",
						new HashMap<String, Object>() {
							{
								put(
									"externalReferenceCode",
									"\"" +
										testGraphQLDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode() +
											"\"");
								put(
									"paymentIntegrationKey",
									"\"" +
										paymentMethodGroupRel1.
											getPaymentIntegrationKey() + "\"");
							}
						})),
				"JSONObject/data",
				"Object/deleteChannelByExternalReferenceCodePaymentMethodGroupRel"));

		JSONArray errorsJSONArray1 = JSONUtil.getValueAsJSONArray(
			invokeGraphQLQuery(
				new GraphQLField(
					"channelByExternalReferenceCodePaymentMethodGroupRel",
					new HashMap<String, Object>() {
						{
							put(
								"externalReferenceCode",
								"\"" +
									testGraphQLDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode() +
										"\"");
							put(
								"paymentIntegrationKey",
								"\"" +
									paymentMethodGroupRel1.
										getPaymentIntegrationKey() + "\"");
						}
					},
					getGraphQLFields())),
			"JSONArray/errors");

		Assert.assertTrue(errorsJSONArray1.length() > 0);

		// Using the namespace headlessCommerceAdminChannel_v1_0

		@SuppressWarnings("PMD.UnusedLocalVariable")
		PaymentMethodGroupRel paymentMethodGroupRel2 =
			testGraphQLDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel();

		Assert.assertTrue(
			JSONUtil.getValueAsBoolean(
				invokeGraphQLMutation(
					new GraphQLField(
						"headlessCommerceAdminChannel_v1_0",
						new GraphQLField(
							"deleteChannelByExternalReferenceCodePaymentMethodGroupRel",
							new HashMap<String, Object>() {
								{
									put(
										"externalReferenceCode",
										"\"" +
											testGraphQLDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode() +
												"\"");
									put(
										"paymentIntegrationKey",
										"\"" +
											paymentMethodGroupRel2.
												getPaymentIntegrationKey() +
													"\"");
								}
							}))),
				"JSONObject/data",
				"JSONObject/headlessCommerceAdminChannel_v1_0",
				"Object/deleteChannelByExternalReferenceCodePaymentMethodGroupRel"));

		JSONArray errorsJSONArray2 = JSONUtil.getValueAsJSONArray(
			invokeGraphQLQuery(
				new GraphQLField(
					"headlessCommerceAdminChannel_v1_0",
					new GraphQLField(
						"channelByExternalReferenceCodePaymentMethodGroupRel",
						new HashMap<String, Object>() {
							{
								put(
									"externalReferenceCode",
									"\"" +
										testGraphQLDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode() +
											"\"");
								put(
									"paymentIntegrationKey",
									"\"" +
										paymentMethodGroupRel2.
											getPaymentIntegrationKey() + "\"");
							}
						},
						getGraphQLFields()))),
			"JSONArray/errors");

		Assert.assertTrue(errorsJSONArray2.length() > 0);
	}

	protected String
			testGraphQLDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	protected PaymentMethodGroupRel
			testGraphQLDeleteChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel()
		throws Exception {

		return testGraphQLPaymentMethodGroupRel_addPaymentMethodGroupRel();
	}

	@Test
	public void testGetChannelByExternalReferenceCodePaymentMethodGroupRel()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			testGetChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel();

		PaymentMethodGroupRel getPaymentMethodGroupRel =
			paymentMethodGroupRelResource.
				getChannelByExternalReferenceCodePaymentMethodGroupRel(
					testGetChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode(),
					postPaymentMethodGroupRel.getPaymentIntegrationKey());

		assertEquals(postPaymentMethodGroupRel, getPaymentMethodGroupRel);
		assertValid(getPaymentMethodGroupRel);
	}

	protected PaymentMethodGroupRel
			testGetChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	protected String
			testGetChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRel()
		throws Exception {

		PaymentMethodGroupRel paymentMethodGroupRel =
			testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel();

		// No namespace

		Assert.assertTrue(
			equals(
				paymentMethodGroupRel,
				PaymentMethodGroupRelSerDes.toDTO(
					JSONUtil.getValueAsString(
						invokeGraphQLQuery(
							new GraphQLField(
								"channelByExternalReferenceCodePaymentMethodGroupRel",
								new HashMap<String, Object>() {
									{
										put(
											"externalReferenceCode",
											"\"" +
												testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode() +
													"\"");
										put(
											"paymentIntegrationKey",
											"\"" +
												paymentMethodGroupRel.
													getPaymentIntegrationKey() +
														"\"");
									}
								},
								getGraphQLFields())),
						"JSONObject/data",
						"Object/channelByExternalReferenceCodePaymentMethodGroupRel"))));

		// Using the namespace headlessCommerceAdminChannel_v1_0

		Assert.assertTrue(
			equals(
				paymentMethodGroupRel,
				PaymentMethodGroupRelSerDes.toDTO(
					JSONUtil.getValueAsString(
						invokeGraphQLQuery(
							new GraphQLField(
								"headlessCommerceAdminChannel_v1_0",
								new GraphQLField(
									"channelByExternalReferenceCodePaymentMethodGroupRel",
									new HashMap<String, Object>() {
										{
											put(
												"externalReferenceCode",
												"\"" +
													testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode() +
														"\"");
											put(
												"paymentIntegrationKey",
												"\"" +
													paymentMethodGroupRel.
														getPaymentIntegrationKey() +
															"\"");
										}
									},
									getGraphQLFields()))),
						"JSONObject/data",
						"JSONObject/headlessCommerceAdminChannel_v1_0",
						"Object/channelByExternalReferenceCodePaymentMethodGroupRel"))));
	}

	protected String
			testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRelNotFound()
		throws Exception {

		String irrelevantExternalReferenceCode =
			"\"" + RandomTestUtil.randomString() + "\"";
		String irrelevantPaymentIntegrationKey =
			"\"" + RandomTestUtil.randomString() + "\"";

		// No namespace

		Assert.assertEquals(
			"Not Found",
			JSONUtil.getValueAsString(
				invokeGraphQLQuery(
					new GraphQLField(
						"channelByExternalReferenceCodePaymentMethodGroupRel",
						new HashMap<String, Object>() {
							{
								put(
									"externalReferenceCode",
									irrelevantExternalReferenceCode);
								put(
									"paymentIntegrationKey",
									irrelevantPaymentIntegrationKey);
							}
						},
						getGraphQLFields())),
				"JSONArray/errors", "Object/0", "JSONObject/extensions",
				"Object/code"));

		// Using the namespace headlessCommerceAdminChannel_v1_0

		Assert.assertEquals(
			"Not Found",
			JSONUtil.getValueAsString(
				invokeGraphQLQuery(
					new GraphQLField(
						"headlessCommerceAdminChannel_v1_0",
						new GraphQLField(
							"channelByExternalReferenceCodePaymentMethodGroupRel",
							new HashMap<String, Object>() {
								{
									put(
										"externalReferenceCode",
										irrelevantExternalReferenceCode);
									put(
										"paymentIntegrationKey",
										irrelevantPaymentIntegrationKey);
								}
							},
							getGraphQLFields()))),
				"JSONArray/errors", "Object/0", "JSONObject/extensions",
				"Object/code"));
	}

	protected PaymentMethodGroupRel
			testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel()
		throws Exception {

		return testGraphQLPaymentMethodGroupRel_addPaymentMethodGroupRel();
	}

	@Test
	public void testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage()
		throws Exception {

		String externalReferenceCode =
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_getExternalReferenceCode();
		String irrelevantExternalReferenceCode =
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_getIrrelevantExternalReferenceCode();

		Page<PaymentMethodGroupRel> page =
			paymentMethodGroupRelResource.
				getChannelByExternalReferenceCodePaymentMethodGroupRelsPage(
					externalReferenceCode, Pagination.of(1, 10));

		long totalCount = page.getTotalCount();

		if (irrelevantExternalReferenceCode != null) {
			PaymentMethodGroupRel irrelevantPaymentMethodGroupRel =
				testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
					irrelevantExternalReferenceCode,
					randomIrrelevantPaymentMethodGroupRel());

			page =
				paymentMethodGroupRelResource.
					getChannelByExternalReferenceCodePaymentMethodGroupRelsPage(
						irrelevantExternalReferenceCode,
						Pagination.of(1, (int)totalCount + 1));

			Assert.assertEquals(totalCount + 1, page.getTotalCount());

			assertContains(
				irrelevantPaymentMethodGroupRel,
				(List<PaymentMethodGroupRel>)page.getItems());
			assertValid(
				page,
				testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_getExpectedActions(
					irrelevantExternalReferenceCode));
		}

		PaymentMethodGroupRel paymentMethodGroupRel1 =
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				externalReferenceCode, randomPaymentMethodGroupRel());

		PaymentMethodGroupRel paymentMethodGroupRel2 =
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				externalReferenceCode, randomPaymentMethodGroupRel());

		page =
			paymentMethodGroupRelResource.
				getChannelByExternalReferenceCodePaymentMethodGroupRelsPage(
					externalReferenceCode,
					Pagination.of(1, (int)totalCount + 2));

		Assert.assertEquals(totalCount + 2, page.getTotalCount());

		assertContains(
			paymentMethodGroupRel1,
			(List<PaymentMethodGroupRel>)page.getItems());
		assertContains(
			paymentMethodGroupRel2,
			(List<PaymentMethodGroupRel>)page.getItems());
		assertValid(
			page,
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_getExpectedActions(
				externalReferenceCode));
	}

	protected Map<String, Map<String, String>>
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_getExpectedActions(
				String externalReferenceCode)
		throws Exception {

		Map<String, Map<String, String>> expectedActions = new HashMap<>();

		return expectedActions;
	}

	@Test
	public void testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPageWithPagination()
		throws Exception {

		String externalReferenceCode =
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_getExternalReferenceCode();

		Page<PaymentMethodGroupRel> paymentMethodGroupRelsPage =
			paymentMethodGroupRelResource.
				getChannelByExternalReferenceCodePaymentMethodGroupRelsPage(
					externalReferenceCode, null);

		int totalCount = GetterUtil.getInteger(
			paymentMethodGroupRelsPage.getTotalCount());

		PaymentMethodGroupRel paymentMethodGroupRel1 =
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				externalReferenceCode, randomPaymentMethodGroupRel());

		PaymentMethodGroupRel paymentMethodGroupRel2 =
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				externalReferenceCode, randomPaymentMethodGroupRel());

		PaymentMethodGroupRel paymentMethodGroupRel3 =
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				externalReferenceCode, randomPaymentMethodGroupRel());

		// See com.liferay.portal.vulcan.internal.configuration.HeadlessAPICompanyConfiguration#pageSizeLimit

		int pageSizeLimit = 500;

		if (totalCount >= (pageSizeLimit - 2)) {
			Page<PaymentMethodGroupRel> page1 =
				paymentMethodGroupRelResource.
					getChannelByExternalReferenceCodePaymentMethodGroupRelsPage(
						externalReferenceCode,
						Pagination.of(
							(int)Math.ceil((totalCount + 1.0) / pageSizeLimit),
							pageSizeLimit));

			Assert.assertEquals(totalCount + 3, page1.getTotalCount());

			assertContains(
				paymentMethodGroupRel1,
				(List<PaymentMethodGroupRel>)page1.getItems());

			Page<PaymentMethodGroupRel> page2 =
				paymentMethodGroupRelResource.
					getChannelByExternalReferenceCodePaymentMethodGroupRelsPage(
						externalReferenceCode,
						Pagination.of(
							(int)Math.ceil((totalCount + 2.0) / pageSizeLimit),
							pageSizeLimit));

			assertContains(
				paymentMethodGroupRel2,
				(List<PaymentMethodGroupRel>)page2.getItems());

			Page<PaymentMethodGroupRel> page3 =
				paymentMethodGroupRelResource.
					getChannelByExternalReferenceCodePaymentMethodGroupRelsPage(
						externalReferenceCode,
						Pagination.of(
							(int)Math.ceil((totalCount + 3.0) / pageSizeLimit),
							pageSizeLimit));

			assertContains(
				paymentMethodGroupRel3,
				(List<PaymentMethodGroupRel>)page3.getItems());
		}
		else {
			Page<PaymentMethodGroupRel> page1 =
				paymentMethodGroupRelResource.
					getChannelByExternalReferenceCodePaymentMethodGroupRelsPage(
						externalReferenceCode,
						Pagination.of(1, totalCount + 2));

			List<PaymentMethodGroupRel> paymentMethodGroupRels1 =
				(List<PaymentMethodGroupRel>)page1.getItems();

			Assert.assertEquals(
				paymentMethodGroupRels1.toString(), totalCount + 2,
				paymentMethodGroupRels1.size());

			Page<PaymentMethodGroupRel> page2 =
				paymentMethodGroupRelResource.
					getChannelByExternalReferenceCodePaymentMethodGroupRelsPage(
						externalReferenceCode,
						Pagination.of(2, totalCount + 2));

			Assert.assertEquals(totalCount + 3, page2.getTotalCount());

			List<PaymentMethodGroupRel> paymentMethodGroupRels2 =
				(List<PaymentMethodGroupRel>)page2.getItems();

			Assert.assertEquals(
				paymentMethodGroupRels2.toString(), 1,
				paymentMethodGroupRels2.size());

			Page<PaymentMethodGroupRel> page3 =
				paymentMethodGroupRelResource.
					getChannelByExternalReferenceCodePaymentMethodGroupRelsPage(
						externalReferenceCode,
						Pagination.of(1, (int)totalCount + 3));

			assertContains(
				paymentMethodGroupRel1,
				(List<PaymentMethodGroupRel>)page3.getItems());
			assertContains(
				paymentMethodGroupRel2,
				(List<PaymentMethodGroupRel>)page3.getItems());
			assertContains(
				paymentMethodGroupRel3,
				(List<PaymentMethodGroupRel>)page3.getItems());
		}
	}

	protected PaymentMethodGroupRel
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				String externalReferenceCode,
				PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	protected String
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_getExternalReferenceCode()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	protected String
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_getIrrelevantExternalReferenceCode()
		throws Exception {

		return null;
	}

	@Test
	public void testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage()
		throws Exception {

		String externalReferenceCode =
			testGetChannelByExternalReferenceCodePaymentMethodGroupRelsPage_getExternalReferenceCode();

		GraphQLField graphQLField =
			testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRelsPageChannelPaymentMethodGroupRel_getGraphQLField(
				externalReferenceCode);

		// No namespace

		JSONObject
			channelByExternalReferenceCodePaymentMethodGroupRelsJSONObject =
				JSONUtil.getValueAsJSONObject(
					invokeGraphQLQuery(graphQLField), "JSONObject/data",
					"JSONObject/channelByExternalReferenceCodePaymentMethodGroupRels");

		long totalCount =
			channelByExternalReferenceCodePaymentMethodGroupRelsJSONObject.
				getLong("totalCount");

		PaymentMethodGroupRel paymentMethodGroupRel1 =
			testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRelsPageChannelPaymentMethodGroupRel_addPaymentMethodGroupRel(
				externalReferenceCode, randomPaymentMethodGroupRel());

		PaymentMethodGroupRel paymentMethodGroupRel2 =
			testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRelsPageChannelPaymentMethodGroupRel_addPaymentMethodGroupRel(
				externalReferenceCode, randomPaymentMethodGroupRel());

		channelByExternalReferenceCodePaymentMethodGroupRelsJSONObject =
			JSONUtil.getValueAsJSONObject(
				invokeGraphQLQuery(graphQLField), "JSONObject/data",
				"JSONObject/channelByExternalReferenceCodePaymentMethodGroupRels");

		Assert.assertEquals(
			totalCount + 2,
			channelByExternalReferenceCodePaymentMethodGroupRelsJSONObject.
				getLong("totalCount"));

		assertContains(
			paymentMethodGroupRel1,
			Arrays.asList(
				PaymentMethodGroupRelSerDes.toDTOs(
					channelByExternalReferenceCodePaymentMethodGroupRelsJSONObject.
						getString("items"))));
		assertContains(
			paymentMethodGroupRel2,
			Arrays.asList(
				PaymentMethodGroupRelSerDes.toDTOs(
					channelByExternalReferenceCodePaymentMethodGroupRelsJSONObject.
						getString("items"))));

		// Using the namespace headlessCommerceAdminChannel_v1_0

		channelByExternalReferenceCodePaymentMethodGroupRelsJSONObject =
			JSONUtil.getValueAsJSONObject(
				invokeGraphQLQuery(
					new GraphQLField(
						"headlessCommerceAdminChannel_v1_0", graphQLField)),
				"JSONObject/data",
				"JSONObject/headlessCommerceAdminChannel_v1_0",
				"JSONObject/channelByExternalReferenceCodePaymentMethodGroupRels");

		Assert.assertEquals(
			totalCount + 2,
			channelByExternalReferenceCodePaymentMethodGroupRelsJSONObject.
				getLong("totalCount"));

		assertContains(
			paymentMethodGroupRel1,
			Arrays.asList(
				PaymentMethodGroupRelSerDes.toDTOs(
					channelByExternalReferenceCodePaymentMethodGroupRelsJSONObject.
						getString("items"))));
		assertContains(
			paymentMethodGroupRel2,
			Arrays.asList(
				PaymentMethodGroupRelSerDes.toDTOs(
					channelByExternalReferenceCodePaymentMethodGroupRelsJSONObject.
						getString("items"))));
	}

	protected GraphQLField
			testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRelsPageChannelPaymentMethodGroupRel_getGraphQLField(
				String externalReferenceCode)
		throws Exception {

		return new GraphQLField(
			"channelByExternalReferenceCodePaymentMethodGroupRels",
			new HashMap<String, Object>() {
				{
					put(
						"externalReferenceCode",
						"\"" + externalReferenceCode + "\"");
					put("page", 1);
					put("pageSize", 10);
				}
			},
			new GraphQLField("items", getGraphQLFields()),
			new GraphQLField("page"), new GraphQLField("totalCount"));
	}

	protected PaymentMethodGroupRel
			testGraphQLGetChannelByExternalReferenceCodePaymentMethodGroupRelsPageChannelPaymentMethodGroupRel_addPaymentMethodGroupRel(
				String externalReferenceCode,
				PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testGetChannelPaymentMethodGroupRelsPage() throws Exception {
		Long channelId =
			testGetChannelPaymentMethodGroupRelsPage_getChannelId();
		Long irrelevantChannelId =
			testGetChannelPaymentMethodGroupRelsPage_getIrrelevantChannelId();

		Page<PaymentMethodGroupRel> page =
			paymentMethodGroupRelResource.getChannelPaymentMethodGroupRelsPage(
				channelId, Pagination.of(1, 10));

		long totalCount = page.getTotalCount();

		if (irrelevantChannelId != null) {
			PaymentMethodGroupRel irrelevantPaymentMethodGroupRel =
				testGetChannelPaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
					irrelevantChannelId,
					randomIrrelevantPaymentMethodGroupRel());

			page =
				paymentMethodGroupRelResource.
					getChannelPaymentMethodGroupRelsPage(
						irrelevantChannelId,
						Pagination.of(1, (int)totalCount + 1));

			Assert.assertEquals(totalCount + 1, page.getTotalCount());

			assertContains(
				irrelevantPaymentMethodGroupRel,
				(List<PaymentMethodGroupRel>)page.getItems());
			assertValid(
				page,
				testGetChannelPaymentMethodGroupRelsPage_getExpectedActions(
					irrelevantChannelId));
		}

		PaymentMethodGroupRel paymentMethodGroupRel1 =
			testGetChannelPaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				channelId, randomPaymentMethodGroupRel());

		PaymentMethodGroupRel paymentMethodGroupRel2 =
			testGetChannelPaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				channelId, randomPaymentMethodGroupRel());

		page =
			paymentMethodGroupRelResource.getChannelPaymentMethodGroupRelsPage(
				channelId, Pagination.of(1, (int)totalCount + 2));

		Assert.assertEquals(totalCount + 2, page.getTotalCount());

		assertContains(
			paymentMethodGroupRel1,
			(List<PaymentMethodGroupRel>)page.getItems());
		assertContains(
			paymentMethodGroupRel2,
			(List<PaymentMethodGroupRel>)page.getItems());
		assertValid(
			page,
			testGetChannelPaymentMethodGroupRelsPage_getExpectedActions(
				channelId));
	}

	protected Map<String, Map<String, String>>
			testGetChannelPaymentMethodGroupRelsPage_getExpectedActions(
				Long channelId)
		throws Exception {

		Map<String, Map<String, String>> expectedActions = new HashMap<>();

		Map createBatchAction = new HashMap<>();
		createBatchAction.put("method", "POST");
		createBatchAction.put(
			"href",
			("http://localhost:" + PortalUtil.getPortalServerPort(false) +
				"/o/headless-commerce-admin-channel/v1.0/channels/{channelId}/payment-method-group-rels/batch").
					replace("{channelId}", String.valueOf(channelId)));

		expectedActions.put("createBatch", createBatchAction);

		return expectedActions;
	}

	@Test
	public void testGetChannelPaymentMethodGroupRelsPageWithPagination()
		throws Exception {

		Long channelId =
			testGetChannelPaymentMethodGroupRelsPage_getChannelId();

		Page<PaymentMethodGroupRel> paymentMethodGroupRelsPage =
			paymentMethodGroupRelResource.getChannelPaymentMethodGroupRelsPage(
				channelId, null);

		int totalCount = GetterUtil.getInteger(
			paymentMethodGroupRelsPage.getTotalCount());

		PaymentMethodGroupRel paymentMethodGroupRel1 =
			testGetChannelPaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				channelId, randomPaymentMethodGroupRel());

		PaymentMethodGroupRel paymentMethodGroupRel2 =
			testGetChannelPaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				channelId, randomPaymentMethodGroupRel());

		PaymentMethodGroupRel paymentMethodGroupRel3 =
			testGetChannelPaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				channelId, randomPaymentMethodGroupRel());

		// See com.liferay.portal.vulcan.internal.configuration.HeadlessAPICompanyConfiguration#pageSizeLimit

		int pageSizeLimit = 500;

		if (totalCount >= (pageSizeLimit - 2)) {
			Page<PaymentMethodGroupRel> page1 =
				paymentMethodGroupRelResource.
					getChannelPaymentMethodGroupRelsPage(
						channelId,
						Pagination.of(
							(int)Math.ceil((totalCount + 1.0) / pageSizeLimit),
							pageSizeLimit));

			Assert.assertEquals(totalCount + 3, page1.getTotalCount());

			assertContains(
				paymentMethodGroupRel1,
				(List<PaymentMethodGroupRel>)page1.getItems());

			Page<PaymentMethodGroupRel> page2 =
				paymentMethodGroupRelResource.
					getChannelPaymentMethodGroupRelsPage(
						channelId,
						Pagination.of(
							(int)Math.ceil((totalCount + 2.0) / pageSizeLimit),
							pageSizeLimit));

			assertContains(
				paymentMethodGroupRel2,
				(List<PaymentMethodGroupRel>)page2.getItems());

			Page<PaymentMethodGroupRel> page3 =
				paymentMethodGroupRelResource.
					getChannelPaymentMethodGroupRelsPage(
						channelId,
						Pagination.of(
							(int)Math.ceil((totalCount + 3.0) / pageSizeLimit),
							pageSizeLimit));

			assertContains(
				paymentMethodGroupRel3,
				(List<PaymentMethodGroupRel>)page3.getItems());
		}
		else {
			Page<PaymentMethodGroupRel> page1 =
				paymentMethodGroupRelResource.
					getChannelPaymentMethodGroupRelsPage(
						channelId, Pagination.of(1, totalCount + 2));

			List<PaymentMethodGroupRel> paymentMethodGroupRels1 =
				(List<PaymentMethodGroupRel>)page1.getItems();

			Assert.assertEquals(
				paymentMethodGroupRels1.toString(), totalCount + 2,
				paymentMethodGroupRels1.size());

			Page<PaymentMethodGroupRel> page2 =
				paymentMethodGroupRelResource.
					getChannelPaymentMethodGroupRelsPage(
						channelId, Pagination.of(2, totalCount + 2));

			Assert.assertEquals(totalCount + 3, page2.getTotalCount());

			List<PaymentMethodGroupRel> paymentMethodGroupRels2 =
				(List<PaymentMethodGroupRel>)page2.getItems();

			Assert.assertEquals(
				paymentMethodGroupRels2.toString(), 1,
				paymentMethodGroupRels2.size());

			Page<PaymentMethodGroupRel> page3 =
				paymentMethodGroupRelResource.
					getChannelPaymentMethodGroupRelsPage(
						channelId, Pagination.of(1, (int)totalCount + 3));

			assertContains(
				paymentMethodGroupRel1,
				(List<PaymentMethodGroupRel>)page3.getItems());
			assertContains(
				paymentMethodGroupRel2,
				(List<PaymentMethodGroupRel>)page3.getItems());
			assertContains(
				paymentMethodGroupRel3,
				(List<PaymentMethodGroupRel>)page3.getItems());
		}
	}

	protected PaymentMethodGroupRel
			testGetChannelPaymentMethodGroupRelsPage_addPaymentMethodGroupRel(
				Long channelId, PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		return paymentMethodGroupRelResource.postChannelPaymentMethodGroupRel(
			channelId, paymentMethodGroupRel);
	}

	protected Long testGetChannelPaymentMethodGroupRelsPage_getChannelId()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	protected Long
			testGetChannelPaymentMethodGroupRelsPage_getIrrelevantChannelId()
		throws Exception {

		return null;
	}

	@Test
	public void testGraphQLGetChannelPaymentMethodGroupRelsPage()
		throws Exception {

		Long channelId =
			testGetChannelPaymentMethodGroupRelsPage_getChannelId();

		GraphQLField graphQLField =
			testGraphQLGetChannelPaymentMethodGroupRelsPageChannelPaymentMethodGroupRel_getGraphQLField(
				channelId);

		// No namespace

		JSONObject channelPaymentMethodGroupRelsJSONObject =
			JSONUtil.getValueAsJSONObject(
				invokeGraphQLQuery(graphQLField), "JSONObject/data",
				"JSONObject/channelPaymentMethodGroupRels");

		long totalCount = channelPaymentMethodGroupRelsJSONObject.getLong(
			"totalCount");

		PaymentMethodGroupRel paymentMethodGroupRel1 =
			testGraphQLChannelPaymentMethodGroupRel_addPaymentMethodGroupRel(
				channelId, randomPaymentMethodGroupRel());

		PaymentMethodGroupRel paymentMethodGroupRel2 =
			testGraphQLChannelPaymentMethodGroupRel_addPaymentMethodGroupRel(
				channelId, randomPaymentMethodGroupRel());

		channelPaymentMethodGroupRelsJSONObject = JSONUtil.getValueAsJSONObject(
			invokeGraphQLQuery(graphQLField), "JSONObject/data",
			"JSONObject/channelPaymentMethodGroupRels");

		Assert.assertEquals(
			totalCount + 2,
			channelPaymentMethodGroupRelsJSONObject.getLong("totalCount"));

		assertContains(
			paymentMethodGroupRel1,
			Arrays.asList(
				PaymentMethodGroupRelSerDes.toDTOs(
					channelPaymentMethodGroupRelsJSONObject.getString(
						"items"))));
		assertContains(
			paymentMethodGroupRel2,
			Arrays.asList(
				PaymentMethodGroupRelSerDes.toDTOs(
					channelPaymentMethodGroupRelsJSONObject.getString(
						"items"))));

		// Using the namespace headlessCommerceAdminChannel_v1_0

		channelPaymentMethodGroupRelsJSONObject = JSONUtil.getValueAsJSONObject(
			invokeGraphQLQuery(
				new GraphQLField(
					"headlessCommerceAdminChannel_v1_0", graphQLField)),
			"JSONObject/data", "JSONObject/headlessCommerceAdminChannel_v1_0",
			"JSONObject/channelPaymentMethodGroupRels");

		Assert.assertEquals(
			totalCount + 2,
			channelPaymentMethodGroupRelsJSONObject.getLong("totalCount"));

		assertContains(
			paymentMethodGroupRel1,
			Arrays.asList(
				PaymentMethodGroupRelSerDes.toDTOs(
					channelPaymentMethodGroupRelsJSONObject.getString(
						"items"))));
		assertContains(
			paymentMethodGroupRel2,
			Arrays.asList(
				PaymentMethodGroupRelSerDes.toDTOs(
					channelPaymentMethodGroupRelsJSONObject.getString(
						"items"))));
	}

	protected GraphQLField
			testGraphQLGetChannelPaymentMethodGroupRelsPageChannelPaymentMethodGroupRel_getGraphQLField(
				Long channelId)
		throws Exception {

		return new GraphQLField(
			"channelPaymentMethodGroupRels",
			new HashMap<String, Object>() {
				{
					put("channelId", channelId);
					put("page", 1);
					put("pageSize", 10);
				}
			},
			new GraphQLField("items", getGraphQLFields()),
			new GraphQLField("page"), new GraphQLField("totalCount"));
	}

	@Test
	public void testPatchChannelByExternalReferenceCodePaymentMethodGroupRel()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			testPatchChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel();

		PaymentMethodGroupRel randomPatchPaymentMethodGroupRel =
			randomPatchPaymentMethodGroupRel();

		@SuppressWarnings("PMD.UnusedLocalVariable")
		PaymentMethodGroupRel patchPaymentMethodGroupRel =
			paymentMethodGroupRelResource.
				patchChannelByExternalReferenceCodePaymentMethodGroupRel(
					null, postPaymentMethodGroupRel.getPaymentIntegrationKey(),
					randomPatchPaymentMethodGroupRel);

		PaymentMethodGroupRel expectedPatchPaymentMethodGroupRel =
			postPaymentMethodGroupRel.clone();

		BeanTestUtil.copyProperties(
			randomPatchPaymentMethodGroupRel,
			expectedPatchPaymentMethodGroupRel);

		PaymentMethodGroupRel getPaymentMethodGroupRel =
			paymentMethodGroupRelResource.
				getChannelByExternalReferenceCodePaymentMethodGroupRel(
					null,
					patchPaymentMethodGroupRel.getPaymentIntegrationKey());

		assertEquals(
			expectedPatchPaymentMethodGroupRel, getPaymentMethodGroupRel);
		assertValid(getPaymentMethodGroupRel);
	}

	protected PaymentMethodGroupRel
			testPatchChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testPostChannelByExternalReferenceCodePaymentMethodGroupRel()
		throws Exception {

		PaymentMethodGroupRel randomPaymentMethodGroupRel =
			randomPaymentMethodGroupRel();

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			testPostChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel(
				randomPaymentMethodGroupRel);

		assertEquals(randomPaymentMethodGroupRel, postPaymentMethodGroupRel);
		assertValid(postPaymentMethodGroupRel);
	}

	protected PaymentMethodGroupRel
			testPostChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel(
				PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testGraphQLPostChannelByExternalReferenceCodePaymentMethodGroupRel()
		throws Exception {

		PaymentMethodGroupRel randomPaymentMethodGroupRel =
			randomPaymentMethodGroupRel();

		PaymentMethodGroupRel paymentMethodGroupRel =
			testGraphQLChannelPaymentMethodGroupRel_addPaymentMethodGroupRel(
				testGraphQLPostChannelByExternalReferenceCodePaymentMethodGroupRel_getChannelId(),
				randomPaymentMethodGroupRel);

		Assert.assertTrue(
			equals(randomPaymentMethodGroupRel, paymentMethodGroupRel));
	}

	protected Long
			testGraphQLPostChannelByExternalReferenceCodePaymentMethodGroupRel_getChannelId()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testPostChannelPaymentMethodGroupRel() throws Exception {
		PaymentMethodGroupRel randomPaymentMethodGroupRel =
			randomPaymentMethodGroupRel();

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			testPostChannelPaymentMethodGroupRel_addPaymentMethodGroupRel(
				randomPaymentMethodGroupRel);

		assertEquals(randomPaymentMethodGroupRel, postPaymentMethodGroupRel);
		assertValid(postPaymentMethodGroupRel);
	}

	protected PaymentMethodGroupRel
			testPostChannelPaymentMethodGroupRel_addPaymentMethodGroupRel(
				PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		return paymentMethodGroupRelResource.postChannelPaymentMethodGroupRel(
			testGetChannelPaymentMethodGroupRelsPage_getChannelId(),
			paymentMethodGroupRel);
	}

	@Test
	public void testGraphQLPostChannelPaymentMethodGroupRel() throws Exception {
		PaymentMethodGroupRel randomPaymentMethodGroupRel =
			randomPaymentMethodGroupRel();

		PaymentMethodGroupRel paymentMethodGroupRel =
			testGraphQLChannelPaymentMethodGroupRel_addPaymentMethodGroupRel(
				testGraphQLPostChannelPaymentMethodGroupRel_getChannelId(),
				randomPaymentMethodGroupRel);

		Assert.assertTrue(
			equals(randomPaymentMethodGroupRel, paymentMethodGroupRel));
	}

	protected Long testGraphQLPostChannelPaymentMethodGroupRel_getChannelId()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testPutChannelByExternalReferenceCodePaymentMethodGroupRel()
		throws Exception {

		PaymentMethodGroupRel postPaymentMethodGroupRel =
			testPutChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel();

		PaymentMethodGroupRel randomPaymentMethodGroupRel =
			randomPaymentMethodGroupRel();

		PaymentMethodGroupRel putPaymentMethodGroupRel =
			paymentMethodGroupRelResource.
				putChannelByExternalReferenceCodePaymentMethodGroupRel(
					testPutChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode(),
					postPaymentMethodGroupRel.getPaymentIntegrationKey(),
					randomPaymentMethodGroupRel);

		assertEquals(randomPaymentMethodGroupRel, putPaymentMethodGroupRel);
		assertValid(putPaymentMethodGroupRel);

		PaymentMethodGroupRel getPaymentMethodGroupRel =
			paymentMethodGroupRelResource.
				getChannelByExternalReferenceCodePaymentMethodGroupRel(
					testPutChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode(),
					putPaymentMethodGroupRel.getPaymentIntegrationKey());

		assertEquals(randomPaymentMethodGroupRel, getPaymentMethodGroupRel);
		assertValid(getPaymentMethodGroupRel);
	}

	protected PaymentMethodGroupRel
			testPutChannelByExternalReferenceCodePaymentMethodGroupRel_addPaymentMethodGroupRel()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	protected String
			testPutChannelByExternalReferenceCodePaymentMethodGroupRel_getExternalReferenceCode()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testBatchEngineDeleteImportTask() throws Exception {
		Assert.assertTrue(true);
	}

	protected PaymentMethodGroupRel
			testGraphQLPaymentMethodGroupRel_addPaymentMethodGroupRel()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	protected PaymentMethodGroupRel
			testGraphQLChannelPaymentMethodGroupRel_addPaymentMethodGroupRel()
		throws Exception {

		return testGraphQLChannelPaymentMethodGroupRel_addPaymentMethodGroupRel(
			testGraphQLChannelPaymentMethodGroupRel_getChannelId(),
			randomPaymentMethodGroupRel());
	}

	protected Long testGraphQLChannelPaymentMethodGroupRel_getChannelId()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	protected PaymentMethodGroupRel
			testGraphQLChannelPaymentMethodGroupRel_addPaymentMethodGroupRel(
				Long channelId, PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		JSONDeserializer<PaymentMethodGroupRel> jsonDeserializer =
			JSONFactoryUtil.createJSONDeserializer();

		StringBuilder sb = new StringBuilder("{");

		for (java.lang.reflect.Field field :
				getDeclaredFields(PaymentMethodGroupRel.class)) {

			if (getGraphQLValue(field.get(paymentMethodGroupRel)) != null) {
				if (sb.length() > 1) {
					sb.append(", ");
				}

				sb.append(field.getName());
				sb.append(": ");
				sb.append(getGraphQLValue(field.get(paymentMethodGroupRel)));
			}
		}

		sb.append("}");

		List<GraphQLField> graphQLFields = getGraphQLFields();

		return jsonDeserializer.deserialize(
			JSONUtil.getValueAsString(
				invokeGraphQLMutation(
					new GraphQLField(
						"createChannelPaymentMethodGroupRel",
						new HashMap<String, Object>() {
							{
								put("channelId", channelId);
								put("paymentMethodGroupRel", sb.toString());
							}
						},
						graphQLFields)),
				"JSONObject/data",
				"JSONObject/createChannelPaymentMethodGroupRel"),
			PaymentMethodGroupRel.class);
	}

	protected String getGraphQLValue(Object value) throws Exception {
		if (value == null) {
			return null;
		}
		else if (value instanceof Boolean || value instanceof Number) {
			return value.toString();
		}
		else if (value instanceof Date) {
			Date date = (Date)value;

			return "\"" +
				DateUtil.getDate(
					date, "yyyy-MM-dd'T'HH:mm:ss'Z'", LocaleUtil.getDefault(),
					TimeZone.getTimeZone("UTC")) + "\"";
		}
		else if (value instanceof Enum) {
			Enum<?> enm = (Enum<?>)value;

			return enm.name();
		}
		else if (value instanceof Map) {
			Map<?, ?> map = (Map<?, ?>)value;

			List<String> entries = new ArrayList<>();

			for (Map.Entry<?, ?> entry : map.entrySet()) {
				String graphQLValue = getGraphQLValue(entry.getValue());

				if (graphQLValue != null) {
					entries.add(entry.getKey() + ": " + graphQLValue);
				}
			}

			return "{" + String.join(", ", entries) + "}";
		}
		else if (value instanceof Object[]) {
			Object[] array = (Object[])value;

			List<String> entries = new ArrayList<>();

			for (Object entry : array) {
				String graphQLValue = getGraphQLValue(entry);

				if (graphQLValue != null) {
					entries.add(graphQLValue);
				}
			}

			return "[" + String.join(", ", entries) + "]";
		}
		else if (value instanceof String) {
			return "\"" + value + "\"";
		}
		else {
			List<String> entries = new ArrayList<>();

			Class<?> clazz = value.getClass();
			java.lang.reflect.Field[] declaredFields = getDeclaredFields(clazz);

			if (declaredFields.length == 0) {
				declaredFields = getDeclaredFields(clazz.getSuperclass());
			}

			for (java.lang.reflect.Field field : declaredFields) {
				String graphQLValue = getGraphQLValue(field.get(value));

				if (graphQLValue != null) {
					entries.add(field.getName() + ": " + graphQLValue);
				}
			}

			return "{" + String.join(", ", entries) + "}";
		}
	}

	protected void assertContains(
		PaymentMethodGroupRel paymentMethodGroupRel,
		List<PaymentMethodGroupRel> paymentMethodGroupRels) {

		boolean contains = false;

		for (PaymentMethodGroupRel item : paymentMethodGroupRels) {
			if (equals(paymentMethodGroupRel, item)) {
				contains = true;

				break;
			}
		}

		Assert.assertTrue(
			paymentMethodGroupRels + " does not contain " +
				paymentMethodGroupRel,
			contains);
	}

	protected void assertHttpResponseStatusCode(
		int expectedHttpResponseStatusCode,
		HttpInvoker.HttpResponse actualHttpResponse) {

		Assert.assertEquals(
			expectedHttpResponseStatusCode, actualHttpResponse.getStatusCode());
	}

	protected void assertEquals(
		PaymentMethodGroupRel paymentMethodGroupRel1,
		PaymentMethodGroupRel paymentMethodGroupRel2) {

		Assert.assertTrue(
			paymentMethodGroupRel1 + " does not equal " +
				paymentMethodGroupRel2,
			equals(paymentMethodGroupRel1, paymentMethodGroupRel2));
	}

	protected void assertEquals(
		List<PaymentMethodGroupRel> paymentMethodGroupRels1,
		List<PaymentMethodGroupRel> paymentMethodGroupRels2) {

		Assert.assertEquals(
			paymentMethodGroupRels1.size(), paymentMethodGroupRels2.size());

		for (int i = 0; i < paymentMethodGroupRels1.size(); i++) {
			PaymentMethodGroupRel paymentMethodGroupRel1 =
				paymentMethodGroupRels1.get(i);
			PaymentMethodGroupRel paymentMethodGroupRel2 =
				paymentMethodGroupRels2.get(i);

			assertEquals(paymentMethodGroupRel1, paymentMethodGroupRel2);
		}
	}

	protected void assertEqualsIgnoringOrder(
		List<PaymentMethodGroupRel> paymentMethodGroupRels1,
		List<PaymentMethodGroupRel> paymentMethodGroupRels2) {

		Assert.assertEquals(
			paymentMethodGroupRels1.size(), paymentMethodGroupRels2.size());

		for (PaymentMethodGroupRel paymentMethodGroupRel1 :
				paymentMethodGroupRels1) {

			boolean contains = false;

			for (PaymentMethodGroupRel paymentMethodGroupRel2 :
					paymentMethodGroupRels2) {

				if (equals(paymentMethodGroupRel1, paymentMethodGroupRel2)) {
					contains = true;

					break;
				}
			}

			Assert.assertTrue(
				paymentMethodGroupRels2 + " does not contain " +
					paymentMethodGroupRel1,
				contains);
		}
	}

	protected void assertValid(PaymentMethodGroupRel paymentMethodGroupRel)
		throws Exception {

		boolean valid = true;

		if (paymentMethodGroupRel.getId() == null) {
			valid = false;
		}

		for (String additionalAssertFieldName :
				getAdditionalAssertFieldNames()) {

			if (Objects.equals("active", additionalAssertFieldName)) {
				if (paymentMethodGroupRel.getActive() == null) {
					valid = false;
				}

				continue;
			}

			if (Objects.equals("description", additionalAssertFieldName)) {
				if (paymentMethodGroupRel.getDescription() == null) {
					valid = false;
				}

				continue;
			}

			if (Objects.equals("name", additionalAssertFieldName)) {
				if (paymentMethodGroupRel.getName() == null) {
					valid = false;
				}

				continue;
			}

			if (Objects.equals(
					"paymentIntegrationKey", additionalAssertFieldName)) {

				if (paymentMethodGroupRel.getPaymentIntegrationKey() == null) {
					valid = false;
				}

				continue;
			}

			if (Objects.equals(
					"paymentMethodGroupRelOrderTypes",
					additionalAssertFieldName)) {

				if (paymentMethodGroupRel.
						getPaymentMethodGroupRelOrderTypes() == null) {

					valid = false;
				}

				continue;
			}

			if (Objects.equals(
					"paymentMethodGroupRelTerms", additionalAssertFieldName)) {

				if (paymentMethodGroupRel.getPaymentMethodGroupRelTerms() ==
						null) {

					valid = false;
				}

				continue;
			}

			if (Objects.equals("priority", additionalAssertFieldName)) {
				if (paymentMethodGroupRel.getPriority() == null) {
					valid = false;
				}

				continue;
			}

			if (Objects.equals("typeSettings", additionalAssertFieldName)) {
				if (paymentMethodGroupRel.getTypeSettings() == null) {
					valid = false;
				}

				continue;
			}

			throw new IllegalArgumentException(
				"Invalid additional assert field name " +
					additionalAssertFieldName);
		}

		Assert.assertTrue(valid);
	}

	protected void assertValid(Page<PaymentMethodGroupRel> page) {
		assertValid(page, Collections.emptyMap());
	}

	protected void assertValid(
		Page<PaymentMethodGroupRel> page,
		Map<String, Map<String, String>> expectedActions) {

		boolean valid = false;

		java.util.Collection<PaymentMethodGroupRel> paymentMethodGroupRels =
			page.getItems();

		int size = paymentMethodGroupRels.size();

		if ((page.getLastPage() > 0) && (page.getPage() > 0) &&
			(page.getPageSize() > 0) && (page.getTotalCount() > 0) &&
			(size > 0)) {

			valid = true;
		}

		Assert.assertTrue(valid);

		assertValid(page.getActions(), expectedActions);
	}

	protected void assertValid(
		Map<String, Map<String, String>> actions1,
		Map<String, Map<String, String>> actions2) {

		for (String key : actions2.keySet()) {
			Map action = actions1.get(key);

			Assert.assertNotNull(key + " does not contain an action", action);

			Map<String, String> expectedAction = actions2.get(key);

			Assert.assertEquals(
				expectedAction.get("method"), action.get("method"));
			Assert.assertEquals(expectedAction.get("href"), action.get("href"));
		}
	}

	protected String[] getAdditionalAssertFieldNames() {
		return new String[0];
	}

	protected List<GraphQLField> getGraphQLFields() throws Exception {
		List<GraphQLField> graphQLFields = new ArrayList<>();

		graphQLFields.add(new GraphQLField("id"));

		for (java.lang.reflect.Field field :
				getDeclaredFields(
					com.liferay.headless.commerce.admin.channel.dto.v1_0.
						PaymentMethodGroupRel.class)) {

			if (!ArrayUtil.contains(
					getAdditionalAssertFieldNames(), field.getName())) {

				continue;
			}

			graphQLFields.addAll(getGraphQLFields(field));
		}

		return graphQLFields;
	}

	protected List<GraphQLField> getGraphQLFields(
			java.lang.reflect.Field... fields)
		throws Exception {

		List<GraphQLField> graphQLFields = new ArrayList<>();

		for (java.lang.reflect.Field field : fields) {
			com.liferay.portal.vulcan.graphql.annotation.GraphQLField
				vulcanGraphQLField = field.getAnnotation(
					com.liferay.portal.vulcan.graphql.annotation.GraphQLField.
						class);

			if (vulcanGraphQLField != null) {
				Class<?> clazz = field.getType();

				if (clazz.isArray()) {
					clazz = clazz.getComponentType();
				}

				List<GraphQLField> childrenGraphQLFields = getGraphQLFields(
					getDeclaredFields(clazz));

				graphQLFields.add(
					new GraphQLField(field.getName(), childrenGraphQLFields));
			}
		}

		return graphQLFields;
	}

	protected String[] getIgnoredEntityFieldNames() {
		return new String[0];
	}

	protected boolean equals(
		PaymentMethodGroupRel paymentMethodGroupRel1,
		PaymentMethodGroupRel paymentMethodGroupRel2) {

		if (paymentMethodGroupRel1 == paymentMethodGroupRel2) {
			return true;
		}

		for (String additionalAssertFieldName :
				getAdditionalAssertFieldNames()) {

			if (Objects.equals("active", additionalAssertFieldName)) {
				if (!Objects.deepEquals(
						paymentMethodGroupRel1.getActive(),
						paymentMethodGroupRel2.getActive())) {

					return false;
				}

				continue;
			}

			if (Objects.equals("description", additionalAssertFieldName)) {
				if (!equals(
						(Map)paymentMethodGroupRel1.getDescription(),
						(Map)paymentMethodGroupRel2.getDescription())) {

					return false;
				}

				continue;
			}

			if (Objects.equals("id", additionalAssertFieldName)) {
				if (!Objects.deepEquals(
						paymentMethodGroupRel1.getId(),
						paymentMethodGroupRel2.getId())) {

					return false;
				}

				continue;
			}

			if (Objects.equals("name", additionalAssertFieldName)) {
				if (!equals(
						(Map)paymentMethodGroupRel1.getName(),
						(Map)paymentMethodGroupRel2.getName())) {

					return false;
				}

				continue;
			}

			if (Objects.equals(
					"paymentIntegrationKey", additionalAssertFieldName)) {

				if (!Objects.deepEquals(
						paymentMethodGroupRel1.getPaymentIntegrationKey(),
						paymentMethodGroupRel2.getPaymentIntegrationKey())) {

					return false;
				}

				continue;
			}

			if (Objects.equals(
					"paymentMethodGroupRelOrderTypes",
					additionalAssertFieldName)) {

				if (!Objects.deepEquals(
						paymentMethodGroupRel1.
							getPaymentMethodGroupRelOrderTypes(),
						paymentMethodGroupRel2.
							getPaymentMethodGroupRelOrderTypes())) {

					return false;
				}

				continue;
			}

			if (Objects.equals(
					"paymentMethodGroupRelTerms", additionalAssertFieldName)) {

				if (!Objects.deepEquals(
						paymentMethodGroupRel1.getPaymentMethodGroupRelTerms(),
						paymentMethodGroupRel2.
							getPaymentMethodGroupRelTerms())) {

					return false;
				}

				continue;
			}

			if (Objects.equals("priority", additionalAssertFieldName)) {
				if (!Objects.deepEquals(
						paymentMethodGroupRel1.getPriority(),
						paymentMethodGroupRel2.getPriority())) {

					return false;
				}

				continue;
			}

			if (Objects.equals("typeSettings", additionalAssertFieldName)) {
				if (!equals(
						(Map)paymentMethodGroupRel1.getTypeSettings(),
						(Map)paymentMethodGroupRel2.getTypeSettings())) {

					return false;
				}

				continue;
			}

			throw new IllegalArgumentException(
				"Invalid additional assert field name " +
					additionalAssertFieldName);
		}

		return true;
	}

	protected boolean equals(
		Map<String, Object> map1, Map<String, Object> map2) {

		if (Objects.equals(map1.keySet(), map2.keySet())) {
			for (Map.Entry<String, Object> entry : map1.entrySet()) {
				if (entry.getValue() instanceof Map) {
					if (!equals(
							(Map)entry.getValue(),
							(Map)map2.get(entry.getKey()))) {

						return false;
					}
				}
				else if (!Objects.deepEquals(
							entry.getValue(), map2.get(entry.getKey()))) {

					return false;
				}
			}

			return true;
		}

		return false;
	}

	protected java.lang.reflect.Field[] getDeclaredFields(Class clazz)
		throws Exception {

		if (clazz.getClassLoader() == null) {
			return new java.lang.reflect.Field[0];
		}

		return TransformUtil.transform(
			ReflectionUtil.getDeclaredFields(clazz),
			field -> {
				if (field.isSynthetic()) {
					return null;
				}

				return field;
			},
			java.lang.reflect.Field.class);
	}

	protected java.util.Collection<EntityField> getEntityFields()
		throws Exception {

		if (!(_paymentMethodGroupRelResource instanceof EntityModelResource)) {
			throw new UnsupportedOperationException(
				"Resource is not an instance of EntityModelResource");
		}

		EntityModelResource entityModelResource =
			(EntityModelResource)_paymentMethodGroupRelResource;

		EntityModel entityModel = entityModelResource.getEntityModel(
			new MultivaluedHashMap());

		if (entityModel == null) {
			return Collections.emptyList();
		}

		Map<String, EntityField> entityFieldsMap =
			entityModel.getEntityFieldsMap();

		return entityFieldsMap.values();
	}

	protected List<EntityField> getEntityFields(EntityField.Type type)
		throws Exception {

		return TransformUtil.transform(
			getEntityFields(),
			entityField -> {
				if (!Objects.equals(entityField.getType(), type) ||
					ArrayUtil.contains(
						getIgnoredEntityFieldNames(), entityField.getName())) {

					return null;
				}

				return entityField;
			});
	}

	protected String getFilterString(
		EntityField entityField, String operator,
		PaymentMethodGroupRel paymentMethodGroupRel) {

		StringBundler sb = new StringBundler();

		String entityFieldName = entityField.getName();

		sb.append(entityFieldName);

		sb.append(" ");
		sb.append(operator);
		sb.append(" ");

		if (entityFieldName.equals("active")) {
			throw new IllegalArgumentException(
				"Invalid entity field " + entityFieldName);
		}

		if (entityFieldName.equals("description")) {
			throw new IllegalArgumentException(
				"Invalid entity field " + entityFieldName);
		}

		if (entityFieldName.equals("id")) {
			throw new IllegalArgumentException(
				"Invalid entity field " + entityFieldName);
		}

		if (entityFieldName.equals("name")) {
			throw new IllegalArgumentException(
				"Invalid entity field " + entityFieldName);
		}

		if (entityFieldName.equals("paymentIntegrationKey")) {
			Object object = paymentMethodGroupRel.getPaymentIntegrationKey();

			String value = String.valueOf(object);

			if (operator.equals("contains")) {
				sb = new StringBundler();

				sb.append("contains(");
				sb.append(entityFieldName);
				sb.append(",'");

				if ((object != null) && (value.length() > 2)) {
					sb.append(value.substring(1, value.length() - 1));
				}
				else {
					sb.append(value);
				}

				sb.append("')");
			}
			else if (operator.equals("startswith")) {
				sb = new StringBundler();

				sb.append("startswith(");
				sb.append(entityFieldName);
				sb.append(",'");

				if ((object != null) && (value.length() > 1)) {
					sb.append(value.substring(0, value.length() - 1));
				}
				else {
					sb.append(value);
				}

				sb.append("')");
			}
			else {
				sb.append("'");
				sb.append(value);
				sb.append("'");
			}

			return sb.toString();
		}

		if (entityFieldName.equals("paymentMethodGroupRelOrderTypes")) {
			throw new IllegalArgumentException(
				"Invalid entity field " + entityFieldName);
		}

		if (entityFieldName.equals("paymentMethodGroupRelTerms")) {
			throw new IllegalArgumentException(
				"Invalid entity field " + entityFieldName);
		}

		if (entityFieldName.equals("priority")) {
			sb.append(String.valueOf(paymentMethodGroupRel.getPriority()));

			return sb.toString();
		}

		if (entityFieldName.equals("typeSettings")) {
			throw new IllegalArgumentException(
				"Invalid entity field " + entityFieldName);
		}

		throw new IllegalArgumentException(
			"Invalid entity field " + entityFieldName);
	}

	protected String invoke(String query) throws Exception {
		HttpInvoker httpInvoker = HttpInvoker.newHttpInvoker();

		httpInvoker.body(
			JSONUtil.put(
				"query", query
			).toString(),
			"application/json");
		httpInvoker.httpMethod(HttpInvoker.HttpMethod.POST);
		httpInvoker.path(
			"http://localhost:" + PortalUtil.getPortalServerPort(false) +
				"/o/graphql");
		httpInvoker.userNameAndPassword(
			"test@liferay.com:" + PropsValues.DEFAULT_ADMIN_PASSWORD);

		HttpInvoker.HttpResponse httpResponse = httpInvoker.invoke();

		return httpResponse.getContent();
	}

	protected JSONObject invokeGraphQLMutation(GraphQLField graphQLField)
		throws Exception {

		GraphQLField mutationGraphQLField = new GraphQLField(
			"mutation", graphQLField);

		return JSONFactoryUtil.createJSONObject(
			invoke(mutationGraphQLField.toString()));
	}

	protected JSONObject invokeGraphQLQuery(GraphQLField graphQLField)
		throws Exception {

		GraphQLField queryGraphQLField = new GraphQLField(
			"query", graphQLField);

		return JSONFactoryUtil.createJSONObject(
			invoke(queryGraphQLField.toString()));
	}

	protected PaymentMethodGroupRel randomPaymentMethodGroupRel()
		throws Exception {

		return new PaymentMethodGroupRel() {
			{
				active = RandomTestUtil.randomBoolean();
				id = RandomTestUtil.randomLong();
				paymentIntegrationKey = StringUtil.toLowerCase(
					RandomTestUtil.randomString());
				priority = RandomTestUtil.randomDouble();
			}
		};
	}

	protected PaymentMethodGroupRel randomIrrelevantPaymentMethodGroupRel()
		throws Exception {

		PaymentMethodGroupRel randomIrrelevantPaymentMethodGroupRel =
			randomPaymentMethodGroupRel();

		return randomIrrelevantPaymentMethodGroupRel;
	}

	protected PaymentMethodGroupRel randomPatchPaymentMethodGroupRel()
		throws Exception {

		return randomPaymentMethodGroupRel();
	}

	protected PaymentMethodGroupRelResource paymentMethodGroupRelResource;
	protected com.liferay.portal.kernel.model.Group irrelevantGroup;
	protected com.liferay.portal.kernel.model.Company testCompany;
	protected com.liferay.portal.kernel.model.Group testGroup;

	protected static class BeanTestUtil {

		public static void copyProperties(Object source, Object target)
			throws Exception {

			Class<?> sourceClass = source.getClass();

			Class<?> targetClass = target.getClass();

			for (java.lang.reflect.Field field :
					_getAllDeclaredFields(sourceClass)) {

				if (field.isSynthetic()) {
					continue;
				}

				Method getMethod = _getMethod(
					sourceClass, field.getName(), "get");

				try {
					Method setMethod = _getMethod(
						targetClass, field.getName(), "set",
						getMethod.getReturnType());

					setMethod.invoke(target, getMethod.invoke(source));
				}
				catch (Exception e) {
					continue;
				}
			}
		}

		public static boolean hasProperty(Object bean, String name) {
			Method setMethod = _getMethod(
				bean.getClass(), "set" + StringUtil.upperCaseFirstLetter(name));

			if (setMethod != null) {
				return true;
			}

			return false;
		}

		public static void setProperty(Object bean, String name, Object value)
			throws Exception {

			Class<?> clazz = bean.getClass();

			Method setMethod = _getMethod(
				clazz, "set" + StringUtil.upperCaseFirstLetter(name));

			if (setMethod == null) {
				throw new NoSuchMethodException();
			}

			Class<?>[] parameterTypes = setMethod.getParameterTypes();

			setMethod.invoke(bean, _translateValue(parameterTypes[0], value));
		}

		private static List<java.lang.reflect.Field> _getAllDeclaredFields(
			Class<?> clazz) {

			List<java.lang.reflect.Field> fields = new ArrayList<>();

			while ((clazz != null) && (clazz != Object.class)) {
				for (java.lang.reflect.Field field :
						clazz.getDeclaredFields()) {

					fields.add(field);
				}

				clazz = clazz.getSuperclass();
			}

			return fields;
		}

		private static Method _getMethod(Class<?> clazz, String name) {
			for (Method method : clazz.getMethods()) {
				if (name.equals(method.getName()) &&
					(method.getParameterCount() == 1) &&
					_parameterTypes.contains(method.getParameterTypes()[0])) {

					return method;
				}
			}

			return null;
		}

		private static Method _getMethod(
				Class<?> clazz, String fieldName, String prefix,
				Class<?>... parameterTypes)
			throws Exception {

			return clazz.getMethod(
				prefix + StringUtil.upperCaseFirstLetter(fieldName),
				parameterTypes);
		}

		private static Object _translateValue(
			Class<?> parameterType, Object value) {

			if ((value instanceof Integer) &&
				parameterType.equals(Long.class)) {

				Integer intValue = (Integer)value;

				return intValue.longValue();
			}

			return value;
		}

		private static final Set<Class<?>> _parameterTypes = new HashSet<>(
			Arrays.asList(
				Boolean.class, Date.class, Double.class, Integer.class,
				Long.class, Map.class, String.class));

	}

	protected class GraphQLField {

		public GraphQLField(String key, GraphQLField... graphQLFields) {
			this(key, new HashMap<>(), graphQLFields);
		}

		public GraphQLField(String key, List<GraphQLField> graphQLFields) {
			this(key, new HashMap<>(), graphQLFields);
		}

		public GraphQLField(
			String key, Map<String, Object> parameterMap,
			GraphQLField... graphQLFields) {

			_key = key;
			_parameterMap = parameterMap;
			_graphQLFields = Arrays.asList(graphQLFields);
		}

		public GraphQLField(
			String key, Map<String, Object> parameterMap,
			List<GraphQLField> graphQLFields) {

			_key = key;
			_parameterMap = parameterMap;
			_graphQLFields = graphQLFields;
		}

		@Override
		public String toString() {
			StringBuilder sb = new StringBuilder(_key);

			if (!_parameterMap.isEmpty()) {
				sb.append("(");

				for (Map.Entry<String, Object> entry :
						_parameterMap.entrySet()) {

					sb.append(entry.getKey());
					sb.append(": ");
					sb.append(entry.getValue());
					sb.append(", ");
				}

				sb.setLength(sb.length() - 2);

				sb.append(")");
			}

			if (!_graphQLFields.isEmpty()) {
				sb.append("{");

				for (GraphQLField graphQLField : _graphQLFields) {
					sb.append(graphQLField.toString());
					sb.append(", ");
				}

				sb.setLength(sb.length() - 2);

				sb.append("}");
			}

			return sb.toString();
		}

		private final List<GraphQLField> _graphQLFields;
		private final String _key;
		private final Map<String, Object> _parameterMap;

	}

	private static final com.liferay.portal.kernel.log.Log _log =
		LogFactoryUtil.getLog(BasePaymentMethodGroupRelResourceTestCase.class);

	private static Format _format;

	private com.liferay.portal.kernel.model.User _testCompanyAdminUser;

	@Inject
	private com.liferay.headless.commerce.admin.channel.resource.v1_0.
		PaymentMethodGroupRelResource _paymentMethodGroupRelResource;

}
// LIFERAY-REST-BUILDER-HASH:-181825661