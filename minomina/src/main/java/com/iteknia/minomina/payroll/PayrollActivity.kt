package com.iteknia.minomina.payroll

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.Api
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.custom.FileDownloader
import com.iteknia.minomina.generatepassword.ChangePasswordActivity
import com.iteknia.minomina.models.Payroll
import com.iteknia.minomina.notifications.NotificationsActivity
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

        Utils.registerFirebaseToken()

    }

    override fun onBackStackChanged() {
        super.onBackStackChanged()
        Utils.refreshActionBar(this)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        menuInflater.inflate(R.menu.menu_main, menu)
        val visibleFragment: Fragment = mySupportFragmentManager.findFragmentById(R.id.fragment)!!

        if (visibleFragment is PayrollListFragment) {
            supportActionBar?.setDisplayHomeAsUpEnabled(false)
            title?.text = getString(R.string.payroll_title)
        } else if(visibleFragment is PayrollDetailFragment) {
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
        }

        return true
    }

    override fun onBackPressed() {
        val visibleFragment: Fragment = mySupportFragmentManager.findFragmentById(R.id.fragment)!!

        if (visibleFragment is PayrollDetailFragment) {
            if(currentPayroll.status == Payroll.STATUS_NEW)
                Utils.buildOkDialog(this, getString(R.string.payroll_exit_msg))
            else
                super.onBackPressed()
        }

    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> onBackPressed()
            R.id.actionNotifications -> onNotifications()
            R.id.actionChangePassword -> onChangePassword()
            R.id.actionLogout -> onLogout()
        }
        return true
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
        checkPermissions(
            object : OnPermissionsGranted {
                override fun onPermissionGranted() {
                    onViewedOrDownloaded(payrollId, isViewed = true, isDownloaded = true)
                    downloadPdf(currentPayroll.name, currentPayroll.url)
                }

                override fun onPermissionDenied() {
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
        Api.getPayrolls(this, object : Api.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                Utils.log(tag, response.toString())
                val gson = Gson()
                val payrollsList: List<Payroll> = gson.fromJson(
                    response,
                    Array<Payroll>::class.java
                ).toList()
                payrollListFragment.loadPayrolls(payrollsList)
            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
            }
        })
    }

    private fun onViewedOrDownloaded(payrollId: String, isViewed: Boolean, isDownloaded: Boolean) {
        Api.onDownloadOrViewed(this, payrollId, isViewed, isDownloaded,
            object : Api.RequestListener<JsonElement?> {
                override fun onSuccess(response: JsonElement?) {
                    Utils.log(tag, response.toString())
                }

                override fun onResponse() {
                }

                override fun onError(error: String?) {
                }
            })
    }

    private fun onStatusChange(payrollId: String, status: String, observation: String?) {
        isLoading()
        Api.onStatusChanged(this, payrollId, status, observation,
            object : Api.RequestListener<JsonElement?> {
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
                }
            })
    }

    private fun downloadPdf(fileName: String, urlFile: String) {

        val folder: File =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val targetFile = File(folder, fileName)

        disposable = fileDownloader.download(urlFile, targetFile)
            .throttleFirst(2, TimeUnit.SECONDS)
            .toFlowable(BackpressureStrategy.LATEST)
            .subscribeOn(Schedulers.io())
            .observeOn(mainThread())
            .subscribe({
                Toast.makeText(this, "$it% Descargado...", Toast.LENGTH_SHORT).show()
            }, {
                Utils.log(tag, it.localizedMessage!!)
            }, {
                Toast.makeText(this, "Descarga completa", Toast.LENGTH_SHORT).show()

            })
    }

    private fun onChangePassword() {
        startActivity(Intent(this, ChangePasswordActivity::class.java))
    }

    private fun onNotifications() {
        startActivity(Intent(this, NotificationsActivity::class.java))
    }

    private fun onLogout() {
        Utils.buildActionDialog(this, getString(R.string.logout_confirmation_msg),
        object: Utils.OnDialogActionInteraction {
            override fun onDialogAction() {
                Utils.logout(this@PayrollActivity)
            }
        })
    }
}