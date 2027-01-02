/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.channel.dto.v1_0;

import com.fasterxml.jackson.annotation.JsonFilter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import com.liferay.headless.delivery.dto.v1_0.Creator;
import com.liferay.petra.function.UnsafeSupplier;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.vulcan.graphql.annotation.GraphQLField;
import com.liferay.portal.vulcan.graphql.annotation.GraphQLName;
import com.liferay.portal.vulcan.util.ObjectMapperUtil;

import jakarta.annotation.Generated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;

import jakarta.xml.bind.annotation.XmlRootElement;

import java.io.Serializable;

import java.text.DateFormat;
import java.text.SimpleDateFormat;

import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

/**
 * @author Andrea Sbarra
 * @generated
 */
@Generated("")
@GraphQLName(
	description = "Email a channel has queued or sent for a notification template; admin view used to export and import the notification queue by external reference code.",
	value = "NotificationQueueEntry"
)
@io.swagger.v3.oas.annotations.media.Schema(
	description = "Email a channel has queued or sent for a notification template; admin view used to export and import the notification queue by external reference code."
)
@JsonFilter("Liferay.Vulcan")
@XmlRootElement(name = "NotificationQueueEntry")
public class NotificationQueueEntry implements Serializable {

	public static NotificationQueueEntry toDTO(String json) {
		return ObjectMapperUtil.readValue(NotificationQueueEntry.class, json);
	}

	public static NotificationQueueEntry unsafeToDTO(String json) {
		return ObjectMapperUtil.unsafeReadValue(
			NotificationQueueEntry.class, json);
	}

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Blind carbon copy recipients of the email, separated by commas.",
		example = "audit@example.com"
	)
	public String getBcc() {
		if (_bccSupplier != null) {
			bcc = _bccSupplier.get();

			_bccSupplier = null;
		}

		return bcc;
	}

	public void setBcc(String bcc) {
		this.bcc = bcc;

		_bccSupplier = null;
	}

	@JsonIgnore
	public void setBcc(UnsafeSupplier<String, Exception> bccUnsafeSupplier) {
		_bccSupplier = () -> {
			try {
				return bccUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Blind carbon copy recipients of the email, separated by commas."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String bcc;

	@JsonIgnore
	private Supplier<String> _bccSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Body of the email, with the template placeholders already resolved.",
		example = "Your order 41412 has been placed."
	)
	public String getBody() {
		if (_bodySupplier != null) {
			body = _bodySupplier.get();

			_bodySupplier = null;
		}

		return body;
	}

	public void setBody(String body) {
		this.body = body;

		_bodySupplier = null;
	}

	@JsonIgnore
	public void setBody(UnsafeSupplier<String, Exception> bodyUnsafeSupplier) {
		_bodySupplier = () -> {
			try {
				return bodyUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Body of the email, with the template placeholders already resolved."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String body;

	@JsonIgnore
	private Supplier<String> _bodySupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Carbon copy recipients of the email, separated by commas.",
		example = "sales@example.com"
	)
	public String getCc() {
		if (_ccSupplier != null) {
			cc = _ccSupplier.get();

			_ccSupplier = null;
		}

		return cc;
	}

	public void setCc(String cc) {
		this.cc = cc;

		_ccSupplier = null;
	}

	@JsonIgnore
	public void setCc(UnsafeSupplier<String, Exception> ccUnsafeSupplier) {
		_ccSupplier = () -> {
			try {
				return ccUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Carbon copy recipients of the email, separated by commas."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String cc;

	@JsonIgnore
	private Supplier<String> _ccSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "External reference code of the channel that queued the email; takes precedence over `channelId`. Required on create, together with `channelId` as the alternative.",
		example = "AB-34098-789-N"
	)
	public String getChannelExternalReferenceCode() {
		if (_channelExternalReferenceCodeSupplier != null) {
			channelExternalReferenceCode =
				_channelExternalReferenceCodeSupplier.get();

			_channelExternalReferenceCodeSupplier = null;
		}

		return channelExternalReferenceCode;
	}

	public void setChannelExternalReferenceCode(
		String channelExternalReferenceCode) {

		this.channelExternalReferenceCode = channelExternalReferenceCode;

		_channelExternalReferenceCodeSupplier = null;
	}

	@JsonIgnore
	public void setChannelExternalReferenceCode(
		UnsafeSupplier<String, Exception>
			channelExternalReferenceCodeUnsafeSupplier) {

		_channelExternalReferenceCodeSupplier = () -> {
			try {
				return channelExternalReferenceCodeUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "External reference code of the channel that queued the email; takes precedence over `channelId`. Required on create, together with `channelId` as the alternative."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String channelExternalReferenceCode;

	@JsonIgnore
	private Supplier<String> _channelExternalReferenceCodeSupplier;

	@DecimalMin("0")
	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Identifier of the channel that queued the email; used when `channelExternalReferenceCode` is not supplied.",
		example = "30130"
	)
	public Long getChannelId() {
		if (_channelIdSupplier != null) {
			channelId = _channelIdSupplier.get();

			_channelIdSupplier = null;
		}

		return channelId;
	}

	public void setChannelId(Long channelId) {
		this.channelId = channelId;

		_channelIdSupplier = null;
	}

	@JsonIgnore
	public void setChannelId(
		UnsafeSupplier<Long, Exception> channelIdUnsafeSupplier) {

		_channelIdSupplier = () -> {
			try {
				return channelIdUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Identifier of the channel that queued the email; used when `channelExternalReferenceCode` is not supplied."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Long channelId;

	@JsonIgnore
	private Supplier<Long> _channelIdSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "External reference code of the entity the email is about, resolved within `className`. An unresolved code fails the request with 404.",
		example = "AB-34098-789-N"
	)
	public String getClassExternalReferenceCode() {
		if (_classExternalReferenceCodeSupplier != null) {
			classExternalReferenceCode =
				_classExternalReferenceCodeSupplier.get();

			_classExternalReferenceCodeSupplier = null;
		}

		return classExternalReferenceCode;
	}

	public void setClassExternalReferenceCode(
		String classExternalReferenceCode) {

		this.classExternalReferenceCode = classExternalReferenceCode;

		_classExternalReferenceCodeSupplier = null;
	}

	@JsonIgnore
	public void setClassExternalReferenceCode(
		UnsafeSupplier<String, Exception>
			classExternalReferenceCodeUnsafeSupplier) {

		_classExternalReferenceCodeSupplier = () -> {
			try {
				return classExternalReferenceCodeUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "External reference code of the entity the email is about, resolved within `className`. An unresolved code fails the request with 404."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String classExternalReferenceCode;

	@JsonIgnore
	private Supplier<String> _classExternalReferenceCodeSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Class name of the entity the email is about, such as `com.liferay.commerce.model.CommerceOrder`. Only orders can be referenced on create; empty when the email is about no entity.",
		example = "com.liferay.commerce.model.CommerceOrder"
	)
	public String getClassName() {
		if (_classNameSupplier != null) {
			className = _classNameSupplier.get();

			_classNameSupplier = null;
		}

		return className;
	}

	public void setClassName(String className) {
		this.className = className;

		_classNameSupplier = null;
	}

	@JsonIgnore
	public void setClassName(
		UnsafeSupplier<String, Exception> classNameUnsafeSupplier) {

		_classNameSupplier = () -> {
			try {
				return classNameUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Class name of the entity the email is about, such as `com.liferay.commerce.model.CommerceOrder`. Only orders can be referenced on create; empty when the email is about no entity."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String className;

	@JsonIgnore
	private Supplier<String> _classNameSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "User the entry belongs to. Read only; embedded through the `creator` nested field. On import, the batch engine keeps this user."
	)
	@Valid
	public Creator getCreator() {
		if (_creatorSupplier != null) {
			creator = _creatorSupplier.get();

			_creatorSupplier = null;
		}

		return creator;
	}

	public void setCreator(Creator creator) {
		this.creator = creator;

		_creatorSupplier = null;
	}

	@JsonIgnore
	public void setCreator(
		UnsafeSupplier<Creator, Exception> creatorUnsafeSupplier) {

		_creatorSupplier = () -> {
			try {
				return creatorUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "User the entry belongs to. Read only; embedded through the `creator` nested field. On import, the batch engine keeps this user."
	)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	protected Creator creator;

	@JsonIgnore
	private Supplier<Creator> _creatorSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Date and time the entry was created, in ISO 8601 format. Read only.",
		example = "2024-01-15"
	)
	public Date getDateCreated() {
		if (_dateCreatedSupplier != null) {
			dateCreated = _dateCreatedSupplier.get();

			_dateCreatedSupplier = null;
		}

		return dateCreated;
	}

	public void setDateCreated(Date dateCreated) {
		this.dateCreated = dateCreated;

		_dateCreatedSupplier = null;
	}

	@JsonIgnore
	public void setDateCreated(
		UnsafeSupplier<Date, Exception> dateCreatedUnsafeSupplier) {

		_dateCreatedSupplier = () -> {
			try {
				return dateCreatedUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Date and time the entry was created, in ISO 8601 format. Read only."
	)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	protected Date dateCreated;

	@JsonIgnore
	private Supplier<Date> _dateCreatedSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Date and time the entry was last modified, in ISO 8601 format. Read only.",
		example = "2024-01-15"
	)
	public Date getDateModified() {
		if (_dateModifiedSupplier != null) {
			dateModified = _dateModifiedSupplier.get();

			_dateModifiedSupplier = null;
		}

		return dateModified;
	}

	public void setDateModified(Date dateModified) {
		this.dateModified = dateModified;

		_dateModifiedSupplier = null;
	}

	@JsonIgnore
	public void setDateModified(
		UnsafeSupplier<Date, Exception> dateModifiedUnsafeSupplier) {

		_dateModifiedSupplier = () -> {
			try {
				return dateModifiedUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Date and time the entry was last modified, in ISO 8601 format. Read only."
	)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	protected Date dateModified;

	@JsonIgnore
	private Supplier<Date> _dateModifiedSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Idempotency key for create and update; unique per notification queue entry within the company.",
		example = "AB-34098-789-N"
	)
	public String getExternalReferenceCode() {
		if (_externalReferenceCodeSupplier != null) {
			externalReferenceCode = _externalReferenceCodeSupplier.get();

			_externalReferenceCodeSupplier = null;
		}

		return externalReferenceCode;
	}

	public void setExternalReferenceCode(String externalReferenceCode) {
		this.externalReferenceCode = externalReferenceCode;

		_externalReferenceCodeSupplier = null;
	}

	@JsonIgnore
	public void setExternalReferenceCode(
		UnsafeSupplier<String, Exception> externalReferenceCodeUnsafeSupplier) {

		_externalReferenceCodeSupplier = () -> {
			try {
				return externalReferenceCodeUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Idempotency key for create and update; unique per notification queue entry within the company."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String externalReferenceCode;

	@JsonIgnore
	private Supplier<String> _externalReferenceCodeSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Sender email address.", example = "store@example.com"
	)
	public String getFrom() {
		if (_fromSupplier != null) {
			from = _fromSupplier.get();

			_fromSupplier = null;
		}

		return from;
	}

	public void setFrom(String from) {
		this.from = from;

		_fromSupplier = null;
	}

	@JsonIgnore
	public void setFrom(UnsafeSupplier<String, Exception> fromUnsafeSupplier) {
		_fromSupplier = () -> {
			try {
				return fromUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(description = "Sender email address.")
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String from;

	@JsonIgnore
	private Supplier<String> _fromSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Sender display name.", example = "Example Store"
	)
	public String getFromName() {
		if (_fromNameSupplier != null) {
			fromName = _fromNameSupplier.get();

			_fromNameSupplier = null;
		}

		return fromName;
	}

	public void setFromName(String fromName) {
		this.fromName = fromName;

		_fromNameSupplier = null;
	}

	@JsonIgnore
	public void setFromName(
		UnsafeSupplier<String, Exception> fromNameUnsafeSupplier) {

		_fromNameSupplier = () -> {
			try {
				return fromNameUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(description = "Sender display name.")
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String fromName;

	@JsonIgnore
	private Supplier<String> _fromNameSupplier;

	@DecimalMin("0")
	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Primary key of the notification queue entry.",
		example = "30130"
	)
	public Long getId() {
		if (_idSupplier != null) {
			id = _idSupplier.get();

			_idSupplier = null;
		}

		return id;
	}

	public void setId(Long id) {
		this.id = id;

		_idSupplier = null;
	}

	@JsonIgnore
	public void setId(UnsafeSupplier<Long, Exception> idUnsafeSupplier) {
		_idSupplier = () -> {
			try {
				return idUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(description = "Primary key of the notification queue entry.")
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	protected Long id;

	@JsonIgnore
	private Supplier<Long> _idSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "External reference code of the notification template the email was rendered from; takes precedence over `notificationTemplateId`. An unresolved code fails the request with 404.",
		example = "AB-34098-789-N"
	)
	public String getNotificationTemplateExternalReferenceCode() {
		if (_notificationTemplateExternalReferenceCodeSupplier != null) {
			notificationTemplateExternalReferenceCode =
				_notificationTemplateExternalReferenceCodeSupplier.get();

			_notificationTemplateExternalReferenceCodeSupplier = null;
		}

		return notificationTemplateExternalReferenceCode;
	}

	public void setNotificationTemplateExternalReferenceCode(
		String notificationTemplateExternalReferenceCode) {

		this.notificationTemplateExternalReferenceCode =
			notificationTemplateExternalReferenceCode;

		_notificationTemplateExternalReferenceCodeSupplier = null;
	}

	@JsonIgnore
	public void setNotificationTemplateExternalReferenceCode(
		UnsafeSupplier<String, Exception>
			notificationTemplateExternalReferenceCodeUnsafeSupplier) {

		_notificationTemplateExternalReferenceCodeSupplier = () -> {
			try {
				return notificationTemplateExternalReferenceCodeUnsafeSupplier.
					get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "External reference code of the notification template the email was rendered from; takes precedence over `notificationTemplateId`. An unresolved code fails the request with 404."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String notificationTemplateExternalReferenceCode;

	@JsonIgnore
	private Supplier<String> _notificationTemplateExternalReferenceCodeSupplier;

	@DecimalMin("0")
	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Identifier of the notification template the email was rendered from; used when `notificationTemplateExternalReferenceCode` is not supplied. Empty when the template was deleted.",
		example = "30130"
	)
	public Long getNotificationTemplateId() {
		if (_notificationTemplateIdSupplier != null) {
			notificationTemplateId = _notificationTemplateIdSupplier.get();

			_notificationTemplateIdSupplier = null;
		}

		return notificationTemplateId;
	}

	public void setNotificationTemplateId(Long notificationTemplateId) {
		this.notificationTemplateId = notificationTemplateId;

		_notificationTemplateIdSupplier = null;
	}

	@JsonIgnore
	public void setNotificationTemplateId(
		UnsafeSupplier<Long, Exception> notificationTemplateIdUnsafeSupplier) {

		_notificationTemplateIdSupplier = () -> {
			try {
				return notificationTemplateIdUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Identifier of the notification template the email was rendered from; used when `notificationTemplateExternalReferenceCode` is not supplied. Empty when the template was deleted."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Long notificationTemplateId;

	@JsonIgnore
	private Supplier<Long> _notificationTemplateIdSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Sending priority of the entry.", example = "0"
	)
	public Double getPriority() {
		if (_prioritySupplier != null) {
			priority = _prioritySupplier.get();

			_prioritySupplier = null;
		}

		return priority;
	}

	public void setPriority(Double priority) {
		this.priority = priority;

		_prioritySupplier = null;
	}

	@JsonIgnore
	public void setPriority(
		UnsafeSupplier<Double, Exception> priorityUnsafeSupplier) {

		_prioritySupplier = () -> {
			try {
				return priorityUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(description = "Sending priority of the entry.")
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Double priority;

	@JsonIgnore
	private Supplier<Double> _prioritySupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Whether the email has been sent. Entries that are not sent are sent by the notification queue scheduler.",
		example = "true"
	)
	public Boolean getSent() {
		if (_sentSupplier != null) {
			sent = _sentSupplier.get();

			_sentSupplier = null;
		}

		return sent;
	}

	public void setSent(Boolean sent) {
		this.sent = sent;

		_sentSupplier = null;
	}

	@JsonIgnore
	public void setSent(UnsafeSupplier<Boolean, Exception> sentUnsafeSupplier) {
		_sentSupplier = () -> {
			try {
				return sentUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Whether the email has been sent. Entries that are not sent are sent by the notification queue scheduler."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Boolean sent;

	@JsonIgnore
	private Supplier<Boolean> _sentSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Date and time the email was sent, in ISO 8601 format.",
		example = "2024-01-15"
	)
	public Date getSentDate() {
		if (_sentDateSupplier != null) {
			sentDate = _sentDateSupplier.get();

			_sentDateSupplier = null;
		}

		return sentDate;
	}

	public void setSentDate(Date sentDate) {
		this.sentDate = sentDate;

		_sentDateSupplier = null;
	}

	@JsonIgnore
	public void setSentDate(
		UnsafeSupplier<Date, Exception> sentDateUnsafeSupplier) {

		_sentDateSupplier = () -> {
			try {
				return sentDateUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Date and time the email was sent, in ISO 8601 format."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected Date sentDate;

	@JsonIgnore
	private Supplier<Date> _sentDateSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Subject of the email, with the template placeholders already resolved.",
		example = "Order placed"
	)
	public String getSubject() {
		if (_subjectSupplier != null) {
			subject = _subjectSupplier.get();

			_subjectSupplier = null;
		}

		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;

		_subjectSupplier = null;
	}

	@JsonIgnore
	public void setSubject(
		UnsafeSupplier<String, Exception> subjectUnsafeSupplier) {

		_subjectSupplier = () -> {
			try {
				return subjectUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(
		description = "Subject of the email, with the template placeholders already resolved."
	)
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String subject;

	@JsonIgnore
	private Supplier<String> _subjectSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Recipient email address.", example = "buyer@example.com"
	)
	public String getTo() {
		if (_toSupplier != null) {
			to = _toSupplier.get();

			_toSupplier = null;
		}

		return to;
	}

	public void setTo(String to) {
		this.to = to;

		_toSupplier = null;
	}

	@JsonIgnore
	public void setTo(UnsafeSupplier<String, Exception> toUnsafeSupplier) {
		_toSupplier = () -> {
			try {
				return toUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(description = "Recipient email address.")
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String to;

	@JsonIgnore
	private Supplier<String> _toSupplier;

	@io.swagger.v3.oas.annotations.media.Schema(
		description = "Recipient display name.", example = "Jane Buyer"
	)
	public String getToName() {
		if (_toNameSupplier != null) {
			toName = _toNameSupplier.get();

			_toNameSupplier = null;
		}

		return toName;
	}

	public void setToName(String toName) {
		this.toName = toName;

		_toNameSupplier = null;
	}

	@JsonIgnore
	public void setToName(
		UnsafeSupplier<String, Exception> toNameUnsafeSupplier) {

		_toNameSupplier = () -> {
			try {
				return toNameUnsafeSupplier.get();
			}
			catch (RuntimeException runtimeException) {
				throw runtimeException;
			}
			catch (Exception exception) {
				throw new RuntimeException(exception);
			}
		};
	}

	@GraphQLField(description = "Recipient display name.")
	@JsonProperty(access = JsonProperty.Access.READ_WRITE)
	protected String toName;

	@JsonIgnore
	private Supplier<String> _toNameSupplier;

	@Override
	public boolean equals(Object object) {
		if (this == object) {
			return true;
		}

		if (!(object instanceof NotificationQueueEntry)) {
			return false;
		}

		NotificationQueueEntry notificationQueueEntry =
			(NotificationQueueEntry)object;

		return Objects.equals(toString(), notificationQueueEntry.toString());
	}

	@Override
	public int hashCode() {
		String string = toString();

		return string.hashCode();
	}

	public String toString() {
		StringBundler sb = new StringBundler();

		sb.append("{");

		DateFormat liferayToJSONDateFormat = new SimpleDateFormat(
			"yyyy-MM-dd'T'HH:mm:ss'Z'");

		String bcc = getBcc();

		if (bcc != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"bcc\": ");

			sb.append("\"");

			sb.append(_escape(bcc));

			sb.append("\"");
		}

		String body = getBody();

		if (body != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"body\": ");

			sb.append("\"");

			sb.append(_escape(body));

			sb.append("\"");
		}

		String cc = getCc();

		if (cc != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"cc\": ");

			sb.append("\"");

			sb.append(_escape(cc));

			sb.append("\"");
		}

		String channelExternalReferenceCode = getChannelExternalReferenceCode();

		if (channelExternalReferenceCode != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"channelExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(_escape(channelExternalReferenceCode));

			sb.append("\"");
		}

		Long channelId = getChannelId();

		if (channelId != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"channelId\": ");

			sb.append(channelId);
		}

		String classExternalReferenceCode = getClassExternalReferenceCode();

		if (classExternalReferenceCode != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"classExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(_escape(classExternalReferenceCode));

			sb.append("\"");
		}

		String className = getClassName();

		if (className != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"className\": ");

			sb.append("\"");

			sb.append(_escape(className));

			sb.append("\"");
		}

		Creator creator = getCreator();

		if (creator != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"creator\": ");

			sb.append(creator);
		}

		Date dateCreated = getDateCreated();

		if (dateCreated != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"dateCreated\": ");

			sb.append("\"");

			sb.append(liferayToJSONDateFormat.format(dateCreated));

			sb.append("\"");
		}

		Date dateModified = getDateModified();

		if (dateModified != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"dateModified\": ");

			sb.append("\"");

			sb.append(liferayToJSONDateFormat.format(dateModified));

			sb.append("\"");
		}

		String externalReferenceCode = getExternalReferenceCode();

		if (externalReferenceCode != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"externalReferenceCode\": ");

			sb.append("\"");

			sb.append(_escape(externalReferenceCode));

			sb.append("\"");
		}

		String from = getFrom();

		if (from != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"from\": ");

			sb.append("\"");

			sb.append(_escape(from));

			sb.append("\"");
		}

		String fromName = getFromName();

		if (fromName != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"fromName\": ");

			sb.append("\"");

			sb.append(_escape(fromName));

			sb.append("\"");
		}

		Long id = getId();

		if (id != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"id\": ");

			sb.append(id);
		}

		String notificationTemplateExternalReferenceCode =
			getNotificationTemplateExternalReferenceCode();

		if (notificationTemplateExternalReferenceCode != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"notificationTemplateExternalReferenceCode\": ");

			sb.append("\"");

			sb.append(_escape(notificationTemplateExternalReferenceCode));

			sb.append("\"");
		}

		Long notificationTemplateId = getNotificationTemplateId();

		if (notificationTemplateId != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"notificationTemplateId\": ");

			sb.append(notificationTemplateId);
		}

		Double priority = getPriority();

		if (priority != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"priority\": ");

			sb.append(priority);
		}

		Boolean sent = getSent();

		if (sent != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"sent\": ");

			sb.append(sent);
		}

		Date sentDate = getSentDate();

		if (sentDate != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"sentDate\": ");

			sb.append("\"");

			sb.append(liferayToJSONDateFormat.format(sentDate));

			sb.append("\"");
		}

		String subject = getSubject();

		if (subject != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"subject\": ");

			sb.append("\"");

			sb.append(_escape(subject));

			sb.append("\"");
		}

		String to = getTo();

		if (to != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"to\": ");

			sb.append("\"");

			sb.append(_escape(to));

			sb.append("\"");
		}

		String toName = getToName();

		if (toName != null) {
			if (sb.length() > 1) {
				sb.append(", ");
			}

			sb.append("\"toName\": ");

			sb.append("\"");

			sb.append(_escape(toName));

			sb.append("\"");
		}

		sb.append("}");

		return sb.toString();
	}

	@io.swagger.v3.oas.annotations.media.Schema(
		accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY,
		defaultValue = "com.liferay.headless.commerce.admin.channel.dto.v1_0.NotificationQueueEntry",
		name = "x-class-name"
	)
	public String xClassName;

	private static String _escape(Object object) {
		return StringUtil.replace(
			String.valueOf(object), _JSON_ESCAPE_STRINGS[0],
			_JSON_ESCAPE_STRINGS[1]);
	}

	private static boolean _isArray(Object value) {
		if (value == null) {
			return false;
		}

		Class<?> clazz = value.getClass();

		return clazz.isArray();
	}

	private static String _toJSON(Map<String, ?> map) {
		StringBuilder sb = new StringBuilder("{");

		@SuppressWarnings("unchecked")
		Set set = map.entrySet();

		@SuppressWarnings("unchecked")
		Iterator<Map.Entry<String, ?>> iterator = set.iterator();

		while (iterator.hasNext()) {
			Map.Entry<String, ?> entry = iterator.next();

			sb.append("\"");
			sb.append(_escape(entry.getKey()));
			sb.append("\": ");

			Object value = entry.getValue();

			if (_isArray(value)) {
				sb.append("[");

				Object[] valueArray = (Object[])value;

				for (int i = 0; i < valueArray.length; i++) {
					if (valueArray[i] instanceof Map) {
						sb.append(_toJSON((Map<String, ?>)valueArray[i]));
					}
					else if (valueArray[i] instanceof String) {
						sb.append("\"");
						sb.append(valueArray[i]);
						sb.append("\"");
					}
					else {
						sb.append(valueArray[i]);
					}

					if ((i + 1) < valueArray.length) {
						sb.append(", ");
					}
				}

				sb.append("]");
			}
			else if (value instanceof Map) {
				sb.append(_toJSON((Map<String, ?>)value));
			}
			else if (value instanceof String) {
				sb.append("\"");
				sb.append(_escape(value));
				sb.append("\"");
			}
			else {
				sb.append(value);
			}

			if (iterator.hasNext()) {
				sb.append(", ");
			}
		}

		sb.append("}");

		return sb.toString();
	}

	private static String _toJSON(Object value) {
		if (value instanceof Collection) {
			return String.valueOf(
				JSONFactoryUtil.createJSONArray((Collection<?>)value));
		}
		else if (value instanceof Map) {
			return String.valueOf(
				JSONFactoryUtil.createJSONObject((Map<?, ?>)value));
		}
		else if (value instanceof Object[]) {
			return String.valueOf(
				JSONFactoryUtil.createJSONArray(
					Arrays.asList((Object[])value)));
		}
		else if (value instanceof String) {
			return StringBundler.concat("\"", _escape(value), "\"");
		}

		return String.valueOf(value);
	}

	private static final String[][] _JSON_ESCAPE_STRINGS = {
		{"\\", "\"", "\b", "\f", "\n", "\r", "\t"},
		{"\\\\", "\\\"", "\\b", "\\f", "\\n", "\\r", "\\t"}
	};

	private Map<String, Serializable> _extendedProperties;

}
// LIFERAY-REST-BUILDER-HASH:1007151500