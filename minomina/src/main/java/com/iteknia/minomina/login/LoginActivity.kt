package com.iteknia.minomina.login

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.text.method.PasswordTransformationMethod
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.FragmentManager
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.ApiInvetek
import com.iteknia.minomina.api.Fields
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.menu.MainMenuActivity
import com.iteknia.minomina.utils.Utils

class LoginActivity : BaseActivity(), View.OnClickListener {

    override val tag = LoginActivity::class.java.simpleName
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager
    override val layoutId = R.layout.activity_login
    private var showPassword = false

    private lateinit var passwordET: EditText
    private lateinit var usernameET: EditText
    private lateinit var showPasswordImg: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Utils.isLoggedIn()) {
            startActivity(Intent(this, MainMenuActivity::class.java))
            finish()
            return
        }

        passwordET = findViewById(R.id.passwordET)
        usernameET = findViewById(R.id.usernameET)
        showPasswordImg = findViewById(R.id.showPasswordImg)

        val versionTV = findViewById<TextView>(R.id.versionTV)
        val loginMsg = findViewById<TextView>(R.id.loginMsg)
        val loginBtn = findViewById<AppCompatButton>(R.id.loginBtn)

        versionTV.text = Utils.getFullVersion()
        loginMsg.text = getString(R.string.login_app_msg)

        loginBtn.setOnClickListener(this)
        showPasswordImg.setOnClickListener(this)

        passwordET.setOnEditorActionListener { _, actionId, event ->
            if (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER ||
                actionId == EditorInfo.IME_ACTION_DONE
            ) {
                onHandleLogin()
                true
            } else
                false
        }
    }

    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.showPasswordImg -> onShowPassword()
            R.id.loginBtn -> onHandleLogin()
        }
    }

    private fun onShowPassword() {
        if (!showPassword) {
            showPassword = true
            passwordET.transformationMethod = null
            showPasswordImg.setText(R.string.hide_pass_hint)
        } else {
            showPassword = false
            passwordET.transformationMethod = PasswordTransformationMethod()
            showPasswordImg.setText(R.string.show_pass_hint)
        }
        passwordET.setSelection(passwordET.text.toString().length)
    }

    private fun checkUser(): Boolean {
        if (TextUtils.isEmpty(usernameET.text.toString().trim())) {
            Utils.buildOkDialog(this, getString(R.string.username_blank_error))
            return false
        }
        return true
    }

    private fun checkData(): Boolean {
        if (!checkUser()) return false
        if (passwordET.text.toString().trim().isBlank()) {
            Utils.buildOkDialog(this, getString(R.string.password_blank_error))
            return false
        }
        return true
    }

    private fun onHandleLogin() {
        if (!checkData()) return
        isLoading()
        val user = usernameET.text.toString().trim()
        val password = passwordET.text.toString()
        Utils.setPreference(Fields.USERNAME, user)

        ApiInvetek.login(this, user, password, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                val jwt = response?.asJsonObject?.get("userToken")?.asString
                if (jwt.isNullOrBlank()) {
                    Utils.buildOkDialog(this@LoginActivity, getString(R.string.client_not_exists_error))
                    isDone()
                    return
                }
                Utils.setPreference(Fields.JWT_INVTEK, jwt)
                loadEmployeeProfileAndContinue()
            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
                val msg = when {
                    error == "invalid_credentials" -> getString(R.string.client_not_exists_error)
                    !error.isNullOrBlank() -> error
                    else -> getString(R.string.client_not_exists_error)
                }
                Utils.buildOkDialog(this@LoginActivity, msg)
            }
        })
    }

    private fun loadEmployeeProfileAndContinue() {
        ApiInvetek.me(this, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                val name = response?.asJsonObject?.get("EMP_Nombre")?.asString
                Utils.saveEmployeeDisplayName(name)
                finishLoginFlow()
            }

            override fun onResponse() {}

            override fun onError(error: String?) {
                finishLoginFlow()
            }
        })
    }

    private fun finishLoginFlow() {
        registerFcmTokenForInvtek()
        isDone()
        launchMainMenu()
    }

    private fun registerFcmTokenForInvtek() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) return@addOnCompleteListener
            val fcmToken = task.result ?: return@addOnCompleteListener
            ApiInvetek.saveFcmToken(this, fcmToken, object : ApiInvetek.RequestListener<JsonElement?> {
                override fun onSuccess(response: JsonElement?) {
                    Utils.log(tag, "FCM token guardado (Invtek)")
                }

                override fun onResponse() {}

                override fun onError(error: String?) {}
            })
        }
    }

    private fun launchMainMenu() {
        finish()
        startActivity(Intent(this, MainMenuActivity::class.java))
    }
}
