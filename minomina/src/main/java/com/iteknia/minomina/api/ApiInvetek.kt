package com.iteknia.minomina.api

import android.content.Context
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
import java.net.SocketTimeoutException
import java.util.*
import java.util.concurrent.TimeUnit

private const val RESOURCE_API = "api"

private const val PATH_LOGIN = "/login"
private const val PATH_HOME = "/home"
private const val PATH_HUMAN_CAPITAL = "/capital-humano/permisos"
private const val PATH_HUMAN_CAPITAL_LEAVE_UPDATE = "/capital-humano/permisos-update"
private const val PATH_HUMAN_CAPITAL_LEAVE_DELETE = "/capital-humano/permisos-delete"
private const val PATH_HUMAN_CAPITAL_TYPES = "/capital-humano/permisos/tipos"


private const val QUERY_USER = "user"
private const val QUERY_PASS = "password"

var INVTEK_TAG: String = MiNomina.TAG.toString() + "API"

object ApiInvetek {

    private val appContext: Context = MiNomina.context
    private val API_BASE: String = MiNomina.API_BASE_INVTEK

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
                .header("Accept", "application/json")
                .header("apiKey", "bc853qwwd95r253a2nytv9gaeamhe2he")
                .header("platform", "android")
                .header("app", Utils.getPackage())
                .header("version", java.lang.String.valueOf(Utils.getBuild()))
                .header("versionString", java.lang.String.valueOf(Utils.getVersion()))
                .header("language", "es")
                //.header("token", Utils.getPreference(Fields.JWT))
                .header("Authorization", "Bearer ${Utils.getPreference(Fields.JWT_INVTEK)}")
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


    //INVTEK
    fun login(
        context: Context,
        employeeNumber: String,
        password: String,
        listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "login")
        api.login(employeeNumber, password)
            .enqueue(ApiCallback(context, listener))
    }

    fun me(
        context: Context,
        listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "me")
        api.me().enqueue(ApiCallback(context, listener))
    }


    fun getLeaveOfAbsences(
        context: Context,
        listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "getLeaveOfAbsences")
        api.getLeaveOfAbsences().enqueue(ApiCallback(context, listener))
    }

    fun getLeaveOfAbsencesTypes(
        context: Context,
        listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "getLeaveOfAbsencesTypes")
        api.getLeaveOfAbsencesTypes().enqueue(ApiCallback(context, listener))
    }

    fun saveLeaveOfAbsences(
        context: Context,
        leaveOfAbsenceRequest: LeaveOfAbsenceRequest,
        listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "saveLeaveOfAbsences")
        api.saveLeaveOfAbsence(
            leaveOfAbsenceRequest.incidenciaId,
            leaveOfAbsenceRequest.fechaHoraInicio,
            leaveOfAbsenceRequest.fechaHoraTermino,
            leaveOfAbsenceRequest.descripcion
        ).enqueue(ApiCallback(context, listener))
    }

    fun updateLeaveOfAbsences(
        context: Context,
        leaveOfAbsenceId: String,
        leaveOfAbsenceRequest: LeaveOfAbsenceRequest,
        listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "updateLeaveOfAbsences")
        api.updateLeaveOfAbsence(
            leaveOfAbsenceId,
            leaveOfAbsenceRequest.incidenciaId,
            leaveOfAbsenceRequest.fechaHoraInicio,
            leaveOfAbsenceRequest.fechaHoraTermino,
            leaveOfAbsenceRequest.descripcion
        ).enqueue(ApiCallback(context, listener))
    }

    fun deleteLeaveOfAbsences(
        context: Context,
        leaveOfAbsenceId: String,
        listener: RequestListener<JsonElement?>
    ) {

        Utils.log(TAG, "deleteLeaveOfAbsences")
        api.deleteLeaveOfAbsence(
            leaveOfAbsenceId
        ).enqueue(ApiCallback(context, listener))
    }
    interface API {



        ///INVTEK

        @POST("$RESOURCE_API$PATH_LOGIN")
        fun login(@Query(QUERY_USER) user: String,
                    @Query(QUERY_PASS) password: String): Call<JsonElement?>

        @GET("$RESOURCE_API$PATH_HOME")
        fun me(): Call<JsonElement?>

        @GET("$RESOURCE_API$PATH_HUMAN_CAPITAL")
        fun getLeaveOfAbsences(): Call<JsonElement?>

        @GET("$RESOURCE_API$PATH_HUMAN_CAPITAL_TYPES")
        fun getLeaveOfAbsencesTypes(): Call<JsonElement?>


        @FormUrlEncoded
        @POST("$RESOURCE_API$PATH_HUMAN_CAPITAL")
        fun saveLeaveOfAbsence(
            @Field("incidenciaId")incidenciaId: String,
            @Field("fechaHoraInicio")fechaHoraInicio: String,
            @Field("fechaHoraTermino")fechaHoraTermino: String,
            @Field("descripcion")descripcion: String): Call<JsonElement?>

        @FormUrlEncoded
        @POST("$RESOURCE_API$PATH_HUMAN_CAPITAL_LEAVE_UPDATE")
        fun updateLeaveOfAbsence(
            @Field("id")id: String,
            @Field("incidenciaId")incidenciaId: String,
            @Field("fechaHoraInicio")fechaHoraInicio: String,
            @Field("fechaHoraTermino")fechaHoraTermino: String,
            @Field("descripcion")descripcion: String): Call<JsonElement?>
        @FormUrlEncoded
        @POST("$RESOURCE_API$PATH_HUMAN_CAPITAL_LEAVE_DELETE")
        fun deleteLeaveOfAbsence(
            @Field("id")id: String): Call<JsonElement?>
    }

    data class LeaveOfAbsenceRequest(val incidenciaId: String,
                                     val fechaHoraInicio: String,
                                     val fechaHoraTermino: String,
                                     val descripcion: String)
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
/*                        if (responseJson.has("error")) {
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
                             if (errorCode == Errors.CUSTOM_ERROR) {
                                Utils.buildOkDialog(context, errorMessage!!)
                            }
                        }*/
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

}