/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.resource.v1_0.test;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.util.ISO8601DateFormat;

import com.liferay.headless.batch.engine.client.dto.v1_0.ImportTask;
import com.liferay.headless.batch.engine.client.resource.v1_0.ImportTaskResource;
import com.liferay.headless.commerce.admin.catalog.client.dto.v1_0.WishList;
import com.liferay.headless.commerce.admin.catalog.client.http.HttpInvoker;
import com.liferay.headless.commerce.admin.catalog.client.pagination.Page;
import com.liferay.headless.commerce.admin.catalog.client.pagination.Pagination;
import com.liferay.headless.commerce.admin.catalog.client.resource.v1_0.WishListResource;
import com.liferay.headless.commerce.admin.catalog.client.serdes.v1_0.WishListSerDes;
import com.liferay.oauth2.provider.scope.ScopeChecker;
import com.liferay.petra.function.UnsafeTriConsumer;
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
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.service.ResourceActionLocalService;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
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
import com.liferay.portal.kernel.util.Time;
import com.liferay.portal.odata.entity.EntityField;
import com.liferay.portal.odata.entity.EntityModel;
import com.liferay.portal.search.test.rule.SearchTestRule;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;
import com.liferay.portal.vulcan.accept.language.AcceptLanguage;
import com.liferay.portal.vulcan.crud.VulcanCRUDItemDelegateBuilder.VulcanCRUDItemDelegateSafeCloseable;
import com.liferay.portal.vulcan.crud.VulcanCRUDItemDelegateBuilderRegistry;
import com.liferay.portal.vulcan.resource.EntityModelResource;

import jakarta.annotation.Generated;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.PathSegment;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;

import java.lang.reflect.Method;

import java.net.URI;

import java.text.Format;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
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

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * @author Zoltán Takács
 * @generated
 */
@Generated("")
public abstract class BaseWishListResourceTestCase {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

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

		_wishListResource.setContextCompany(testCompany);

		_testCompanyAdminUser = UserTestUtil.getAdminUser(
			testCompany.getCompanyId());

		wishListResource = WishListResource.builder(
		).authentication(
			_testCompanyAdminUser.getEmailAddress(),
			PropsValues.DEFAULT_ADMIN_PASSWORD
		).endpoint(
			testCompany.getVirtualHostname(),
			PortalUtil.getPortalServerPort(false), "http"
		).locale(
			LocaleUtil.getDefault()
		).build();

		importTaskResource = ImportTaskResource.builder(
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

		WishList wishList1 = randomWishList();

		String json = objectMapper.writeValueAsString(wishList1);

		WishList wishList2 = WishListSerDes.toDTO(json);

		Assert.assertTrue(equals(wishList1, wishList2));
	}

	@Test
	public void testClientSerDesToJSON() throws Exception {
		ObjectMapper objectMapper = getClientSerDesObjectMapper();

		WishList wishList = randomWishList();

		String json1 = objectMapper.writeValueAsString(wishList);
		String json2 = WishListSerDes.toJSON(wishList);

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

		WishList wishList = randomWishList();

		wishList.setExternalReferenceCode(regex);
		wishList.setName(regex);
		wishList.setSiteExternalReferenceCode(regex);

		String json = WishListSerDes.toJSON(wishList);

		Assert.assertFalse(json.contains(regex));

		wishList = WishListSerDes.toDTO(json);

		Assert.assertEquals(regex, wishList.getExternalReferenceCode());
		Assert.assertEquals(regex, wishList.getName());
		Assert.assertEquals(regex, wishList.getSiteExternalReferenceCode());
	}

	@Test
	public void testDeleteWishList() throws Exception {
		@SuppressWarnings("PMD.UnusedLocalVariable")
		WishList wishList = testDeleteWishList_addWishList();

		assertHttpResponseStatusCode(
			204, wishListResource.deleteWishListHttpResponse(wishList.getId()));

		assertHttpResponseStatusCode(
			404, wishListResource.getWishListHttpResponse(wishList.getId()));
		assertHttpResponseStatusCode(
			404, wishListResource.getWishListHttpResponse(0L));
	}

	protected WishList testDeleteWishList_addWishList() throws Exception {
		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testGraphQLDeleteWishList() throws Exception {

		// No namespace

		@SuppressWarnings("PMD.UnusedLocalVariable")
		WishList wishList1 = testGraphQLDeleteWishList_addWishList();

		Assert.assertTrue(
			JSONUtil.getValueAsBoolean(
				invokeGraphQLMutation(
					new GraphQLField(
						"deleteWishList",
						new HashMap<String, Object>() {
							{
								put("id", wishList1.getId());
							}
						})),
				"JSONObject/data", "Object/deleteWishList"));

		JSONArray errorsJSONArray1 = JSONUtil.getValueAsJSONArray(
			invokeGraphQLQuery(
				new GraphQLField(
					"wishList",
					new HashMap<String, Object>() {
						{
							put("id", wishList1.getId());
						}
					},
					getGraphQLFields())),
			"JSONArray/errors");

		Assert.assertTrue(errorsJSONArray1.length() > 0);

		// Using the namespace headlessCommerceAdminCatalog_v1_0

		@SuppressWarnings("PMD.UnusedLocalVariable")
		WishList wishList2 = testGraphQLDeleteWishList_addWishList();

		Assert.assertTrue(
			JSONUtil.getValueAsBoolean(
				invokeGraphQLMutation(
					new GraphQLField(
						"headlessCommerceAdminCatalog_v1_0",
						new GraphQLField(
							"deleteWishList",
							new HashMap<String, Object>() {
								{
									put("id", wishList2.getId());
								}
							}))),
				"JSONObject/data",
				"JSONObject/headlessCommerceAdminCatalog_v1_0",
				"Object/deleteWishList"));

		JSONArray errorsJSONArray2 = JSONUtil.getValueAsJSONArray(
			invokeGraphQLQuery(
				new GraphQLField(
					"headlessCommerceAdminCatalog_v1_0",
					new GraphQLField(
						"wishList",
						new HashMap<String, Object>() {
							{
								put("id", wishList2.getId());
							}
						},
						getGraphQLFields()))),
			"JSONArray/errors");

		Assert.assertTrue(errorsJSONArray2.length() > 0);
	}

	protected WishList testGraphQLDeleteWishList_addWishList()
		throws Exception {

		return testGraphQLWishList_addWishList();
	}

	@Test
	public void testDeleteWishListBatch() throws Exception {
		WishList wishList1 = testDeleteWishListBatch_addWishList();

		testDeleteWishListBatch_deleteWishList(
			202, wishList1.getExternalReferenceCode(), null);

		assertHttpResponseStatusCode(
			404, wishListResource.getWishListHttpResponse(wishList1.getId()));

		wishList1 = testDeleteWishListBatch_addWishList();

		testDeleteWishListBatch_deleteWishList(202, null, wishList1.getId());

		assertHttpResponseStatusCode(
			404, wishListResource.getWishListHttpResponse(wishList1.getId()));

		wishList1 = testDeleteWishListBatch_addWishList();
		WishList wishList2 = testDeleteWishListBatch_addWishList();

		testDeleteWishListBatch_deleteWishList(
			202, wishList2.getExternalReferenceCode(), wishList1.getId());

		assertHttpResponseStatusCode(
			404, wishListResource.getWishListHttpResponse(wishList1.getId()));
		assertHttpResponseStatusCode(
			200, wishListResource.getWishListHttpResponse(wishList2.getId()));

		testDeleteWishListBatch_deleteWishList(
			202, wishList2.getExternalReferenceCode(), wishList1.getId());

		assertHttpResponseStatusCode(
			404, wishListResource.getWishListHttpResponse(wishList2.getId()));
	}

	protected WishList testDeleteWishListBatch_addWishList() throws Exception {
		return testDeleteWishList_addWishList();
	}

	protected void testDeleteWishListBatch_deleteWishList(
			int expectedStatusCode, String externalReferenceCode, Long id)
		throws Exception {

		HttpInvoker.HttpResponse httpResponse =
			wishListResource.deleteWishListBatchHttpResponse(
				null,
				JSONUtil.putAll(
					JSONUtil.put(
						"externalReferenceCode", () -> externalReferenceCode
					).put(
						"id", () -> id
					)));

		Assert.assertEquals(expectedStatusCode, httpResponse.getStatusCode());

		waitForFinish(
			"COMPLETED",
			JSONFactoryUtil.createJSONObject(httpResponse.getContent()));
	}

	@Test
	public void testDeleteWishListByExternalReferenceCode() throws Exception {
		@SuppressWarnings("PMD.UnusedLocalVariable")
		WishList wishList =
			testDeleteWishListByExternalReferenceCode_addWishList();

		assertHttpResponseStatusCode(
			204,
			wishListResource.deleteWishListByExternalReferenceCodeHttpResponse(
				wishList.getExternalReferenceCode()));

		assertHttpResponseStatusCode(
			404,
			wishListResource.getWishListByExternalReferenceCodeHttpResponse(
				wishList.getExternalReferenceCode()));
		assertHttpResponseStatusCode(
			404,
			wishListResource.getWishListByExternalReferenceCodeHttpResponse(
				"-"));
	}

	protected WishList testDeleteWishListByExternalReferenceCode_addWishList()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testGraphQLDeleteWishListByExternalReferenceCode()
		throws Exception {

		// No namespace

		@SuppressWarnings("PMD.UnusedLocalVariable")
		WishList wishList1 =
			testGraphQLDeleteWishListByExternalReferenceCode_addWishList();

		Assert.assertTrue(
			JSONUtil.getValueAsBoolean(
				invokeGraphQLMutation(
					new GraphQLField(
						"deleteWishListByExternalReferenceCode",
						new HashMap<String, Object>() {
							{
								put(
									"externalReferenceCode",
									"\"" +
										wishList1.getExternalReferenceCode() +
											"\"");
							}
						})),
				"JSONObject/data",
				"Object/deleteWishListByExternalReferenceCode"));

		JSONArray errorsJSONArray1 = JSONUtil.getValueAsJSONArray(
			invokeGraphQLQuery(
				new GraphQLField(
					"wishListByExternalReferenceCode",
					new HashMap<String, Object>() {
						{
							put(
								"externalReferenceCode",
								"\"" + wishList1.getExternalReferenceCode() +
									"\"");
						}
					},
					getGraphQLFields())),
			"JSONArray/errors");

		Assert.assertTrue(errorsJSONArray1.length() > 0);

		// Using the namespace headlessCommerceAdminCatalog_v1_0

		@SuppressWarnings("PMD.UnusedLocalVariable")
		WishList wishList2 =
			testGraphQLDeleteWishListByExternalReferenceCode_addWishList();

		Assert.assertTrue(
			JSONUtil.getValueAsBoolean(
				invokeGraphQLMutation(
					new GraphQLField(
						"headlessCommerceAdminCatalog_v1_0",
						new GraphQLField(
							"deleteWishListByExternalReferenceCode",
							new HashMap<String, Object>() {
								{
									put(
										"externalReferenceCode",
										"\"" +
											wishList2.
												getExternalReferenceCode() +
													"\"");
								}
							}))),
				"JSONObject/data",
				"JSONObject/headlessCommerceAdminCatalog_v1_0",
				"Object/deleteWishListByExternalReferenceCode"));

		JSONArray errorsJSONArray2 = JSONUtil.getValueAsJSONArray(
			invokeGraphQLQuery(
				new GraphQLField(
					"headlessCommerceAdminCatalog_v1_0",
					new GraphQLField(
						"wishListByExternalReferenceCode",
						new HashMap<String, Object>() {
							{
								put(
									"externalReferenceCode",
									"\"" +
										wishList2.getExternalReferenceCode() +
											"\"");
							}
						},
						getGraphQLFields()))),
			"JSONArray/errors");

		Assert.assertTrue(errorsJSONArray2.length() > 0);
	}

	protected WishList
			testGraphQLDeleteWishListByExternalReferenceCode_addWishList()
		throws Exception {

		return testGraphQLWishList_addWishList();
	}

	@Test
	public void testGetWishList() throws Exception {
		WishList postWishList = testGetWishList_addWishList();

		WishList getWishList = wishListResource.getWishList(
			postWishList.getId());

		assertEquals(postWishList, getWishList);
		assertValid(getWishList);
	}

	@Test
	public void testVulcanCRUDItemDelegateGetItem() throws Exception {
		WishList postWishList = testGetWishList_addWishList();

		WishList getWishList = wishListResource.getWishList(
			postWishList.getId());

		try (VulcanCRUDItemDelegateSafeCloseable<?>
				vulcanCRUDItemDelegateSafeCloseable =
					_vulcanCRUDItemDelegateBuilderRegistry.builder(
						testCompany,
						"com.liferay.headless.commerce.admin.catalog.dto.v1_0.WishList"
					).acceptLanguage(
						new AcceptLanguage() {

							@Override
							public List<Locale> getLocales() {
								return Arrays.asList(LocaleUtil.getDefault());
							}

							@Override
							public String getPreferredLanguageId() {
								return LocaleUtil.toLanguageId(
									LocaleUtil.getDefault());
							}

							@Override
							public Locale getPreferredLocale() {
								return LocaleUtil.getDefault();
							}

						}
					).groupLocalService(
						_groupLocalService
					).httpServletRequest(
						testVulcanCRUDItemDelegate_getHttpServletRequest()
					).httpServletResponse(
						new MockHttpServletResponse()
					).resourceActionLocalService(
						_resourceActionLocalService
					).resourcePermissionLocalService(
						_resourcePermissionLocalService
					).roleLocalService(
						_roleLocalService
					).scopeChecker(
						_scopeChecker
					).uriInfo(
						testVulcanCRUDItemDelegate_getUriInfo()
					).user(
						testVulcanCRUDItemDelegate_getUser()
					).buildWithSafeCloseable()) {

			Object item = vulcanCRUDItemDelegateSafeCloseable.getItem(
				postWishList.getId());

			assertEquals(getWishList, WishListSerDes.toDTO(item.toString()));
		}
	}

	protected HttpServletRequest
		testVulcanCRUDItemDelegate_getHttpServletRequest() {

		return new MockHttpServletRequest() {

			@Override
			public StringBuffer getRequestURL() {
				return new StringBuffer(
					StringBundler.concat(
						"http://localhost:",
						String.valueOf(PortalUtil.getPortalServerPort(false)),
						"/o/v1.0/", RandomTestUtil.randomString(), "/",
						RandomTestUtil.randomString()));
			}

		};
	}

	protected UriInfo testVulcanCRUDItemDelegate_getUriInfo() {
		String applicationPath = RandomTestUtil.randomString() + "/";
		String resourcePath = RandomTestUtil.randomString();

		return new UriInfo() {

			@Override
			public String getPath() {
				return resourcePath;
			}

			@Override
			public String getPath(boolean decode) {
				return getPath();
			}

			@Override
			public List<PathSegment> getPathSegments() {
				return Collections.emptyList();
			}

			@Override
			public List<PathSegment> getPathSegments(boolean decode) {
				return getPathSegments();
			}

			@Override
			public URI getRequestUri() {
				return URI.create(
					StringBundler.concat(
						"http://localhost:",
						PortalUtil.getPortalServerPort(false), "/o/",
						applicationPath, resourcePath));
			}

			@Override
			public UriBuilder getRequestUriBuilder() {
				return UriBuilder.fromUri(getRequestUri());
			}

			@Override
			public URI getAbsolutePath() {
				return getRequestUri();
			}

			@Override
			public UriBuilder getAbsolutePathBuilder() {
				return getRequestUriBuilder();
			}

			@Override
			public URI getBaseUri() {
				return URI.create(
					StringBundler.concat(
						"http://localhost:",
						PortalUtil.getPortalServerPort(false), "/o/",
						applicationPath));
			}

			@Override
			public UriBuilder getBaseUriBuilder() {
				return UriBuilder.fromUri(getBaseUri());
			}

			@Override
			public MultivaluedMap<String, String> getPathParameters() {
				return new MultivaluedHashMap<>();
			}

			@Override
			public MultivaluedMap<String, String> getPathParameters(
				boolean decode) {

				return getPathParameters();
			}

			@Override
			public MultivaluedMap<String, String> getQueryParameters() {
				return new MultivaluedHashMap<>();
			}

			@Override
			public MultivaluedMap<String, String> getQueryParameters(
				boolean decode) {

				return getQueryParameters();
			}

			@Override
			public List<String> getMatchedURIs() {
				return Collections.emptyList();
			}

			@Override
			public List<String> getMatchedURIs(boolean decode) {
				return getMatchedURIs();
			}

			@Override
			public List<Object> getMatchedResources() {
				return Collections.emptyList();
			}

			@Override
			public URI resolve(URI requestUri) {
				return getBaseUri().resolve(requestUri);
			}

			@Override
			public URI relativize(URI uri) {
				return getBaseUri().relativize(uri);
			}

		};
	}

	protected com.liferay.portal.kernel.model.User
		testVulcanCRUDItemDelegate_getUser() {

		return _testCompanyAdminUser;
	}

	protected WishList testGetWishList_addWishList() throws Exception {
		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testGraphQLGetWishList() throws Exception {
		WishList wishList = testGraphQLGetWishList_addWishList();

		// No namespace

		Assert.assertTrue(
			equals(
				wishList,
				WishListSerDes.toDTO(
					JSONUtil.getValueAsString(
						invokeGraphQLQuery(
							new GraphQLField(
								"wishList",
								new HashMap<String, Object>() {
									{
										put("id", wishList.getId());
									}
								},
								getGraphQLFields())),
						"JSONObject/data", "Object/wishList"))));

		// Using the namespace headlessCommerceAdminCatalog_v1_0

		Assert.assertTrue(
			equals(
				wishList,
				WishListSerDes.toDTO(
					JSONUtil.getValueAsString(
						invokeGraphQLQuery(
							new GraphQLField(
								"headlessCommerceAdminCatalog_v1_0",
								new GraphQLField(
									"wishList",
									new HashMap<String, Object>() {
										{
											put("id", wishList.getId());
										}
									},
									getGraphQLFields()))),
						"JSONObject/data",
						"JSONObject/headlessCommerceAdminCatalog_v1_0",
						"Object/wishList"))));
	}

	@Test
	public void testGraphQLGetWishListNotFound() throws Exception {
		Long irrelevantId = RandomTestUtil.randomLong();

		// No namespace

		Assert.assertEquals(
			"Not Found",
			JSONUtil.getValueAsString(
				invokeGraphQLQuery(
					new GraphQLField(
						"wishList",
						new HashMap<String, Object>() {
							{
								put("id", irrelevantId);
							}
						},
						getGraphQLFields())),
				"JSONArray/errors", "Object/0", "JSONObject/extensions",
				"Object/code"));

		// Using the namespace headlessCommerceAdminCatalog_v1_0

		Assert.assertEquals(
			"Not Found",
			JSONUtil.getValueAsString(
				invokeGraphQLQuery(
					new GraphQLField(
						"headlessCommerceAdminCatalog_v1_0",
						new GraphQLField(
							"wishList",
							new HashMap<String, Object>() {
								{
									put("id", irrelevantId);
								}
							},
							getGraphQLFields()))),
				"JSONArray/errors", "Object/0", "JSONObject/extensions",
				"Object/code"));
	}

	protected WishList testGraphQLGetWishList_addWishList() throws Exception {
		return testGraphQLWishList_addWishList();
	}

	@Test
	public void testGetWishListByExternalReferenceCode() throws Exception {
		WishList postWishList =
			testGetWishListByExternalReferenceCode_addWishList();

		WishList getWishList =
			wishListResource.getWishListByExternalReferenceCode(
				postWishList.getExternalReferenceCode());

		assertEquals(postWishList, getWishList);
		assertValid(getWishList);
	}

	protected WishList testGetWishListByExternalReferenceCode_addWishList()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testGraphQLGetWishListByExternalReferenceCode()
		throws Exception {

		WishList wishList =
			testGraphQLGetWishListByExternalReferenceCode_addWishList();

		// No namespace

		Assert.assertTrue(
			equals(
				wishList,
				WishListSerDes.toDTO(
					JSONUtil.getValueAsString(
						invokeGraphQLQuery(
							new GraphQLField(
								"wishListByExternalReferenceCode",
								new HashMap<String, Object>() {
									{
										put(
											"externalReferenceCode",
											"\"" +
												wishList.
													getExternalReferenceCode() +
														"\"");
									}
								},
								getGraphQLFields())),
						"JSONObject/data",
						"Object/wishListByExternalReferenceCode"))));

		// Using the namespace headlessCommerceAdminCatalog_v1_0

		Assert.assertTrue(
			equals(
				wishList,
				WishListSerDes.toDTO(
					JSONUtil.getValueAsString(
						invokeGraphQLQuery(
							new GraphQLField(
								"headlessCommerceAdminCatalog_v1_0",
								new GraphQLField(
									"wishListByExternalReferenceCode",
									new HashMap<String, Object>() {
										{
											put(
												"externalReferenceCode",
												"\"" +
													wishList.
														getExternalReferenceCode() +
															"\"");
										}
									},
									getGraphQLFields()))),
						"JSONObject/data",
						"JSONObject/headlessCommerceAdminCatalog_v1_0",
						"Object/wishListByExternalReferenceCode"))));
	}

	@Test
	public void testGraphQLGetWishListByExternalReferenceCodeNotFound()
		throws Exception {

		String irrelevantExternalReferenceCode =
			"\"" + RandomTestUtil.randomString() + "\"";

		// No namespace

		Assert.assertEquals(
			"Not Found",
			JSONUtil.getValueAsString(
				invokeGraphQLQuery(
					new GraphQLField(
						"wishListByExternalReferenceCode",
						new HashMap<String, Object>() {
							{
								put(
									"externalReferenceCode",
									irrelevantExternalReferenceCode);
							}
						},
						getGraphQLFields())),
				"JSONArray/errors", "Object/0", "JSONObject/extensions",
				"Object/code"));

		// Using the namespace headlessCommerceAdminCatalog_v1_0

		Assert.assertEquals(
			"Not Found",
			JSONUtil.getValueAsString(
				invokeGraphQLQuery(
					new GraphQLField(
						"headlessCommerceAdminCatalog_v1_0",
						new GraphQLField(
							"wishListByExternalReferenceCode",
							new HashMap<String, Object>() {
								{
									put(
										"externalReferenceCode",
										irrelevantExternalReferenceCode);
								}
							},
							getGraphQLFields()))),
				"JSONArray/errors", "Object/0", "JSONObject/extensions",
				"Object/code"));
	}

	protected WishList
			testGraphQLGetWishListByExternalReferenceCode_addWishList()
		throws Exception {

		return testGraphQLWishList_addWishList();
	}

	@Test
	public void testGetWishListsPage() throws Exception {
		Page<WishList> page = wishListResource.getWishListsPage(
			null, null, Pagination.of(1, 10), null);

		long totalCount = page.getTotalCount();

		WishList wishList1 = testGetWishListsPage_addWishList(randomWishList());

		WishList wishList2 = testGetWishListsPage_addWishList(randomWishList());

		page = wishListResource.getWishListsPage(
			null, null, Pagination.of(1, (int)totalCount + 2), null);

		Assert.assertEquals(totalCount + 2, page.getTotalCount());

		assertContains(wishList1, (List<WishList>)page.getItems());
		assertContains(wishList2, (List<WishList>)page.getItems());
		assertValid(page, testGetWishListsPage_getExpectedActions());

		wishListResource.deleteWishList(wishList1.getId());

		wishListResource.deleteWishList(wishList2.getId());
	}

	protected Map<String, Map<String, String>>
			testGetWishListsPage_getExpectedActions()
		throws Exception {

		Map<String, Map<String, String>> expectedActions = new HashMap<>();

		return expectedActions;
	}

	@Test
	public void testGetWishListsPageWithFilterDateTimeEquals()
		throws Exception {

		List<EntityField> entityFields = getEntityFields(
			EntityField.Type.DATE_TIME);

		if (entityFields.isEmpty()) {
			return;
		}

		WishList wishList1 = randomWishList();

		wishList1 = testGetWishListsPage_addWishList(wishList1);

		for (EntityField entityField : entityFields) {
			Page<WishList> page = wishListResource.getWishListsPage(
				null, getFilterString(entityField, "between", wishList1),
				Pagination.of(1, 2), null);

			assertEquals(
				Collections.singletonList(wishList1),
				(List<WishList>)page.getItems());
		}
	}

	@Test
	public void testGetWishListsPageWithFilterDoubleEquals() throws Exception {
		testGetWishListsPageWithFilter("eq", EntityField.Type.DOUBLE);
	}

	@Test
	public void testGetWishListsPageWithFilterStringContains()
		throws Exception {

		testGetWishListsPageWithFilter("contains", EntityField.Type.STRING);
	}

	@Test
	public void testGetWishListsPageWithFilterStringEquals() throws Exception {
		testGetWishListsPageWithFilter("eq", EntityField.Type.STRING);
	}

	@Test
	public void testGetWishListsPageWithFilterStringStartsWith()
		throws Exception {

		testGetWishListsPageWithFilter("startswith", EntityField.Type.STRING);
	}

	protected void testGetWishListsPageWithFilter(
			String operator, EntityField.Type type)
		throws Exception {

		List<EntityField> entityFields = getEntityFields(type);

		if (entityFields.isEmpty()) {
			return;
		}

		WishList wishList1 = testGetWishListsPage_addWishList(randomWishList());

		@SuppressWarnings("PMD.UnusedLocalVariable")
		WishList wishList2 = testGetWishListsPage_addWishList(randomWishList());

		for (EntityField entityField : entityFields) {
			Page<WishList> page = wishListResource.getWishListsPage(
				null, getFilterString(entityField, operator, wishList1),
				Pagination.of(1, 2), null);

			assertEquals(
				Collections.singletonList(wishList1),
				(List<WishList>)page.getItems());
		}
	}

	@Test
	public void testGetWishListsPageWithPagination() throws Exception {
		Page<WishList> wishListsPage = wishListResource.getWishListsPage(
			null, null, null, null);

		int totalCount = GetterUtil.getInteger(wishListsPage.getTotalCount());

		WishList wishList1 = testGetWishListsPage_addWishList(randomWishList());

		WishList wishList2 = testGetWishListsPage_addWishList(randomWishList());

		WishList wishList3 = testGetWishListsPage_addWishList(randomWishList());

		// See com.liferay.portal.vulcan.internal.configuration.HeadlessAPICompanyConfiguration#pageSizeLimit

		int pageSizeLimit = 500;

		if (totalCount >= (pageSizeLimit - 2)) {
			Page<WishList> page1 = wishListResource.getWishListsPage(
				null, null,
				Pagination.of(
					(int)Math.ceil((totalCount + 1.0) / pageSizeLimit),
					pageSizeLimit),
				null);

			Assert.assertEquals(totalCount + 3, page1.getTotalCount());

			assertContains(wishList1, (List<WishList>)page1.getItems());

			Page<WishList> page2 = wishListResource.getWishListsPage(
				null, null,
				Pagination.of(
					(int)Math.ceil((totalCount + 2.0) / pageSizeLimit),
					pageSizeLimit),
				null);

			assertContains(wishList2, (List<WishList>)page2.getItems());

			Page<WishList> page3 = wishListResource.getWishListsPage(
				null, null,
				Pagination.of(
					(int)Math.ceil((totalCount + 3.0) / pageSizeLimit),
					pageSizeLimit),
				null);

			assertContains(wishList3, (List<WishList>)page3.getItems());
		}
		else {
			Page<WishList> page1 = wishListResource.getWishListsPage(
				null, null, Pagination.of(1, totalCount + 2), null);

			List<WishList> wishLists1 = (List<WishList>)page1.getItems();

			Assert.assertEquals(
				wishLists1.toString(), totalCount + 2, wishLists1.size());

			Page<WishList> page2 = wishListResource.getWishListsPage(
				null, null, Pagination.of(2, totalCount + 2), null);

			Assert.assertEquals(totalCount + 3, page2.getTotalCount());

			List<WishList> wishLists2 = (List<WishList>)page2.getItems();

			Assert.assertEquals(wishLists2.toString(), 1, wishLists2.size());

			Page<WishList> page3 = wishListResource.getWishListsPage(
				null, null, Pagination.of(1, (int)totalCount + 3), null);

			assertContains(wishList1, (List<WishList>)page3.getItems());
			assertContains(wishList2, (List<WishList>)page3.getItems());
			assertContains(wishList3, (List<WishList>)page3.getItems());
		}
	}

	@Test
	public void testGetWishListsPageWithSortDateTime() throws Exception {
		testGetWishListsPageWithSort(
			EntityField.Type.DATE_TIME,
			(entityField, wishList1, wishList2) -> {
				BeanTestUtil.setProperty(
					wishList1, entityField.getName(),
					new Date(System.currentTimeMillis() - (2 * Time.MINUTE)));
			});
	}

	@Test
	public void testGetWishListsPageWithSortDouble() throws Exception {
		testGetWishListsPageWithSort(
			EntityField.Type.DOUBLE,
			(entityField, wishList1, wishList2) -> {
				BeanTestUtil.setProperty(wishList1, entityField.getName(), 0.1);
				BeanTestUtil.setProperty(wishList2, entityField.getName(), 0.5);
			});
	}

	@Test
	public void testGetWishListsPageWithSortInteger() throws Exception {
		testGetWishListsPageWithSort(
			EntityField.Type.INTEGER,
			(entityField, wishList1, wishList2) -> {
				BeanTestUtil.setProperty(wishList1, entityField.getName(), 0);
				BeanTestUtil.setProperty(wishList2, entityField.getName(), 1);
			});
	}

	@Test
	public void testGetWishListsPageWithSortString() throws Exception {
		testGetWishListsPageWithSort(
			EntityField.Type.STRING,
			(entityField, wishList1, wishList2) -> {
				Class<?> clazz = wishList1.getClass();

				String entityFieldName = entityField.getName();

				Method method = clazz.getMethod(
					"get" + StringUtil.upperCaseFirstLetter(entityFieldName));

				Class<?> returnType = method.getReturnType();

				if (returnType.isAssignableFrom(Map.class)) {
					BeanTestUtil.setProperty(
						wishList1, entityFieldName,
						Collections.singletonMap("Aaa", "Aaa"));
					BeanTestUtil.setProperty(
						wishList2, entityFieldName,
						Collections.singletonMap("Bbb", "Bbb"));
				}
				else if (entityFieldName.contains("email")) {
					BeanTestUtil.setProperty(
						wishList1, entityFieldName,
						"aaa" +
							StringUtil.toLowerCase(
								RandomTestUtil.randomString()) +
									"@liferay.com");
					BeanTestUtil.setProperty(
						wishList2, entityFieldName,
						"bbb" +
							StringUtil.toLowerCase(
								RandomTestUtil.randomString()) +
									"@liferay.com");
				}
				else {
					BeanTestUtil.setProperty(
						wishList1, entityFieldName,
						"aaa" +
							StringUtil.toLowerCase(
								RandomTestUtil.randomString()));
					BeanTestUtil.setProperty(
						wishList2, entityFieldName,
						"bbb" +
							StringUtil.toLowerCase(
								RandomTestUtil.randomString()));
				}
			});
	}

	protected void testGetWishListsPageWithSort(
			EntityField.Type type,
			UnsafeTriConsumer<EntityField, WishList, WishList, Exception>
				unsafeTriConsumer)
		throws Exception {

		List<EntityField> entityFields = getEntityFields(type);

		if (entityFields.isEmpty()) {
			return;
		}

		WishList wishList1 = randomWishList();
		WishList wishList2 = randomWishList();

		for (EntityField entityField : entityFields) {
			unsafeTriConsumer.accept(entityField, wishList1, wishList2);
		}

		wishList1 = testGetWishListsPage_addWishList(wishList1);

		wishList2 = testGetWishListsPage_addWishList(wishList2);

		Page<WishList> page = wishListResource.getWishListsPage(
			null, null, null, null);

		for (EntityField entityField : entityFields) {
			Page<WishList> ascPage = wishListResource.getWishListsPage(
				null, null, Pagination.of(1, (int)page.getTotalCount() + 1),
				entityField.getName() + ":asc");

			assertContains(wishList1, (List<WishList>)ascPage.getItems());
			assertContains(wishList2, (List<WishList>)ascPage.getItems());

			Page<WishList> descPage = wishListResource.getWishListsPage(
				null, null, Pagination.of(1, (int)page.getTotalCount() + 1),
				entityField.getName() + ":desc");

			assertContains(wishList2, (List<WishList>)descPage.getItems());
			assertContains(wishList1, (List<WishList>)descPage.getItems());
		}
	}

	protected WishList testGetWishListsPage_addWishList(WishList wishList)
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testGraphQLGetWishListsPage() throws Exception {
		GraphQLField graphQLField =
			testGraphQLGetWishListsPageWishList_getGraphQLField();

		// No namespace

		JSONObject wishListsJSONObject = JSONUtil.getValueAsJSONObject(
			invokeGraphQLQuery(graphQLField), "JSONObject/data",
			"JSONObject/wishLists");

		long totalCount = wishListsJSONObject.getLong("totalCount");

		WishList wishList1 = testGraphQLWishList_addWishList(randomWishList());

		WishList wishList2 = testGraphQLWishList_addWishList(randomWishList());

		wishListsJSONObject = JSONUtil.getValueAsJSONObject(
			invokeGraphQLQuery(graphQLField), "JSONObject/data",
			"JSONObject/wishLists");

		Assert.assertEquals(
			totalCount + 2, wishListsJSONObject.getLong("totalCount"));

		assertContains(
			wishList1,
			Arrays.asList(
				WishListSerDes.toDTOs(wishListsJSONObject.getString("items"))));
		assertContains(
			wishList2,
			Arrays.asList(
				WishListSerDes.toDTOs(wishListsJSONObject.getString("items"))));

		// Using the namespace headlessCommerceAdminCatalog_v1_0

		wishListsJSONObject = JSONUtil.getValueAsJSONObject(
			invokeGraphQLQuery(
				new GraphQLField(
					"headlessCommerceAdminCatalog_v1_0", graphQLField)),
			"JSONObject/data", "JSONObject/headlessCommerceAdminCatalog_v1_0",
			"JSONObject/wishLists");

		Assert.assertEquals(
			totalCount + 2, wishListsJSONObject.getLong("totalCount"));

		assertContains(
			wishList1,
			Arrays.asList(
				WishListSerDes.toDTOs(wishListsJSONObject.getString("items"))));
		assertContains(
			wishList2,
			Arrays.asList(
				WishListSerDes.toDTOs(wishListsJSONObject.getString("items"))));
	}

	protected GraphQLField testGraphQLGetWishListsPageWishList_getGraphQLField()
		throws Exception {

		return new GraphQLField(
			"wishLists",
			new HashMap<String, Object>() {
				{
					put("search", null);
					put("page", 1);
					put("pageSize", 10);
				}
			},
			new GraphQLField("items", getGraphQLFields()),
			new GraphQLField("page"), new GraphQLField("totalCount"));
	}

	@Test
	public void testPostWishList() throws Exception {
		WishList randomWishList = randomWishList();

		WishList postWishList = testPostWishList_addWishList(randomWishList);

		assertEquals(randomWishList, postWishList);
		assertValid(postWishList);
	}

	protected WishList testPostWishList_addWishList(WishList wishList)
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	@Test
	public void testGraphQLPostWishList() throws Exception {
		WishList randomWishList = randomWishList();

		WishList wishList = testGraphQLWishList_addWishList(randomWishList);

		Assert.assertTrue(equals(randomWishList, wishList));
	}

	@Test
	public void testPutWishListByExternalReferenceCode() throws Exception {
		WishList postWishList =
			testPutWishListByExternalReferenceCode_addWishList();

		WishList randomWishList = randomWishList();

		WishList putWishList =
			wishListResource.putWishListByExternalReferenceCode(
				postWishList.getExternalReferenceCode(), randomWishList);

		assertEquals(randomWishList, putWishList);
		assertValid(putWishList);

		WishList getWishList =
			wishListResource.getWishListByExternalReferenceCode(
				putWishList.getExternalReferenceCode());

		assertEquals(randomWishList, getWishList);
		assertValid(getWishList);

		WishList newWishList =
			testPutWishListByExternalReferenceCode_createWishList();

		putWishList = wishListResource.putWishListByExternalReferenceCode(
			newWishList.getExternalReferenceCode(), newWishList);

		assertEquals(newWishList, putWishList);
		assertValid(putWishList);

		getWishList = wishListResource.getWishListByExternalReferenceCode(
			putWishList.getExternalReferenceCode());

		assertEquals(newWishList, getWishList);

		Assert.assertEquals(
			newWishList.getExternalReferenceCode(),
			putWishList.getExternalReferenceCode());
	}

	protected WishList testPutWishListByExternalReferenceCode_addWishList()
		throws Exception {

		throw new UnsupportedOperationException(
			"This method needs to be implemented");
	}

	protected WishList testPutWishListByExternalReferenceCode_createWishList()
		throws Exception {

		return randomWishList();
	}

	@Test
	public void testBatchEngineDeleteImportTask() throws Exception {
		WishList wishList1 = testBatchEngineDeleteImportTask_addWishList();

		testBatchEngineDeleteImportTask_deleteWishList(
			200, wishList1.getExternalReferenceCode(), null);

		assertHttpResponseStatusCode(
			404, wishListResource.getWishListHttpResponse(wishList1.getId()));

		wishList1 = testBatchEngineDeleteImportTask_addWishList();

		testBatchEngineDeleteImportTask_deleteWishList(
			200, null, wishList1.getId());

		assertHttpResponseStatusCode(
			404, wishListResource.getWishListHttpResponse(wishList1.getId()));

		wishList1 = testBatchEngineDeleteImportTask_addWishList();
		WishList wishList2 = testBatchEngineDeleteImportTask_addWishList();

		testBatchEngineDeleteImportTask_deleteWishList(
			200, wishList2.getExternalReferenceCode(), wishList1.getId());

		assertHttpResponseStatusCode(
			404, wishListResource.getWishListHttpResponse(wishList1.getId()));
		assertHttpResponseStatusCode(
			200, wishListResource.getWishListHttpResponse(wishList2.getId()));

		testBatchEngineDeleteImportTask_deleteWishList(
			200, wishList2.getExternalReferenceCode(), wishList1.getId());

		assertHttpResponseStatusCode(
			404, wishListResource.getWishListHttpResponse(wishList2.getId()));
	}

	protected WishList testBatchEngineDeleteImportTask_addWishList()
		throws Exception {

		return testDeleteWishList_addWishList();
	}

	protected void testBatchEngineDeleteImportTask_deleteWishList(
			int expectedStatusCode, String externalReferenceCode, Long id,
			String... parameters)
		throws Exception {

		HttpInvoker httpInvoker = HttpInvoker.newHttpInvoker();

		httpInvoker.body(
			JSONUtil.putAll(
				JSONUtil.put(
					"externalReferenceCode", () -> externalReferenceCode
				).put(
					"id", () -> id
				)
			).toString(),
			"application/json");
		httpInvoker.httpMethod(HttpInvoker.HttpMethod.DELETE);

		for (int i = 0; i < parameters.length; i += 2) {
			httpInvoker.parameter(parameters[i], parameters[i + 1]);
		}

		httpInvoker.path(
			"http://" + testCompany.getVirtualHostname() + ":" +
				PortalUtil.getPortalServerPort(false) +
					"/o/headless-batch-engine/v1.0/import-task/com.liferay.headless.commerce.admin.catalog.dto.v1_0.WishList");
		httpInvoker.userNameAndPassword(
			_testCompanyAdminUser.getEmailAddress() + ":" +
				PropsValues.DEFAULT_ADMIN_PASSWORD);

		HttpInvoker.HttpResponse httpResponse = httpInvoker.invoke();

		Assert.assertEquals(expectedStatusCode, httpResponse.getStatusCode());

		if (expectedStatusCode == 200) {
			waitForFinish(
				"COMPLETED",
				JSONFactoryUtil.createJSONObject(httpResponse.getContent()));
		}
	}

	@Rule
	public SearchTestRule searchTestRule = new SearchTestRule();

	protected WishList testGraphQLWishList_addWishList() throws Exception {
		return testGraphQLWishList_addWishList(randomWishList());
	}

	protected WishList testGraphQLWishList_addWishList(WishList wishList)
		throws Exception {

		JSONDeserializer<WishList> jsonDeserializer =
			JSONFactoryUtil.createJSONDeserializer();

		StringBuilder sb = new StringBuilder("{");

		for (java.lang.reflect.Field field :
				getDeclaredFields(WishList.class)) {

			if (getGraphQLValue(field.get(wishList)) != null) {
				if (sb.length() > 1) {
					sb.append(", ");
				}

				sb.append(field.getName());
				sb.append(": ");
				sb.append(getGraphQLValue(field.get(wishList)));
			}
		}

		sb.append("}");

		List<GraphQLField> graphQLFields = getGraphQLFields();

		return jsonDeserializer.deserialize(
			JSONUtil.getValueAsString(
				invokeGraphQLMutation(
					new GraphQLField(
						"createWishList",
						new HashMap<String, Object>() {
							{
								put("wishList", sb.toString());
							}
						},
						graphQLFields)),
				"JSONObject/data", "JSONObject/createWishList"),
			WishList.class);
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

	protected void assertContains(WishList wishList, List<WishList> wishLists) {
		boolean contains = false;

		for (WishList item : wishLists) {
			if (equals(wishList, item)) {
				contains = true;

				break;
			}
		}

		Assert.assertTrue(
			wishLists + " does not contain " + wishList, contains);
	}

	protected void assertHttpResponseStatusCode(
		int expectedHttpResponseStatusCode,
		HttpInvoker.HttpResponse actualHttpResponse) {

		Assert.assertEquals(
			expectedHttpResponseStatusCode, actualHttpResponse.getStatusCode());
	}

	protected void assertEquals(WishList wishList1, WishList wishList2) {
		Assert.assertTrue(
			wishList1 + " does not equal " + wishList2,
			equals(wishList1, wishList2));
	}

	protected void assertEquals(
		List<WishList> wishLists1, List<WishList> wishLists2) {

		Assert.assertEquals(wishLists1.size(), wishLists2.size());

		for (int i = 0; i < wishLists1.size(); i++) {
			WishList wishList1 = wishLists1.get(i);
			WishList wishList2 = wishLists2.get(i);

			assertEquals(wishList1, wishList2);
		}
	}

	protected void assertEqualsIgnoringOrder(
		List<WishList> wishLists1, List<WishList> wishLists2) {

		Assert.assertEquals(wishLists1.size(), wishLists2.size());

		for (WishList wishList1 : wishLists1) {
			boolean contains = false;

			for (WishList wishList2 : wishLists2) {
				if (equals(wishList1, wishList2)) {
					contains = true;

					break;
				}
			}

			Assert.assertTrue(
				wishLists2 + " does not contain " + wishList1, contains);
		}
	}

	protected void assertValid(WishList wishList) throws Exception {
		boolean valid = true;

		if (wishList.getDateCreated() == null) {
			valid = false;
		}

		if (wishList.getDateModified() == null) {
			valid = false;
		}

		if (wishList.getId() == null) {
			valid = false;
		}

		if (!Objects.equals(wishList.getSiteId(), testGroup.getGroupId())) {
			valid = false;
		}

		for (String additionalAssertFieldName :
				getAdditionalAssertFieldNames()) {

			if (Objects.equals("creator", additionalAssertFieldName)) {
				if (wishList.getCreator() == null) {
					valid = false;
				}

				continue;
			}

			if (Objects.equals("defaultWishList", additionalAssertFieldName)) {
				if (wishList.getDefaultWishList() == null) {
					valid = false;
				}

				continue;
			}

			if (Objects.equals(
					"externalReferenceCode", additionalAssertFieldName)) {

				if (wishList.getExternalReferenceCode() == null) {
					valid = false;
				}

				continue;
			}

			if (Objects.equals("name", additionalAssertFieldName)) {
				if (wishList.getName() == null) {
					valid = false;
				}

				continue;
			}

			if (Objects.equals(
					"siteExternalReferenceCode", additionalAssertFieldName)) {

				if (wishList.getSiteExternalReferenceCode() == null) {
					valid = false;
				}

				continue;
			}

			if (Objects.equals("wishListItems", additionalAssertFieldName)) {
				if (wishList.getWishListItems() == null) {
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

	protected void assertValid(Page<WishList> page) {
		assertValid(page, Collections.emptyMap());
	}

	protected void assertValid(
		Page<WishList> page, Map<String, Map<String, String>> expectedActions) {

		boolean valid = false;

		java.util.Collection<WishList> wishLists = page.getItems();

		int size = wishLists.size();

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

		graphQLFields.add(new GraphQLField("externalReferenceCode"));

		graphQLFields.add(new GraphQLField("id"));

		graphQLFields.add(new GraphQLField("siteId"));

		for (java.lang.reflect.Field field :
				getDeclaredFields(
					com.liferay.headless.commerce.admin.catalog.dto.v1_0.
						WishList.class)) {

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

	protected boolean equals(WishList wishList1, WishList wishList2) {
		if (wishList1 == wishList2) {
			return true;
		}

		if (!Objects.equals(wishList1.getSiteId(), wishList2.getSiteId())) {
			return false;
		}

		for (String additionalAssertFieldName :
				getAdditionalAssertFieldNames()) {

			if (Objects.equals("creator", additionalAssertFieldName)) {
				if (!Objects.deepEquals(
						wishList1.getCreator(), wishList2.getCreator())) {

					return false;
				}

				continue;
			}

			if (Objects.equals("dateCreated", additionalAssertFieldName)) {
				if (!Objects.deepEquals(
						wishList1.getDateCreated(),
						wishList2.getDateCreated())) {

					return false;
				}

				continue;
			}

			if (Objects.equals("dateModified", additionalAssertFieldName)) {
				if (!Objects.deepEquals(
						wishList1.getDateModified(),
						wishList2.getDateModified())) {

					return false;
				}

				continue;
			}

			if (Objects.equals("defaultWishList", additionalAssertFieldName)) {
				if (!Objects.deepEquals(
						wishList1.getDefaultWishList(),
						wishList2.getDefaultWishList())) {

					return false;
				}

				continue;
			}

			if (Objects.equals(
					"externalReferenceCode", additionalAssertFieldName)) {

				if (!Objects.deepEquals(
						wishList1.getExternalReferenceCode(),
						wishList2.getExternalReferenceCode())) {

					return false;
				}

				continue;
			}

			if (Objects.equals("id", additionalAssertFieldName)) {
				if (!Objects.deepEquals(wishList1.getId(), wishList2.getId())) {
					return false;
				}

				continue;
			}

			if (Objects.equals("name", additionalAssertFieldName)) {
				if (!Objects.deepEquals(
						wishList1.getName(), wishList2.getName())) {

					return false;
				}

				continue;
			}

			if (Objects.equals(
					"siteExternalReferenceCode", additionalAssertFieldName)) {

				if (!Objects.deepEquals(
						wishList1.getSiteExternalReferenceCode(),
						wishList2.getSiteExternalReferenceCode())) {

					return false;
				}

				continue;
			}

			if (Objects.equals("wishListItems", additionalAssertFieldName)) {
				if (!Objects.deepEquals(
						wishList1.getWishListItems(),
						wishList2.getWishListItems())) {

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

		if (!(_wishListResource instanceof EntityModelResource)) {
			throw new UnsupportedOperationException(
				"Resource is not an instance of EntityModelResource");
		}

		EntityModelResource entityModelResource =
			(EntityModelResource)_wishListResource;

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
		EntityField entityField, String operator, WishList wishList) {

		StringBundler sb = new StringBundler();

		String entityFieldName = entityField.getName();

		sb.append(entityFieldName);

		sb.append(" ");
		sb.append(operator);
		sb.append(" ");

		if (entityFieldName.equals("creator")) {
			throw new IllegalArgumentException(
				"Invalid entity field " + entityFieldName);
		}

		if (entityFieldName.equals("dateCreated")) {
			if (operator.equals("between")) {
				Date date = wishList.getDateCreated();

				sb = new StringBundler();

				sb.append("(");
				sb.append(entityFieldName);
				sb.append(" gt ");
				sb.append(_format.format(date.getTime() - (2 * Time.SECOND)));
				sb.append(" and ");
				sb.append(entityFieldName);
				sb.append(" lt ");
				sb.append(_format.format(date.getTime() + (2 * Time.SECOND)));
				sb.append(")");
			}
			else {
				sb.append(entityFieldName);

				sb.append(" ");
				sb.append(operator);
				sb.append(" ");

				sb.append(_format.format(wishList.getDateCreated()));
			}

			return sb.toString();
		}

		if (entityFieldName.equals("dateModified")) {
			if (operator.equals("between")) {
				Date date = wishList.getDateModified();

				sb = new StringBundler();

				sb.append("(");
				sb.append(entityFieldName);
				sb.append(" gt ");
				sb.append(_format.format(date.getTime() - (2 * Time.SECOND)));
				sb.append(" and ");
				sb.append(entityFieldName);
				sb.append(" lt ");
				sb.append(_format.format(date.getTime() + (2 * Time.SECOND)));
				sb.append(")");
			}
			else {
				sb.append(entityFieldName);

				sb.append(" ");
				sb.append(operator);
				sb.append(" ");

				sb.append(_format.format(wishList.getDateModified()));
			}

			return sb.toString();
		}

		if (entityFieldName.equals("defaultWishList")) {
			throw new IllegalArgumentException(
				"Invalid entity field " + entityFieldName);
		}

		if (entityFieldName.equals("externalReferenceCode")) {
			Object object = wishList.getExternalReferenceCode();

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

		if (entityFieldName.equals("id")) {
			throw new IllegalArgumentException(
				"Invalid entity field " + entityFieldName);
		}

		if (entityFieldName.equals("name")) {
			Object object = wishList.getName();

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

		if (entityFieldName.equals("siteExternalReferenceCode")) {
			Object object = wishList.getSiteExternalReferenceCode();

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

		if (entityFieldName.equals("siteId")) {
			throw new IllegalArgumentException(
				"Invalid entity field " + entityFieldName);
		}

		if (entityFieldName.equals("wishListItems")) {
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

	protected WishList randomWishList() throws Exception {
		return new WishList() {
			{
				dateCreated = RandomTestUtil.nextDate();
				dateModified = RandomTestUtil.nextDate();
				defaultWishList = RandomTestUtil.randomBoolean();
				externalReferenceCode = StringUtil.toLowerCase(
					RandomTestUtil.randomString());
				id = RandomTestUtil.randomLong();
				name = StringUtil.toLowerCase(RandomTestUtil.randomString());
				siteExternalReferenceCode =
					testGroup.getExternalReferenceCode();
				siteId = testGroup.getGroupId();
			}
		};
	}

	protected WishList randomIrrelevantWishList() throws Exception {
		WishList randomIrrelevantWishList = randomWishList();

		randomIrrelevantWishList.setSiteExternalReferenceCode(
			irrelevantGroup.getExternalReferenceCode());

		randomIrrelevantWishList.setSiteId(irrelevantGroup.getGroupId());

		return randomIrrelevantWishList;
	}

	protected WishList randomPatchWishList() throws Exception {
		return randomWishList();
	}

	protected final JSONObject waitForFinish(
			String expectedExecuteStatus, JSONObject jsonObject)
		throws Exception {

		while (true) {
			ImportTask importTask = importTaskResource.getImportTask(
				jsonObject.getLong("id"));

			ImportTask.ExecuteStatus executeStatus =
				importTask.getExecuteStatus();

			if (StringUtil.equals(executeStatus.getValue(), "COMPLETED") ||
				StringUtil.equals(executeStatus.getValue(), "FAILED")) {

				Assert.assertEquals(
					expectedExecuteStatus, executeStatus.getValue());

				return jsonObject;
			}
		}
	}

	protected WishListResource wishListResource;
	protected ImportTaskResource importTaskResource;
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
		LogFactoryUtil.getLog(BaseWishListResourceTestCase.class);

	private static Format _format;

	private com.liferay.portal.kernel.model.User _testCompanyAdminUser;

	@Inject
	private
		com.liferay.headless.commerce.admin.catalog.resource.v1_0.
			WishListResource _wishListResource;

	@Inject
	private GroupLocalService _groupLocalService;

	@Inject
	private ResourceActionLocalService _resourceActionLocalService;

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	@Inject
	private RoleLocalService _roleLocalService;

	@Inject
	private ScopeChecker _scopeChecker;

	@Inject
	private VulcanCRUDItemDelegateBuilderRegistry
		_vulcanCRUDItemDelegateBuilderRegistry;

}
// LIFERAY-REST-BUILDER-HASH:-2044912260