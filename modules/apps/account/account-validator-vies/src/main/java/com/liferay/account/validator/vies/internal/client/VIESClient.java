/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.account.validator.vies.internal.client;

import com.liferay.account.validator.vies.configuration.VIESAccountEntryValidatorConfiguration;
import com.liferay.portal.configuration.module.configuration.ConfigurationProviderUtil;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.module.configuration.ConfigurationException;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.InetAddressUtil;
import com.liferay.portal.security.configuration.URLFetchSecurityCompanyConfiguration;

import java.io.IOException;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;

import java.nio.charset.StandardCharsets;

import org.apache.http.StatusLine;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultHttpRequestRetryHandler;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;

/**
 * @author Crescenzo Rega
 */
public class VIESClient {

	public JSONObject checkVatNumber(long companyId, JSONObject jsonObject) {
		try (CloseableHttpResponse closeableHttpResponse = _execute(
				companyId, jsonObject)) {

			if (_log.isTraceEnabled()) {
				StatusLine statusLine = closeableHttpResponse.getStatusLine();

				_log.trace(
					"Server returned status " + statusLine.getStatusCode());
			}

			return JSONFactoryUtil.createJSONObject(
				EntityUtils.toString(
					closeableHttpResponse.getEntity(), StandardCharsets.UTF_8));
		}
		catch (Exception exception) {
			_log.error("Unable to check VAT number", exception);

			return JSONUtil.put(
				"actionSucceed", false
			).put(
				"errorWrappers",
				JSONUtil.putAll(
					JSONUtil.put(
						"error", "IO_ERROR"
					).put(
						"message", exception.getMessage()
					))
			);
		}
	}

	private static InetAddress[] _resolve(String host)
		throws UnknownHostException {

		InetAddress inetAddress = InetAddressUtil.getInetAddressByName(host);

		if ((inetAddress == null) ||
			InetAddressUtil.isLocalInetAddress(inetAddress)) {

			throw new UnknownHostException(
				"Invalid VIES endpoint host " + host);
		}

		return new InetAddress[] {inetAddress};
	}

	private CloseableHttpResponse _execute(
			long companyId, JSONObject jsonObject)
		throws ConfigurationException, IOException {

		HttpPost httpPost = _getHttpPost(companyId, jsonObject);

		URLFetchSecurityCompanyConfiguration
			urlFetchSecurityCompanyConfiguration =
				ConfigurationProviderUtil.getCompanyConfiguration(
					URLFetchSecurityCompanyConfiguration.class, companyId);

		String[] urlHostsAllowed =
			urlFetchSecurityCompanyConfiguration.urlHostsAllowed();

		URI uri = httpPost.getURI();

		String host = uri.getHost();

		if (ArrayUtil.isNotEmpty(urlHostsAllowed) &&
			!ArrayUtil.contains(urlHostsAllowed, host, true)) {

			throw new ConfigurationException(
				"VIES endpoint host " + host + " is not allowed");
		}

		if (urlFetchSecurityCompanyConfiguration.
				urlLocalNetworkAccessEnabled()) {

			return _localNetworkCloseableHttpClient.execute(httpPost);
		}

		return _closeableHttpClient.execute(httpPost);
	}

	private HttpPost _getHttpPost(long companyId, JSONObject jsonObject)
		throws ConfigurationException {

		VIESAccountEntryValidatorConfiguration
			viesAccountEntryValidatorConfiguration =
				ConfigurationProviderUtil.getCompanyConfiguration(
					VIESAccountEntryValidatorConfiguration.class, companyId);

		HttpPost httpPost = new HttpPost(
			viesAccountEntryValidatorConfiguration.viesEndpointURL());

		httpPost.addHeader("Accept", "application/json");
		httpPost.setEntity(
			new StringEntity(
				JSONUtil.put(
					"countryCode", jsonObject.getString("countryCode")
				).put(
					"vatNumber", jsonObject.getString("vatNumber")
				).toString(),
				ContentType.APPLICATION_JSON));

		return httpPost;
	}

	private static final Log _log = LogFactoryUtil.getLog(VIESClient.class);

	private static final CloseableHttpClient _closeableHttpClient =
		HttpClientBuilder.create(
		).setDnsResolver(
			VIESClient::_resolve
		).setRetryHandler(
			new DefaultHttpRequestRetryHandler(1, true)
		).build();
	private static final CloseableHttpClient _localNetworkCloseableHttpClient =
		HttpClientBuilder.create(
		).setRetryHandler(
			new DefaultHttpRequestRetryHandler(1, true)
		).build();

}