/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.notification.service;

import com.liferay.commerce.notification.model.CommerceNotificationQueueEntry;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.module.service.Snapshot;
import com.liferay.portal.kernel.util.OrderByComparator;

import java.util.List;

/**
 * Provides the remote service utility for CommerceNotificationQueueEntry. This utility wraps
 * <code>com.liferay.commerce.notification.service.impl.CommerceNotificationQueueEntryServiceImpl</code> and is an
 * access point for service operations in application layer code running on a
 * remote server. Methods of this service are expected to have security checks
 * based on the propagated JAAS credentials because this service can be
 * accessed remotely.
 *
 * @author Alessio Antonio Rendina
 * @see CommerceNotificationQueueEntryService
 * @deprecated As of Cavanaugh (7.4.x)
 * @generated
 */
@Deprecated
public class CommerceNotificationQueueEntryServiceUtil {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this class directly. Add custom service methods to <code>com.liferay.commerce.notification.service.impl.CommerceNotificationQueueEntryServiceImpl</code> and rerun ServiceBuilder to regenerate this class.
	 */
	public static CommerceNotificationQueueEntry
			addCommerceNotificationQueueEntry(
				String externalReferenceCode, long groupId, String className,
				long classPK, long commerceNotificationTemplateId, String from,
				String fromName, String to, String toName, String cc,
				String bcc, String subject, String body, double priority)
		throws PortalException {

		return getService().addCommerceNotificationQueueEntry(
			externalReferenceCode, groupId, className, classPK,
			commerceNotificationTemplateId, from, fromName, to, toName, cc, bcc,
			subject, body, priority);
	}

	public static void deleteCommerceNotificationQueueEntry(
			long commerceNotificationQueueEntryId)
		throws PortalException {

		getService().deleteCommerceNotificationQueueEntry(
			commerceNotificationQueueEntryId);
	}

	public static CommerceNotificationQueueEntry
			fetchCommerceNotificationQueueEntryByExternalReferenceCode(
				String externalReferenceCode, long companyId)
		throws PortalException {

		return getService().
			fetchCommerceNotificationQueueEntryByExternalReferenceCode(
				externalReferenceCode, companyId);
	}

	public static List<CommerceNotificationQueueEntry>
			getCommerceNotificationQueueEntries(
				long groupId, int start, int end,
				OrderByComparator<CommerceNotificationQueueEntry>
					orderByComparator)
		throws PortalException {

		return getService().getCommerceNotificationQueueEntries(
			groupId, start, end, orderByComparator);
	}

	public static int getCommerceNotificationQueueEntriesCount(long groupId)
		throws PortalException {

		return getService().getCommerceNotificationQueueEntriesCount(groupId);
	}

	public static CommerceNotificationQueueEntry
			getCommerceNotificationQueueEntry(
				long commerceNotificationQueueEntryId)
		throws PortalException {

		return getService().getCommerceNotificationQueueEntry(
			commerceNotificationQueueEntryId);
	}

	/**
	 * Returns the OSGi service identifier.
	 *
	 * @return the OSGi service identifier
	 */
	public static String getOSGiServiceIdentifier() {
		return getService().getOSGiServiceIdentifier();
	}

	public static CommerceNotificationQueueEntry
			resendCommerceNotificationQueueEntry(
				long commerceNotificationQueueEntryId)
		throws PortalException {

		return getService().resendCommerceNotificationQueueEntry(
			commerceNotificationQueueEntryId);
	}

	public static CommerceNotificationQueueEntry
			updateCommerceNotificationQueueEntry(
				long commerceNotificationQueueEntryId,
				long commerceNotificationTemplateId, String from,
				String fromName, String to, String toName, String cc,
				String bcc, String subject, String body, double priority,
				boolean sent, java.util.Date sentDate)
		throws PortalException {

		return getService().updateCommerceNotificationQueueEntry(
			commerceNotificationQueueEntryId, commerceNotificationTemplateId,
			from, fromName, to, toName, cc, bcc, subject, body, priority, sent,
			sentDate);
	}

	public static CommerceNotificationQueueEntryService getService() {
		return _serviceSnapshot.get();
	}

	private static final Snapshot<CommerceNotificationQueueEntryService>
		_serviceSnapshot = new Snapshot<>(
			CommerceNotificationQueueEntryServiceUtil.class,
			CommerceNotificationQueueEntryService.class);

}
// LIFERAY-SERVICE-BUILDER-HASH:1323949201