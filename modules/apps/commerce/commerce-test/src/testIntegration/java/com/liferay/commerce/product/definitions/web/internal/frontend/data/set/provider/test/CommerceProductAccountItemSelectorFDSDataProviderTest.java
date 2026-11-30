/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.definitions.web.internal.frontend.data.set.provider.test;

import com.liferay.account.constants.AccountActionKeys;
import com.liferay.account.model.AccountEntry;
import com.liferay.account.model.AccountGroup;
import com.liferay.account.model.AccountRole;
import com.liferay.account.service.AccountEntryLocalService;
import com.liferay.account.service.AccountGroupRelLocalService;
import com.liferay.account.service.AccountRoleLocalService;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.account.test.util.CommerceAccountTestUtil;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.product.constants.CPPortletKeys;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CPDefinitionVisibilityRelLocalService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.test.util.CommerceAccountGroupTestUtil;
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
import com.liferay.portal.kernel.search.IndexStatusManagerThreadLocal;
import com.liferay.portal.kernel.search.Indexer;
import com.liferay.portal.kernel.search.IndexerRegistryUtil;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.util.List;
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
public class CommerceProductAccountItemSelectorFDSDataProviderTest {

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

		String keywords = RandomTestUtil.randomString();

		AccountEntry accountEntry = _addAccountEntry(keywords, null);

		_cpDefinitionVisibilityRelLocalService.addCPDefinitionVisibilityRel(
			null, TestPropsValues.getUserId(),
			_cpDefinition.getCPDefinitionId(), AccountEntry.class.getName(),
			accountEntry.getAccountEntryId());

		_mockHttpServletRequest.setParameter(
			"cpDefinitionId",
			String.valueOf(_cpDefinition.getCPDefinitionId()));
		_mockHttpServletRequest.setParameter("search", keywords);

		_fdsDataProvider = _fdsDataProviderRegistry.getFDSDataProvider(
			_FDS_NAME);
		_keywords = keywords;
	}

	@Test
	public void testGetItems() throws Exception {
		try {
			_getAccounts(_addUser(ActionKeys.VIEW));

			Assert.fail();
		}
		catch (PrincipalException.MustHavePermission principalException) {
			Assert.assertArrayEquals(
				new String[] {ActionKeys.UPDATE}, principalException.actionId);
		}

		AccountGroup accountGroup =
			CommerceAccountGroupTestUtil.addAccountGroup(
				TestPropsValues.getGroupId());

		User user1 = _addUser(ActionKeys.UPDATE, ActionKeys.VIEW);

		AccountEntry accountEntry1 = _addAccountEntry(
			accountGroup, _keywords, user1);

		User user2 = _addUser(ActionKeys.UPDATE, ActionKeys.VIEW);

		AccountEntry accountEntry2 = _addAccountEntry(
			accountGroup, _keywords, user2);

		_addViewAccountGroupsAccountRole(accountEntry2, user2);

		_addAccountEntry(RandomTestUtil.randomString(), null);

		Assert.assertEquals(
			SetUtil.fromArray(
				_toString(accountEntry1, accountGroup.getName()),
				_toString(accountEntry2, accountGroup.getName())),
			_getAccounts(TestPropsValues.getUser()));
		Assert.assertEquals(
			SetUtil.fromArray(_toString(accountEntry1)), _getAccounts(user1));
		Assert.assertEquals(
			SetUtil.fromArray(_toString(accountEntry2, accountGroup.getName())),
			_getAccounts(user2));
	}

	@Test
	public void testGetItemsCount() throws Exception {
		try {
			_getItemsCount(_addUser(ActionKeys.VIEW));

			Assert.fail();
		}
		catch (PrincipalException.MustHavePermission principalException) {
			Assert.assertArrayEquals(
				new String[] {ActionKeys.UPDATE}, principalException.actionId);
		}

		User user = _addUser(ActionKeys.UPDATE, ActionKeys.VIEW);

		_addAccountEntry(_keywords, new long[] {user.getUserId()});

		_addAccountEntry(RandomTestUtil.randomString(), null);
		_addAccountEntry(_keywords, null);

		Assert.assertEquals(2, _getItemsCount(TestPropsValues.getUser()));
		Assert.assertEquals(1, _getItemsCount(user));
	}

	@Test
	public void testGetItemsWithDeletedAccountEntry() throws Exception {
		AccountEntry accountEntry1 = _addAccountEntry(_keywords, null);

		boolean indexReadOnly = IndexStatusManagerThreadLocal.isIndexReadOnly();

		IndexStatusManagerThreadLocal.setIndexReadOnly(true);

		try {
			_accountEntryLocalService.deleteAccountEntry(accountEntry1);
		}
		finally {
			IndexStatusManagerThreadLocal.setIndexReadOnly(indexReadOnly);
		}

		AccountEntry accountEntry2 = _addAccountEntry(_keywords, null);

		Assert.assertEquals(
			SetUtil.fromArray(_toString(accountEntry2)),
			_getAccounts(TestPropsValues.getUser()));

		Indexer<AccountEntry> indexer = IndexerRegistryUtil.nullSafeGetIndexer(
			AccountEntry.class);

		indexer.delete(accountEntry1);
	}

	private AccountEntry _addAccountEntry(
			AccountGroup accountGroup, String keywords, User user)
		throws Exception {

		AccountEntry accountEntry = _addAccountEntry(
			keywords, new long[] {user.getUserId()});

		_accountGroupRelLocalService.addAccountGroupRel(
			accountGroup.getAccountGroupId(), AccountEntry.class.getName(),
			accountEntry.getAccountEntryId());

		return accountEntry;
	}

	private AccountEntry _addAccountEntry(String keywords, long[] userIds)
		throws Exception {

		return CommerceAccountTestUtil.addBusinessAccountEntry(
			TestPropsValues.getUserId(),
			keywords + " " + RandomTestUtil.randomString(),
			RandomTestUtil.randomString() + "@liferay.com",
			RandomTestUtil.randomString(), userIds, null,
			ServiceContextTestUtil.getServiceContext(
				TestPropsValues.getGroupId()));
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

	private void _addViewAccountGroupsAccountRole(
			AccountEntry accountEntry, User user)
		throws Exception {

		AccountRole accountRole = _accountRoleLocalService.addAccountRole(
			RandomTestUtil.randomString(), TestPropsValues.getUserId(),
			accountEntry.getAccountEntryId(), RandomTestUtil.randomString(),
			RandomTestUtil.randomLocaleStringMap(),
			RandomTestUtil.randomLocaleStringMap());

		RoleTestUtil.addResourcePermission(
			accountRole.getRole(), AccountEntry.class.getName(),
			ResourceConstants.SCOPE_GROUP_TEMPLATE, "0",
			AccountActionKeys.VIEW_ACCOUNT_GROUPS);

		_accountRoleLocalService.associateUser(
			accountEntry.getAccountEntryId(), accountRole.getAccountRoleId(),
			user.getUserId());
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

	private Set<String> _getAccounts(User user) throws Exception {
		FDSKeywordsFactory fdsKeywordsFactory =
			_fdsKeywordsFactoryRegistry.getFDSKeywordsFactory(_FDS_NAME);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, PermissionCheckerFactoryUtil.create(user))) {

			return SetUtil.fromList(
				TransformUtil.transform(
					_fdsDataProvider.getItems(
						fdsKeywordsFactory.create(_mockHttpServletRequest),
						_createFDSPagination(), _mockHttpServletRequest, null),
					item -> {
						List<Object> accountGroupBriefs =
							ReflectionTestUtil.invoke(
								item, "getAccountGroupBriefs", new Class<?>[0]);

						return StringUtil.merge(
							new String[] {
								ReflectionTestUtil.invoke(
									item, "getExternalReferenceCode",
									new Class<?>[0]),
								String.valueOf(
									(Long)ReflectionTestUtil.invoke(
										item, "getId", new Class<?>[0])),
								ReflectionTestUtil.invoke(
									item, "getName", new Class<?>[0]),
								ReflectionTestUtil.invoke(
									item, "getType", new Class<?>[0]),
								StringUtil.merge(
									TransformUtil.transformToArray(
										accountGroupBriefs,
										accountGroupBrief ->
											ReflectionTestUtil.<String>invoke(
												accountGroupBrief, "getName",
												new Class<?>[0]),
										String.class),
									",")
							},
							"|");
					}));
		}
	}

	private int _getItemsCount(User user) throws Exception {
		FDSKeywordsFactory fdsKeywordsFactory =
			_fdsKeywordsFactoryRegistry.getFDSKeywordsFactory(_FDS_NAME);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, PermissionCheckerFactoryUtil.create(user))) {

			return _fdsDataProvider.getItemsCount(
				fdsKeywordsFactory.create(_mockHttpServletRequest),
				_mockHttpServletRequest);
		}
	}

	private String _toString(
		AccountEntry accountEntry, String... accountGroupNames) {

		return StringUtil.merge(
			new String[] {
				accountEntry.getExternalReferenceCode(),
				String.valueOf(accountEntry.getAccountEntryId()),
				accountEntry.getName(), accountEntry.getType(),
				StringUtil.merge(accountGroupNames, ",")
			},
			"|");
	}

	private static final String _FDS_NAME =
		CPPortletKeys.CP_DEFINITIONS + "-productAccountsItemSelector";

	@Inject
	private AccountEntryLocalService _accountEntryLocalService;

	@Inject
	private AccountGroupRelLocalService _accountGroupRelLocalService;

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

	private String _keywords;
	private final MockHttpServletRequest _mockHttpServletRequest =
		new MockHttpServletRequest();

	@Inject
	private UserLocalService _userLocalService;

}