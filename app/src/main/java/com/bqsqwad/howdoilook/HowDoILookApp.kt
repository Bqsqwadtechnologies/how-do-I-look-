package com.bqsqwad.howdoilook

import android.app.Application

class HowDoILookApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Reminders.createChannel(this)
    }
}
