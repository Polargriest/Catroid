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

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

class BitmapImageLoader: ImageLoader {
    override fun load(file: File): ImageData? {
        val bitmap = BitmapFactory.decodeFile(file.path) ?: return null
        return BitmapImageData(bitmap)
    }
}

class BitmapImageData(
    private val bitmap: Bitmap
): ImageData {
    override val width: Int get() = bitmap.width
    override val height: Int get() = bitmap.height

    override fun crop(x: Int, y: Int, width: Int, height: Int): ImageData {
        return BitmapImageData(Bitmap.createBitmap(bitmap, x, y, width, height))
    }

    override fun scale(width: Int, height: Int): ImageData {
        return BitmapImageData(Bitmap.createScaledBitmap(bitmap, width, height, true))
    }

    fun unwrap(): Bitmap = bitmap
}