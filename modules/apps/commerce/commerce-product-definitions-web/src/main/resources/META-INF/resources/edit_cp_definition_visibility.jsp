<%--
/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */
--%>

<%@ include file="/init.jsp" %>

<%
CPDefinitionsDisplayContext cpDefinitionsDisplayContext = (CPDefinitionsDisplayContext)request.getAttribute(WebKeys.PORTLET_DISPLAY_CONTEXT);

CPDefinition cpDefinition = cpDefinitionsDisplayContext.getCPDefinition();

long cpDefinitionId = cpDefinitionsDisplayContext.getCPDefinitionId();

Map<String, String> contextParams = HashMapBuilder.<String, String>put(
	"cpDefinitionId", String.valueOf(cpDefinitionId)
).build();
%>

<portlet:actionURL name="/cp_definitions/edit_cp_definition" var="editProductDefinitionActionURL" />

<aui:form action="<%= editProductDefinitionActionURL %>" cssClass="pt-4" method="post" name="fm">
	<aui:input name="<%= Constants.CMD %>" type="hidden" value="updateVisibility" />
	<aui:input name="redirect" type="hidden" value="<%= currentURL %>" />
	<aui:input name="cpDefinitionId" type="hidden" value="<%= String.valueOf(cpDefinitionId) %>" />
	<aui:input name="commerceAccountGroupIds" type="hidden" value="" />
	<aui:input name="commerceChannelIds" type="hidden" value="" />
	<aui:input name="workflowAction" type="hidden" value="<%= WorkflowConstants.ACTION_SAVE_DRAFT %>" />

	<c:if test="<%= cpDefinitionsDisplayContext.hasManageCommerceProductChannelVisibility() %>">
		<commerce-ui:panel
			bodyClasses="p-0"
			collapsed="<%= !cpDefinition.isChannelFilterEnabled() %>"
			collapseLabel='<%= LanguageUtil.get(request, "filter") %>'
			collapseSwitchName='<%= liferayPortletResponse.getNamespace() + "channelFilterEnabled" %>'
			title='<%= LanguageUtil.get(request, "channels") %>'
		>
			<frontend-data-set:classic-display
				contextParams="<%= contextParams %>"
				creationMenu="<%= cpDefinitionsDisplayContext.getChannelsCreationMenu() %>"
				dataProviderKey="<%= CommerceProductFDSNames.PRODUCT_CHANNELS %>"
				formName="fm"
				id="<%= CommerceProductFDSNames.PRODUCT_CHANNELS %>"
			/>
		</commerce-ui:panel>
	</c:if>

	<c:choose>
		<c:when test="<%= cpDefinitionsDisplayContext.isVisibilityFeatureFlagEnabled() %>">

			<%
			boolean updatePermission = cpDefinitionsDisplayContext.hasUpdatePermission();
			%>

			<commerce-ui:panel
				bodyClasses="p-0"
				collapsed="<%= !cpDefinition.isAccountGroupFilterEnabled() %>"
				collapseLabel='<%= LanguageUtil.get(request, "filter") %>'
				collapseSwitchName='<%= liferayPortletResponse.getNamespace() + "accountGroupFilterEnabled" %>'
				elementClasses="overflow-hidden"
				helpMessage='<%= LanguageUtil.get(request, "visible-to-accounts-in-any-of-these-account-groups-or-to-any-of-the-specific-accounts-listed") %>'
				title='<%= LanguageUtil.get(request, "account-groups") %>'
			>
				<clay:tabs
					tabsItems="<%= cpDefinitionsDisplayContext.getAccountGroupsTabsItems() %>"
				>
					<clay:tabs-panel>
						<frontend-data-set:classic-display
							contextParams="<%= contextParams %>"
							creationMenu="<%= cpDefinitionsDisplayContext.getAccountGroupsCreationMenu() %>"
							dataProviderKey="<%= CommerceProductFDSNames.PRODUCT_ACCOUNT_GROUPS %>"
							formName="fm"
							id="<%= CommerceProductFDSNames.PRODUCT_ACCOUNT_GROUPS %>"
						/>
					</clay:tabs-panel>

					<clay:tabs-panel>
						<frontend-data-set:classic-display
							contextParams="<%= contextParams %>"
							creationMenu="<%= cpDefinitionsDisplayContext.getAccountsCreationMenu() %>"
							dataProviderKey="<%= CommerceProductFDSNames.PRODUCT_ACCOUNTS %>"
							formName="fm"
							id="<%= CommerceProductFDSNames.PRODUCT_ACCOUNTS %>"
						/>
					</clay:tabs-panel>
				</clay:tabs>
			</commerce-ui:panel>

			<commerce-ui:panel
				bodyClasses="p-0"
				collapsed="<%= !cpDefinition.isRoleFilterEnabled() %>"
				collapseLabel='<%= updatePermission ? LanguageUtil.get(request, "filter") : null %>'
				collapseSwitchName='<%= updatePermission ? liferayPortletResponse.getNamespace() + "roleFilterEnabled" : null %>'
				elementClasses="overflow-hidden"
				helpMessage='<%= LanguageUtil.get(request, "visible-to-users-with-any-of-these-roles-or-account-roles.-applies-on-top-of-channels-and-account-groups") %>'
				title='<%= LanguageUtil.get(request, "roles") %>'
				titleLabel='<%= LanguageUtil.get(request, "new") %>'
			>
				<clay:tabs
					tabsItems="<%= cpDefinitionsDisplayContext.getRolesTabsItems() %>"
				>
					<clay:tabs-panel>
						<frontend-data-set:classic-display
							contextParams='<%=
								HashMapBuilder.<String, String>putAll(
									contextParams
								).put(
									"roleType", "account"
								).build()
							%>'
							creationMenu="<%= cpDefinitionsDisplayContext.getAccountRolesCreationMenu() %>"
							dataProviderKey="<%= CommerceProductFDSNames.PRODUCT_ACCOUNT_ROLES %>"
							formName="fm"
							id="<%= CommerceProductFDSNames.PRODUCT_ACCOUNT_ROLES %>"
						/>
					</clay:tabs-panel>

					<clay:tabs-panel>
						<frontend-data-set:classic-display
							contextParams="<%= contextParams %>"
							creationMenu="<%= cpDefinitionsDisplayContext.getRegularRolesCreationMenu() %>"
							dataProviderKey="<%= CommerceProductFDSNames.PRODUCT_REGULAR_ROLES %>"
							formName="fm"
							id="<%= CommerceProductFDSNames.PRODUCT_REGULAR_ROLES %>"
						/>
					</clay:tabs-panel>
				</clay:tabs>
			</commerce-ui:panel>
		</c:when>
		<c:otherwise>
			<commerce-ui:panel
				bodyClasses="p-0"
				collapsed="<%= !cpDefinition.isAccountGroupFilterEnabled() %>"
				collapseLabel='<%= LanguageUtil.get(request, "filter") %>'
				collapseSwitchName='<%= liferayPortletResponse.getNamespace() + "accountGroupFilterEnabled" %>'
				title='<%= LanguageUtil.get(request, "account-groups") %>'
			>
				<frontend-data-set:classic-display
					contextParams="<%= contextParams %>"
					creationMenu="<%= cpDefinitionsDisplayContext.getAccountGroupsCreationMenu() %>"
					dataProviderKey="<%= CommerceProductFDSNames.PRODUCT_ACCOUNT_GROUPS %>"
					formName="fm"
					id="<%= CommerceProductFDSNames.PRODUCT_ACCOUNT_GROUPS %>"
				/>
			</commerce-ui:panel>
		</c:otherwise>
	</c:choose>
</aui:form>

<liferay-frontend:component
	context='<%=
		HashMapBuilder.<String, Object>put(
			"accountGroupDataSetId", CommerceProductFDSNames.PRODUCT_ACCOUNT_GROUPS
		).put(
			"accountGroupIds", cpDefinitionsDisplayContext.getAccountGroupIds()
		).put(
			"channelDataSetId", CommerceProductFDSNames.PRODUCT_CHANNELS
		).put(
			"commerceChannelIds", cpDefinitionsDisplayContext.getCommerceChannelIds()
		).put(
			"cpDefinitionId", cpDefinitionId
		).put(
			"productAccountDataSetId", CommerceProductFDSNames.PRODUCT_ACCOUNTS
		).put(
			"productAccountRoleDataSetId", CommerceProductFDSNames.PRODUCT_ACCOUNT_ROLES
		).put(
			"productAccountsItemSelectorDataProviderKey", CommerceProductFDSNames.PRODUCT_ACCOUNTS_ITEM_SELECTOR
		).put(
			"productId", cpDefinition.getCProductId()
		).put(
			"productRegularRoleDataSetId", CommerceProductFDSNames.PRODUCT_REGULAR_ROLES
		).put(
			"productRolesItemSelectorDataProviderKey", CommerceProductFDSNames.PRODUCT_ROLES_ITEM_SELECTOR
		).put(
			"visibilityFeatureFlagEnabled", cpDefinitionsDisplayContext.isVisibilityFeatureFlagEnabled()
		).build()
	%>'
	module="{editCpDefinitionVisibility} from commerce-product-definitions-web"
/>