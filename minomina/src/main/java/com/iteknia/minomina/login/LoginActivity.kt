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
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.Api
import com.iteknia.minomina.api.ApiInvetek
import com.iteknia.minomina.api.Errors
import com.iteknia.minomina.api.Fields
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.leaveOfAbsence.LeaveOfAbsenceListActivity
import com.iteknia.minomina.menu.MainMenuActivity
import com.iteknia.minomina.payroll.PayrollActivity
import com.iteknia.minomina.utils.Utils

class LoginActivity : BaseActivity(), View.OnClickListener{

    override val tag = LoginActivity::class.java.simpleName
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager
    override val layoutId = R.layout.activity_login
    private var showPassword = false

    private lateinit var  passwordET : EditText
    private lateinit var  usernameET : EditText
    private lateinit var  showPasswordImg : TextView
    private lateinit var  loginType: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        passwordET = findViewById(R.id.passwordET)
        usernameET = findViewById(R.id.usernameET)
        showPasswordImg = findViewById(R.id.showPasswordImg)

        val versionTV = findViewById<TextView>(R.id.versionTV)
        val loginMsg = findViewById<TextView>(R.id.loginMsg)
        val loginBtn = findViewById<AppCompatButton>(R.id.loginBtn)

        versionTV.text = Utils.getFullVersion()

        loginType = intent.extras?.getString("loginType")!!

        if(loginType == "MiNomina")
            loginMsg.text = getString(R.string.login_to_continue_mi_nomina_msg)
        else
            loginMsg.text = getString(R.string.login_to_continue_invtek_msg)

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
        passwordET.setSelection(passwordET.getText().toString().length)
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
        if (passwordET.text.toString().trim().length < 8) {
            Utils.buildOkDialog(this, getString(R.string.password_length_error))
            return false
        }
        return true
    }

    private fun onHandleLogin() {
        if(loginType == "MiNomina")
            onLogin()
        else
            onInvtekLogin()
    }
    private fun onLogin() {
        if (checkData()) {
            isLoading()
            try {
                Api.login(this@LoginActivity,
                        usernameET.text.toString().trim(),
                        Utils.getSHA1(passwordET.text.toString()),
                        object : Api.RequestListener<JsonElement?> {

                            override fun onSuccess(response: JsonElement?) {
                                Utils.log(tag, response.toString())
                                Utils.saveLoginObject(response?.asJsonObject!!)
                                Utils.setPreference(Fields.USERNAME,
                                        usernameET.text.toString().trim())
                                launchMainActivity()
                            }

                            override fun onResponse() {
                                isDone()
                            }

                            override fun onError(error: String?) {
                                if (error == Errors.ERROR_ENTITY_NOT_EXISTS) {
                                    Utils.buildOkDialog(this@LoginActivity,
                                            getString(R.string.client_not_exists_error))
                                }
                            }
                        })
            } catch (e: Exception) {
                Utils.error(tag, e.message, e)
            }
        }
    }

    private fun onInvtekLogin() {

        //launchMainActivity()
        isLoading()
        try {

            ApiInvetek.login(this@LoginActivity,usernameET.text.toString().trim(),
                passwordET.text.toString(), object: ApiInvetek.RequestListener<JsonElement?> {
                    override fun onSuccess(response: JsonElement?) {
                        Utils.log(tag, response.toString())

                        val jwt = response?.asJsonObject?.get("userToken")?.asString
                        Utils.setPreference(Fields.JWT_INVTEK, jwt!!)
                        launchMainActivity()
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
                }
            )
//            Api.validateEmployee(this@LoginActivity,
//                    employeeNumber,
//                    object : Api.RequestListener<JsonElement?> {
//
//                        override fun onSuccess(response: JsonElement?) {
//                            Utils.log(tag, response.toString())
//                            val realm = Realm.getDefaultInstance()
//                            realm.beginTransaction()
//                            val currentUser = realm.createOrUpdateObjectFromJson(Employee::class.java, JSONObject(response.toString()))
//                            if (workCenterId != null && workCenterId.isNotEmpty())
//                                    currentUser.workCenterId = workCenterId
//                            realm.commitTransaction()
//                            Utils.setPreference(Constants.PREFERENCE_CURRENT_EMPLOYEE,  currentUser.NUMERO!!)
//                            launchMainActivity()
//                        }
//
//                        override fun onResponse() {
//                            isDone()
//                        }
//
//                        override fun onError(error: String?) {
//                            if (error == Errors.ERROR_ENTITY_NOT_EXISTS) {
//                                Utils.buildOkDialog(this@LoginActivity,
//                                        getString(R.string.client_not_exists_error))
//                            }
//                        }
//                    })
        } catch (e: Exception) {
            Utils.error(tag, e.message, e)
        }

    }

    private fun launchMainActivity() {
        finish()
        if(loginType == "MiNomina")
            startActivity(Intent(this, PayrollActivity::class.java))
        else
            startActivity(Intent(this, LeaveOfAbsenceListActivity::class.java))
    }

}