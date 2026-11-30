package com.example.lab12

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class MyService : Service() {

    // 用 Handler 做延遲，不必另開 Thread 再 sleep，也能隨時取消
    private val handler = Handler(Looper.getMainLooper())

    private val openSecActivity = Runnable {
        // 從 Service 啟動 Activity 需加上 FLAG_ACTIVITY_NEW_TASK
        startActivity(
            Intent(this, SecActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        // 工作完成後自行結束，避免 Service 一直留在背景
        stopSelf()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // 重複啟動時先取消舊的排程，確保只會開一次畫面
        handler.removeCallbacks(openSecActivity)
        handler.postDelayed(openSecActivity, DELAY_MS)
        // START_NOT_STICKY：被系統回收後不需重啟
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        // Service 結束時移除尚未執行的工作，避免記憶體洩漏
        handler.removeCallbacks(openSecActivity)
        super.onDestroy()
    }

    // 本例不需要與 Activity 綁定
    override fun onBind(intent: Intent): IBinder? = null

    companion object {
        private const val DELAY_MS = 3_000L
    }
}
