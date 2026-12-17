/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.media.internal;

import com.liferay.commerce.media.internal.configuration.CommerceMediaDefaultImageConfiguration;
import com.liferay.document.library.kernel.service.DLAppLocalService;
import com.liferay.document.library.kernel.service.DLAppService;
import com.liferay.portal.configuration.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.PropsKeys;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Federico Toldo
 */
public class CommerceMediaProviderImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() throws Exception {
		ReflectionTestUtil.setFieldValue(
			_commerceMediaProviderImpl, "_companyLocalService",
			_companyLocalService);
		ReflectionTestUtil.setFieldValue(
			_commerceMediaProviderImpl, "_configurationProvider",
			_configurationProvider);
		ReflectionTestUtil.setFieldValue(
			_commerceMediaProviderImpl, "_dlAppLocalService",
			_dlAppLocalService);
		ReflectionTestUtil.setFieldValue(
			_commerceMediaProviderImpl, "_dlAppService", _dlAppService);

		Mockito.when(
			_companyLocalService.getCompany(_COMPANY_ID)
		).thenReturn(
			_company
		);

		Mockito.when(
			_company.getGroupId()
		).thenReturn(
			_COMPANY_GROUP_ID
		);

		Mockito.when(
			_configurationProvider.getGroupConfiguration(
				CommerceMediaDefaultImageConfiguration.class, _COMPANY_ID,
				_GROUP_ID)
		).thenReturn(
			_commerceMediaDefaultImageConfiguration
		);

		Mockito.when(
			_commerceMediaDefaultImageConfiguration.defaultFileEntryId()
		).thenReturn(
			_FILE_ENTRY_ID
		);

		Mockito.when(
			_dlAppLocalService.fetchFileEntryByExternalReferenceCode(
				_COMPANY_GROUP_ID, PropsKeys.IMAGE_DEFAULT_COMPANY_LOGO)
		).thenReturn(
			_defaultFileEntry
		);
	}

	@Test
	public void testGetDefaultImageFileEntry() throws Exception {
		Mockito.when(
			_dlAppService.getFileEntry(_FILE_ENTRY_ID)
		).thenReturn(
			_fileEntry
		);

		Mockito.when(
			_fileEntry.getCompanyId()
		).thenReturn(
			_COMPANY_ID
		);

		Assert.assertSame(
			_fileEntry,
			_commerceMediaProviderImpl.getDefaultImageFileEntry(
				_COMPANY_ID, _GROUP_ID));
	}

	@Test
	public void testGetDefaultImageFileEntryFromAnotherCompany()
		throws Exception {

		Mockito.when(
			_dlAppService.getFileEntry(_FILE_ENTRY_ID)
		).thenReturn(
			_fileEntry
		);

		Mockito.when(
			_fileEntry.getCompanyId()
		).thenReturn(
			_COMPANY_ID + 1
		);

		Assert.assertSame(
			_defaultFileEntry,
			_commerceMediaProviderImpl.getDefaultImageFileEntry(
				_COMPANY_ID, _GROUP_ID));
	}

	@Test
	public void testGetDefaultImageFileEntryWithoutViewPermission()
		throws Exception {

		Mockito.when(
			_dlAppService.getFileEntry(_FILE_ENTRY_ID)
		).thenThrow(
			new PortalException()
		);

		Assert.assertSame(
			_defaultFileEntry,
			_commerceMediaProviderImpl.getDefaultImageFileEntry(
				_COMPANY_ID, _GROUP_ID));
	}

	private static final long _COMPANY_GROUP_ID = RandomTestUtil.randomLong();

	private static final long _COMPANY_ID = RandomTestUtil.randomLong();

	private static final long _FILE_ENTRY_ID = RandomTestUtil.randomLong();

	private static final long _GROUP_ID = RandomTestUtil.randomLong();

	private final CommerceMediaDefaultImageConfiguration
		_commerceMediaDefaultImageConfiguration = Mockito.mock(
			CommerceMediaDefaultImageConfiguration.class);
	private final CommerceMediaProviderImpl _commerceMediaProviderImpl =
		new CommerceMediaProviderImpl();
	private final Company _company = Mockito.mock(Company.class);
	private final CompanyLocalService _companyLocalService = Mockito.mock(
		CompanyLocalService.class);
	private final ConfigurationProvider _configurationProvider = Mockito.mock(
		ConfigurationProvider.class);
	private final FileEntry _defaultFileEntry = Mockito.mock(FileEntry.class);
	private final DLAppLocalService _dlAppLocalService = Mockito.mock(
		DLAppLocalService.class);
	private final DLAppService _dlAppService = Mockito.mock(DLAppService.class);
	private final FileEntry _fileEntry = Mockito.mock(FileEntry.class);

}