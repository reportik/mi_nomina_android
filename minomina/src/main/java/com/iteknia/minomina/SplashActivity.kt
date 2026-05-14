package com.iteknia.minomina

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.fragment.app.FragmentManager
import com.iteknia.minomina.api.Fields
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
        Handler().postDelayed({ init() }, 2000)
    }

    private fun init() {
        finish()
        startActivity(Intent(this@SplashActivity, MainMenuActivity::class.java))

    }
}