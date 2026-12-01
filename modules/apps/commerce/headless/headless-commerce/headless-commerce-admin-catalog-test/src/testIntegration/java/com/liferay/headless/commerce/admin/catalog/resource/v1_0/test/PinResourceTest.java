/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.resource.v1_0.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CProduct;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.shop.by.diagram.constants.CSDiagramCPTypeConstants;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.headless.commerce.admin.catalog.client.dto.v1_0.MappedProduct;
import com.liferay.headless.commerce.admin.catalog.client.dto.v1_0.Pin;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.UserTestUtil;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Zoltán Takács
 */
@RunWith(Arquillian.class)
public class PinResourceTest extends BasePinResourceTestCase {

	@Before
	@Override
	public void setUp() throws Exception {
		super.setUp();

		_commerceCurrency = CommerceCurrencyTestUtil.addCommerceCurrency(
			testCompany.getCompanyId());

		_user = UserTestUtil.addUser(testCompany);

		_commerceCatalog = CommerceTestUtil.addCommerceCatalog(
			testCompany.getCompanyId(), testCompany.getGroupId(),
			_user.getUserId(), _commerceCurrency.getCode());
	}

	@Ignore
	@Override
	@Test
	public void testPatchPin() throws Exception {
	}

	@Override
	protected Pin testDeletePin_addPin() throws Exception {
		CProduct cProduct = _addCProduct();

		Pin pin = randomPin();

		pin.setMappedProduct(
			new MappedProduct() {
				{
					quantity = RandomTestUtil.randomInt();
					sequence = pin.getSequence();
					sku = RandomTestUtil.randomString();
					type = MappedProduct.Type.EXTERNAL;
				}
			});

		return pinResource.postProductIdPin(cProduct.getCProductId(), pin);
	}

	@Override
	protected Pin testGetProductByExternalReferenceCodePinsPage_addPin(
			String externalReferenceCode, Pin pin)
		throws Exception {

		return pinResource.postProductByExternalReferenceCodePin(
			externalReferenceCode, pin);
	}

	@Override
	protected String
			testGetProductByExternalReferenceCodePinsPage_getExternalReferenceCode()
		throws Exception {

		CProduct cProduct = _addCProduct();

		return cProduct.getExternalReferenceCode();
	}

	@Override
	protected Pin testGetProductIdPinsPage_addPin(Long id, Pin pin)
		throws Exception {

		return pinResource.postProductIdPin(id, pin);
	}

	@Override
	protected Long testGetProductIdPinsPage_getId() throws Exception {
		CProduct cProduct = _addCProduct();

		return cProduct.getCProductId();
	}

	@Override
	protected Pin testGraphQLPin_addPin() throws Exception {
		return testDeletePin_addPin();
	}

	@Override
	protected Pin testPostProductByExternalReferenceCodePin_addPin(Pin pin)
		throws Exception {

		CProduct cProduct = _addCProduct();

		return pinResource.postProductByExternalReferenceCodePin(
			cProduct.getExternalReferenceCode(), pin);
	}

	@Override
	protected Pin testPostProductIdPin_addPin(Pin pin) throws Exception {
		CProduct cProduct = _addCProduct();

		return pinResource.postProductIdPin(cProduct.getCProductId(), pin);
	}

	private CProduct _addCProduct() throws Exception {
		CPDefinition cpDefinition = CPTestUtil.addCPDefinitionFromCatalog(
			_commerceCatalog.getGroupId(), CSDiagramCPTypeConstants.NAME, true,
			true);

		return cpDefinition.getCProduct();
	}

	@DeleteAfterTestRun
	private CommerceCatalog _commerceCatalog;

	@DeleteAfterTestRun
	private CommerceCurrency _commerceCurrency;

	@DeleteAfterTestRun
	private User _user;

}