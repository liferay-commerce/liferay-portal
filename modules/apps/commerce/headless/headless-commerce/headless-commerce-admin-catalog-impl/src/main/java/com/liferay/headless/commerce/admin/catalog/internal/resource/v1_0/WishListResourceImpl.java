/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.catalog.internal.resource.v1_0;

import com.liferay.account.constants.AccountConstants;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.service.CommerceCurrencyService;
import com.liferay.commerce.product.exception.NoSuchCPInstanceException;
import com.liferay.commerce.product.exception.NoSuchCProductException;
import com.liferay.commerce.product.exception.NoSuchCatalogException;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CPInstance;
import com.liferay.commerce.product.model.CommerceCatalog;
import com.liferay.commerce.product.service.CPDefinitionService;
import com.liferay.commerce.product.service.CPInstanceService;
import com.liferay.commerce.product.service.CommerceCatalogService;
import com.liferay.commerce.product.type.simple.constants.SimpleCPTypeConstants;
import com.liferay.commerce.wish.list.constants.CommerceWishListPortletKeys;
import com.liferay.commerce.wish.list.exception.NoSuchWishListException;
import com.liferay.commerce.wish.list.model.CommerceWishList;
import com.liferay.commerce.wish.list.service.CommerceWishListItemService;
import com.liferay.commerce.wish.list.service.CommerceWishListService;
import com.liferay.exportimport.constants.ExportImportConstants;
import com.liferay.exportimport.vulcan.batch.engine.ExportImportVulcanBatchEngineTaskItemDelegate;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.WishList;
import com.liferay.headless.commerce.admin.catalog.dto.v1_0.WishListItem;
import com.liferay.headless.commerce.admin.catalog.internal.odata.entity.v1_0.WishListEntityModel;
import com.liferay.headless.commerce.admin.catalog.internal.util.v1_0.ProductUtil;
import com.liferay.headless.commerce.admin.catalog.resource.v1_0.WishListResource;
import com.liferay.headless.commerce.core.util.CommerceCurrencyUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.NoSuchGroupException;
import com.liferay.portal.kernel.lazy.referencing.LazyReferencingThreadLocal;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.search.BooleanClauseOccur;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.search.filter.BooleanFilter;
import com.liferay.portal.kernel.search.filter.Filter;
import com.liferay.portal.kernel.search.filter.TermsFilter;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.GroupService;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.odata.entity.EntityModel;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;
import com.liferay.portal.vulcan.dto.converter.DefaultDTOConverterContext;
import com.liferay.portal.vulcan.pagination.Page;
import com.liferay.portal.vulcan.pagination.Pagination;
import com.liferay.portal.vulcan.util.SearchUtil;

import jakarta.ws.rs.core.MultivaluedMap;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ServiceScope;

/**
 * @author Matyas Wollner
 */
@Component(
	properties = "OSGI-INF/liferay/rest/v1_0/wish-list.properties",
	property = "export.import.vulcan.batch.engine.task.item.delegate=true",
	scope = ServiceScope.PROTOTYPE, service = WishListResource.class
)
public class WishListResourceImpl
	extends BaseWishListResourceImpl
	implements ExportImportVulcanBatchEngineTaskItemDelegate<WishList> {

	@Override
	public void deleteWishList(Long id) throws Exception {
		_commerceWishListService.deleteCommerceWishList(id);
	}

	@Override
	public void deleteWishListByExternalReferenceCode(
			String externalReferenceCode)
		throws Exception {

		CommerceWishList commerceWishList = _getCommerceWishList(
			externalReferenceCode);

		_commerceWishListService.deleteCommerceWishList(
			commerceWishList.getCommerceWishListId());
	}

	@Override
	public EntityModel getEntityModel(MultivaluedMap multivaluedMap)
		throws Exception {

		return _entityModel;
	}

	@Override
	public ExportImportDescriptor<CommerceWishList>
		getExportImportDescriptor() {

		return new ExportImportDescriptor<>() {

			@Override
			public Function<CommerceWishList, Boolean>
				getApplicableModelFunction() {

				return commerceWishList -> !_isGuestUser(
					commerceWishList.getUserId());
			}

			@Override
			public String getKey() {
				return WishListResourceImpl.class.getName();
			}

			@Override
			public String getLabelLanguageKey() {
				return "wish-lists";
			}

			@Override
			public Class<CommerceWishList> getModelClass() {
				return CommerceWishList.class;
			}

			@Override
			public List<String> getNestedFields() {
				return List.of("creator");
			}

			@Override
			public String getPortletId() {
				return CommerceWishListPortletKeys.MY_COMMERCE_WISH_LISTS;
			}

			@Override
			public Scope getScope() {
				return Scope.COMPANY;
			}

			@Override
			public String getSectionKey() {
				return ExportImportConstants.SECTION_KEY_STORE_MANAGEMENT;
			}

		};
	}

	@Override
	public WishList getWishList(Long id) throws Exception {
		return _toWishList(GetterUtil.getLong(id));
	}

	@Override
	public WishList getWishListByExternalReferenceCode(
			String externalReferenceCode)
		throws Exception {

		CommerceWishList commerceWishList = _getCommerceWishList(
			externalReferenceCode);

		return _toWishList(commerceWishList.getCommerceWishListId());
	}

	@Override
	public Page<WishList> getWishListsPage(
			String search, Filter filter, Pagination pagination, Sort[] sorts)
		throws Exception {

		return SearchUtil.search(
			Collections.emptyMap(),
			booleanQuery -> {
				BooleanFilter booleanFilter =
					booleanQuery.getPreBooleanFilter();

				TermsFilter termsFilter = new TermsFilter(Field.USER_ID);

				termsFilter.addValues(
					String.valueOf(
						_userLocalService.getGuestUserId(
							contextCompany.getCompanyId())),
					"0");

				booleanFilter.add(termsFilter, BooleanClauseOccur.MUST_NOT);

				PermissionChecker permissionChecker =
					PermissionThreadLocal.getPermissionChecker();

				if (!permissionChecker.isCompanyAdmin(
						contextCompany.getCompanyId())) {

					booleanFilter.addRequiredTerm(
						Field.USER_ID, contextUser.getUserId());
				}
			},
			filter, CommerceWishList.class.getName(), search, pagination,
			queryConfig -> queryConfig.setSelectedFieldNames(
				Field.ENTRY_CLASS_PK),
			searchContext -> searchContext.setCompanyId(
				contextCompany.getCompanyId()),
			sorts,
			document -> _toWishList(
				GetterUtil.getLong(document.get(Field.ENTRY_CLASS_PK))));
	}

	@Override
	public WishList postWishList(WishList wishList) throws Exception {
		CommerceWishList commerceWishList = _addOrUpdateCommerceWishList(
			wishList.getExternalReferenceCode(), wishList);

		return _toWishList(commerceWishList.getCommerceWishListId());
	}

	@Override
	public WishList putWishListByExternalReferenceCode(
			String externalReferenceCode, WishList wishList)
		throws Exception {

		CommerceWishList commerceWishList = _addOrUpdateCommerceWishList(
			externalReferenceCode, wishList);

		return _toWishList(commerceWishList.getCommerceWishListId());
	}

	private CommerceWishList _addOrUpdateCommerceWishList(
			String externalReferenceCode, WishList wishList)
		throws Exception {

		CommerceWishList commerceWishList = null;

		if (Validator.isNotNull(externalReferenceCode)) {
			commerceWishList =
				_commerceWishListService.
					fetchCommerceWishListByExternalReferenceCode(
						externalReferenceCode, contextCompany.getCompanyId());
		}

		if (commerceWishList == null) {
			commerceWishList = _commerceWishListService.addCommerceWishList(
				externalReferenceCode, _getSiteGroupId(wishList),
				wishList.getName(),
				GetterUtil.getBoolean(wishList.getDefaultWishList()));
		}
		else {
			commerceWishList = _commerceWishListService.updateCommerceWishList(
				commerceWishList.getCommerceWishListId(),
				GetterUtil.getString(
					wishList.getName(), commerceWishList.getName()),
				GetterUtil.getBoolean(
					wishList.getDefaultWishList(),
					commerceWishList.isDefaultWishList()));
		}

		WishListItem[] wishListItems = wishList.getWishListItems();

		if (wishListItems == null) {
			return commerceWishList;
		}

		for (WishListItem wishListItem : wishListItems) {
			CPInstance cpInstance = _getCPInstance(wishListItem);

			if (cpInstance == null) {
				CPDefinition cpDefinition = _getCPDefinition(wishListItem);

				_commerceWishListItemService.addOrUpdateCommerceWishListItem(
					AccountConstants.ACCOUNT_ENTRY_ID_DEFAULT,
					commerceWishList.getCommerceWishListId(), StringPool.BLANK,
					cpDefinition.getCProductId(), wishListItem.getJson());

				continue;
			}

			CPDefinition cpDefinition = cpInstance.getCPDefinition();

			_commerceWishListItemService.addOrUpdateCommerceWishListItem(
				AccountConstants.ACCOUNT_ENTRY_ID_DEFAULT,
				commerceWishList.getCommerceWishListId(),
				cpInstance.getCPInstanceUuid(), cpDefinition.getCProductId(),
				wishListItem.getJson());
		}

		return commerceWishList;
	}

	private CPDefinition _getCPDefinition(WishListItem wishListItem)
		throws Exception {

		String productExternalReferenceCode =
			wishListItem.getProductExternalReferenceCode();

		if (Validator.isNotNull(productExternalReferenceCode)) {
			CPDefinition cpDefinition =
				ProductUtil.fetchCPDefinitionByCProductExternalReferenceCode(
					productExternalReferenceCode, contextCompany.getCompanyId(),
					_cpDefinitionService);

			if (cpDefinition != null) {
				return cpDefinition;
			}

			if (!LazyReferencingThreadLocal.isEnabled()) {
				throw new NoSuchCProductException();
			}

			CommerceCatalog commerceCatalog = _getCommerceCatalog(wishListItem);

			return _cpDefinitionService.getOrAddEmptyCPDefinition(
				productExternalReferenceCode, commerceCatalog.getGroupId(),
				null,
				GetterUtil.getString(
					wishListItem.getProductType(), SimpleCPTypeConstants.NAME));
		}

		long productId = GetterUtil.getLong(wishListItem.getProductId());

		CPDefinition cpDefinition =
			_cpDefinitionService.fetchCPDefinitionByCProductId(
				productId, false);

		if ((cpDefinition == null) ||
			(cpDefinition.getCompanyId() != contextCompany.getCompanyId())) {

			throw new NoSuchCProductException();
		}

		return cpDefinition;
	}

	private CPInstance _getCPInstance(WishListItem wishListItem)
		throws Exception {

		String skuExternalReferenceCode =
			wishListItem.getSkuExternalReferenceCode();

		if (Validator.isNotNull(skuExternalReferenceCode)) {
			CPInstance cpInstance =
				_cpInstanceService.fetchCPInstanceByExternalReferenceCode(
					skuExternalReferenceCode, contextCompany.getCompanyId());

			if (cpInstance != null) {
				return cpInstance;
			}

			if (!LazyReferencingThreadLocal.isEnabled()) {
				throw new NoSuchCPInstanceException();
			}

			CPDefinition cpDefinition = _getCPDefinition(wishListItem);

			return _cpInstanceService.getOrAddEmptyCPInstance(
				skuExternalReferenceCode, cpDefinition.getCPDefinitionId(),
				cpDefinition.getGroupId());
		}

		long skuId = GetterUtil.getLong(wishListItem.getSkuId());

		if (skuId <= 0) {
			return null;
		}

		CPInstance cpInstance = _cpInstanceService.fetchCPInstance(skuId);

		if ((cpInstance == null) ||
			(cpInstance.getCompanyId() != contextCompany.getCompanyId())) {

			throw new NoSuchCPInstanceException();
		}

		return cpInstance;
	}

	private CommerceCatalog _getCommerceCatalog(WishListItem wishListItem)
		throws Exception {

		String catalogExternalReferenceCode =
			wishListItem.getCatalogExternalReferenceCode();

		CommerceCatalog commerceCatalog =
			_commerceCatalogService.fetchCommerceCatalogByExternalReferenceCode(
				catalogExternalReferenceCode, contextCompany.getCompanyId());

		if (commerceCatalog != null) {
			return commerceCatalog;
		}

		if (Validator.isNull(catalogExternalReferenceCode)) {
			throw new NoSuchCatalogException();
		}

		CommerceCurrency commerceCurrency =
			CommerceCurrencyUtil.fetchCommerceCurrency(
				contextCompany.getCompanyId(),
				wishListItem.getCatalogCurrencyCode(),
				wishListItem.getCatalogCurrencyExternalReferenceCode(), 0);

		if (commerceCurrency == null) {
			commerceCurrency =
				_commerceCurrencyService.getOrAddEmptyCommerceCurrency(
					wishListItem.getCatalogCurrencyExternalReferenceCode(),
					wishListItem.getCatalogCurrencyCode());
		}

		return _commerceCatalogService.getOrAddEmptyCommerceCatalog(
			catalogExternalReferenceCode, null, commerceCurrency.getCode());
	}

	private CommerceWishList _getCommerceWishList(String externalReferenceCode)
		throws Exception {

		CommerceWishList commerceWishList =
			_commerceWishListService.
				fetchCommerceWishListByExternalReferenceCode(
					externalReferenceCode, contextCompany.getCompanyId());

		if (commerceWishList == null) {
			throw new NoSuchWishListException();
		}

		return commerceWishList;
	}

	private long _getSiteGroupId(WishList wishList) throws Exception {
		String siteExternalReferenceCode =
			wishList.getSiteExternalReferenceCode();

		if (Validator.isNotNull(siteExternalReferenceCode)) {
			Group group = _groupService.getGroupByExternalReferenceCode(
				siteExternalReferenceCode, contextCompany.getCompanyId());

			return group.getGroupId();
		}

		long siteId = GetterUtil.getLong(wishList.getSiteId());

		Group group = _groupService.getGroup(siteId);

		if (group.getCompanyId() != contextCompany.getCompanyId()) {
			throw new NoSuchGroupException();
		}

		return group.getGroupId();
	}

	private boolean _isGuestUser(long userId) {
		User user = _userLocalService.fetchUser(userId);

		if ((user == null) || user.isGuestUser()) {
			return true;
		}

		return false;
	}

	private WishList _toWishList(long commerceWishListId) throws Exception {
		return _wishListDTOConverter.toDTO(
			new DefaultDTOConverterContext(
				commerceWishListId,
				contextAcceptLanguage.getPreferredLocale()));
	}

	private static final EntityModel _entityModel = new WishListEntityModel();

	@Reference
	private CommerceCatalogService _commerceCatalogService;

	@Reference
	private CommerceCurrencyService _commerceCurrencyService;

	@Reference
	private CommerceWishListItemService _commerceWishListItemService;

	@Reference
	private CommerceWishListService _commerceWishListService;

	@Reference
	private CPDefinitionService _cpDefinitionService;

	@Reference
	private CPInstanceService _cpInstanceService;

	@Reference
	private GroupService _groupService;

	@Reference
	private UserLocalService _userLocalService;

	@Reference(
		target = "(component.name=com.liferay.headless.commerce.admin.catalog.internal.dto.v1_0.converter.WishListDTOConverter)"
	)
	private DTOConverter<CommerceWishList, WishList> _wishListDTOConverter;

}