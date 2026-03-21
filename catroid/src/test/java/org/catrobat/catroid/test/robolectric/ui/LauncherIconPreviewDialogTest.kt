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

package org.catrobat.catroid.test.robolectric.ui

import android.graphics.Bitmap
import android.os.Build
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.catrobat.catroid.R
import org.catrobat.catroid.ui.projectlist.LauncherIconPreviewDialog
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.P])
class LauncherIconPreviewDialogTest {
    private lateinit var activity: AppCompatActivity
    private lateinit var dialog: LauncherIconPreviewDialog
    private val projectName = "Test Name"
    private val projectIcon = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)

    @Before
    fun setUp() {
        activity = Robolectric.buildActivity(AppCompatActivity::class.java)
            .create()
            .resume()
            .get()

        dialog = LauncherIconPreviewDialog(projectName, projectIcon)
        dialog.show(activity.supportFragmentManager, LauncherIconPreviewDialog.TAG)
        activity.supportFragmentManager.executePendingTransactions()
    }

    @Test
    fun testDialogShowsProjectNameCorrectly() {
        val textView = dialog.dialog!!.findViewById<TextView>(R.id.project_name)
        assertEquals(projectName, textView.text)
    }

    @Test
    fun testDialogClosesWhenOKButtonIsPressed() {
        dialog.dialog!!.findViewById<Button>(android.R.id.button1)?.performClick()
        ShadowLooper.idleMainLooper()
        assertNull(dialog.dialog)
    }
}