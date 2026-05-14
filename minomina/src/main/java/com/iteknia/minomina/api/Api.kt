package com.iteknia.minomina.api

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Build.VERSION_CODES
import com.google.gson.JsonElement
import com.iteknia.minomina.MiNomina
import com.iteknia.minomina.R
import com.iteknia.minomina.utils.Constants
import com.iteknia.minomina.utils.Utils
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.io.IOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

private const val RESOURCE_LOGIN = "api/auth/login"
private const val RESOURCE_EMPLOYEES = "api/employees"
private const val RESOURCE_PAYROLLS = "api/payrolls"

private const val PATH_UPDATE_PASSWORD = "/updatePassword"
private const val PATH_EMPLOYEES = "/employees"
private const val PATH_DOWNLOAD_OR_VIEWED = "/downloadOrViewed"
private const val PATH_ACCEPT_OR_REJECT = "/acceptOrReject"
private const val PATH_UPDATE_FB_TOKEN = "/updateFBToken"
private const val PATH_NOTIFICATIONS = "/notifications"

private const val VAR_ID = "id"

var TAG: String = MiNomina.TAG.toString() + "API"

object Api {

    private val appContext: Context = MiNomina.context
    private val API_BASE: String = MiNomina.API_BASE

    private const val TIME_OUT_MINUTES = 10



    private var api: API
    private lateinit var client: OkHttpClient

    init {
        val retrofit: Retrofit = Retrofit.Builder()
            .baseUrl(API_BASE)
            .client(getClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        api = retrofit.create(API::class.java)
    }

    private fun getClient(): OkHttpClient {

        val logging = HttpLoggingInterceptor()
        logging.setLevel(HttpLoggingInterceptor.Level.BODY)
        val builder = OkHttpClient.Builder()
        client = builder.connectTimeout(TIME_OUT_MINUTES.toLong(), TimeUnit.MINUTES)
            .readTimeout(
                    TIME_OUT_MINUTES.toLong(),
                    TimeUnit.MINUTES
            )
            .addInterceptor(getInterceptor())
            .addInterceptor(logging)
            .build()

        return client
    }

    private fun getInterceptor(): Interceptor {
        return Interceptor { chain ->
            val original = chain.request()
            val builder: Request.Builder = original.newBuilder()
            builder
                .header("apiKey", "cR7BvKDhbWcQBDvZ73ptKMdrx9cwVUXn")
                .header("platform", "android")
                .header("app", Utils.getPackage())
                .header("version", java.lang.String.valueOf(Utils.getBuild()))
                .header("versionString", java.lang.String.valueOf(Utils.getVersion()))
                .header("language", "en")
                .header("token", Utils.getPreference(Fields.JWT))
                .header("device", Build.MANUFACTURER + " " + Build.MODEL)
                .header(
                        "osVersion",
                        Build.VERSION.RELEASE + " " + VERSION_CODES::class.java.fields[Build.VERSION.SDK_INT].name
                )
                .method(original.method, original.body)

            if (Utils.isConnected(appContext)) {
                builder.header("Cache-Control", "public, max-age=0")
            } else {
                builder.header(
                        "Cache-Control",
                        "public, only-if-cached, max-stale=" +
                                Constants.MAX_CACHE_STALE
                )
            }
            chain.proceed(builder.build())
        }
    }

    fun login(
            context: Context, username: String,
            password: String,
            listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "login")
        api.login(LoginRequest(username, password)).enqueue(ApiCallback(context, listener))
    }

    fun changePassword(
            context: Context, employeeNumber: String,
            password: String, newPassword: String,
            listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "changePassword")
        api.changePassword(ChangePasswordRequest(employeeNumber, password, newPassword))
                .enqueue(ApiCallback(context, listener))
    }

    fun getPayrolls(
            context: Context, listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "generatePayrolls")
        api.getPayrolls().enqueue(ApiCallback(context, listener))
    }

    fun onDownloadOrViewed(
        context: Context,
        payrollId: String,
        isViewed: Boolean,
        isDownloaded: Boolean,
        listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "onDownloadOrViewed")
        api.onDownloadOrViewed(payrollId, DownloadOrViewRequest(isViewed, isDownloaded))
            .enqueue(ApiCallback(context, listener))
    }

    fun onStatusChanged(
        context: Context,
        payrollId: String,
        status: String,
        observation: String?,
        listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "onStatusChanged")
        api.onStatusChanged(payrollId, StatusChangedRequest(status, observation))
            .enqueue(ApiCallback(context, listener))
    }

    fun registerFirebaseToken(token:String, listener: RequestListener<JsonElement?>) {

        Utils.log(TAG, "registerFirebaseToken")
        api.registerFirebaseToken(Utils.getPreference(Fields.USERNAME),
            FirebaseTokenRequest(token))
            .enqueue(ApiCallback(appContext, listener))
    }

    fun getNotifications(
        context: Context, listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "getNotifications")
        api.getNotifications().enqueue(ApiCallback(context, listener))
    }

    interface API {

        @POST(RESOURCE_LOGIN)
        fun login(@Body loginRequest: LoginRequest): Call<JsonElement?>

        @PUT(RESOURCE_EMPLOYEES + PATH_UPDATE_PASSWORD)
        fun changePassword(@Body changePasswordRequest: ChangePasswordRequest):
                Call<JsonElement?>

        @GET(RESOURCE_PAYROLLS + PATH_EMPLOYEES)
        fun getPayrolls(): Call<JsonElement?>

        @PUT("$RESOURCE_PAYROLLS$PATH_DOWNLOAD_OR_VIEWED/{$VAR_ID}")
        fun onDownloadOrViewed(@Path(VAR_ID)payrollId: String,
                               @Body downloadOrViewRequest: DownloadOrViewRequest):
                Call<JsonElement?>

        @PUT("$RESOURCE_PAYROLLS$PATH_ACCEPT_OR_REJECT/{$VAR_ID}")
        fun onStatusChanged(@Path(VAR_ID)payrollId: String,
                            @Body statusChangedRequest: StatusChangedRequest):
                Call<JsonElement?>

        @PUT("$RESOURCE_EMPLOYEES$PATH_UPDATE_FB_TOKEN/{$VAR_ID}")
        fun registerFirebaseToken(@Path(VAR_ID) employeeNumber: String,
                                  @Body firebaseTokenRequest: FirebaseTokenRequest): Call<JsonElement?>

        @GET(RESOURCE_EMPLOYEES + PATH_NOTIFICATIONS)
        fun getNotifications(): Call<JsonElement?>

    }

    interface RequestListener<T> {
        fun onSuccess(response: T)
        fun onResponse()
        fun onError(error: String?)
    }

    class ApiCallback<T>(var context: Context, var listener: RequestListener<T>) : Callback<T> {


        private var error = ""
        override fun onResponse(call: Call<T>, response: Response<T>) {

            Utils.log(TAG, "onResponse +++ " + response.raw())
            listener.onResponse()

            when {
                response.code() >= 500 -> {
                    Utils.buildNoCancelableDialog(context,
                            context.getString(R.string.under_maintenance_lbl),
                            object : Utils.OnDialogActionInteraction {
                                override fun onDialogAction() {
                                    listener.onError(null)
                                }
                            })
                }
                response.code() >= 400 -> {
                    try {
                        val body = String(response.errorBody()!!.bytes())
                        Utils.log(TAG, body)
                        val responseJson = JSONObject(body)
                        var errorCode = -1
                        var errorMessage: String? = null
                        if (responseJson.has("error")) {
                            val errorJson = responseJson.getJSONObject("error")
                            if(errorJson.has(Fields.CODE))
                                errorCode = errorJson.getInt(Fields.CODE)
                            errorMessage = errorJson.getString(Fields.MESSAGE)
                        }

                        if (response.code() == HttpURLConnection.HTTP_BAD_REQUEST) {
                            if (errorCode == Errors.ENTITY_ALREADY_EXISTS) {
                                error = Errors.ERROR_ENTITY_EXISTS
                            } else if (errorCode == Errors.ENTITY_DOES_NOT_EXISTS) {
                                error = Errors.ERROR_ENTITY_NOT_EXISTS
                            }
                        }
                        if (response.code() == HttpURLConnection.HTTP_UNAUTHORIZED) {
                            Utils.buildNoCancelableDialog(context,
                                    context.getString(R.string.session_expired_msg),
                                    object : Utils.OnDialogActionInteraction {
                                        override fun onDialogAction() {
                                            Utils.logout(context)
                                        }
                                    })
                        }
                        if (response.code() == Errors.STATUS_CODE_UNPROCESSABLE) {
                            if(errorCode == Errors.APP_NEEDS_UPDATE) {
                                Utils.buildNoCancelableDialog(context,
                                    context.getString(R.string.app_needs_update_msg),
                                    R.string.update_lbl,
                                    object : Utils.OnDialogActionInteraction {
                                        override fun onDialogAction() {
                                            val urlIntent = Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("http://iteknia.ddnsgeek.com/api/public/minomina.apk")
                                            )
                                            context.startActivity(urlIntent)
                                        }
                                    })
                            } else if (errorCode == Errors.CUSTOM_ERROR) {
                                Utils.buildOkDialog(context, errorMessage!!)
                            }
                        }
                        listener.onError(error)
                    } catch (e: JSONException) {
                        Utils.error(TAG, e.message, e)
                    } catch (e: IOException) {
                        Utils.error(TAG, e.message, e)
                    }
                }
                else -> {
                    listener.onSuccess(response.body()!!)
                }
            }
        }

        override fun onFailure(call: Call<T>, t: Throwable) {
            Utils.log(TAG, "onFailure")
            try {
                if (t is SocketTimeoutException) {
                    Utils.buildOkDialog(context, context.getString(R.string.error_timeout))
                } else if (t is ConnectException) {
                    Utils.buildNoCancelableDialog(context,
                            context.getString(R.string.under_maintenance_lbl),
                            object : Utils.OnDialogActionInteraction {
                                override fun onDialogAction() {
                                    listener.onError(null)
                                }
                            })
                } else {
                    Utils.error(TAG, t.message, t)
                    Utils.buildNoCancelableDialog(context,
                            context.getString(R.string.under_maintenance_lbl),
                            object : Utils.OnDialogActionInteraction {
                                override fun onDialogAction() {
                                    listener.onError(null)
                                }
                            })
                }
            } catch (e: Exception) {
                Utils.error(TAG, e.message, e)
                Utils.buildOkDialog(context, context.getString(R.string.error_timeout))
            }
            listener.onResponse()
        }

    }

    data class LoginRequest(var user: String, var password: String)
    data class ChangePasswordRequest(var employeeNumber: String, var password: String, var newPassword: String)
    data class DownloadOrViewRequest(var isViewed: Boolean, var isDownloaded: Boolean)
    data class StatusChangedRequest(var status: String, var observation: String?)
    data class FirebaseTokenRequest(var fbToken: String)

}