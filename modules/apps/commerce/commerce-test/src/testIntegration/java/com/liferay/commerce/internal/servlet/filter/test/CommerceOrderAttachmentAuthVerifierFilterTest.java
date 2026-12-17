/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.servlet.filter.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.portal.kernel.servlet.HttpHeaders;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.BundleContextTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Collection;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * @author Federico Toldo
 */
@RunWith(Arquillian.class)
public class CommerceOrderAttachmentAuthVerifierFilterTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Test
	public void testDoFilterRefusesBearerToken() throws Exception {
		BundleContext bundleContext = BundleContextTestUtil.getBundleContext(
			CommerceOrderAttachmentAuthVerifierFilterTest.class);

		Collection<ServiceReference<Filter>> serviceReferences =
			bundleContext.getServiceReferences(
				Filter.class,
				"(osgi.http.whiteboard.filter.name=com.liferay.commerce." +
					"internal.servlet.filter." +
						"CommerceOrderAttachmentAuthVerifierFilter)");

		Assert.assertEquals(
			serviceReferences.toString(), 1, serviceReferences.size());

		ServiceReference<Filter> serviceReference = serviceReferences.iterator(
		).next();

		Filter filter = bundleContext.getService(serviceReference);

		try {
			MockHttpServletRequest mockHttpServletRequest =
				new MockHttpServletRequest(
					"GET", "/commerce-order-attachment/1");

			mockHttpServletRequest.addHeader(
				HttpHeaders.AUTHORIZATION,
				"Bearer " + RandomTestUtil.randomString());

			MockHttpServletResponse mockHttpServletResponse =
				new MockHttpServletResponse();

			AtomicBoolean chainInvoked = new AtomicBoolean();

			filter.doFilter(
				mockHttpServletRequest, mockHttpServletResponse,
				(request, response) -> chainInvoked.set(true));

			Assert.assertEquals(
				HttpServletResponse.SC_FORBIDDEN,
				mockHttpServletResponse.getStatus());
			Assert.assertFalse(chainInvoked.get());
		}
		finally {
			bundleContext.ungetService(serviceReference);
		}
	}

	@Test
	public void testOAuth2RESTAuthVerifierIsNotIncluded() throws Exception {
		BundleContext bundleContext = BundleContextTestUtil.getBundleContext(
			CommerceOrderAttachmentAuthVerifierFilterTest.class);

		Collection<ServiceReference<Filter>> serviceReferences =
			bundleContext.getServiceReferences(
				Filter.class,
				"(osgi.http.whiteboard.filter.name=com.liferay.commerce." +
					"internal.servlet.filter." +
						"CommerceOrderAttachmentAuthVerifierFilter)");

		Assert.assertEquals(
			serviceReferences.toString(), 1, serviceReferences.size());

		for (ServiceReference<Filter> serviceReference : serviceReferences) {
			Assert.assertNull(
				serviceReference.getProperty(
					"filter.init.auth.verifier.OAuth2RESTAuthVerifier.urls." +
						"includes"));
		}
	}

}