package com.example.lab13

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvMsg: TextView

    // 記錄接收器是否已註冊，避免重複註冊或解除未註冊的接收器而閃退
    private var isReceiverRegistered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            intent.getStringExtra(MyService.EXTRA_MSG)?.let { tvMsg.text = it }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvMsg = findViewById(R.id.tvMsg)

        // 三個按鈕邏輯相同，用對照表一次設定監聽器
        mapOf(
            R.id.btnMusic to MyService.CHANNEL_MUSIC,
            R.id.btnNew to MyService.CHANNEL_NEWS,
            R.id.btnSport to MyService.CHANNEL_SPORT,
        ).forEach { (buttonId, channel) ->
            findViewById<Button>(buttonId).setOnClickListener { tuneIn(channel) }
        }
    }

    override fun onDestroy() {
        unregisterIfNeeded()
        // 離開畫面時一併停止 Service，避免背景殘留
        stopService(Intent(this, MyService::class.java))
        super.onDestroy()
    }

    private fun tuneIn(channel: String) {
        // 切換頻道前先解除舊的註冊，接收器同一時間只聽一個頻道
        unregisterIfNeeded()
        // ContextCompat 會自動處理各 Android 版本的差異；
        // RECEIVER_NOT_EXPORTED 表示只接收本 App 發出的廣播
        ContextCompat.registerReceiver(
            this, receiver, IntentFilter(channel), ContextCompat.RECEIVER_NOT_EXPORTED
        )
        isReceiverRegistered = true

        startService(
            Intent(this, MyService::class.java).putExtra(MyService.EXTRA_CHANNEL, channel)
        )
    }

    private fun unregisterIfNeeded() {
        if (isReceiverRegistered) {
            unregisterReceiver(receiver)
            isReceiverRegistered = false
        }
    }
}
