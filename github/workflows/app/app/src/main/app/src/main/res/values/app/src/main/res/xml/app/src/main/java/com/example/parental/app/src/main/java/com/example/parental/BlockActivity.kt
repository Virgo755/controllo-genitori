package com.example.parental

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class BlockActivity : AppCompatActivity() {
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        setContentView(TextView(this).apply {
            text = "Tempo esaurito per questa app.\nChiedi a un genitore."
            textSize = 22f
            setPadding(60, 200, 60, 60)
        })
    }
}
