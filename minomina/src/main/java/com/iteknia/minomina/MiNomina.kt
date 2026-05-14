package com.iteknia.minomina

import android.app.Application
import android.content.Context
import com.downloader.PRDownloader

class MiNomina: Application() {

    override fun onCreate() {
        super.onCreate()
        context = applicationContext
        PRDownloader.initialize(applicationContext)
    }

    companion object{
        enum class Env {
            DEV, QA, PROD
        }

        @JvmStatic
        lateinit var context : Context
        @JvmStatic
        val TAG = MiNomina::class.java.name
        @JvmStatic
        // Cambia SOLO este valor para switchear entorno de la app.
        private val CURRENT_ENV = Env.DEV

        // DEV: emulador Android Studio -> host local del PC
        private const val API_BASE_DEV = "http://10.0.2.2:8080/"
        private const val API_BASE_QA = "https://10.0.2.2:8080/"
        private const val API_BASE_PROD = "192.168.0.141"

        val API_BASE: String = when (CURRENT_ENV) {
            Env.DEV -> API_BASE_DEV
            Env.QA -> API_BASE_QA
            Env.PROD -> API_BASE_PROD
        }

        private const val API_BASE_INVTEK_DEV = "http://iteknia.ddnsgeek.com:8088"
        private const val API_BASE_INVTEK_QA = "http://iteknia.ddnsgeek.com:8088"
        private const val API_BASE_INVTEK_PROD = "http://iteknia.ddnsgeek.com:8087"

        val API_BASE_INVTEK: String = when (CURRENT_ENV) {
            Env.DEV -> API_BASE_INVTEK_DEV
            Env.QA -> API_BASE_INVTEK_QA
            Env.PROD -> API_BASE_INVTEK_PROD
        }
    }
}   