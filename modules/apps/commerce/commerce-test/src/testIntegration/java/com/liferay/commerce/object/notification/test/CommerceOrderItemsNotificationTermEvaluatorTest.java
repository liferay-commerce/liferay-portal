/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.object.notification.test;

import com.liferay.account.model.AccountEntry;
import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.account.test.util.CommerceAccountTestUtil;
import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.service.CommerceCurrencyLocalServiceUtil;
import com.liferay.commerce.currency.test.util.CommerceCurrencyTestUtil;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.model.CommerceOrderItem;
import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.constants.CPMeasurementUnitConstants;
import com.liferay.commerce.product.model.CPDefinitionOptionValueRel;
import com.liferay.commerce.product.model.CPInstance;
import com.liferay.commerce.product.model.CPMeasurementUnit;
import com.liferay.commerce.product.model.CPOption;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.service.CPMeasurementUnitLocalService;
import com.liferay.commerce.product.test.util.CPTestUtil;
import com.liferay.commerce.service.CommerceOrderItemLocalService;
import com.liferay.commerce.test.util.CommerceTestUtil;
import com.liferay.notification.context.NotificationContextBuilder;
import com.liferay.notification.term.evaluator.NotificationTermEvaluatorTracker;
import com.liferay.notification.type.util.NotificationTypeUtil;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.CompanyLocalServiceUtil;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.Sync;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.HtmlUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.math.BigDecimal;

import java.util.Map;

import org.frutilla.FrutillaRule;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Danny Situ
 */
@RunWith(Arquillian.class)
@Sync
public class CommerceOrderItemsNotificationTermEvaluatorTest {

	@ClassRule
	@Rule
	public static AggregateTestRule aggregateTestRule = new AggregateTestRule(
		new LiferayIntegrationTestRule(),
		PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		Group group = GroupTestUtil.addGroup();

		_company = CompanyLocalServiceUtil.getCompany(group.getCompanyId());

		_commerceCurrency = CommerceCurrencyTestUtil.addCommerceCurrency(
			group.getCompanyId());

		_commerceChannel = CommerceTestUtil.addCommerceChannel(
			group.getGroupId(), _commerceCurrency.getCode());

		_user = UserTestUtil.addUser(_company);

		_serviceContext = ServiceContextTestUtil.getServiceContext(
			group.getGroupId());

		_accountEntry = CommerceAccountTestUtil.addBusinessAccountEntry(
			_user.getUserId(), RandomTestUtil.randomString(),
			RandomTestUtil.randomString() + "@liferay.com",
			RandomTestUtil.randomString(), new long[] {_user.getUserId()},
			new long[0], _serviceContext);
	}

	@Test
	public void testCommerceOrderItemsNotificationTermEvaluator()
		throws Exception {

		frutillaRule.scenario(
			"Order notifications can provide a list of order items"
		).given(
			"A notification template has the [%COMMERCEORDER_ORDER_ITEMS%] term"
		).and(
			"The template is linked to an CommerceOrder object action"
		).when(
			"The term [%COMMERCEORDER_ORDER_ITEMS%] is used"
		).then(
			"A list of commerce order items is returned"
		);

		String symbol = "<b>" + RandomTestUtil.randomString() + "</b>";

		_commerceCurrency.setFormatPattern(
			"'" + symbol + "' ###,##0.00", _user.getLocale());

		_commerceCurrency =
			CommerceCurrencyLocalServiceUtil.updateCommerceCurrency(
				_commerceCurrency);

		CommerceOrder commerceOrder = CommerceTestUtil.addB2BCommerceOrder(
			_commerceChannel.getSiteGroupId(), _user.getUserId(),
			_accountEntry.getAccountEntryId(),
			_commerceCurrency.getCommerceCurrencyId());

		CPInstance cpInstance = CPTestUtil.addCPInstance(
			_commerceChannel.getSiteGroupId());

		CommerceTestUtil.updateBackOrderCPDefinitionInventory(
			cpInstance.getCPDefinition());

		CommerceOrderItem commerceOrderItem =
			CommerceTestUtil.addCommerceOrderItem(
				commerceOrder.getCommerceOrderId(),
				cpInstance.getCPInstanceId(), BigDecimal.TEN);

		commerceOrderItem.setName(
			CommerceTestUtil.getMarkup(), _user.getLocale());
		commerceOrderItem.setSku(CommerceTestUtil.getMarkup());
		commerceOrderItem.setUnitOfMeasureKey(CommerceTestUtil.getMarkup());

		CPMeasurementUnit cpMeasurementUnit =
			_cpMeasurementUnitLocalService.addCPMeasurementUnit(
				null,
				HashMapBuilder.put(
					_user.getLocale(), CommerceTestUtil.getMarkup()
				).build(),
				RandomTestUtil.randomString(), 1, false, 1,
				CPMeasurementUnitConstants.TYPE_UNIT, _serviceContext);

		commerceOrderItem.setCPMeasurementUnitId(
			cpMeasurementUnit.getCPMeasurementUnitId());

		CPOption cpOption = CPTestUtil.addCPOption(
			_commerceChannel.getSiteGroupId(), false);

		CPTestUtil.addCPDefinitionOptionRel(
			_commerceChannel.getSiteGroupId(), cpInstance.getCPDefinitionId(),
			cpOption.getCPOptionId());

		CPDefinitionOptionValueRel cpDefinitionOptionValueRel =
			CPTestUtil.addCPDefinitionOptionValueRel(
				cpInstance.getCPDefinitionId(), cpOption.getCPOptionId(),
				RandomTestUtil.randomString(), CommerceTestUtil.getMarkup(),
				CPConstants.PRODUCT_OPTION_PRICE_TYPE_STATIC,
				cpOption.isRequired(), cpOption.isSkuContributor(),
				_serviceContext);

		commerceOrderItem.setJson(
			JSONUtil.put(
				JSONUtil.put(
					"key", cpOption.getKey()
				).put(
					"value",
					JSONUtil.putAll(cpDefinitionOptionValueRel.getKey())
				)
			).toString());

		commerceOrderItem =
			_commerceOrderItemLocalService.updateCommerceOrderItem(
				commerceOrderItem);

		String cdnURL = CPTestUtil.getCDNURLWithDoubleQuote();

		CPTestUtil.addCDNCPAttachmentFileEntry(
			cdnURL, cpInstance.getCPDefinitionId(), cpInstance.getGroupId(),
			_user.getUserId());

		String content = "[%COMMERCEORDER_ORDER_ITEMS%]";

		Map<String, Object> termValues = HashMapBuilder.<String, Object>put(
			"externalReferenceCode", commerceOrder.getExternalReferenceCode()
		).put(
			"groupId", commerceOrder.getGroupId()
		).put(
			"id", commerceOrder.getCommerceOrderId()
		).build();

		content = NotificationTypeUtil.evaluateTerms(
			content,
			new NotificationContextBuilder(
			).className(
				CommerceOrder.class.getName()
			).classPK(
				GetterUtil.getLong(termValues.get("id"))
			).externalReferenceCode(
				GetterUtil.getString(termValues.get("externalReferenceCode"))
			).groupId(
				GetterUtil.getLong(termValues.get("groupId"))
			).termValues(
				termValues
			).build(),
			_notificationTermEvaluatorTracker);

		Assert.assertTrue(
			"Commerce order items table is missing.",
			content.contains("<table>"));
		Assert.assertFalse(content.contains(cdnURL));
		Assert.assertTrue(content.contains(HtmlUtil.escapeAttribute(cdnURL)));

		CommerceTestUtil.assertEscaped(
			content, commerceOrderItem.getName(_user.getLocale()));
		CommerceTestUtil.assertEscaped(content, commerceOrderItem.getSku());
		CommerceTestUtil.assertEscaped(
			content, cpDefinitionOptionValueRel.getName(_user.getLocale()));
		CommerceTestUtil.assertEscaped(
			content, cpMeasurementUnit.getName(_user.getLocale()));
		CommerceTestUtil.assertEscaped(
			content, commerceOrderItem.getUnitOfMeasureKey());
		CommerceTestUtil.assertEscaped(content, symbol);
	}

	@Rule
	public FrutillaRule frutillaRule = new FrutillaRule();

	private AccountEntry _accountEntry;
	private CommerceChannel _commerceChannel;
	private CommerceCurrency _commerceCurrency;

	@Inject
	private CommerceOrderItemLocalService _commerceOrderItemLocalService;

	private Company _company;

	@Inject
	private CPMeasurementUnitLocalService _cpMeasurementUnitLocalService;

	@Inject
	private NotificationTermEvaluatorTracker _notificationTermEvaluatorTracker;

	private ServiceContext _serviceContext;
	private User _user;

}