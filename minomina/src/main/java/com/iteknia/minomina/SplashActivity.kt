package com.iteknia.minomina

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.fragment.app.FragmentManager
import com.google.firebase.messaging.FirebaseMessaging
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.login.LoginActivity
import com.iteknia.minomina.menu.MainMenuActivity
import com.iteknia.minomina.utils.Utils

class SplashActivity : BaseActivity() {

    override val tag: String
        get() = SplashActivity::class.java.name
    override val layoutId: Int
        get() = R.layout.activity_splash
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ensureNotificationPermission {
            logFcmToken()
            Handler(Looper.getMainLooper()).postDelayed({ init() }, 2000)
        }
    }

    private fun logFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM_TOKEN", "getToken falló", task.exception)
                return@addOnCompleteListener
            }
            val token = task.result
            Log.d("FCM_TOKEN", "Token: $token")
        }
    }

    private fun init() {
        finish()
        val next = if (Utils.isLoggedIn()) MainMenuActivity::class.java else LoginActivity::class.java
        startActivity(Intent(this@SplashActivity, next))
    }
}