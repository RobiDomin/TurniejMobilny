package com.example.turniejmobilny.ui.match

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.turniejmobilny.R

class MatchDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_match_detail)
    }

    companion object {
        const val EXTRA_MATCH_ID = "extra_match_id"
    }
}
