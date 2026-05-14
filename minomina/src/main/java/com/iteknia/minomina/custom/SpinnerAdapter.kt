package com.iteknia.minomina.custom

import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.iteknia.minomina.R

class SpinnerAdapter(private val mContext: Context, textViewResourceId: Int) : ArrayAdapter<String?>(
    mContext, textViewResourceId
) {
    private val isDisable = false
    override fun isEnabled(position: Int): Boolean {
        return position != 0
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getDropDownView(position, convertView, parent)
        val tv = view as TextView
        if (position == 0) {
            // Set the hint text color gray
            tv.setTextColor(Color.GRAY)
        } else {
            tv.setTextColor(Color.BLACK)
        }
        return view
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getView(position, convertView, parent)
        val tv = view as TextView
        if (isDisable) tv.setTextColor(context.resources.getColor(R.color.inactive))
        return view
    }
}