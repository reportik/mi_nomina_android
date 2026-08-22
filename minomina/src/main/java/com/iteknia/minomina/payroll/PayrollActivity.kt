package com.iteknia.minomina.payroll

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.ApiInvetek
import com.iteknia.minomina.api.Fields
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.custom.FileDownloader
import com.iteknia.minomina.models.Payroll
import com.iteknia.minomina.utils.Constants
import com.iteknia.minomina.utils.Utils
import io.reactivex.BackpressureStrategy
import io.reactivex.android.schedulers.AndroidSchedulers.mainThread
import io.reactivex.disposables.Disposables
import io.reactivex.schedulers.Schedulers
import okhttp3.OkHttpClient
import org.joda.time.DateTime
import java.io.File
import java.util.concurrent.TimeUnit

class PayrollActivity : BaseActivity(),
    PayrollListFragment.OnFragmentInteractionListener,
    PayrollDetailFragment.OnFragmentInteractionListener,
    PayrollObservationsBottomSheetFragment.OnFragmentInteractionListener{

    override val tag: String
        get() = PayrollActivity::class.java.name
    override val layoutId: Int
        get() = R.layout.activity_base
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager

    private val payrollListFragment: PayrollListFragment
                by lazy { PayrollListFragment.newInstance() }

    private val fileDownloader by lazy {
        FileDownloader(
            OkHttpClient.Builder().build()
        )
    }

    private var disposable = Disposables.disposed()
    private lateinit var payrollDetailFragment: PayrollDetailFragment

    private lateinit var currentPayroll: Payroll
    private var payrollObservationsBottomSheetFragment: PayrollObservationsBottomSheetFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        getToolbar()
        setupActionBar()

        Utils.changeFragment(
            mySupportFragmentManager, payrollListFragment,
            R.id.fragment
        )
    }

    override fun onBackStackChanged() {
        super.onBackStackChanged()
        Utils.refreshActionBar(this)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Sin menú overflow (cambio de contraseña / logout están en menú principal y Mi Perfil).
        val visibleFragment = mySupportFragmentManager.findFragmentById(R.id.fragment)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        if (visibleFragment is PayrollListFragment) {
            title?.text = getString(R.string.payroll_title)
        }
        return true
    }

    override fun onBackPressed() {
        val visibleFragment = mySupportFragmentManager.findFragmentById(R.id.fragment)

        when (visibleFragment) {
            is PayrollDetailFragment -> {
                if (currentPayroll.status == Payroll.STATUS_NEW) {
                    Utils.buildOkDialog(this, getString(R.string.payroll_exit_msg))
                } else {
                    super.onBackPressed()
                }
            }
            else -> finish() // Volver al menú principal
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }


    override fun onPayrollListFragmentReady() {
        getPayrolls()
    }

    override fun onPayrollSelected(payroll: Payroll) {
        val lastPayrollNew = payrollListFragment.getLastPayrollNew()
        if( lastPayrollNew == null || lastPayrollNew._id == payroll._id ||
                DateTime(lastPayrollNew.createdDate).isAfter(DateTime(payroll.createdDate)) ) {
            currentPayroll = payroll
            title?.text = payroll.name
            payrollDetailFragment = PayrollDetailFragment.newInstance(payroll)
            Utils.changeFragment(mySupportFragmentManager, payrollDetailFragment, R.id.fragment)
        } else {
            Utils.buildNoCancelableDialog(this, getString(R.string.payroll_not_available_msg),
                object : Utils.OnDialogActionInteraction {
                    override fun onDialogAction() {
                        currentPayroll = lastPayrollNew
                        title?.text = lastPayrollNew.name
                        payrollDetailFragment = PayrollDetailFragment.newInstance(lastPayrollNew)
                        Utils.changeFragment(
                            mySupportFragmentManager,
                            payrollDetailFragment,
                            R.id.fragment
                        )
                    }
                })
        }
    }

    override fun onPayrollViewed(payrollId: String) {
        onViewedOrDownloaded(payrollId, isViewed = true, isDownloaded = false)
    }

    override fun onPayrollDownloaded(payrollId: String) {
        val startDownload = {
            onViewedOrDownloaded(payrollId, isViewed = true, isDownloaded = true)
            downloadPdf(currentPayroll.name, currentPayroll.url)
        }

        // Android 10+: MediaStore Descargas no requiere WRITE_EXTERNAL_STORAGE.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startDownload()
            return
        }

        checkPermissions(
            object : OnPermissionsGranted {
                override fun onPermissionGranted() {
                    startDownload()
                }

                override fun onPermissionDenied() {
                    Utils.toast(getString(R.string.general_error_msg))
                }

                override fun onNotPermissions() {
                    requestPermissions(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
                }
            }, Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
    }

    override fun onPayrollStatusChanged(payrollId: String, status: String, observation: String?) {
        onStatusChange(payrollId, status, observation)
    }

    override fun onPayrollRejected() {
        payrollObservationsBottomSheetFragment = PayrollObservationsBottomSheetFragment(this)
        payrollObservationsBottomSheetFragment?.show(
            mySupportFragmentManager,
                payrollObservationsBottomSheetFragment!!.tag
        )
    }

    override fun onObservations(observations: String) {
        onStatusChange(currentPayroll._id, Payroll.STATUS_REJECTED, observations)
    }

    private fun setupActionBar() {
        Utils.log(tag, "setupActionBar")
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar ?: return
        actionBar.setDisplayHomeAsUpEnabled(true)
        actionBar.setDisplayShowHomeEnabled(true)
        actionBar.elevation = 5f
        actionBar.setDisplayShowTitleEnabled(false)
    }

    private fun getPayrolls() {
        isLoading()
        ApiInvetek.getPayrolls(this, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                Utils.log(tag, response.toString())
                val array = response?.asJsonObject?.get("data")?.asJsonArray
                val payrollsList = Gson().fromJson(array, Array<Payroll>::class.java).toList()
                payrollListFragment.loadPayrolls(payrollsList)
            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
                Utils.buildOkDialog(
                    this@PayrollActivity,
                    error ?: getString(R.string.general_error_msg)
                )
            }
        })
    }

    private fun onViewedOrDownloaded(payrollId: String, isViewed: Boolean, isDownloaded: Boolean) {
        ApiInvetek.onDownloadOrViewed(this, payrollId, isViewed, isDownloaded,
            object : ApiInvetek.RequestListener<JsonElement?> {
                override fun onSuccess(response: JsonElement?) {
                    Utils.log(tag, response.toString())
                }

                override fun onResponse() {
                }

                override fun onError(error: String?) {
                    Utils.log(tag, error ?: "Error al marcar visto/descargado")
                }
            })
    }

    private fun onStatusChange(payrollId: String, status: String, observation: String?) {
        isLoading()
        ApiInvetek.onStatusChanged(this, payrollId, status, observation,
            object : ApiInvetek.RequestListener<JsonElement?> {
                override fun onSuccess(response: JsonElement?) {
                    Utils.log(tag, response.toString())
                    if (payrollObservationsBottomSheetFragment != null &&
                        payrollObservationsBottomSheetFragment?.isVisible!!
                    )
                        payrollObservationsBottomSheetFragment?.dismiss()
                    Utils.buildNoCancelableDialog(this@PayrollActivity,
                        getString(R.string.payroll_status_changed_msg),
                        object : Utils.OnDialogActionInteraction {
                            override fun onDialogAction() {
                                currentPayroll.status = status
                                payrollDetailFragment.displayDownloadView()
                            }
                        })
                }

                override fun onResponse() {
                    isDone()
                }

                override fun onError(error: String?) {
                    Utils.buildOkDialog(
                        this@PayrollActivity,
                        error ?: getString(R.string.general_error_msg)
                    )
                }
            })
    }

    private fun downloadPdf(fileName: String, urlFile: String) {
        val token = Utils.getPreference(Fields.JWT_INVTEK)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            downloadPdfToPublicDownloads(fileName, urlFile, token)
        } else {
            downloadPdfLegacy(fileName, urlFile, token)
        }
    }

    /** Android 10+: guarda en Descargas públicas vía MediaStore (sin permiso WRITE). */
    private fun downloadPdfToPublicDownloads(fileName: String, urlFile: String, token: String) {
        val resolver = contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val itemUri = resolver.insert(collection, values)
        if (itemUri == null) {
            Utils.toast(getString(R.string.pdf_load_failed_error))
            return
        }

        disposable = fileDownloader
            .download(urlFile, token) {
                resolver.openOutputStream(itemUri)
                    ?: throw IllegalStateException("No se pudo abrir Descargas para escribir el PDF")
            }
            .throttleFirst(2, TimeUnit.SECONDS)
            .toFlowable(BackpressureStrategy.LATEST)
            .subscribeOn(Schedulers.io())
            .observeOn(mainThread())
            .subscribe({
                Toast.makeText(this, "$it% Descargado...", Toast.LENGTH_SHORT).show()
            }, {
                Utils.log(tag, it.localizedMessage ?: "Error al descargar PDF")
                resolver.delete(itemUri, null, null)
                Utils.toast(getString(R.string.pdf_load_failed_error))
            }, {
                val done = ContentValues().apply {
                    put(MediaStore.Downloads.IS_PENDING, 0)
                }
                resolver.update(itemUri, done, null, null)
                Toast.makeText(this, "Guardado en Descargas", Toast.LENGTH_SHORT).show()
                openDownloadedPdf(itemUri)
            })
    }

    /** Android 9 y anteriores: Descargas públicas con permiso WRITE. */
    private fun downloadPdfLegacy(fileName: String, urlFile: String, token: String) {
        val folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!folder.exists()) {
            folder.mkdirs()
        }
        val targetFile = File(folder, fileName)

        disposable = fileDownloader.download(urlFile, targetFile, token)
            .throttleFirst(2, TimeUnit.SECONDS)
            .toFlowable(BackpressureStrategy.LATEST)
            .subscribeOn(Schedulers.io())
            .observeOn(mainThread())
            .subscribe({
                Toast.makeText(this, "$it% Descargado...", Toast.LENGTH_SHORT).show()
            }, {
                Utils.log(tag, it.localizedMessage ?: "Error al descargar PDF")
                Utils.toast(getString(R.string.pdf_load_failed_error))
            }, {
                Toast.makeText(this, "Guardado en Descargas", Toast.LENGTH_SHORT).show()
                openDownloadedPdf(targetFile)
            })
    }

    private fun openDownloadedPdf(uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Abrir recibo"))
        } catch (e: Exception) {
            Utils.log(tag, e.localizedMessage ?: "No se pudo abrir el PDF descargado")
        }
    }

    private fun openDownloadedPdf(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                file
            )
            openDownloadedPdf(uri)
        } catch (e: Exception) {
            Utils.log(tag, e.localizedMessage ?: "No se pudo abrir el PDF descargado")
        }
    }
}