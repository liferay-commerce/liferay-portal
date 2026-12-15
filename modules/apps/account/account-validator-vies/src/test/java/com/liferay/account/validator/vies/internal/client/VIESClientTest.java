/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.account.validator.vies.internal.client;

import com.liferay.account.validator.vies.configuration.VIESAccountEntryValidatorConfiguration;
import com.liferay.portal.configuration.module.configuration.ConfigurationProviderUtil;
import com.liferay.portal.json.JSONFactoryImpl;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.InetAddressUtil;
import com.liferay.portal.security.configuration.URLFetchSecurityCompanyConfiguration;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.IOException;

import java.net.InetAddress;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * @author Crescenzo Rega
 */
public class VIESClientTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@BeforeClass
	public static void setUpClass() {
		JSONFactoryUtil jsonFactoryUtil = new JSONFactoryUtil();

		jsonFactoryUtil.setJSONFactory(new JSONFactoryImpl());
	}

	@Before
	public void setUp() throws Exception {
		_configurationProviderUtilMockedStatic.when(
			() -> ConfigurationProviderUtil.getCompanyConfiguration(
				URLFetchSecurityCompanyConfiguration.class, _COMPANY_ID)
		).thenReturn(
			_urlFetchSecurityCompanyConfiguration
		);

		_inetAddressUtilMockedStatic.when(
			() -> InetAddressUtil.getInetAddressByName(Mockito.anyString())
		).thenReturn(
			InetAddress.getByName(_PUBLIC_IP_ADDRESS)
		);

		_inetAddressUtilMockedStatic.when(
			() -> InetAddressUtil.getInetAddressByName("127.0.0.1")
		).thenReturn(
			InetAddress.getLoopbackAddress()
		);

		_inetAddressUtilMockedStatic.when(
			() -> InetAddressUtil.isLocalInetAddress(
				Mockito.any(InetAddress.class))
		).thenCallRealMethod();
	}

	@After
	public void tearDown() {
		_configurationProviderUtilMockedStatic.close();
		_inetAddressUtilMockedStatic.close();
	}

	@Test
	public void testCheckVatNumber() throws Exception {
		_testCheckVatNumber();
		_testCheckVatNumberWithLocalNetworkAddress();
		_testCheckVatNumberWithURLHostsAllowed();
	}

	private void _assertError(
		String expectedError, JSONObject responseJSONObject) {

		JSONArray jsonArray = responseJSONObject.getJSONArray("errorWrappers");

		JSONObject jsonObject = jsonArray.getJSONObject(0);

		Assert.assertEquals(expectedError, jsonObject.getString("error"));

		Assert.assertEquals(jsonArray.toString(), 1, jsonArray.length());
	}

	private void _mockResponse(String response) throws Exception {
		CloseableHttpResponse closeableHttpResponse = Mockito.mock(
			CloseableHttpResponse.class);

		Mockito.when(
			closeableHttpResponse.getEntity()
		).thenReturn(
			new StringEntity(response, ContentType.APPLICATION_JSON)
		);

		Mockito.doReturn(
			closeableHttpResponse
		).when(
			_closeableHttpClient
		).execute(
			Mockito.any(HttpUriRequest.class)
		);
	}

	private void _mockVIESEndpointURL(String viesEndpointURL) {
		VIESAccountEntryValidatorConfiguration
			viesAccountEntryValidatorConfiguration = Mockito.mock(
				VIESAccountEntryValidatorConfiguration.class);

		Mockito.when(
			viesAccountEntryValidatorConfiguration.viesEndpointURL()
		).thenReturn(
			viesEndpointURL
		);

		_configurationProviderUtilMockedStatic.when(
			() -> ConfigurationProviderUtil.getCompanyConfiguration(
				VIESAccountEntryValidatorConfiguration.class, _COMPANY_ID)
		).thenReturn(
			viesAccountEntryValidatorConfiguration
		);
	}

	private void _testCheckVatNumber() throws Exception {
		String viesEndpointURL =
			"https://" + RandomTestUtil.randomString() + "/check-vat-number";

		_mockVIESEndpointURL(viesEndpointURL);

		try (AutoCloseable autoCloseable =
				ReflectionTestUtil.setFieldValueWithAutoCloseable(
					VIESClient.class, "_closeableHttpClient",
					_closeableHttpClient)) {

			Mockito.doThrow(
				new IOException(RandomTestUtil.randomString())
			).when(
				_closeableHttpClient
			).execute(
				Mockito.any(HttpUriRequest.class)
			);

			VIESClient viesClient = new VIESClient();

			_assertError(
				"IO_ERROR",
				viesClient.checkVatNumber(
					_COMPANY_ID,
					JSONUtil.put(
						"countryCode", "IT"
					).put(
						"vatNumber", RandomTestUtil.randomString()
					)));

			_mockResponse(
				JSONUtil.put(
					"actionSucceed", false
				).put(
					"errorWrappers",
					JSONUtil.putAll(JSONUtil.put("error", "MS_UNAVAILABLE"))
				).toString());

			_assertError(
				"MS_UNAVAILABLE",
				viesClient.checkVatNumber(
					_COMPANY_ID,
					JSONUtil.put(
						"countryCode", "IT"
					).put(
						"vatNumber", RandomTestUtil.randomString()
					)));

			String countryCode = RandomTestUtil.randomString();
			String vatNumber = RandomTestUtil.randomString();

			_mockResponse(
				JSONUtil.put(
					"countryCode", countryCode
				).put(
					"valid", true
				).put(
					"vatNumber", vatNumber
				).toString());

			JSONObject jsonObject = viesClient.checkVatNumber(
				_COMPANY_ID,
				JSONUtil.put(
					"countryCode", "IT"
				).put(
					"vatNumber", RandomTestUtil.randomString()
				));

			Assert.assertEquals(
				countryCode, jsonObject.getString("countryCode"));
			Assert.assertNull(jsonObject.opt("errorWrappers"));
			Assert.assertTrue(jsonObject.getBoolean("valid"));
			Assert.assertEquals(vatNumber, jsonObject.getString("vatNumber"));

			ArgumentCaptor<HttpUriRequest> argumentCaptor =
				ArgumentCaptor.forClass(HttpUriRequest.class);

			Mockito.verify(
				_closeableHttpClient, Mockito.times(3)
			).execute(
				argumentCaptor.capture()
			);

			HttpUriRequest httpUriRequest = argumentCaptor.getValue();

			Assert.assertEquals(
				viesEndpointURL, String.valueOf(httpUriRequest.getURI()));
		}
	}

	private void _testCheckVatNumberWithLocalNetworkAddress() throws Exception {
		Assert.assertArrayEquals(
			new InetAddress[] {InetAddress.getByName(_PUBLIC_IP_ADDRESS)},
			ReflectionTestUtil.invoke(
				VIESClient.class, "_resolve", new Class<?>[] {String.class},
				RandomTestUtil.randomString()));

		_mockVIESEndpointURL("http://127.0.0.1/check-vat-number");

		VIESClient viesClient = new VIESClient();

		JSONObject jsonObject = viesClient.checkVatNumber(
			_COMPANY_ID,
			JSONUtil.put(
				"countryCode", "IT"
			).put(
				"vatNumber", RandomTestUtil.randomString()
			));

		_assertError("IO_ERROR", jsonObject);

		JSONArray jsonArray = jsonObject.getJSONArray("errorWrappers");

		JSONObject errorWrapperJSONObject = jsonArray.getJSONObject(0);

		Assert.assertEquals(
			"Invalid VIES endpoint host 127.0.0.1",
			errorWrapperJSONObject.getString("message"));

		try (AutoCloseable autoCloseable =
				ReflectionTestUtil.setFieldValueWithAutoCloseable(
					VIESClient.class, "_localNetworkCloseableHttpClient",
					_closeableHttpClient)) {

			Mockito.when(
				_urlFetchSecurityCompanyConfiguration.
					urlLocalNetworkAccessEnabled()
			).thenReturn(
				true
			);

			_mockResponse(
				JSONUtil.put(
					"valid", true
				).toString());

			jsonObject = viesClient.checkVatNumber(
				_COMPANY_ID,
				JSONUtil.put(
					"countryCode", "IT"
				).put(
					"vatNumber", RandomTestUtil.randomString()
				));

			Assert.assertTrue(jsonObject.getBoolean("valid"));

			Mockito.when(
				_urlFetchSecurityCompanyConfiguration.
					urlLocalNetworkAccessEnabled()
			).thenReturn(
				false
			);
		}
	}

	private void _testCheckVatNumberWithURLHostsAllowed() throws Exception {
		String host = RandomTestUtil.randomString();

		_mockVIESEndpointURL("https://" + host + "/check-vat-number");

		try (AutoCloseable autoCloseable =
				ReflectionTestUtil.setFieldValueWithAutoCloseable(
					VIESClient.class, "_closeableHttpClient",
					_closeableHttpClient)) {

			Mockito.when(
				_urlFetchSecurityCompanyConfiguration.urlHostsAllowed()
			).thenReturn(
				new String[] {host}
			);

			_mockResponse(
				JSONUtil.put(
					"valid", true
				).toString());

			VIESClient viesClient = new VIESClient();

			JSONObject jsonObject = viesClient.checkVatNumber(
				_COMPANY_ID,
				JSONUtil.put(
					"countryCode", "IT"
				).put(
					"vatNumber", RandomTestUtil.randomString()
				));

			Assert.assertTrue(jsonObject.getBoolean("valid"));

			Mockito.when(
				_urlFetchSecurityCompanyConfiguration.urlHostsAllowed()
			).thenReturn(
				new String[] {RandomTestUtil.randomString()}
			);

			jsonObject = viesClient.checkVatNumber(
				_COMPANY_ID,
				JSONUtil.put(
					"countryCode", "IT"
				).put(
					"vatNumber", RandomTestUtil.randomString()
				));

			_assertError("IO_ERROR", jsonObject);

			JSONArray jsonArray = jsonObject.getJSONArray("errorWrappers");

			JSONObject errorWrapperJSONObject = jsonArray.getJSONObject(0);

			Assert.assertEquals(
				"VIES endpoint host " + host + " is not allowed",
				errorWrapperJSONObject.getString("message"));
		}
	}

	private static final long _COMPANY_ID = RandomTestUtil.randomLong();

	private static final String _PUBLIC_IP_ADDRESS = "203.0.113.1";

	private final CloseableHttpClient _closeableHttpClient = Mockito.mock(
		CloseableHttpClient.class);
	private final MockedStatic<ConfigurationProviderUtil>
		_configurationProviderUtilMockedStatic = Mockito.mockStatic(
			ConfigurationProviderUtil.class);
	private final MockedStatic<InetAddressUtil> _inetAddressUtilMockedStatic =
		Mockito.mockStatic(InetAddressUtil.class);
	private final URLFetchSecurityCompanyConfiguration
		_urlFetchSecurityCompanyConfiguration = Mockito.mock(
			URLFetchSecurityCompanyConfiguration.class);

}