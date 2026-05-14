package com.iteknia.minomina.payroll

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.iteknia.minomina.R
import com.iteknia.minomina.models.Payroll
import org.joda.time.DateTime

class PayrollListFragment : Fragment(), PayrollAdapter.OnPayrollListInteraction {

    companion object {

        @JvmStatic
        fun newInstance() =
                PayrollListFragment()
    }

    private lateinit var mListener : OnFragmentInteractionListener
    private lateinit var payrollList: List<Payroll>

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_payroll_list, container, false)
    }


    override fun onResume() {
        super.onResume()
        mListener.onPayrollListFragmentReady()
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

    override fun onItemSelected(payroll: Payroll) {
        mListener.onPayrollSelected(payroll)
    }

    fun loadPayrolls(payrolls: List<Payroll>) {

        this.payrollList = payrolls

        val payrollsRecycler = view?.findViewById<RecyclerView>(R.id.payrollsRecycler)
        val payrollEmptyView = view?.findViewById<LinearLayout>(R.id.emptyView)

        if(this.payrollList.isEmpty()) {
            payrollsRecycler?.visibility = View.GONE
            payrollEmptyView?.visibility = View.VISIBLE

        } else {
            payrollsRecycler?.visibility = View.VISIBLE
            payrollEmptyView?.visibility = View.GONE

            val payrollAdapter = PayrollAdapter(requireActivity(), payrolls, this)
            payrollsRecycler?.adapter = payrollAdapter
            payrollsRecycler?.layoutManager = LinearLayoutManager(requireActivity())
        }

    }

    fun getLastPayrollNew(): Payroll? {
        return payrollList.findLast { it.status == Payroll.STATUS_NEW }
    }

    interface OnFragmentInteractionListener {
        fun onPayrollListFragmentReady()
        fun onPayrollSelected(payroll: Payroll)
    }
}