package org.meshlink.app

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Read-only launch smoke test: does not seed users, start radios, or erase existing app data. */
@RunWith(AndroidJUnit4::class)
class LaunchTest {
    @Test fun nativeLaunchShowsIdentityAndExperimentalNoticeWithoutStartingSession() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val root = activity.findViewById<View>(android.R.id.content)
                assertTrue(hasText(root, activity.getString(R.string.app_name)))
                assertTrue(hasText(root, activity.getString(R.string.experimental)))
                assertTrue(hasText(root, activity.getString(R.string.stopped)))
                assertFalse(activity.isFinishing)
            }
        }
    }
    private fun hasText(view: View, expected: String): Boolean {
        if (view is TextView && view.text.toString() == expected) return true
        if (view is ViewGroup) for (i in 0 until view.childCount) if (hasText(view.getChildAt(i), expected)) return true
        return false
    }
}
