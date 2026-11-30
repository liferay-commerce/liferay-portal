/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.frontend.data.set.provider.test;

import com.liferay.account.constants.AccountConstants;
import com.liferay.account.model.AccountEntry;
import com.liferay.account.model.AccountRole;
import com.liferay.account.service.AccountRoleLocalService;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.account.test.util.CommerceAccountTestUtil;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.product.constants.CPDefinitionVisibilityRelConstants;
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
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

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
public class CommerceProductRoleFDSDataProviderTest {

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
	}

	@Test
	public void testGetItems() throws Exception {
		try {
			_getCProductRoles(
				_userLocalService.getGuestUser(TestPropsValues.getCompanyId()));

			Assert.fail();
		}
		catch (PrincipalException.MustHavePermission principalException) {
			Assert.assertArrayEquals(
				new String[] {ActionKeys.VIEW}, principalException.actionId);
		}

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		_addCPDefinitionVisibilityRel(role);

		_addCPDefinitionVisibilityRel(
			_roleLocalService.getRole(
				TestPropsValues.getCompanyId(), RoleConstants.GUEST));
		_addCPDefinitionVisibilityRel(
			_roleLocalService.getRole(
				TestPropsValues.getCompanyId(), RoleConstants.USER));

		AccountRole accountRole = _addAccountRole(
			AccountConstants.ACCOUNT_ENTRY_ID_DEFAULT);

		_addCPDefinitionVisibilityRel(accountRole.getRole());

		Assert.assertEquals(
			SetUtil.fromArray(
				_toString(
					CPDefinitionVisibilityRelConstants.
						EXTERNAL_REFERENCE_CODE_SIGNED_IN_USERS,
					"Any Signed In User", ""),
				_toString(
					CPDefinitionVisibilityRelConstants.
						EXTERNAL_REFERENCE_CODE_GUESTS,
					"Guests", ""),
				_toString(
					role.getExternalReferenceCode(),
					role.getTitle(_getLocale()), "")),
			_getCProductRoles(TestPropsValues.getUser()));
		Assert.assertEquals(
			SetUtil.fromArray(
				_toString(
					CPDefinitionVisibilityRelConstants.
						EXTERNAL_REFERENCE_CODE_SIGNED_IN_USERS,
					"Any Signed In User", ""),
				_toString(
					CPDefinitionVisibilityRelConstants.
						EXTERNAL_REFERENCE_CODE_GUESTS,
					"Guests", "")),
			_getCProductRoles(_addUser(ActionKeys.VIEW)));
	}

	@Test
	public void testGetItemsWithAccountRoles() throws Exception {
		AccountRole accountRole1 = _addAccountRole(
			AccountConstants.ACCOUNT_ENTRY_ID_DEFAULT);

		_addCPDefinitionVisibilityRel(accountRole1.getRole());

		AccountEntry accountEntry =
			CommerceAccountTestUtil.addBusinessAccountEntry(
				TestPropsValues.getUserId(), RandomTestUtil.randomString(),
				RandomTestUtil.randomString() + "@liferay.com",
				ServiceContextTestUtil.getServiceContext(
					TestPropsValues.getGroupId()));

		AccountRole accountRole2 = _addAccountRole(
			accountEntry.getAccountEntryId());

		_addCPDefinitionVisibilityRel(accountRole2.getRole());

		_addCPDefinitionVisibilityRel(
			RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR));

		_mockHttpServletRequest.setParameter("roleType", "account");

		Role role1 = accountRole1.getRole();
		Role role2 = accountRole2.getRole();

		Assert.assertEquals(
			SetUtil.fromArray(
				_toString(
					role1.getExternalReferenceCode(),
					role1.getTitle(_getLocale()), "All Accounts"),
				_toString(
					role2.getExternalReferenceCode(),
					role2.getTitle(_getLocale()),
					accountEntry.getName() + " Only")),
			_getCProductRoles(TestPropsValues.getUser()));
	}

	@Test
	public void testGetItemsWithKeywords() throws Exception {
		String keywords = RandomTestUtil.randomString();

		Role role1 = RoleTestUtil.addRole(
			"A" + keywords, RoleConstants.TYPE_REGULAR);

		_addCPDefinitionVisibilityRel(role1);

		Role role2 = RoleTestUtil.addRole(
			"B" + keywords, RoleConstants.TYPE_REGULAR);

		_addCPDefinitionVisibilityRel(role2);

		_addCPDefinitionVisibilityRel(
			RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR));

		_mockHttpServletRequest.setParameter("search", keywords);

		Assert.assertEquals(
			Arrays.asList(
				role1.getTitle(_getLocale()), role2.getTitle(_getLocale())),
			_getNames(TestPropsValues.getUser()));
	}

	@Test
	public void testGetItemsWithSystemRolesWithoutViewPermission()
		throws Exception {

		Role role1 = _roleLocalService.getRole(
			TestPropsValues.getCompanyId(), RoleConstants.GUEST);

		_addCPDefinitionVisibilityRel(role1);

		Role role2 = _roleLocalService.getRole(
			TestPropsValues.getCompanyId(), RoleConstants.USER);

		_addCPDefinitionVisibilityRel(role2);

		RoleTestUtil.removeResourcePermission(
			RoleConstants.USER, Role.class.getName(),
			ResourceConstants.SCOPE_INDIVIDUAL,
			String.valueOf(role1.getRoleId()), ActionKeys.VIEW);

		try {
			Assert.assertEquals(
				Collections.singleton(
					_toString(
						CPDefinitionVisibilityRelConstants.
							EXTERNAL_REFERENCE_CODE_SIGNED_IN_USERS,
						"Any Signed In User", "")),
				_getCProductRoles(_addUser(ActionKeys.VIEW)));
		}
		finally {
			_resourcePermissionLocalService.setResourcePermissions(
				TestPropsValues.getCompanyId(), Role.class.getName(),
				ResourceConstants.SCOPE_INDIVIDUAL,
				String.valueOf(role1.getRoleId()), role2.getRoleId(),
				new String[] {ActionKeys.VIEW});
		}
	}

	private AccountRole _addAccountRole(long accountEntryId) throws Exception {
		return _accountRoleLocalService.addAccountRole(
			RandomTestUtil.randomString(), TestPropsValues.getUserId(),
			accountEntryId, RandomTestUtil.randomString(),
			RandomTestUtil.randomLocaleStringMap(),
			RandomTestUtil.randomLocaleStringMap());
	}

	private void _addCPDefinitionVisibilityRel(Role role) throws Exception {
		_cpDefinitionVisibilityRelLocalService.addCPDefinitionVisibilityRel(
			null, TestPropsValues.getUserId(),
			_cpDefinition.getCPDefinitionId(), Role.class.getName(),
			role.getRoleId());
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

	private Set<String> _getCProductRoles(User user) throws Exception {
		FDSKeywordsFactory fdsKeywordsFactory =
			_fdsKeywordsFactoryRegistry.getFDSKeywordsFactory(_FDS_NAME);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, PermissionCheckerFactoryUtil.create(user))) {

			return SetUtil.fromList(
				TransformUtil.transform(
					_fdsDataProvider.getItems(
						fdsKeywordsFactory.create(_mockHttpServletRequest),
						_createFDSPagination(), _mockHttpServletRequest, null),
					item -> _toString(
						ReflectionTestUtil.<String>invoke(
							item, "getExternalReferenceCode", new Class<?>[0]),
						ReflectionTestUtil.<String>invoke(
							item, "getName", new Class<?>[0]),
						ReflectionTestUtil.<String>invoke(
							item, "getScope", new Class<?>[0]))));
		}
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

	private String _toString(
		String externalReferenceCode, String name, String scope) {

		return StringUtil.merge(
			new String[] {externalReferenceCode, name, scope}, "|");
	}

	private static final String _FDS_NAME =
		CPPortletKeys.CP_DEFINITIONS + "-productRegularRoles";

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

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	@Inject
	private RoleLocalService _roleLocalService;

	@Inject
	private UserLocalService _userLocalService;

}