package com.infix.relearnservice

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Process
import android.util.Log
import android.widget.Toast
import java.lang.Exception

//xử lí công việc tuần tự
class ServiceCustom : Service() {
    private var handle: HandleCustom? = null

    //Cho phép gọi stopSelf
    private inner class HandleCustom(looper: Looper, private val callback: MessageResponse) :
        Handler(looper) {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            try {
                Thread.sleep(5000)
            } catch (e: Exception) {
                //Đánh dấu lại trạng thái bị ngắt
                Thread.currentThread().interrupt()
            }
            stopSelf(msg.arg1)
            callback.showToast("Service với mã: ${msg.arg1} đã dừng")
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("SVU", "Service create")
        HandlerThread("ThreadLoop", Process.THREAD_PRIORITY_BACKGROUND).apply {
            start()
            handle = HandleCustom(looper, object : MessageResponse {
                override fun showToast(msg: String) {
                    Toast.makeText(applicationContext, msg, Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("SVU", "Service onStartCommand")
        handle?.sendMessage(Message().apply {
            arg1 = startId
        })

        return START_STICKY
    }

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            Thread.sleep(2000)
        } catch (e: Exception) {
            //Đánh dấu lại trạng thái bị ngắt
            Thread.currentThread().interrupt()
        }
        Log.d("SVU", "Service destroy")
        Toast.makeText(applicationContext, "Service destroy", Toast.LENGTH_SHORT).show()
    }
}