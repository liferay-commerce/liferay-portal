/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.frontend.data.set.provider.test;

import com.liferay.account.constants.AccountConstants;
import com.liferay.account.model.AccountRole;
import com.liferay.account.service.AccountRoleLocalService;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.product.constants.CPPortletKeys;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CPDefinitionVisibilityRelLocalService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.frontend.data.set.provider.FDSDataProvider;
import com.liferay.frontend.data.set.provider.FDSDataProviderRegistry;
import com.liferay.frontend.data.set.provider.search.FDSKeywordsFactory;
import com.liferay.frontend.data.set.provider.search.FDSKeywordsFactoryRegistry;
import com.liferay.frontend.data.set.provider.search.FDSPagination;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Fabio Monaco
 */
@RunWith(Arquillian.class)
public class CommerceProductRoleItemSelectorFDSDataProviderTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		CommerceCurrency commerceCurrency =
			CommerceCurrencyTestUtil.addCommerceCurrency(
				TestPropsValues.getCompanyId());

		CommerceCatalog commerceCatalog = CommerceTestUtil.addCommerceCatalog(
			TestPropsValues.getCompanyId(), TestPropsValues.getGroupId(),
			TestPropsValues.getUserId(), commerceCurrency.getCode());

		_cpDefinition = CPTestUtil.addCPDefinition(
			commerceCatalog.getGroupId());

		_mockHttpServletRequest.setParameter(
			"cpDefinitionId",
			String.valueOf(_cpDefinition.getCPDefinitionId()));

		_fdsDataProvider = _fdsDataProviderRegistry.getFDSDataProvider(
			_FDS_NAME);

		_accountRole = _accountRoleLocalService.addAccountRole(
			RandomTestUtil.randomString(), TestPropsValues.getUserId(),
			AccountConstants.ACCOUNT_ENTRY_ID_DEFAULT,
			RandomTestUtil.randomString(),
			RandomTestUtil.randomLocaleStringMap(),
			RandomTestUtil.randomLocaleStringMap());

		_role1 = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		_cpDefinitionVisibilityRelLocalService.addCPDefinitionVisibilityRel(
			null, TestPropsValues.getUserId(),
			_cpDefinition.getCPDefinitionId(), Role.class.getName(),
			_role1.getRoleId());

		_role2 = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);
	}

	@Test
	public void testGetItems() throws Exception {
		try {
			_getNames(_addUser(ActionKeys.VIEW));

			Assert.fail();
		}
		catch (PrincipalException.MustHavePermission principalException) {
			Assert.assertArrayEquals(
				new String[] {ActionKeys.UPDATE}, principalException.actionId);
		}

		Role role = _accountRole.getRole();

		List<String> names = _getNames(TestPropsValues.getUser());

		Assert.assertTrue(names.contains("Any Signed In User"));
		Assert.assertTrue(names.contains("Guests"));
		Assert.assertFalse(names.contains(role.getTitle(_getLocale())));
		Assert.assertFalse(names.contains(_role1.getTitle(_getLocale())));
		Assert.assertTrue(names.contains(_role2.getTitle(_getLocale())));

		Assert.assertTrue(
			names.indexOf("Any Signed In User") < names.indexOf("Guests"));

		names = _getNames(_addUser(ActionKeys.UPDATE, ActionKeys.VIEW));

		Assert.assertFalse(names.contains(_role2.getTitle(_getLocale())));
	}

	@Test
	public void testGetItemsWithAccountRoles() throws Exception {
		_mockHttpServletRequest.setParameter("roleType", "account");

		Role role = _accountRole.getRole();

		List<String> names = _getNames(TestPropsValues.getUser());

		Assert.assertTrue(names.contains(role.getTitle(_getLocale())));
		Assert.assertFalse(names.contains(_role2.getTitle(_getLocale())));
	}

	@Test
	public void testGetItemsWithKeywords() throws Exception {
		String keywords = RandomTestUtil.randomString();

		Role role1 = RoleTestUtil.addRole(
			"B" + keywords, RoleConstants.TYPE_REGULAR);
		Role role2 = RoleTestUtil.addRole(
			"A" + keywords, RoleConstants.TYPE_REGULAR);

		_mockHttpServletRequest.setParameter("search", keywords);

		Assert.assertEquals(
			Arrays.asList(
				role2.getTitle(_getLocale()), role1.getTitle(_getLocale())),
			_getNames(TestPropsValues.getUser()));
	}

	private User _addUser(String... actionIds) throws Exception {
		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		for (String actionId : actionIds) {
			RoleTestUtil.addResourcePermission(
				role, CommerceCatalog.class.getName(),
				ResourceConstants.SCOPE_COMPANY,
				String.valueOf(TestPropsValues.getCompanyId()), actionId);
		}

		User user = UserTestUtil.addUser();

		_userLocalService.addRoleUser(role.getRoleId(), user);

		return user;
	}

	private FDSPagination _createFDSPagination() {
		return new FDSPagination() {

			@Override
			public int getEndPosition() {
				return 100;
			}

			@Override
			public int getPage() {
				return 1;
			}

			@Override
			public int getPageSize() {
				return 100;
			}

			@Override
			public int getStartPosition() {
				return 0;
			}

		};
	}

	private Locale _getLocale() {
		return PortalUtil.getLocale(_mockHttpServletRequest);
	}

	private List<String> _getNames(User user) throws Exception {
		FDSKeywordsFactory fdsKeywordsFactory =
			_fdsKeywordsFactoryRegistry.getFDSKeywordsFactory(_FDS_NAME);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, PermissionCheckerFactoryUtil.create(user))) {

			return TransformUtil.transform(
				_fdsDataProvider.getItems(
					fdsKeywordsFactory.create(_mockHttpServletRequest),
					_createFDSPagination(), _mockHttpServletRequest, null),
				item -> ReflectionTestUtil.<String>invoke(
					item, "getName", new Class<?>[0]));
		}
	}

	private static final String _FDS_NAME =
		CPPortletKeys.CP_DEFINITIONS + "-productRolesItemSelector";

	private AccountRole _accountRole;

	@Inject
	private AccountRoleLocalService _accountRoleLocalService;

	private CPDefinition _cpDefinition;

	@Inject
	private CPDefinitionVisibilityRelLocalService
		_cpDefinitionVisibilityRelLocalService;

	private FDSDataProvider<?> _fdsDataProvider;

	@Inject
	private FDSDataProviderRegistry _fdsDataProviderRegistry;

	@Inject
	private FDSKeywordsFactoryRegistry _fdsKeywordsFactoryRegistry;

	private final MockHttpServletRequest _mockHttpServletRequest =
		new MockHttpServletRequest();
	private Role _role1;
	private Role _role2;

	@Inject
	private UserLocalService _userLocalService;

}