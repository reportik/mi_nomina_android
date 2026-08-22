package com.iteknia.minomina.custom

import android.Manifest
import android.annotation.TargetApi
import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.fragment.app.FragmentManager
import com.iteknia.minomina.R
import com.iteknia.minomina.utils.Utils

abstract class BaseActivity : AppCompatActivity(),
    FragmentManager.OnBackStackChangedListener {

    abstract val tag : String
    abstract val layoutId : Int
    abstract val mySupportFragmentManager : FragmentManager
    private var loading: ProgressDialog? = null
    private val REQUEST_CODE_OVERLAY = 10000
    private val REQUESTCODE_PERMISSION = 300
    private var onPermissionsGranted: OnPermissionsGranted? = null
    private var feedback: AlertDialog? = null

    protected var toolbar: Toolbar? = null
    protected var title: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(layoutId)
        mySupportFragmentManager.addOnBackStackChangedListener(this)
        /*window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )*/
        //checkOverlayPermission()
    }


    protected open fun getToolbar() {
        toolbar = findViewById(R.id.toolbar)
        title = toolbar?.findViewById(R.id.textViewTitle)
    }

    override fun onBackStackChanged() {
        Utils.log(tag, "onBackStackChanged")
        if (mySupportFragmentManager.backStackEntryCount < 1) {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }
    }


    protected fun isLoading() {
        isLoading(R.string.general_loading_lbl)
    }

    protected fun isLoading(message: Int) {
        Utils.log(tag, "isLoading")
        if (loading != null && loading?.isShowing == true)
            loading?.dismiss()
        loading = ProgressDialog.show(
            this, "",
            getString(message), true
        )
        loading?.show()
    }

    protected fun isDone() {
        Utils.log(tag, "isOffline")
        if (loading != null)
            loading?.dismiss()
    }

    private fun checkOverlayPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT < 26) {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, getString(R.string.permissions_not_granted), Toast.LENGTH_LONG).show()
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivityForResult(intent, REQUEST_CODE_OVERLAY)
            }
        }
    }

    @TargetApi(Build.VERSION_CODES.M)
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_OVERLAY) {
            if (!Settings.canDrawOverlays(this)) {
                checkOverlayPermission()
            }
        }
    }

    protected fun checkPermissions(
        onPermissionsGranted: OnPermissionsGranted,
        vararg permissions: String
    ) {

        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && permissions != null) {
            this.onPermissionsGranted = onPermissionsGranted

            if (!hasPermissions(*permissions)) {
                this.onPermissionsGranted?.onNotPermissions()

            } else {
                if (this.onPermissionsGranted != null)
                    this.onPermissionsGranted?.onPermissionGranted()
            }
        } else
            onPermissionsGranted.onPermissionGranted()
    }

    protected fun requestPermissions(vararg permissions: String) {
        ActivityCompat.requestPermissions(this, permissions, REQUESTCODE_PERMISSION)
    }

    /**
     * Android 13+ (API 33): POST_NOTIFICATIONS es obligatorio para FCM en primer plano/background.
     */
    protected fun enableToolbarBackNavigation(titleText: String? = null) {
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            titleText?.let { title = it }
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateUpOrFinish()
            }
        })
    }

    protected fun navigateUpOrFinish() {
        if (!supportFragmentManager.popBackStackImmediate()) {
            finish()
        }
    }

    protected fun handleToolbarLogoutItem(item: MenuItem, onLogout: () -> Unit): Boolean {
        return when (item.itemId) {
            R.id.actionLogout -> {
                onLogout()
                true
            }
            android.R.id.home -> {
                navigateUpOrFinish()
                true
            }
            else -> false
        }
    }

    protected fun confirmLogout() {
        Utils.buildActionDialog(
            this,
            getString(R.string.logout_confirmation_msg),
            object : Utils.OnDialogActionInteraction {
                override fun onDialogAction() {
                    Utils.logout(this@BaseActivity)
                }
            })
    }

    protected fun ensureNotificationPermission(onFinished: () -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            onFinished()
            return
        }
        checkPermissions(object : OnPermissionsGranted {
            override fun onPermissionGranted() = onFinished()
            override fun onPermissionDenied() = onFinished()
            override fun onNotPermissions() {
                if (ActivityCompat.shouldShowRequestPermissionRationale(
                        this@BaseActivity,
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                ) {
                    AlertDialog.Builder(this@BaseActivity)
                        .setMessage(R.string.notification_permission_rationale)
                        .setPositiveButton(android.R.string.ok) { _, _ ->
                            requestPermissions(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        .setNegativeButton(android.R.string.cancel) { _, _ -> onFinished() }
                        .show()
                } else {
                    requestPermissions(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }, Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun hasPermissions(vararg permissions: String): Boolean {

        for (permission in permissions) {
            if (ActivityCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }
        return true
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        when (requestCode) {
            REQUESTCODE_PERMISSION -> {
                var allGranted = true
                for (grantResult in grantResults) {
                    if (grantResult != PackageManager.PERMISSION_GRANTED) {
                        allGranted = false
                        break
                    }
                }
                if (allGranted) {
                    if (this@BaseActivity.onPermissionsGranted != null)
                        this@BaseActivity.onPermissionsGranted?.onPermissionGranted()
                } else {
                    if (this@BaseActivity.onPermissionsGranted != null)
                        this@BaseActivity.onPermissionsGranted?.onPermissionDenied()
                }
            }
            else -> super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        }
    }

    interface OnPermissionsGranted {
        fun onPermissionGranted()
        fun onPermissionDenied()
        fun onNotPermissions()
    }
}