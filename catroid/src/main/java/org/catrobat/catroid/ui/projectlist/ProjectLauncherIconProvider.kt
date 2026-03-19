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

package org.catrobat.catroid.ui.projectlist

import java.io.File

interface ImageData {
    val width: Int
    val height: Int
    fun crop(x: Int, y: Int, width: Int, height: Int): ImageData
    fun scale(width: Int, height: Int): ImageData
}

interface ImageLoader {
    fun load(file: File): ImageData?
}

class ProjectLauncherIconProvider(
    private val imageLoader: ImageLoader,
    private val fallbackIcon: ImageData
) {
    companion object {
        const val ICON_SIZE = 128
        // Filenames are mirrored from Constants.SCREENSHOT_MANUAL_FILE_NAME and
        // Constants.SCREENSHOT_AUTOMATIC_FILE_NAME to avoid Android dependencies in this
        // JVM-Testable class.
        const val SCREENSHOT_MANUAL_FILE_NAME = "manual_screenshot.png"
        const val SCREENSHOT_AUTOMATIC_FILE_NAME = "automatic_screenshot.png"
    }

    fun getProjectIcon(projectDir: File): ImageData {
        val imageData = getImageDataFromProject(projectDir) ?: return fallbackIcon
        return cropToSquare(imageData).scale(ICON_SIZE, ICON_SIZE)
    }

    fun getImageDataFromProject(projectDir: File): ImageData? {
        val manualScreenshot = File(projectDir, SCREENSHOT_MANUAL_FILE_NAME)
        if (manualScreenshot.exists()) {
            return imageLoader.load(manualScreenshot)
        }

        val autoScreenshot = File(projectDir, SCREENSHOT_AUTOMATIC_FILE_NAME)
        if (autoScreenshot.exists()) {
            return imageLoader.load(autoScreenshot)
        }

        return null
    }

    fun cropToSquare(imageData: ImageData): ImageData {
        val size = minOf(imageData.width, imageData.height)
        val x = (imageData.width - size) / 2
        val y = (imageData.height - size) / 2

        return imageData.crop(x, y, size, size)
    }
}