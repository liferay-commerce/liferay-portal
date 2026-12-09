<#if entries?has_content>
	<#list entries as curCPCatalogEntry>
		<p>Product Details ${curCPCatalogEntry.getName()}</p>
	</#list>
</#if>