package com.iteknia.minomina.api

import android.content.Context
import android.os.Build
import android.os.Build.VERSION_CODES
import com.google.gson.Gson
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

private const val RESOURCE_API = "api"

private const val PATH_LOGIN = "/login"
private const val PATH_HOME = "/home"
private const val PATH_SAVE_FCM_TOKEN = "/guarda-token"
private const val PATH_HUMAN_CAPITAL = "/capital-humano/permisos/mis-registros"
private const val PATH_HUMAN_CAPITAL_CREATE = "/capital-humano/permisos/crear"
private const val PATH_HUMAN_CAPITAL_DELETE = "/capital-humano/permisos/eliminar"
private const val PATH_HUMAN_CAPITAL_TYPES = "/capital-humano/permisos/tipos"
private const val PATH_HUMAN_CAPITAL_SUMMARY = "/capital-humano/permisos/resumen"
private const val PATH_HUMAN_CAPITAL_VACATIONS = "/capital-humano/permisos/vacaciones-disponibles"
private const val PATH_HUMAN_CAPITAL_PROFILE = "/capital-humano/mi-perfil"
private const val PATH_HUMAN_CAPITAL_PROFILE_CHANGES = "/capital-humano/mi-perfil/solicitar-cambios"
private const val PATH_CHANGE_PASSWORD = "/capital-humano/change-password"
private const val PATH_NOMINA_MIS_RECIBOS = "/capital-humano/nomina/mis-recibos"
private const val PATH_NOMINA_ESTATUS = "/capital-humano/nomina/recibos"
private const val PATH_NOMINA_VISTO_DESCARGADO = "/capital-humano/nomina/recibos"
private const val PATH_NOTIFICACIONES = "/notificaciones"
private const val PATH_NOTIFICACIONES_UNREAD = "/notificaciones/unread-count"
private const val PATH_NOTIFICACIONES_READ_ALL = "/notificaciones/read-all"
private const val PATH_NOTIFICACIONES_READ = "/notificaciones"
private const val PATH_NOTIFICACIONES_DELETE_ALL = "/notificaciones/all"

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

    fun parseApiResponse(response: JsonElement?): ApiResponseResult {
        val obj = response?.asJsonObject ?: return ApiResponseResult(true, null)
        val status = obj.get("Status")?.asString
        if (status == null) {
            return ApiResponseResult(true, null)
        }
        val mensaje = obj.get("Mensaje")?.asString
        return if (status.equals("Valido", ignoreCase = true)) {
            ApiResponseResult(true, mensaje)
        } else {
            ApiResponseResult(false, mensaje)
        }
    }

    data class ApiResponseResult(val isValid: Boolean, val mensaje: String?)

    private fun getClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor()
        logging.setLevel(HttpLoggingInterceptor.Level.BODY)
        val builder = OkHttpClient.Builder()
        client = builder.connectTimeout(TIME_OUT_MINUTES.toLong(), TimeUnit.MINUTES)
            .readTimeout(TIME_OUT_MINUTES.toLong(), TimeUnit.MINUTES)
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
                    "public, only-if-cached, max-stale=" + Constants.MAX_CACHE_STALE
                )
            }
            chain.proceed(builder.build())
        }
    }

    fun login(
        context: Context,
        employeeNumber: String,
        password: String,
        listener: RequestListener<JsonElement?>
    ) {
        Utils.log(TAG, "login")
        api.login(employeeNumber, password).enqueue(ApiCallback(context, listener))
    }

    fun me(context: Context, listener: RequestListener<JsonElement?>) {
        Utils.log(TAG, "me")
        api.me().enqueue(ApiCallback(context, listener))
    }

    fun saveFcmToken(
        context: Context,
        token: String,
        listener: RequestListener<JsonElement?>
    ) {
        Utils.log(TAG, "saveFcmToken")
        api.saveFcmToken(token, "mi-nomina").enqueue(ApiCallback(context, listener))
    }

    fun getLeaveOfAbsences(context: Context, listener: RequestListener<JsonElement?>) {
        Utils.log(TAG, "getLeaveOfAbsences")
        api.getLeaveOfAbsences().enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun getLeaveOfAbsencesSummary(context: Context, listener: RequestListener<JsonElement?>) {
        Utils.log(TAG, "getLeaveOfAbsencesSummary")
        api.getLeaveOfAbsencesSummary().enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun getVacacionesDisponibles(context: Context, listener: RequestListener<JsonElement?>) {
        Utils.log(TAG, "getVacacionesDisponibles")
        api.getVacacionesDisponibles().enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun getLeaveOfAbsencesTypes(context: Context, listener: RequestListener<JsonElement?>) {
        Utils.log(TAG, "getLeaveOfAbsencesTypes")
        api.getLeaveOfAbsencesTypes().enqueue(ApiCallback(context, listener, validateStatus = true))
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
        ).enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun deleteLeaveOfAbsences(
        context: Context,
        leaveOfAbsenceId: String,
        accion: String,
        listener: RequestListener<JsonElement?>
    ) {
        Utils.log(TAG, "deleteLeaveOfAbsences")
        api.deleteLeaveOfAbsence(leaveOfAbsenceId, accion)
            .enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun getProfile(context: Context, listener: RequestListener<JsonElement?>) {
        Utils.log(TAG, "getProfile")
        api.getProfile().enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun submitProfileChanges(
        context: Context,
        changes: List<com.iteknia.minomina.models.ProfileChange>,
        listener: RequestListener<JsonElement?>
    ) {
        Utils.log(TAG, "submitProfileChanges")
        val cambiosJson = Gson().toJson(changes)
        api.submitProfileChanges(cambiosJson)
            .enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun changePassword(
        context: Context,
        currentPassword: String,
        newPassword: String,
        confirmation: String,
        listener: RequestListener<JsonElement?>
    ) {
        Utils.log(TAG, "changePassword")
        api.changePassword(currentPassword, newPassword, confirmation)
            .enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun getPayrolls(context: Context, listener: RequestListener<JsonElement?>) {
        Utils.log(TAG, "getPayrolls")
        api.getPayrolls().enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun onDownloadOrViewed(
        context: Context,
        payrollId: String,
        isViewed: Boolean,
        isDownloaded: Boolean,
        listener: RequestListener<JsonElement?>
    ) {
        Utils.log(TAG, "onDownloadOrViewed")
        api.onDownloadOrViewed(payrollId, isViewed, isDownloaded)
            .enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun onStatusChanged(
        context: Context,
        payrollId: String,
        status: String,
        observation: String?,
        listener: RequestListener<JsonElement?>
    ) {
        Utils.log(TAG, "onStatusChanged")
        api.onStatusChanged(payrollId, status, observation)
            .enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun getNotifications(context: Context, listener: RequestListener<JsonElement?>) {
        Utils.log(TAG, "getNotifications")
        api.getNotifications().enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun getUnreadNotificationsCount(context: Context, listener: RequestListener<JsonElement?>) {
        Utils.log(TAG, "getUnreadNotificationsCount")
        api.getUnreadNotificationsCount()
            .enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun markNotificationAsRead(
        context: Context,
        notificationId: String,
        listener: RequestListener<JsonElement?>
    ) {
        Utils.log(TAG, "markNotificationAsRead")
        api.markNotificationAsRead(notificationId)
            .enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun markAllNotificationsAsRead(context: Context, listener: RequestListener<JsonElement?>) {
        Utils.log(TAG, "markAllNotificationsAsRead")
        api.markAllNotificationsAsRead()
            .enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun deleteNotification(
        context: Context,
        notificationId: String,
        listener: RequestListener<JsonElement?>
    ) {
        Utils.log(TAG, "deleteNotification")
        api.deleteNotification(notificationId)
            .enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    fun deleteAllNotifications(context: Context, listener: RequestListener<JsonElement?>) {
        Utils.log(TAG, "deleteAllNotifications")
        api.deleteAllNotifications()
            .enqueue(ApiCallback(context, listener, validateStatus = true))
    }

    interface API {
        @POST("$RESOURCE_API$PATH_LOGIN")
        fun login(
            @Query(QUERY_USER) user: String,
            @Query(QUERY_PASS) password: String
        ): Call<JsonElement?>

        @GET("$RESOURCE_API$PATH_HOME")
        fun me(): Call<JsonElement?>

        @FormUrlEncoded
        @POST("$RESOURCE_API$PATH_SAVE_FCM_TOKEN")
        fun saveFcmToken(
            @Field("token") token: String,
            @Field("app") app: String
        ): Call<JsonElement?>

        @GET("$RESOURCE_API$PATH_HUMAN_CAPITAL")
        fun getLeaveOfAbsences(): Call<JsonElement?>

        @GET("$RESOURCE_API$PATH_HUMAN_CAPITAL_SUMMARY")
        fun getLeaveOfAbsencesSummary(): Call<JsonElement?>

        @GET("$RESOURCE_API$PATH_HUMAN_CAPITAL_VACATIONS")
        fun getVacacionesDisponibles(): Call<JsonElement?>

        @GET("$RESOURCE_API$PATH_HUMAN_CAPITAL_TYPES")
        fun getLeaveOfAbsencesTypes(): Call<JsonElement?>

        @FormUrlEncoded
        @POST("$RESOURCE_API$PATH_HUMAN_CAPITAL_CREATE")
        fun saveLeaveOfAbsence(
            @Field("incidenciaId") incidenciaId: String,
            @Field("fechaHoraInicio") fechaHoraInicio: String,
            @Field("fechaHoraTermino") fechaHoraTermino: String,
            @Field("descripcion") descripcion: String
        ): Call<JsonElement?>

        @FormUrlEncoded
        @POST("$RESOURCE_API$PATH_HUMAN_CAPITAL_DELETE")
        fun deleteLeaveOfAbsence(
            @Field("id") id: String,
            @Field("accion") accion: String
        ): Call<JsonElement?>

        @GET("$RESOURCE_API$PATH_HUMAN_CAPITAL_PROFILE")
        fun getProfile(): Call<JsonElement?>

        @FormUrlEncoded
        @POST("$RESOURCE_API$PATH_HUMAN_CAPITAL_PROFILE_CHANGES")
        fun submitProfileChanges(
            @Field("cambios") cambios: String
        ): Call<JsonElement?>

        @FormUrlEncoded
        @POST("$RESOURCE_API$PATH_CHANGE_PASSWORD")
        fun changePassword(
            @Field("current_password") currentPassword: String,
            @Field("password") password: String,
            @Field("password_confirmation") passwordConfirmation: String
        ): Call<JsonElement?>

        @GET("$RESOURCE_API$PATH_NOMINA_MIS_RECIBOS")
        fun getPayrolls(): Call<JsonElement?>

        @FormUrlEncoded
        @POST("$RESOURCE_API$PATH_NOMINA_ESTATUS/{id}/estatus")
        fun onStatusChanged(
            @Path("id") payrollId: String,
            @Field("status") status: String,
            @Field("observation") observation: String?
        ): Call<JsonElement?>

        @FormUrlEncoded
        @POST("$RESOURCE_API$PATH_NOMINA_VISTO_DESCARGADO/{id}/visto-descargado")
        fun onDownloadOrViewed(
            @Path("id") payrollId: String,
            @Field("isViewed") isViewed: Boolean,
            @Field("isDownloaded") isDownloaded: Boolean
        ): Call<JsonElement?>

        @GET("$RESOURCE_API$PATH_NOTIFICACIONES")
        fun getNotifications(): Call<JsonElement?>

        @GET("$RESOURCE_API$PATH_NOTIFICACIONES_UNREAD")
        fun getUnreadNotificationsCount(): Call<JsonElement?>

        @POST("$RESOURCE_API$PATH_NOTIFICACIONES_READ/{id}/read")
        fun markNotificationAsRead(@Path("id") notificationId: String): Call<JsonElement?>

        @POST("$RESOURCE_API$PATH_NOTIFICACIONES_READ_ALL")
        fun markAllNotificationsAsRead(): Call<JsonElement?>

        @DELETE("$RESOURCE_API$PATH_NOTIFICACIONES/{id}")
        fun deleteNotification(@Path("id") notificationId: String): Call<JsonElement?>

        @DELETE("$RESOURCE_API$PATH_NOTIFICACIONES_DELETE_ALL")
        fun deleteAllNotifications(): Call<JsonElement?>
    }

    data class LeaveOfAbsenceRequest(
        val incidenciaId: String,
        val fechaHoraInicio: String,
        val fechaHoraTermino: String,
        val descripcion: String
    )

    interface RequestListener<T> {
        fun onSuccess(response: T)
        fun onResponse()
        fun onError(error: String?)
    }

    class ApiCallback<T>(
        var context: Context,
        var listener: RequestListener<T>,
        private val validateStatus: Boolean = false
    ) : Callback<T> {

        private var error = ""

        override fun onResponse(call: Call<T>, response: Response<T>) {
            Utils.log(TAG, "onResponse +++ " + response.raw())
            listener.onResponse()

            when {
                response.code() >= 500 -> {
                    val serverMessage = extractErrorBodyMessage(response)
                    Utils.log(TAG, "HTTP ${response.code()} ${response.message()} $serverMessage")
                    listener.onError(serverMessage ?: context.getString(R.string.server_error_msg))
                }
                response.code() == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                    handleUnauthorized(call, response)
                }
                response.code() >= 400 -> {
                    try {
                        val body = String(response.errorBody()!!.bytes())
                        Utils.log(TAG, body)
                        val responseJson = JSONObject(body)
                        listener.onError(extractErrorMessage(responseJson))
                    } catch (e: JSONException) {
                        Utils.error(TAG, e.message, e)
                        listener.onError(null)
                    } catch (e: IOException) {
                        Utils.error(TAG, e.message, e)
                        listener.onError(null)
                    }
                }
                else -> {
                    val body = response.body()
                    if (validateStatus && body is JsonElement) {
                        val result = parseApiResponse(body)
                        if (!result.isValid) {
                            listener.onError(result.mensaje)
                            return
                        }
                    }
                    listener.onSuccess(body!!)
                }
            }
        }

        override fun onFailure(call: Call<T>, t: Throwable) {
            Utils.log(TAG, "onFailure")
            try {
                if (t is SocketTimeoutException) {
                    Utils.buildOkDialog(context, context.getString(R.string.error_timeout))
                } else if (t is ConnectException) {
                    Utils.log(TAG, "ConnectException: ${t.message}")
                    Utils.buildNoCancelableDialog(
                        context,
                        context.getString(R.string.server_connection_error_msg),
                        object : Utils.OnDialogActionInteraction {
                            override fun onDialogAction() {
                                listener.onError(null)
                            }
                        })
                } else {
                    Utils.error(TAG, t.message, t)
                    Utils.buildNoCancelableDialog(
                        context,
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

        private fun handleUnauthorized(call: Call<T>, response: Response<T>) {
            val path = call.request().url.encodedPath
            val body = try {
                response.errorBody()?.string().orEmpty()
            } catch (e: IOException) {
                Utils.error(TAG, e.message, e)
                ""
            }
            if (body.isNotBlank()) {
                Utils.log(TAG, body)
            }

            if (path.contains(PATH_LOGIN)) {
                listener.onError(parseUnauthorizedError(body, "invalid_credentials"))
                return
            }

            try {
                if (body.isNotBlank()) {
                    val responseJson = JSONObject(body)
                    if (responseJson.optString("Status") == "Error") {
                        listener.onError(extractErrorMessage(responseJson))
                        return
                    }
                }
            } catch (e: JSONException) {
                Utils.error(TAG, e.message, e)
            }

            if (!Utils.canShowDialog(context)) {
                Utils.logout(context)
                return
            }

            Utils.buildNoCancelableDialog(
                context,
                context.getString(R.string.session_expired_msg),
                object : Utils.OnDialogActionInteraction {
                    override fun onDialogAction() {
                        Utils.logout(context)
                    }
                }
            )
        }

        private fun parseUnauthorizedError(body: String, fallback: String): String? {
            if (body.isBlank()) return fallback
            return try {
                extractErrorMessage(JSONObject(body)) ?: fallback
            } catch (e: JSONException) {
                fallback
            }
        }

        private fun extractErrorBodyMessage(response: Response<T>): String? {
            return try {
                val body = response.errorBody()?.string() ?: return null
                if (body.isBlank()) return null
                Utils.log(TAG, body)
                extractErrorMessage(JSONObject(body))
            } catch (e: Exception) {
                Utils.error(TAG, e.message, e)
                null
            }
        }

        private fun extractErrorMessage(responseJson: JSONObject): String? {
            return when {
                responseJson.has("Mensaje") -> responseJson.getString("Mensaje")
                responseJson.has("message") -> responseJson.getString("message")
                responseJson.has("error") -> {
                    val err = responseJson.get("error")
                    if (err is String) err else null
                }
                else -> null
            }
        }
    }
}
