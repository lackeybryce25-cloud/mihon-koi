package eu.kanade.tachiyomi.ui.nemo

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import eu.kanade.tachiyomi.ui.main.MainActivity

/**
 * Takes a page shared from another app and opens the screen that saves it as a streaming link. It is a separate
 * share target so sharing to the app's search keeps working.
 */
class ShareStreamingLinkActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val forward = Intent(intent).apply {
            action = MainActivity.INTENT_SAVE_STREAMING_LINK
            flags = flags or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            setClass(applicationContext, MainActivity::class.java)
        }
        startActivity(forward)
        finish()
    }
}
