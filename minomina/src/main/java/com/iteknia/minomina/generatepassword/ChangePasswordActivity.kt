package com.iteknia.minomina.generatepassword

import android.os.Bundle
import android.text.TextUtils
import android.text.method.PasswordTransformationMethod
import android.view.KeyEvent
import android.view.MenuItem
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.FragmentManager
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.Api
import com.iteknia.minomina.api.Errors
import com.iteknia.minomina.api.Fields
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.utils.Utils

class ChangePasswordActivity: BaseActivity(), View.OnClickListener {

    override val tag: String
        get() = ChangePasswordActivity::class.java.name
    override val layoutId: Int
        get() = R.layout.activity_change_password
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager

    private var showCurrentPassword = false
    private var showPassword = false
    private var showConfirmPassword = false

    private lateinit var  currentPasswordET : EditText
    private lateinit var  passwordET : EditText
    private lateinit var  confirmPasswordET : EditText
    private lateinit var  showCurrentPasswordImg : TextView
    private lateinit var  showPasswordImg : TextView
    private lateinit var  showConfirmPasswordImg : TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        currentPasswordET = findViewById(R.id.currentPasswordET)
        passwordET = findViewById(R.id.passwordET)
        confirmPasswordET = findViewById(R.id.confirmPasswordET)
        showCurrentPasswordImg = findViewById(R.id.showCurrentPasswordImg)
        showPasswordImg = findViewById(R.id.showPasswordImg)
        showConfirmPasswordImg = findViewById(R.id.showConfirmPasswordImg)

        val generatePassBtn = findViewById<AppCompatButton>(R.id.generatePassBtn)


        generatePassBtn.setOnClickListener(this)
        showCurrentPasswordImg.setOnClickListener(this)
        showPasswordImg.setOnClickListener(this)
        showConfirmPasswordImg.setOnClickListener(this)

        confirmPasswordET.setOnEditorActionListener { _, actionId, event ->
            if (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER ||
                    actionId == EditorInfo.IME_ACTION_DONE
            ) {
                onGeneratePassword()
                true
            } else
                false
        }

        getToolbar()
        setupActionBar()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> onBackPressed()
        }
        return true
    }

    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.showPasswordImg -> onShowPassword()
            R.id.showCurrentPasswordImg -> onShowCurrentPassword()
            R.id.showConfirmPasswordImg -> onShowConfirmPassword()
            R.id.generatePassBtn -> onGeneratePassword()
        }
    }

    private fun setupActionBar() {
        Utils.log(tag, "setupActionBar")
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar ?: return
        actionBar.setDisplayHomeAsUpEnabled(true)
        actionBar.setDisplayShowHomeEnabled(true)
        actionBar.elevation = 5f
        actionBar.setDisplayShowTitleEnabled(false)
        title?.text = getString(R.string.generate_pass_title)
    }

    private fun onShowCurrentPassword() {
        if (!showCurrentPassword) {
            showCurrentPassword = true
            currentPasswordET.transformationMethod = null
            showCurrentPasswordImg.setText(R.string.hide_pass_hint)
        } else {
            showCurrentPassword = false
            currentPasswordET.transformationMethod = PasswordTransformationMethod()
            showCurrentPasswordImg.setText(R.string.show_pass_hint)
        }
        currentPasswordET.setSelection(currentPasswordET.getText().toString().length)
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

    private fun onShowConfirmPassword() {
        if (!showConfirmPassword) {
            showConfirmPassword = true
            confirmPasswordET.transformationMethod = null
            showConfirmPasswordImg.setText(R.string.hide_pass_hint)
        } else {
            showConfirmPassword = false
            confirmPasswordET.transformationMethod = PasswordTransformationMethod()
            showConfirmPasswordImg.setText(R.string.show_pass_hint)
        }
        confirmPasswordET.setSelection(confirmPasswordET.getText().toString().length)
    }

    private fun checkData(): Boolean {

        if (currentPasswordET.text.toString().trim().isBlank()) {
            Utils.buildOkDialog(this, getString(R.string.current_password_blank_error))
            return false
        }

        if (passwordET.text.toString().trim().isBlank()) {
            Utils.buildOkDialog(this, getString(R.string.password_blank_error))
            return false
        }
        if (passwordET.text.toString().trim().length < 8) {
            Utils.buildOkDialog(this, getString(R.string.password_length_error))
            return false
        }
        if(passwordET.text.toString().trim() != confirmPasswordET.text.toString().trim()) {
            Utils.buildOkDialog(this, getString(R.string.password_not_match_error))
            return false
        }
        return true
    }

    private fun onGeneratePassword() {
        if(checkData()) {
            isLoading()
            try {
                Api.changePassword(this,
                        Utils.getPreference(Fields.USERNAME),
                        Utils.getSHA1(currentPasswordET.text.toString()),
                        Utils.getSHA1(passwordET.text.toString()),
                        object : Api.RequestListener<JsonElement?> {
                            override fun onSuccess(response: JsonElement?) {
                                Utils.log(tag, response.toString())
                                Utils.buildNoCancelableDialog(this@ChangePasswordActivity,
                                        getString(R.string.password_generated_successfully),
                                        object : Utils.OnDialogActionInteraction {
                                            override fun onDialogAction() {
                                                finish()
                                            }
                                        })
                            }

                            override fun onResponse() {
                                isDone()
                            }

                            override fun onError(error: String?) {
                                if (error == Errors.ERROR_ENTITY_NOT_EXISTS) {
                                    Utils.buildOkDialog(this@ChangePasswordActivity,
                                            getString(R.string.generate_client_not_exists_error))
                                }
                            }
                        })
            } catch (e: Exception) {
                Utils.error(tag, e.message, e)
            }

        }
    }
}