package com.iteknia.minomina.payroll

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.textfield.TextInputEditText
import com.iteknia.minomina.R

class PayrollObservationsBottomSheetFragment(private val mListener: OnFragmentInteractionListener) :
    BottomSheetDialogFragment(), View.OnClickListener {

    private lateinit var observationsET: TextInputEditText
    private lateinit var createBtn: AppCompatButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.bottom_sheet_payroll_observations, container, false)
        createBtn = view.findViewById(R.id.okBtn)
        observationsET = view.findViewById(R.id.observationsET)
        val characterCounterTV = view.findViewById<TextView>(R.id.characterCounterTV)
        characterCounterTV.text = getString(R.string.payroll_observations_counter, 0)
        createBtn.setOnClickListener(this)
        observationsET.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                checkData()
                characterCounterTV.text = getString(R.string.payroll_observations_counter, s.length)
            }
        })
        return view
    }

    override fun onClick(v: View) {
        mListener.onObservations(observationsET.text.toString().trim())
    }

    interface OnFragmentInteractionListener {
        fun onObservations(observations: String)
    }

    private fun checkData() {
        val length = observationsET.text.toString().trim().length
        if (length in 20..100) {
            createBtn.setBackgroundResource(R.drawable.btn_main)
            createBtn.setTextColor(
                ContextCompat.getColor(
                    requireActivity(),
                    R.color.white
                )
            )
            createBtn.isEnabled = true
        } else {
            createBtn.setBackgroundResource(R.drawable.btn_main_off)
            createBtn.setTextColor(ContextCompat.getColor(requireActivity(), R.color.inactive))
            createBtn.isEnabled = false
        }
    }
}