package com.iteknia.minomina.models

import com.iteknia.minomina.R
import java.io.Serializable
import java.util.*

data class Payroll(var _id: String, var name: String, var status: String,
                   var observation: String?, var isViewed: Boolean, var viewedDate: String?,
                   var isDownloaded: Boolean, var downloadedDate: String?, var folio: String?,
                   var createdDate: String, var url: String, var acceptedOrRejectedDate: String?)
                    : Serializable{
    companion object {
        const val STATUS_NEW = "new"
        const val STATUS_ACCEPTED = "accepted"
        const val STATUS_REJECTED = "rejected"

        fun getStatusString(status: String): Int {

            when(status) {
                STATUS_NEW -> return R.string.payroll_status_new_lbl
                STATUS_ACCEPTED -> return R.string.payroll_status_accepted_lbl
                STATUS_REJECTED -> return R.string.payroll_status_rejected_lbl
            }

            return -1
        }
    }
}
