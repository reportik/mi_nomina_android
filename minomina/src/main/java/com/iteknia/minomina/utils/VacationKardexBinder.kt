package com.iteknia.minomina.utils

import android.view.View
import android.widget.TextView
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.models.VacationSummary

object VacationKardexBinder {
    fun parseSummary(response: JsonElement?): VacationSummary? {
        val json = response?.asJsonObject ?: return null
        val source = json.get("vacaciones")?.asJsonObject ?: json

        return VacationSummary(
            aniosCumplidos = source.get("aniosCumplidos")?.asFloat ?: 0f,
            aniosProporcional = source.get("aniosProporcional")?.asFloat ?: 0f,
            diasDerecho = source.get("diasDerecho")?.asFloat ?: 0f,
            diasTomados = source.get("diasTomados")?.asFloat ?: 0f,
            diasDisponibles = source.get("diasDisponibles")?.asFloat
                ?: source.get("diasVacacionesDisponibles")?.asFloat
                ?: 0f,
            puedeSolicitar = source.get("puedeSolicitar")?.asBoolean
                ?: ((source.get("diasDisponibles")?.asFloat ?: 0f) > 0f)
        )
    }

    fun bind(root: View, summary: VacationSummary) {
        root.findViewById<TextView>(R.id.aniosCumplidosTV)?.text =
            VacationFormatter.format(summary.aniosCumplidos, 0)
        root.findViewById<TextView>(R.id.aniosProporcionalTV)?.text =
            VacationFormatter.format(summary.aniosProporcional, 1)
        root.findViewById<TextView>(R.id.diasVacacionesTV)?.text =
            VacationFormatter.format(summary.diasDerecho, 1)
        root.findViewById<TextView>(R.id.diasTomadosTV)?.text =
            VacationFormatter.format(summary.diasTomados, 1)
        root.findViewById<TextView>(R.id.diasDisfrutarTV)?.text =
            VacationFormatter.format(summary.diasDisponibles, 1)
    }
}
