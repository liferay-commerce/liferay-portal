/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.client.dto.v1_0;

import com.liferay.headless.commerce.admin.channel.client.function.UnsafeSupplier;
import com.liferay.headless.commerce.admin.channel.client.serdes.v1_0.PaymentMethodGroupRelSerDes;

import jakarta.annotation.Generated;

import java.io.Serializable;

import java.util.Map;
import java.util.Objects;

/**
 * @author Andrea Sbarra
 * @generated
 */
@Generated("")
public class PaymentMethodGroupRel implements Cloneable, Serializable {

	public static PaymentMethodGroupRel toDTO(String json) {
		return PaymentMethodGroupRelSerDes.toDTO(json);
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public void setActive(
		UnsafeSupplier<Boolean, Exception> activeUnsafeSupplier) {

		try {
			active = activeUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected Boolean active;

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

	public String getPaymentIntegrationKey() {
		return paymentIntegrationKey;
	}

	public void setPaymentIntegrationKey(String paymentIntegrationKey) {
		this.paymentIntegrationKey = paymentIntegrationKey;
	}

	public void setPaymentIntegrationKey(
		UnsafeSupplier<String, Exception> paymentIntegrationKeyUnsafeSupplier) {

		try {
			paymentIntegrationKey = paymentIntegrationKeyUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected String paymentIntegrationKey;

	public PaymentMethodGroupRelOrderType[]
		getPaymentMethodGroupRelOrderTypes() {

		return paymentMethodGroupRelOrderTypes;
	}

	public void setPaymentMethodGroupRelOrderTypes(
		PaymentMethodGroupRelOrderType[] paymentMethodGroupRelOrderTypes) {

		this.paymentMethodGroupRelOrderTypes = paymentMethodGroupRelOrderTypes;
	}

	public void setPaymentMethodGroupRelOrderTypes(
		UnsafeSupplier<PaymentMethodGroupRelOrderType[], Exception>
			paymentMethodGroupRelOrderTypesUnsafeSupplier) {

		try {
			paymentMethodGroupRelOrderTypes =
				paymentMethodGroupRelOrderTypesUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected PaymentMethodGroupRelOrderType[] paymentMethodGroupRelOrderTypes;

	public PaymentMethodGroupRelTerm[] getPaymentMethodGroupRelTerms() {
		return paymentMethodGroupRelTerms;
	}

	public void setPaymentMethodGroupRelTerms(
		PaymentMethodGroupRelTerm[] paymentMethodGroupRelTerms) {

		this.paymentMethodGroupRelTerms = paymentMethodGroupRelTerms;
	}

	public void setPaymentMethodGroupRelTerms(
		UnsafeSupplier<PaymentMethodGroupRelTerm[], Exception>
			paymentMethodGroupRelTermsUnsafeSupplier) {

		try {
			paymentMethodGroupRelTerms =
				paymentMethodGroupRelTermsUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected PaymentMethodGroupRelTerm[] paymentMethodGroupRelTerms;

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

	public Map<String, String> getTypeSettings() {
		return typeSettings;
	}

	public void setTypeSettings(Map<String, String> typeSettings) {
		this.typeSettings = typeSettings;
	}

	public void setTypeSettings(
		UnsafeSupplier<Map<String, String>, Exception>
			typeSettingsUnsafeSupplier) {

		try {
			typeSettings = typeSettingsUnsafeSupplier.get();
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected Map<String, String> typeSettings;

	@Override
	public PaymentMethodGroupRel clone() throws CloneNotSupportedException {
		return (PaymentMethodGroupRel)super.clone();
	}

	@Override
	public boolean equals(Object object) {
		if (this == object) {
			return true;
		}

		if (!(object instanceof PaymentMethodGroupRel)) {
			return false;
		}

		PaymentMethodGroupRel paymentMethodGroupRel =
			(PaymentMethodGroupRel)object;

		return Objects.equals(toString(), paymentMethodGroupRel.toString());
	}

	@Override
	public int hashCode() {
		String string = toString();

		return string.hashCode();
	}

	public String toString() {
		return PaymentMethodGroupRelSerDes.toJSON(this);
	}

}
// LIFERAY-REST-BUILDER-HASH:-1570026025