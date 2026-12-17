/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.servlet.filter.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.BundleContextTestUtil;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import jakarta.servlet.Filter;

import java.util.Collection;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;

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