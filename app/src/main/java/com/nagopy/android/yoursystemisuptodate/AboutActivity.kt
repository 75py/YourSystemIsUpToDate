package com.nagopy.android.yoursystemisuptodate

import android.app.Activity
import android.os.Bundle

/** Shows the privacy policy link. The launcher icon opens the update screen directly instead. */
class AboutActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)
    }
}
