package com.example.lab13

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class MyService : Service() {

    // 每個頻道的「歡迎訊息」與「三秒後的節目預告」
    private data class Program(val welcome: String, val upcoming: String)

    private val handler = Handler(Looper.getMainLooper())
    private var pendingBroadcast: Runnable? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val channel = intent?.getStringExtra(EXTRA_CHANNEL).orEmpty()
        val program = PROGRAMS[channel]

        // 取消上一個頻道尚未送出的預告，避免切台後收到舊訊息
        pendingBroadcast?.let(handler::removeCallbacks)

        if (program == null) {
            // 未知頻道：沒有任何接收者會聽，直接結束 Service
            stopSelf()
            return START_NOT_STICKY
        }

        sendMessage(channel, program.welcome)
        pendingBroadcast = Runnable { sendMessage(channel, program.upcoming) }
            .also { handler.postDelayed(it, DELAY_MS) }

        // START_NOT_STICKY：被回收後重啟時 Intent 為 null，重啟也沒有意義
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        pendingBroadcast?.let(handler::removeCallbacks)
        super.onDestroy()
    }

    override fun onBind(intent: Intent): IBinder? = null

    // 發送廣播；setPackage 讓廣播只送給本 App，其他 App 收不到
    private fun sendMessage(channel: String, msg: String) {
        sendBroadcast(
            Intent(channel)
                .setPackage(packageName)
                .putExtra(EXTRA_MSG, msg)
        )
    }

    companion object {
        const val CHANNEL_MUSIC = "music"
        const val CHANNEL_NEWS = "new"
        const val CHANNEL_SPORT = "sport"
        const val EXTRA_CHANNEL = "channel"
        const val EXTRA_MSG = "msg"
        private const val DELAY_MS = 3_000L

        private val PROGRAMS = mapOf(
            CHANNEL_MUSIC to Program("歡迎來到音樂頻道", "即將播放本月TOP10音樂"),
            CHANNEL_NEWS to Program("歡迎來到新聞頻道", "即將為您提供獨家新聞"),
            CHANNEL_SPORT to Program("歡迎來到體育頻道", "即將播報本週NBA賽事"),
        )
    }
}
