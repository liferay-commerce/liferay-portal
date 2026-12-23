/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.resource.v1_0.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.inventory.model.CommerceInventoryWarehouse;
import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.commerce.model.CommerceShippingMethod;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.service.CommerceOrderTypeLocalService;
import com.liferay.commerce.service.CommerceShippingMethodLocalService;
import com.liferay.commerce.term.constants.CommerceTermEntryConstants;
import com.liferay.commerce.term.model.CommerceTermEntry;
import com.liferay.commerce.term.service.CommerceTermEntryLocalService;
import com.liferay.commerce.test.util.CommerceInventoryTestUtil;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.ShippingFixedOption;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.ShippingFixedOptionOrderType;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.ShippingFixedOptionRel;
import com.liferay.headless.commerce.admin.channel.client.dto.v1_0.ShippingFixedOptionTerm;
import com.liferay.headless.commerce.admin.channel.client.problem.Problem;
import com.liferay.headless.commerce.core.util.DateConfig;
import com.liferay.headless.commerce.core.util.LanguageUtils;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.rule.Inject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Matyas Wollner
 */
@RunWith(Arquillian.class)
public class ShippingFixedOptionResourceTest
	extends BaseShippingFixedOptionResourceTestCase {

	@Before
	@Override
	public void setUp() throws Exception {
		super.setUp();

		_user = UserTestUtil.addUser(testCompany);

		_serviceContext = ServiceContextTestUtil.getServiceContext(
			testCompany.getCompanyId(), testGroup.getGroupId(),
			_user.getUserId());

		_commerceCurrency = CommerceCurrencyTestUtil.addCommerceCurrency(
			testGroup.getCompanyId());

		_commerceChannel = CommerceTestUtil.addCommerceChannel(
			testGroup.getGroupId(), _commerceCurrency.getCode());

		_commerceShippingMethod = _addCommerceShippingMethod("fixed");
	}

	@Override
	@Test
	public void testDeleteShippingFixedOptionByKey() throws Exception {
		super.testDeleteShippingFixedOptionByKey();
	}

	@Override
	@Test
	public void testGetShippingFixedOptionByKey() throws Exception {
		super.testGetShippingFixedOptionByKey();
	}

	@Override
	@Test
	public void testGetShippingMethodByExternalReferenceCodeShippingFixedOptionsPage()
		throws Exception {

		super.
			testGetShippingMethodByExternalReferenceCodeShippingFixedOptionsPage();
	}

	@Override
	@Test
	public void testPatchShippingFixedOptionByKey() throws Exception {
		super.testPatchShippingFixedOptionByKey();

		_testPatchShippingFixedOptionByKeyWithAnotherKey();
	}

	@Override
	@Test
	public void testPostShippingMethodByExternalReferenceCodeShippingFixedOption()
		throws Exception {

		super.
			testPostShippingMethodByExternalReferenceCodeShippingFixedOption();

		_testPostShippingMethodByExternalReferenceCodeShippingFixedOptionWithExistingKey();
		_testPostShippingMethodByExternalReferenceCodeShippingFixedOptionWithKeyOfAnotherShippingMethod();
		_testPostShippingMethodByExternalReferenceCodeShippingFixedOptionWithNestedFields();
		_testPostShippingMethodByExternalReferenceCodeShippingFixedOptionWithUnknownReference();
	}

	@Override
	@Test
	public void testPutShippingFixedOptionByKey() throws Exception {
		super.testPutShippingFixedOptionByKey();

		_testPutShippingFixedOptionByKeyWithAnotherKey();
		_testPutShippingFixedOptionByKeyWithNewKey();
	}

	@Override
	protected String[] getAdditionalAssertFieldNames() {
		return new String[] {"amount", "description", "name", "priority"};
	}

	@Override
	protected ShippingFixedOption randomPatchShippingFixedOption()
		throws Exception {

		return new ShippingFixedOption() {
			{
				amount = RandomTestUtil.randomDouble();
				description = _randomLanguageIdMap();
				name = _randomLanguageIdMap();
				priority = RandomTestUtil.randomDouble();
			}
		};
	}

	@Override
	protected ShippingFixedOption randomShippingFixedOption() throws Exception {
		ShippingFixedOption shippingFixedOption =
			super.randomShippingFixedOption();

		shippingFixedOption.setDescription(_randomLanguageIdMap());
		shippingFixedOption.setName(_randomLanguageIdMap());
		shippingFixedOption.setShippingMethodExternalReferenceCode(
			_commerceShippingMethod.getExternalReferenceCode());

		return shippingFixedOption;
	}

	@Override
	protected ShippingFixedOption
			testDeleteShippingFixedOptionByKey_addShippingFixedOption()
		throws Exception {

		return _postShippingFixedOption(randomShippingFixedOption());
	}

	@Override
	protected ShippingFixedOption
			testGetShippingFixedOptionByKey_addShippingFixedOption()
		throws Exception {

		return _postShippingFixedOption(randomShippingFixedOption());
	}

	@Override
	protected ShippingFixedOption
			testGetShippingMethodByExternalReferenceCodeShippingFixedOptionsPage_addShippingFixedOption(
				String externalReferenceCode,
				ShippingFixedOption shippingFixedOption)
		throws Exception {

		return shippingFixedOptionResource.
			postShippingMethodByExternalReferenceCodeShippingFixedOption(
				externalReferenceCode, shippingFixedOption);
	}

	@Override
	protected String
			testGetShippingMethodByExternalReferenceCodeShippingFixedOptionsPage_getExternalReferenceCode()
		throws Exception {

		return _commerceShippingMethod.getExternalReferenceCode();
	}

	@Override
	protected ShippingFixedOption
			testGraphQLShippingFixedOption_addShippingFixedOption()
		throws Exception {

		return _postShippingFixedOption(randomShippingFixedOption());
	}

	@Override
	protected ShippingFixedOption
			testPatchShippingFixedOptionByKey_addShippingFixedOption()
		throws Exception {

		return _postShippingFixedOption(randomShippingFixedOption());
	}

	@Override
	protected ShippingFixedOption
			testPostShippingMethodByExternalReferenceCodeShippingFixedOption_addShippingFixedOption(
				ShippingFixedOption shippingFixedOption)
		throws Exception {

		return _postShippingFixedOption(shippingFixedOption);
	}

	@Override
	protected ShippingFixedOption
			testPutShippingFixedOptionByKey_addShippingFixedOption()
		throws Exception {

		return _postShippingFixedOption(randomShippingFixedOption());
	}

	private CommerceOrderType _addCommerceOrderType() throws Exception {
		DateConfig displayDateConfig = DateConfig.toDisplayDateConfig(
			RandomTestUtil.nextDate(), _user.getTimeZone());
		DateConfig expirationDateConfig = DateConfig.toExpirationDateConfig(
			RandomTestUtil.nextDate(), _user.getTimeZone());

		CommerceOrderType commerceOrderType =
			_commerceOrderTypeLocalService.addCommerceOrderType(
				RandomTestUtil.randomString(), _user.getUserId(),
				RandomTestUtil.randomLocaleStringMap(),
				RandomTestUtil.randomLocaleStringMap(), true,
				displayDateConfig.getMonth(), displayDateConfig.getDay(),
				displayDateConfig.getYear(), displayDateConfig.getHour(),
				displayDateConfig.getMinute(), RandomTestUtil.randomInt(),
				expirationDateConfig.getMonth(), expirationDateConfig.getDay(),
				expirationDateConfig.getYear(), expirationDateConfig.getHour(),
				expirationDateConfig.getMinute(), true, _serviceContext);

		_commerceOrderTypes.add(commerceOrderType);

		return commerceOrderType;
	}

	private CommerceShippingMethod _addCommerceShippingMethod(String engineKey)
		throws Exception {

		CommerceShippingMethod commerceShippingMethod =
			_commerceShippingMethodLocalService.addCommerceShippingMethod(
				StringUtil.toLowerCase(RandomTestUtil.randomString()),
				_user.getUserId(), _commerceChannel.getGroupId(),
				RandomTestUtil.randomLocaleStringMap(),
				RandomTestUtil.randomLocaleStringMap(), true, engineKey, null,
				RandomTestUtil.randomDouble(), RandomTestUtil.randomString());

		_commerceShippingMethods.add(commerceShippingMethod);

		return commerceShippingMethod;
	}

	private CommerceTermEntry _addCommerceTermEntry() throws Exception {
		DateConfig displayDateConfig = DateConfig.toDisplayDateConfig(
			RandomTestUtil.nextDate(), _user.getTimeZone());
		DateConfig expirationDateConfig = DateConfig.toExpirationDateConfig(
			RandomTestUtil.nextDate(), _user.getTimeZone());

		CommerceTermEntry commerceTermEntry =
			_commerceTermEntryLocalService.addCommerceTermEntry(
				RandomTestUtil.randomString(), _user.getUserId(), true,
				RandomTestUtil.randomLocaleStringMap(),
				displayDateConfig.getMonth(), displayDateConfig.getDay(),
				displayDateConfig.getYear(), displayDateConfig.getHour(),
				displayDateConfig.getMinute(), expirationDateConfig.getMonth(),
				expirationDateConfig.getDay(), expirationDateConfig.getYear(),
				expirationDateConfig.getHour(),
				expirationDateConfig.getMinute(), true,
				RandomTestUtil.randomLocaleStringMap(),
				RandomTestUtil.randomString(), RandomTestUtil.randomDouble(),
				CommerceTermEntryConstants.TYPE_DELIVERY_TERMS,
				StringPool.BLANK, _serviceContext);

		_commerceTermEntries.add(commerceTermEntry);

		return commerceTermEntry;
	}

	private ShippingFixedOption _postShippingFixedOption(
			ShippingFixedOption shippingFixedOption)
		throws Exception {

		return shippingFixedOptionResource.
			postShippingMethodByExternalReferenceCodeShippingFixedOption(
				_commerceShippingMethod.getExternalReferenceCode(),
				shippingFixedOption);
	}

	private Map<String, String> _randomLanguageIdMap() {
		return LanguageUtils.getLanguageIdMap(
			Collections.singletonMap(
				LocaleUtil.US, RandomTestUtil.randomString()));
	}

	private void _testPatchShippingFixedOptionByKeyWithAnotherKey()
		throws Exception {

		ShippingFixedOption postShippingFixedOption = _postShippingFixedOption(
			randomShippingFixedOption());

		ShippingFixedOption randomPatchShippingFixedOption =
			randomPatchShippingFixedOption();

		randomPatchShippingFixedOption.setKey(RandomTestUtil::randomString);

		ShippingFixedOption patchShippingFixedOption =
			shippingFixedOptionResource.patchShippingFixedOptionByKey(
				postShippingFixedOption.getKey(),
				randomPatchShippingFixedOption);

		Assert.assertEquals(
			postShippingFixedOption.getKey(),
			patchShippingFixedOption.getKey());
		Assert.assertEquals(
			postShippingFixedOption.getShippingMethodExternalReferenceCode(),
			patchShippingFixedOption.getShippingMethodExternalReferenceCode());
	}

	private void _testPostShippingMethodByExternalReferenceCodeShippingFixedOptionWithExistingKey()
		throws Exception {

		ShippingFixedOption postShippingFixedOption = _postShippingFixedOption(
			randomShippingFixedOption());

		ShippingFixedOption randomPatchShippingFixedOption =
			randomPatchShippingFixedOption();

		randomPatchShippingFixedOption.setKey(postShippingFixedOption::getKey);

		ShippingFixedOption repostShippingFixedOption =
			_postShippingFixedOption(randomPatchShippingFixedOption);

		Assert.assertEquals(
			postShippingFixedOption.getId(), repostShippingFixedOption.getId());
		Assert.assertEquals(
			randomPatchShippingFixedOption.getName(),
			repostShippingFixedOption.getName());
	}

	private void _testPostShippingMethodByExternalReferenceCodeShippingFixedOptionWithKeyOfAnotherShippingMethod()
		throws Exception {

		ShippingFixedOption postShippingFixedOption = _postShippingFixedOption(
			randomShippingFixedOption());

		ShippingFixedOption randomShippingFixedOption =
			randomShippingFixedOption();

		randomShippingFixedOption.setKey(postShippingFixedOption::getKey);

		try {
			CommerceShippingMethod commerceShippingMethod =
				_addCommerceShippingMethod("by-weight");

			shippingFixedOptionResource.
				postShippingMethodByExternalReferenceCodeShippingFixedOption(
					commerceShippingMethod.getExternalReferenceCode(),
					randomShippingFixedOption);

			Assert.fail();
		}
		catch (Problem.ProblemException problemException) {
			Problem problem = problemException.getProblem();

			Assert.assertEquals("BAD_REQUEST", problem.getStatus());
		}
	}

	private void _testPostShippingMethodByExternalReferenceCodeShippingFixedOptionWithNestedFields()
		throws Exception {

		CommerceInventoryWarehouse commerceInventoryWarehouse =
			CommerceInventoryTestUtil.addCommerceInventoryWarehouse();

		_commerceInventoryWarehouses.add(commerceInventoryWarehouse);

		CommerceOrderType commerceOrderType1 = _addCommerceOrderType();
		CommerceOrderType commerceOrderType2 = _addCommerceOrderType();
		CommerceTermEntry commerceTermEntry = _addCommerceTermEntry();

		ShippingFixedOption randomShippingFixedOption =
			randomShippingFixedOption();

		randomShippingFixedOption.setShippingFixedOptionOrderTypes(
			() -> new ShippingFixedOptionOrderType[] {
				new ShippingFixedOptionOrderType() {
					{
						orderTypeExternalReferenceCode =
							commerceOrderType1.getExternalReferenceCode();
					}
				},
				new ShippingFixedOptionOrderType() {
					{
						orderTypeExternalReferenceCode =
							commerceOrderType2.getExternalReferenceCode();
					}
				}
			});
		randomShippingFixedOption.setShippingFixedOptionRels(
			() -> new ShippingFixedOptionRel[] {
				new ShippingFixedOptionRel() {
					{
						countryISOCode = "US";
						fixedPrice = RandomTestUtil.randomDouble();
						regionISOCode = "CA";
						warehouseExternalReferenceCode =
							commerceInventoryWarehouse.
								getExternalReferenceCode();
						weightFrom = RandomTestUtil.randomDouble();
						weightTo = weightFrom + RandomTestUtil.randomDouble();
					}
				}
			});
		randomShippingFixedOption.setShippingFixedOptionTerms(
			() -> new ShippingFixedOptionTerm[] {
				new ShippingFixedOptionTerm() {
					{
						termExternalReferenceCode =
							commerceTermEntry.getExternalReferenceCode();
					}
				}
			});

		ShippingFixedOption postShippingFixedOption = _postShippingFixedOption(
			randomShippingFixedOption);

		ShippingFixedOptionOrderType[] shippingFixedOptionOrderTypes =
			postShippingFixedOption.getShippingFixedOptionOrderTypes();

		Assert.assertEquals(
			Arrays.toString(shippingFixedOptionOrderTypes), 2,
			shippingFixedOptionOrderTypes.length);

		ShippingFixedOptionRel[] shippingFixedOptionRels =
			postShippingFixedOption.getShippingFixedOptionRels();

		ShippingFixedOptionRel shippingFixedOptionRel =
			shippingFixedOptionRels[0];

		Assert.assertEquals("US", shippingFixedOptionRel.getCountryISOCode());
		Assert.assertEquals("CA", shippingFixedOptionRel.getRegionISOCode());
		Assert.assertEquals(
			commerceInventoryWarehouse.getExternalReferenceCode(),
			shippingFixedOptionRel.getWarehouseExternalReferenceCode());

		Assert.assertEquals(
			Arrays.toString(shippingFixedOptionRels), 1,
			shippingFixedOptionRels.length);

		ShippingFixedOptionTerm[] shippingFixedOptionTerms =
			postShippingFixedOption.getShippingFixedOptionTerms();

		ShippingFixedOptionTerm shippingFixedOptionTerm =
			shippingFixedOptionTerms[0];

		Assert.assertEquals(
			commerceTermEntry.getExternalReferenceCode(),
			shippingFixedOptionTerm.getTermExternalReferenceCode());

		Assert.assertEquals(
			Arrays.toString(shippingFixedOptionTerms), 1,
			shippingFixedOptionTerms.length);

		randomShippingFixedOption.setShippingFixedOptionOrderTypes(
			() -> new ShippingFixedOptionOrderType[] {
				new ShippingFixedOptionOrderType() {
					{
						orderTypeExternalReferenceCode =
							commerceOrderType2.getExternalReferenceCode();
					}
				}
			});
		randomShippingFixedOption.setShippingFixedOptionRels(
			() -> new ShippingFixedOptionRel[0]);
		randomShippingFixedOption.setShippingFixedOptionTerms(
			(ShippingFixedOptionTerm[])null);

		ShippingFixedOption repostShippingFixedOption =
			_postShippingFixedOption(randomShippingFixedOption);

		shippingFixedOptionOrderTypes =
			repostShippingFixedOption.getShippingFixedOptionOrderTypes();

		ShippingFixedOptionOrderType shippingFixedOptionOrderType =
			shippingFixedOptionOrderTypes[0];

		Assert.assertEquals(
			commerceOrderType2.getExternalReferenceCode(),
			shippingFixedOptionOrderType.getOrderTypeExternalReferenceCode());

		Assert.assertEquals(
			Arrays.toString(shippingFixedOptionOrderTypes), 1,
			shippingFixedOptionOrderTypes.length);

		shippingFixedOptionRels =
			repostShippingFixedOption.getShippingFixedOptionRels();

		Assert.assertEquals(
			Arrays.toString(shippingFixedOptionRels), 0,
			shippingFixedOptionRels.length);

		shippingFixedOptionTerms =
			repostShippingFixedOption.getShippingFixedOptionTerms();

		Assert.assertEquals(
			Arrays.toString(shippingFixedOptionTerms), 1,
			shippingFixedOptionTerms.length);
	}

	private void _testPostShippingMethodByExternalReferenceCodeShippingFixedOptionWithUnknownReference()
		throws Exception {

		ShippingFixedOption randomShippingFixedOption =
			randomShippingFixedOption();

		randomShippingFixedOption.setShippingFixedOptionOrderTypes(
			() -> new ShippingFixedOptionOrderType[] {
				new ShippingFixedOptionOrderType() {
					{
						orderTypeExternalReferenceCode =
							RandomTestUtil.randomString();
					}
				}
			});

		try {
			_postShippingFixedOption(randomShippingFixedOption);

			Assert.fail();
		}
		catch (Problem.ProblemException problemException) {
			Problem problem = problemException.getProblem();

			Assert.assertEquals("NOT_FOUND", problem.getStatus());
		}
	}

	private void _testPutShippingFixedOptionByKeyWithAnotherKey()
		throws Exception {

		ShippingFixedOption postShippingFixedOption = _postShippingFixedOption(
			randomShippingFixedOption());

		ShippingFixedOption randomShippingFixedOption =
			randomShippingFixedOption();

		ShippingFixedOption putShippingFixedOption =
			shippingFixedOptionResource.putShippingFixedOptionByKey(
				postShippingFixedOption.getKey(), randomShippingFixedOption);

		Assert.assertEquals(
			postShippingFixedOption.getId(), putShippingFixedOption.getId());
		Assert.assertEquals(
			postShippingFixedOption.getKey(), putShippingFixedOption.getKey());

		assertHttpResponseStatusCode(
			404,
			shippingFixedOptionResource.getShippingFixedOptionByKeyHttpResponse(
				randomShippingFixedOption.getKey()));
	}

	private void _testPutShippingFixedOptionByKeyWithNewKey() throws Exception {
		ShippingFixedOption randomShippingFixedOption =
			randomShippingFixedOption();

		ShippingFixedOption putShippingFixedOption =
			shippingFixedOptionResource.putShippingFixedOptionByKey(
				randomShippingFixedOption.getKey(), randomShippingFixedOption);

		assertEquals(randomShippingFixedOption, putShippingFixedOption);
		assertValid(putShippingFixedOption);

		Assert.assertEquals(
			randomShippingFixedOption.getKey(),
			putShippingFixedOption.getKey());
		Assert.assertEquals(
			randomShippingFixedOption.getShippingMethodExternalReferenceCode(),
			putShippingFixedOption.getShippingMethodExternalReferenceCode());
	}

	@DeleteAfterTestRun
	private CommerceChannel _commerceChannel;

	@DeleteAfterTestRun
	private CommerceCurrency _commerceCurrency;

	@DeleteAfterTestRun
	private List<CommerceInventoryWarehouse> _commerceInventoryWarehouses =
		new ArrayList<>();

	@Inject
	private CommerceOrderTypeLocalService _commerceOrderTypeLocalService;

	@DeleteAfterTestRun
	private List<CommerceOrderType> _commerceOrderTypes = new ArrayList<>();

	private CommerceShippingMethod _commerceShippingMethod;

	@Inject
	private CommerceShippingMethodLocalService
		_commerceShippingMethodLocalService;

	@DeleteAfterTestRun
	private List<CommerceShippingMethod> _commerceShippingMethods =
		new ArrayList<>();

	@DeleteAfterTestRun
	private List<CommerceTermEntry> _commerceTermEntries = new ArrayList<>();

	@Inject
	private CommerceTermEntryLocalService _commerceTermEntryLocalService;

	private ServiceContext _serviceContext;

	@DeleteAfterTestRun
	private User _user;

}