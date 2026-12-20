package com.example.notaku

import android.app.Application
import com.example.notaku.data.NoteStore

class NotaKuApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NoteStore.init(this)
    }
}
