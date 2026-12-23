/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.client.dto.v1_0;

import com.liferay.headless.commerce.admin.channel.client.function.UnsafeSupplier;
import com.liferay.headless.commerce.admin.channel.client.serdes.v1_0.ShippingFixedOptionSerDes;

import jakarta.annotation.Generated;

import java.io.Serializable;

import java.util.Map;
import java.util.Objects;

/**
 * @author Andrea Sbarra
 * @generated
 */
@Generated("")
public class ShippingFixedOption implements Cloneable, Serializable {

	public static ShippingFixedOption toDTO(String json) {
		return ShippingFixedOptionSerDes.toDTO(json);
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public void setAmount(
		UnsafeSupplier<Double, Exception> amountUnsafeSupplier) {

		try {
			amount = amountUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected Double amount;

	public Map<String, String> getDescription() {
		return description;
	}

	public void setDescription(Map<String, String> description) {
		this.description = description;
	}

	public void setDescription(
		UnsafeSupplier<Map<String, String>, Exception>
			descriptionUnsafeSupplier) {

		try {
			description = descriptionUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected Map<String, String> description;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setId(UnsafeSupplier<Long, Exception> idUnsafeSupplier) {
		try {
			id = idUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected Long id;

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public void setKey(UnsafeSupplier<String, Exception> keyUnsafeSupplier) {
		try {
			key = keyUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected String key;

	public Map<String, String> getName() {
		return name;
	}

	public void setName(Map<String, String> name) {
		this.name = name;
	}

	public void setName(
		UnsafeSupplier<Map<String, String>, Exception> nameUnsafeSupplier) {

		try {
			name = nameUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected Map<String, String> name;

	public Double getPriority() {
		return priority;
	}

	public void setPriority(Double priority) {
		this.priority = priority;
	}

	public void setPriority(
		UnsafeSupplier<Double, Exception> priorityUnsafeSupplier) {

		try {
			priority = priorityUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected Double priority;

	public ShippingFixedOptionOrderType[] getShippingFixedOptionOrderTypes() {
		return shippingFixedOptionOrderTypes;
	}

	public void setShippingFixedOptionOrderTypes(
		ShippingFixedOptionOrderType[] shippingFixedOptionOrderTypes) {

		this.shippingFixedOptionOrderTypes = shippingFixedOptionOrderTypes;
	}

	public void setShippingFixedOptionOrderTypes(
		UnsafeSupplier<ShippingFixedOptionOrderType[], Exception>
			shippingFixedOptionOrderTypesUnsafeSupplier) {

		try {
			shippingFixedOptionOrderTypes =
				shippingFixedOptionOrderTypesUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected ShippingFixedOptionOrderType[] shippingFixedOptionOrderTypes;

	public ShippingFixedOptionRel[] getShippingFixedOptionRels() {
		return shippingFixedOptionRels;
	}

	public void setShippingFixedOptionRels(
		ShippingFixedOptionRel[] shippingFixedOptionRels) {

		this.shippingFixedOptionRels = shippingFixedOptionRels;
	}

	public void setShippingFixedOptionRels(
		UnsafeSupplier<ShippingFixedOptionRel[], Exception>
			shippingFixedOptionRelsUnsafeSupplier) {

		try {
			shippingFixedOptionRels =
				shippingFixedOptionRelsUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected ShippingFixedOptionRel[] shippingFixedOptionRels;

	public ShippingFixedOptionTerm[] getShippingFixedOptionTerms() {
		return shippingFixedOptionTerms;
	}

	public void setShippingFixedOptionTerms(
		ShippingFixedOptionTerm[] shippingFixedOptionTerms) {

		this.shippingFixedOptionTerms = shippingFixedOptionTerms;
	}

	public void setShippingFixedOptionTerms(
		UnsafeSupplier<ShippingFixedOptionTerm[], Exception>
			shippingFixedOptionTermsUnsafeSupplier) {

		try {
			shippingFixedOptionTerms =
				shippingFixedOptionTermsUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected ShippingFixedOptionTerm[] shippingFixedOptionTerms;

	public String getShippingMethodExternalReferenceCode() {
		return shippingMethodExternalReferenceCode;
	}

	public void setShippingMethodExternalReferenceCode(
		String shippingMethodExternalReferenceCode) {

		this.shippingMethodExternalReferenceCode =
			shippingMethodExternalReferenceCode;
	}

	public void setShippingMethodExternalReferenceCode(
		UnsafeSupplier<String, Exception>
			shippingMethodExternalReferenceCodeUnsafeSupplier) {

		try {
			shippingMethodExternalReferenceCode =
				shippingMethodExternalReferenceCodeUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected String shippingMethodExternalReferenceCode;

	public Long getShippingMethodId() {
		return shippingMethodId;
	}

	public void setShippingMethodId(Long shippingMethodId) {
		this.shippingMethodId = shippingMethodId;
	}

	public void setShippingMethodId(
		UnsafeSupplier<Long, Exception> shippingMethodIdUnsafeSupplier) {

		try {
			shippingMethodId = shippingMethodIdUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected Long shippingMethodId;

	@Override
	public ShippingFixedOption clone() throws CloneNotSupportedException {
		return (ShippingFixedOption)super.clone();
	}

	@Override
	public boolean equals(Object object) {
		if (this == object) {
			return true;
		}

		if (!(object instanceof ShippingFixedOption)) {
			return false;
		}

		ShippingFixedOption shippingFixedOption = (ShippingFixedOption)object;

		return Objects.equals(toString(), shippingFixedOption.toString());
	}

	@Override
	public int hashCode() {
		String string = toString();

		return string.hashCode();
	}

	public String toString() {
		return ShippingFixedOptionSerDes.toJSON(this);
	}

}
// LIFERAY-REST-BUILDER-HASH:71509541