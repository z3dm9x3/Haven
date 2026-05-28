package com.zedmyx.havenapp

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val titleView = TextView(this).apply {
            text = "HavenApp"
            textSize = 24f
            gravity = Gravity.CENTER
        }

        setContentView(titleView)
    }
}
