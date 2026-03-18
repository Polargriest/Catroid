/*
 * Catroid: An on-device visual programming system for Android devices
 * Copyright (C) 2010-2026 The Catrobat Team
 * (<http://developer.catrobat.org/credits>)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * An additional term exception under section 7 of the GNU Affero
 * General Public License, version 3, is available at
 * http://developer.catrobat.org/license_additional_term
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.catrobat.catroid.test.ui.projectlist

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotSame
import junit.framework.TestCase.assertSame
import junit.framework.TestCase.assertNotNull
import org.catrobat.catroid.ui.projectlist.ImageData
import org.catrobat.catroid.ui.projectlist.ImageLoader
import org.catrobat.catroid.ui.projectlist.ProjectLauncherIconProvider
import org.catrobat.catroid.ui.projectlist.ProjectLauncherIconProvider.Companion.ICON_SIZE
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class TestImageData (
    override val width: Int,
    override val height: Int,
): ImageData {
    var spyCropX: Int? = null
    var spyCropY: Int? = null
    var spyCropWidth: Int? = null
    var spyCropHeight: Int? = null

    override fun crop(x: Int, y: Int, width: Int, height: Int): ImageData {
        spyCropX = x
        spyCropY = y
        spyCropWidth = width
        spyCropHeight = height

        return TestImageData(width, height)
    }

    override fun scale(width: Int, height: Int): ImageData {
        return TestImageData(width, height)
    }
}

class TestImageLoader(
    val imageData: ImageData?
): ImageLoader {
    override fun load(file: File) = imageData
}

class ProjectLauncherIconProviderTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()
    private lateinit var provider: ProjectLauncherIconProvider
    private lateinit var fallbackIcon: ImageData
    private lateinit var imageData: TestImageData

    fun createProjectDir(thumbnailName: String?, dirName: String): File {
        val projectDir = temporaryFolder.newFolder(dirName)

        if (thumbnailName != null) {
            File(projectDir, thumbnailName).createNewFile()
        }

        return projectDir
    }

    @Before
    fun setUp() {
        fallbackIcon = TestImageData(128, 128)
    }

    fun setUpWithThumbnail(width: Int, height: Int) {
        imageData = TestImageData(width, height)
        val imageLoader = TestImageLoader(imageData)
        provider = ProjectLauncherIconProvider(imageLoader, fallbackIcon)
    }

    fun setUpWithoutThumbnail() {
        val imageLoader = TestImageLoader(null)
        provider = ProjectLauncherIconProvider(imageLoader, fallbackIcon)
    }

    @Test
    fun testProviderReturnsIconWhenManualScreenshotExists() {
        setUpWithThumbnail(1080, 720)
        val projectDir = createProjectDir(
            thumbnailName = "manual_screenshot.png",
            dirName = "manualScreenshot"
        )
        val icon = provider.getProjectIcon(projectDir)

        assertNotNull(icon)
        assertNotSame(fallbackIcon, icon)
        assertEquals(ICON_SIZE, icon.width)
        assertEquals(ICON_SIZE, icon.height)
    }

    @Test
    fun testProviderReturnsIconWhenAutomaticScreenshotExists() {
        setUpWithThumbnail(1080, 720)
        val projectDir = createProjectDir(
            thumbnailName = "automatic_screenshot.png",
            dirName = "automaticScreenshot"
        )
        val icon = provider.getProjectIcon(projectDir)

        assertNotNull(icon)
        assertNotSame(fallbackIcon, icon)
        assertEquals(ICON_SIZE, icon.width)
        assertEquals(ICON_SIZE, icon.height)
    }

    @Test
    fun testProviderReturnsFallbackIconWhenThumbnailMissing() {
        setUpWithoutThumbnail()
        val projectDir = createProjectDir(thumbnailName = null, dirName = "withoutThumbnail")
        val icon = provider.getProjectIcon(projectDir)

        assertSame(fallbackIcon, icon)
    }

    @Test
    fun testProviderCropsCorrectlyOnSmallDimensions() {
        setUpWithThumbnail(1, 1)
        val projectDir = createProjectDir(
            thumbnailName = "manual_screenshot.png",
            dirName = "smallDimensions"
        )
        val icon = provider.getProjectIcon(projectDir)

        assertNotNull(icon)
        assertNotSame(fallbackIcon, icon)
        assertEquals(ICON_SIZE, icon.width)
        assertEquals(ICON_SIZE, icon.height)
    }

    @Test
    fun testProviderCropsCorrectlyOnLargeDimensions() {
        setUpWithThumbnail(20001, 40001)
        val projectDir = createProjectDir(
            thumbnailName = "manual_screenshot.png",
            dirName = "largeDimensions"
        )
        val icon = provider.getProjectIcon(projectDir)

        assertNotNull(icon)
        assertNotSame(fallbackIcon, icon)
        assertEquals(ICON_SIZE, icon.width)
        assertEquals(ICON_SIZE, icon.height)
    }

    @Test
    fun testProviderCropIsCenteredCorrectly() {
        setUpWithThumbnail(1080, 720)
        val projectDir = createProjectDir(
            thumbnailName = "manual_screenshot.png",
            dirName = "centeredCorrectly"
        )
        provider.getProjectIcon(projectDir)

        assertEquals(180, imageData.spyCropX)
        assertEquals(0,   imageData.spyCropY)
        assertEquals(720, imageData.spyCropWidth)
        assertEquals(720, imageData.spyCropHeight)
    }
}