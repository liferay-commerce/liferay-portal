/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.resource.v1_0.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CPDefinitionLocalService;
import com.liferay.commerce.product.service.CommerceCatalogLocalServiceUtil;
import com.liferay.commerce.product.type.simple.constants.SimpleCPTypeConstants;
import com.liferay.commerce.wish.list.model.CommerceWishList;
import com.liferay.commerce.wish.list.service.CommerceWishListLocalService;
import com.liferay.exportimport.test.util.LazyReferencingTestUtil;
import com.liferay.headless.commerce.admin.catalog.client.dto.v1_0.WishList;
import com.liferay.headless.commerce.admin.catalog.client.dto.v1_0.WishListItem;
import com.liferay.headless.commerce.admin.catalog.client.pagination.Page;
import com.liferay.headless.commerce.admin.catalog.client.pagination.Pagination;
import com.liferay.headless.commerce.admin.catalog.client.problem.Problem;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.rule.Inject;

import java.util.Arrays;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Matyas Wollner
 */
@RunWith(Arquillian.class)
public class WishListResourceTest extends BaseWishListResourceTestCase {

	@Before
	@Override
	public void setUp() throws Exception {
		super.setUp();

		_commerceCatalog = CommerceCatalogLocalServiceUtil.addCommerceCatalog(
			StringUtil.toLowerCase(RandomTestUtil.randomString()),
			RandomTestUtil.randomString(), RandomTestUtil.randomString(),
			LocaleUtil.US.getDisplayLanguage(),
			ServiceContextTestUtil.getServiceContext(testCompany.getGroupId()));
	}

	@Override
	@Test
	public void testGetWishListsPage() throws Exception {
		super.testGetWishListsPage();

		_testGetWishListsPageWithGuestWishList();
	}

	@Override
	@Test
	public void testPostWishList() throws Exception {
		super.testPostWishList();

		_testPostWishListWithLazyReferencingDisabled();
		_testPostWishListWithLazyReferencingEnabled();
	}

	@Override
	protected String[] getAdditionalAssertFieldNames() {
		return new String[] {
			"defaultWishList", "name", "siteExternalReferenceCode"
		};
	}

	@Override
	protected WishList randomWishList() throws Exception {
		WishList wishList = super.randomWishList();

		wishList.setDefaultWishList(false);

		return wishList;
	}

	@Override
	protected WishList testDeleteWishList_addWishList() throws Exception {
		return wishListResource.postWishList(randomWishList());
	}

	@Override
	protected WishList testDeleteWishListByExternalReferenceCode_addWishList()
		throws Exception {

		return wishListResource.postWishList(randomWishList());
	}

	@Override
	protected WishList testGetWishList_addWishList() throws Exception {
		return wishListResource.postWishList(randomWishList());
	}

	@Override
	protected WishList testGetWishListByExternalReferenceCode_addWishList()
		throws Exception {

		return wishListResource.postWishList(randomWishList());
	}

	@Override
	protected WishList testGetWishListsPage_addWishList(WishList wishList)
		throws Exception {

		return wishListResource.postWishList(wishList);
	}

	@Override
	protected WishList testPostWishList_addWishList(WishList wishList)
		throws Exception {

		return wishListResource.postWishList(wishList);
	}

	@Override
	protected WishList testPutWishListByExternalReferenceCode_addWishList()
		throws Exception {

		return wishListResource.postWishList(randomWishList());
	}

	private WishList _createWishListWithEmptyProduct() throws Exception {
		WishList wishList = randomWishList();

		wishList.setWishListItems(
			new WishListItem[] {
				new WishListItem() {
					{
						catalogExternalReferenceCode =
							_commerceCatalog.getExternalReferenceCode();
						productExternalReferenceCode = StringUtil.toLowerCase(
							RandomTestUtil.randomString());
						productType = SimpleCPTypeConstants.NAME;
					}
				}
			});

		return wishList;
	}

	private void _testGetWishListsPageWithGuestWishList() throws Exception {
		CommerceWishList commerceWishList =
			_commerceWishListLocalService.addCommerceWishList(
				null,
				_userLocalService.getGuestUserId(testCompany.getCompanyId()),
				testGroup.getGroupId(), RandomTestUtil.randomString(), false);

		Page<WishList> wishListsPage = wishListResource.getWishListsPage(
			null, null, Pagination.of(1, 100), null);

		for (WishList wishList : wishListsPage.getItems()) {
			Assert.assertNotEquals(
				Long.valueOf(commerceWishList.getCommerceWishListId()),
				wishList.getId());
		}

		_commerceWishListLocalService.forceDeleteCommerceWishList(
			commerceWishList);
	}

	private void _testPostWishListWithLazyReferencingDisabled()
		throws Exception {

		try {
			wishListResource.postWishList(_createWishListWithEmptyProduct());

			Assert.fail();
		}
		catch (Problem.ProblemException problemException) {
			Problem problem = problemException.getProblem();

			Assert.assertEquals("NOT_FOUND", problem.getStatus());
		}
	}

	private void _testPostWishListWithLazyReferencingEnabled()
		throws Exception {

		WishList wishList = _createWishListWithEmptyProduct();

		WishList postWishList = null;

		try (SafeCloseable safeCloseable =
				LazyReferencingTestUtil.setLazyReferencingWithSafeCloseable(
					true)) {

			postWishList = wishListResource.postWishList(wishList);
		}

		WishListItem[] wishListItems = wishList.getWishListItems();

		WishListItem wishListItem = wishListItems[0];

		CPDefinition cpDefinition =
			_cpDefinitionLocalService.
				getCPDefinitionByCProductExternalReferenceCode(
					wishListItem.getProductExternalReferenceCode(),
					testCompany.getCompanyId());

		Assert.assertEquals(
			_commerceCatalog.getGroupId(), cpDefinition.getGroupId());
		Assert.assertEquals(
			WorkflowConstants.STATUS_EMPTY, cpDefinition.getStatus());

		WishList getWishList =
			wishListResource.getWishListByExternalReferenceCode(
				postWishList.getExternalReferenceCode());

		WishListItem[] getWishListItems = getWishList.getWishListItems();

		WishListItem getWishListItem = getWishListItems[0];

		Assert.assertEquals(
			wishListItem.getProductExternalReferenceCode(),
			getWishListItem.getProductExternalReferenceCode());
		Assert.assertEquals(
			Long.valueOf(cpDefinition.getCProductId()),
			getWishListItem.getProductId());

		Assert.assertEquals(
			Arrays.toString(getWishListItems), 1, getWishListItems.length);
	}

	private CommerceCatalog _commerceCatalog;

	@Inject
	private CommerceWishListLocalService _commerceWishListLocalService;

	@Inject
	private CPDefinitionLocalService _cpDefinitionLocalService;

	@Inject
	private UserLocalService _userLocalService;

}