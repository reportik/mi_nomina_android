package com.iteknia.minomina.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.os.Build
import android.os.Handler
import android.os.SystemClock
import android.text.Spannable
import android.text.SpannableString
import android.util.Log
import android.util.Pair
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.Transformation
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.iteknia.minomina.MiNomina
import com.iteknia.minomina.R
import com.iteknia.minomina.api.Api
import com.iteknia.minomina.api.Fields
import com.iteknia.minomina.login.LoginActivity

import java.io.IOException
import java.io.InputStream
import java.nio.charset.Charset
import java.security.MessageDigest
import java.util.*

@SuppressLint("StaticFieldLeak")
object Utils {

    @JvmStatic
    private val TAG = MiNomina.TAG + "UTILS"

    @JvmStatic
    fun toast(text: CharSequence) {
        Toast.makeText(MiNomina.context, text, Toast.LENGTH_SHORT).show()
    }

    /**
     * Logs a message using VERBOSE level.
     *
     * @param tag     Log tag
     * @param message Message to log
     */
    @JvmStatic
    fun log(tag: String, message: String) {
        Log.v(tag, message)
    }

    /**
     * Logs a message using DEBUG level.
     *
     * @param tag     Log tag
     * @param message Message to log
     */
    @JvmStatic
    fun debug(tag: String, message: String) {
        Log.d(tag, message)
    }

    /**
     * Logs a message using INFO level.
     *
     * @param tag     Log tag
     * @param message Message to log
     */
    @JvmStatic
    fun info(tag: String, message: String) {
        Log.i(tag, message)
    }

    /**
     * Logs a message using WARNING level.
     *
     * @param tag     Log tag
     * @param message Message to log
     */
    @JvmStatic
    fun warn(tag: String, message: String) {
        Log.w(tag, message)
    }

    /**
     * Logs a message using ERROR level.
     *
     * @param tag     Log tag
     * @param message Message to log
     * @param error   a throwable exception
     */
    @JvmStatic
    fun error(tag: String, message: String?, error: Throwable) {
        Log.e(tag, message, error)
    }

    @JvmStatic
    fun getVersion(): String {
        return try {
            MiNomina.context.packageManager
                .getPackageInfo(MiNomina.context.packageName, 0).versionName
        } catch (e: PackageManager.NameNotFoundException) {
            error(TAG, e.message, e)
            "-"
        }

    }

    @JvmStatic
    fun getBuild(): Int {
        return try {
            MiNomina.context.packageManager.getPackageInfo(
                MiNomina.context.packageName, 0
            ).versionCode
        } catch (e: PackageManager.NameNotFoundException) {
            Utils.error(TAG, e.message, e)
            -1
        }

    }

    @JvmStatic
    fun getPackage(): String {
        try {
            return MiNomina.context.getPackageManager().getPackageInfo(
                MiNomina.context.getPackageName(), 0
            ).packageName
        } catch (e: PackageManager.NameNotFoundException) {
            Utils.error(TAG, e.message, e)
            return "error"
        }

    }

    @JvmStatic
    fun getFullVersion(): String? {
        return try {
            "V" + getVersion() + "_B" + getBuild()
        } catch (e: java.lang.Exception) {
            error(TAG, e.message, e)
            "-"
        }
    }

    @JvmStatic
    fun isConnected(context: Context): Boolean {
        Utils.log(TAG, "isConnected")
        return Utils.isNetworkAvailable(context) || Utils.haveNetworkConnection(context)
    }

    /**
     * Checks if the device has internet access via Wi-Fi or Mobile Data
     *
     * @param context Context
     * @return true if connected, false otherwise
     */
    @JvmStatic
    fun haveNetworkConnection(context: Context): Boolean {
        var haveConnectedWifi = false
        var haveConnectedMobile = false

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = cm.allNetworkInfo
        for (ni in netInfo) {
            if (ni.typeName.equals("WIFI", ignoreCase = true))
                if (ni.isConnected)
                    haveConnectedWifi = true
            if (ni.typeName.equals("MOBILE", ignoreCase = true))
                if (ni.isConnected)
                    haveConnectedMobile = true
        }
        Utils.log(TAG, "wifi:$haveConnectedWifi mobile:$haveConnectedMobile")
        return haveConnectedWifi || haveConnectedMobile
    }

    /**
     * Checks for network availability
     *
     * @param context Context
     * @return true if connected, false otherwise
     */
    @JvmStatic
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetworkInfo = connectivityManager.activeNetworkInfo
        return activeNetworkInfo != null && activeNetworkInfo.isConnected
    }

    @JvmStatic
    fun getPreferenceBoolean(key: String): Boolean {
        return getPreferenceBoolean(key, false)
    }
    @JvmStatic
    fun getPreferenceBoolean(key: String, default: Boolean): Boolean {
        val sharedPref = MiNomina.context.getSharedPreferences(
            Constants.SHARED_PREFERENCES, Context.MODE_PRIVATE
        )
        return sharedPref.getBoolean(key, default)
    }
    @JvmStatic
    fun getPreferenceInt(key: String): Int {
        val sharedPref = MiNomina.context.getSharedPreferences(
            Constants.SHARED_PREFERENCES, Context.MODE_PRIVATE
        )
        return sharedPref.getInt(key, -1)
    }
    @JvmStatic
    fun getPreference(key: String): String {
        val sharedPref = MiNomina.context.getSharedPreferences(
            Constants.SHARED_PREFERENCES, Context.MODE_PRIVATE
        )
        return sharedPref.getString(key, "")!!
    }
    @JvmStatic
    fun getPreferenceLong(key: String): Long {
        val sharedPref = MiNomina.context.getSharedPreferences(
            Constants.SHARED_PREFERENCES, Context.MODE_PRIVATE
        )
        return sharedPref.getLong(key, -1)
    }
    @JvmStatic
    fun setPreference(key: String, value: String) {
        val sharedPref = MiNomina.context.getSharedPreferences(
            Constants.SHARED_PREFERENCES, Context.MODE_PRIVATE
        )
        val editor = sharedPref.edit()
        editor.putString(key, value)
        editor.apply()
    }
    @JvmStatic
    fun setPreference(key: String, value: Boolean) {
        val sharedPref = MiNomina.context.getSharedPreferences(
            Constants.SHARED_PREFERENCES, Context.MODE_PRIVATE
        )
        val editor = sharedPref.edit()
        editor.putBoolean(key, value)
        editor.apply()
    }
    @JvmStatic
    fun setPreference(key: String, value: Int) {
        val sharedPref = MiNomina.context.getSharedPreferences(
            Constants.SHARED_PREFERENCES, Context.MODE_PRIVATE
        )
        val editor = sharedPref.edit()
        editor.putInt(key, value)
        editor.apply()
    }
    @JvmStatic
    fun setPreference(key: String, value: Long) {
        val sharedPref = MiNomina.context.getSharedPreferences(
            Constants.SHARED_PREFERENCES, Context.MODE_PRIVATE
        )
        val editor = sharedPref.edit()
        editor.putLong(key, value)
        editor.apply()
    }
    @JvmStatic
    fun removePreference(key: String) {
        val sharedPref = MiNomina.context.getSharedPreferences(
            Constants.SHARED_PREFERENCES, Context.MODE_PRIVATE
        )
        val editor = sharedPref.edit()
        editor.remove(key)
        editor.apply()
    }

    @JvmStatic
    fun getJsonString(json: JsonObject, field: String?): String {
        return try {
            json[field].asString
        } catch (e: Exception) {
            ""
        }
    }

    @JvmStatic
    fun getJsonInt(json: JsonObject, field: String?): Int {
        return try {
            json[field].asInt
        } catch (e: Exception) {
            0
        }
    }

    @JvmStatic
    fun getJsonDouble(json: JsonObject, field: String?): Double {
        return try {
            json[field].asDouble
        } catch (e: Exception) {
            0.0
        }
    }

    @JvmStatic
    fun getJsonBoolean(json: JsonObject, field: String?): Boolean {
        return try {
            json[field].asBoolean
        } catch (e: Exception) {
            false
        }
    }

    @JvmStatic
    fun canShowDialog(context: Context?): Boolean {
        if (context == null) return false
        if (context !is Activity) return false
        if (context.isFinishing) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && context.isDestroyed) {
            return false
        }
        return true
    }

    @JvmStatic
    fun buildNoCancelableDialog(
        context: Context,
        message: String,
        listener: OnDialogActionInteraction
    ) {
        buildNoCancelableDialog(context, message, R.string.general_ok_lbl, listener)
    }

    @JvmStatic
    fun buildNoCancelableDialog(
        context: Context, message: String, buttonMsg: Int,
        listener: OnDialogActionInteraction
    ) {

        if (!canShowDialog(context)) return

        try {
            AlertDialog.Builder(context)
                .setCancelable(false)
                .setMessage(message)
                .setPositiveButton(buttonMsg) { dialog, id ->
                    dialog.dismiss()
                    listener.onDialogAction()
                }
                .create().show()
        } catch (e: Exception) {
            Utils.error(TAG, e.message, e)
        }

    }

    @JvmStatic
    fun buildOkDialog(context: Context?, message: String) {
        buildOkDialog(context, message, R.string.general_ok_lbl)
    }

    @JvmStatic
    fun buildOkDialog(context: Context?, message: String, buttonMsg: Int) {
        if (!canShowDialog(context)) return

        try {
            AlertDialog.Builder(context)
                .setMessage(message)
                .setPositiveButton(
                    buttonMsg,
                    DialogInterface.OnClickListener { dialog, id -> dialog.dismiss() })
                .create().show()
        } catch (e: Exception) {
            Utils.error(TAG, e.message, e)
        }
    }

    @JvmStatic
    fun buildActionDialog(context: Context, message: String, listener: OnDialogActionInteraction) {
        buildActionDialog(
            context,
            message,
            R.string.general_ok_lbl,
            R.string.general_cancel_lbl,
            listener
        )
    }

    @JvmStatic
    fun buildActionDialog(
        context: Context, message: String,
        positiveResourceMsg: Int, negativeResourceMsg: Int,
        listener: OnDialogActionInteraction
    ) {
        if (!canShowDialog(context)) return

        try {
            AlertDialog.Builder(context)
                .setMessage(message)
                .setNegativeButton(
                    negativeResourceMsg
                ) { dialog, which -> dialog.dismiss() }
                .setPositiveButton(positiveResourceMsg) { dialog, id ->
                    dialog.dismiss()
                    listener.onDialogAction()
                }
                .create().show()
        } catch (e: Exception) {
            Utils.error(TAG, e.message, e)
        }
    }

    @JvmStatic
    fun buildActionDialog(
        context: Context, message: String,
        positiveResourceMsg: Int, negativeResourceMsg: Int,
        listener: OnDialogMultipleInteraction

    ) {
        if (!canShowDialog(context)) return

        try {
            AlertDialog.Builder(context)
                .setMessage(message)
                .setNegativeButton(
                    negativeResourceMsg
                ) { dialog, which ->
                    listener.onDialogCancel()
                }
                .setPositiveButton(positiveResourceMsg) { dialog, id ->
                    dialog.dismiss()
                    listener.onDialogAction()
                }
                .create().show()
        } catch (e: Exception) {
            Utils.error(TAG, e.message, e)
        }
    }

    @JvmStatic
    fun setKeyboardFocus(primaryTextField: EditText) {
        Handler().postDelayed({
            primaryTextField.dispatchTouchEvent(
                MotionEvent.obtain(
                    SystemClock.uptimeMillis(),
                    SystemClock.uptimeMillis(),
                    MotionEvent.ACTION_DOWN,
                    0f,
                    0f,
                    0
                )
            )
            primaryTextField.dispatchTouchEvent(
                MotionEvent.obtain(
                    SystemClock.uptimeMillis(),
                    SystemClock.uptimeMillis(),
                    MotionEvent.ACTION_UP,
                    0f,
                    0f,
                    0
                )
            )
        }, 100)
    }

    @JvmStatic
    fun hideKeyboard(context: Context?, editText: EditText) {
        val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(editText.windowToken, 0)
    }


    @JvmStatic
    fun versionCompare(str1: String, str2: String): Int {
        val vals1 = str1.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        val vals2 = str2.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        var i = 0

        while (i < vals1.size && i < vals2.size && vals1[i] == vals2[i]) {
            i++
        }
        if (i < vals1.size && i < vals2.size) {
            val diff = Integer.valueOf(vals1[i]).compareTo(Integer.valueOf(vals2[i]))
            return Integer.signum(diff)
        }
        return Integer.signum(vals1.size - vals2.size)
    }

    @JvmStatic
    fun changeFragment(fragmentManager: FragmentManager, fragment: Fragment?, layout: Int) {
        fragmentManager.beginTransaction()
            .replace(layout, fragment!!, "")
            .addToBackStack(null)
            .commit()
    }

    @JvmStatic
    fun changeFragmentNoStack(fragmentManager: FragmentManager, fragment: Fragment?, layout: Int) {
        fragmentManager.beginTransaction()
            .replace(layout, fragment!!, "")
            .commit()
    }

    @JvmStatic
    fun refreshActionBar(activity: Activity) {
        activity.invalidateOptionsMenu()
    }

    @JvmStatic
    fun getSHA1(input: String): String {
        val HEX_CHARS = "0123456789ABCDEF"
        val bytes = MessageDigest
            .getInstance("SHA-1")
            .digest(input.toByteArray())
        val result = StringBuilder(bytes.size * 2)

        bytes.forEach {
            val i = it.toInt()
            result.append(HEX_CHARS[i shr 4 and 0x0f])
            result.append(HEX_CHARS[i and 0x0f])
        }

        return result.toString()
    }

    @JvmStatic
    fun isLoggedIn(): Boolean {
        return getPreference(Fields.JWT_INVTEK).isNotBlank()
    }

    @JvmStatic
    fun hasMiNominaSession(): Boolean {
        return isLoggedIn()
    }

    @JvmStatic
    fun saveEmployeeDisplayName(name: String?) {
        if (!name.isNullOrBlank()) {
            setPreference(Fields.EMPLOYEE_DISPLAY_NAME, name.trim())
        }
    }

    @JvmStatic
    fun getEmployeeDisplayName(): String {
        return getPreference(Fields.EMPLOYEE_DISPLAY_NAME)
    }

    @JvmStatic
    fun logout(context: Context) {
        removePreference(Fields.JWT)
        removePreference(Fields.JWT_INVTEK)
        removePreference(Fields.EMPLOYEE_DISPLAY_NAME)
        removePreference(Fields.USERNAME)
        val appContext = context.applicationContext
        val loginIntent = Intent(appContext, LoginActivity::class.java)
        loginIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        appContext.startActivity(loginIntent)
        if (context is Activity) {
            context.finish()
        }
    }

    @JvmStatic
    fun getUniqueId(): Int {
        return (Date().time / 1000L % Int.MAX_VALUE).toInt()
    }

    @JvmStatic
    fun saveLoginObject(loginObject: JsonObject) {
        setPreference(Fields.JWT, getJsonString(loginObject, Fields.JWT))
    }

    @JvmStatic
    fun expand(v: View) {
        val matchParentMeasureSpec =
            View.MeasureSpec.makeMeasureSpec((v.parent as View).width, View.MeasureSpec.EXACTLY)
        val wrapContentMeasureSpec =
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        v.measure(matchParentMeasureSpec, wrapContentMeasureSpec)
        val targetHeight = v.measuredHeight

        // Older versions of android (pre API 21) cancel animations for views with a height of 0.
        v.layoutParams.height = 1
        v.visibility = View.VISIBLE
        val a: Animation = object : Animation() {
            override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
                v.layoutParams.height =
                    if (interpolatedTime == 1f) ViewGroup.LayoutParams.WRAP_CONTENT else (targetHeight * interpolatedTime).toInt()
                v.requestLayout()
            }

            override fun willChangeBounds(): Boolean {
                return true
            }
        }

        // Expansion speed of 1dp/ms

        a.duration = (((targetHeight / v.context.resources.displayMetrics.density))/2).toInt().toLong()
        v.startAnimation(a)
    }

    @JvmStatic
    fun collapse(v: View) {
        val initialHeight = v.measuredHeight
        val a: Animation = object : Animation() {
            override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
                if (interpolatedTime == 1f) {
                    v.visibility = View.GONE
                } else {
                    v.layoutParams.height =
                        initialHeight - (initialHeight * interpolatedTime).toInt()
                    v.requestLayout()
                }
            }

            override fun willChangeBounds(): Boolean {
                return true
            }
        }

        // Collapse speed of 1dp/ms
        a.duration = (((initialHeight / v.context.resources.displayMetrics.density))/2).toInt().toLong()
        v.startAnimation(a)
    }

    @JvmStatic
    fun getCustomString(text: String): SpannableString? {
        val boldPairList: MutableList<Pair<Int, Int>> = ArrayList()
        run {
            var i = 1
            var start = -1
            while (i < text.length) {
                if (text[i] == '*' && text[i - 1] == '*') {
                    start = if (start > 0) {
                        boldPairList.add(Pair(start, i - 2))
                        -1
                    } else {
                        i + 1
                    }
                }
                i++
            }
        }
        val result = SpannableString(text.replace("\\*\\*".toRegex(), ""))
        for (i in boldPairList.indices) {
            val boldPair = boldPairList[i]
            result.setSpan(
                Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD), boldPair.first - 2 - i * 4,
                boldPair.second - 1 - i * 4, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        return result
    }

    @JvmStatic
    fun loadJSONFromAsset(filename: String): String? {
        var json: String? = null
        json = try {
            val `is`: InputStream = MiNomina.context.getAssets().open(filename)
            val size: Int = `is`.available()
            val buffer = ByteArray(size)
            `is`.read(buffer)
            `is`.close()
            String(buffer, Charset.forName("UTF-8"))
        } catch (ex: IOException) {
            ex.printStackTrace()
            return null
        }
        return json
    }

    fun registerFirebaseToken() {
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener(OnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w(TAG, "Fetching FCM registration token failed", task.exception)
                    return@OnCompleteListener
                }
                val token = task.result!!
                Api.registerFirebaseToken(token, object : Api.RequestListener<JsonElement?> {
                    override fun onSuccess(response: JsonElement?) {
                        log("FIREBASE TOKEN REGISTERED", token)
                        setPreference(Constants.PREFERENCE_FIREBASE_TOKEN_REGISTERED, true)
                    }

                    override fun onResponse() {}
                    override fun onError(error: String?) {}
                })
            })
    }

    interface OnDialogActionInteraction {
        fun onDialogAction()
    }

    interface OnDialogMultipleInteraction {
        fun onDialogAction()
        fun onDialogCancel()
    }

}