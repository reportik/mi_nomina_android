package com.iteknia.minomina.payroll

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.github.barteksc.pdfviewer.PDFView
import com.iteknia.minomina.R
import com.iteknia.minomina.custom.FileDownloader
import com.iteknia.minomina.models.Payroll
import com.iteknia.minomina.api.Fields
import com.iteknia.minomina.utils.Utils
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import okhttp3.OkHttpClient
import java.io.File

class PayrollDetailFragment : Fragment(), View.OnClickListener {

    companion object {
        @JvmStatic
        fun newInstance(payroll: Payroll) =
                PayrollDetailFragment().apply {
                    arguments = Bundle().apply {
                        putSerializable("payroll", payroll)
                    }
                }
    }

    private lateinit var mListener : OnFragmentInteractionListener
    private lateinit var rejectBtn : LinearLayout
    private lateinit var acceptBtn : LinearLayout
    private lateinit var downloadBtn : LinearLayout
    private lateinit var pdfView : PDFView
    private var downloadDisposable: Disposable? = null
    private val fileDownloader by lazy {
        FileDownloader(OkHttpClient.Builder().build())
    }
    private val currentPayroll: Payroll  by lazy {
        arguments?.getSerializable("payroll") as Payroll
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_payroll_detail, container, false)
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rejectBtn = view.findViewById(R.id.rejectBtn)
        acceptBtn = view.findViewById(R.id.acceptBtn)
        downloadBtn = view.findViewById(R.id.downloadBtn)
        pdfView = view.findViewById(R.id.pdfView)

        if(currentPayroll.status == Payroll.STATUS_NEW) {
            rejectBtn.setOnClickListener(this)
            acceptBtn.setOnClickListener(this)
        } else {
            displayDownloadView()
        }

        val fileName = "myFile.pdf"
        downloadPdfFromInternet(currentPayroll.url,
            getRootDirPath(requireContext()), fileName)

        if(!currentPayroll.isViewed)
            mListener.onPayrollViewed(currentPayroll._id)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnFragmentInteractionListener) {
            mListener = context
        } else {
            throw RuntimeException(
                context.toString()
                        + " must implement OnFragmentInteractionListener"
            )
        }
    }

    override fun onClick(view: View?) {
        when(view?.id) {
            R.id.rejectBtn -> mListener.onPayrollRejected()
            R.id.acceptBtn -> mListener.onPayrollStatusChanged(
                currentPayroll._id,
                Payroll.STATUS_ACCEPTED,
                null
            )
            R.id.downloadBtn -> mListener.onPayrollDownloaded(currentPayroll._id)
        }
    }

    fun displayDownloadView() {
        rejectBtn.visibility = View.GONE
        acceptBtn.visibility = View.GONE
        downloadBtn.visibility = View.VISIBLE

        downloadBtn.setOnClickListener(this)
    }


    override fun onDestroyView() {
        downloadDisposable?.dispose()
        super.onDestroyView()
    }

    private fun downloadPdfFromInternet(url: String, dirPath: String, fileName: String) {
        val targetFile = File(dirPath, fileName)
        downloadDisposable?.dispose()
        downloadDisposable = fileDownloader
            .download(url, targetFile, Utils.getPreference(Fields.JWT_INVTEK))
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({
                // progreso de descarga
            }, { error ->
                Utils.log("PayrollDetail", error.localizedMessage ?: "pdf download error")
                if (isAdded) {
                    Utils.toast(getString(R.string.pdf_load_failed_error))
                }
            }, {
                if (isAdded) {
                    showPdfFromFile(targetFile)
                }
            })
    }

    private fun showPdfFromFile(file: File) {
        pdfView.fromFile(file)
            .password(null)
            .defaultPage(0)
            .enableSwipe(true)
            .swipeHorizontal(false)
            .enableDoubletap(true)
            .onPageError { page, _ ->
                Utils.toast(getString(R.string.pdf_load_failed_error))
            }
            .load()
    }

    private fun getRootDirPath(context: Context): String {
        return if (Environment.MEDIA_MOUNTED == Environment.getExternalStorageState()) {
            val file: File = ContextCompat.getExternalFilesDirs(
                context.applicationContext,
                null
            )[0]
            file.absolutePath
        } else {
            context.applicationContext.filesDir.absolutePath
        }
    }
    interface OnFragmentInteractionListener {
        fun onPayrollViewed(payrollId: String)
        fun onPayrollDownloaded(payrollId: String)
        fun onPayrollStatusChanged(payrollId: String, status: String, observation: String?)
        fun onPayrollRejected()
    }

}