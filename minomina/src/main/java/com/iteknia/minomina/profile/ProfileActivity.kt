package com.iteknia.minomina.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.FragmentManager
import androidx.appcompat.app.AlertDialog
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.ApiInvetek
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.generatepassword.ChangePasswordActivity
import com.iteknia.minomina.models.EmployeeProfile
import com.iteknia.minomina.models.ProfileChange
import com.iteknia.minomina.utils.Utils

class ProfileActivity : BaseActivity() {

    override val tag: String
        get() = ProfileActivity::class.java.name
    override val layoutId: Int
        get() = R.layout.activity_profile
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager

    private enum class ProfileSection {
        PERSONAL, ADDRESS, CONTACT, EMERGENCY, LABORAL
    }

    private data class FieldBinding(
        val key: String,
        val label: String,
        val section: ProfileSection,
        val editViewId: Int = 0,
        val editable: Boolean = true
    )

    private data class SectionUi(
        val viewContainerId: Int,
        val editContainerId: Int?
    )

    private lateinit var profileNameTV: TextView
    private lateinit var profileCodeTV: TextView
    private lateinit var editModeBanner: View
    private lateinit var editActionsLayout: LinearLayout
    private lateinit var confirmChangesBtn: AppCompatButton
    private lateinit var cancelEditBtn: AppCompatButton

    private var profile: EmployeeProfile? = null
    private var editMode = false
    private val originalValues = linkedMapOf<String, String>()
    private lateinit var fieldBindings: List<FieldBinding>

    private val sectionUi = mapOf(
        ProfileSection.PERSONAL to SectionUi(R.id.personalViewContainer, R.id.personalEditContainer),
        ProfileSection.ADDRESS to SectionUi(R.id.addressViewContainer, R.id.addressEditContainer),
        ProfileSection.CONTACT to SectionUi(R.id.contactViewContainer, R.id.contactEditContainer),
        ProfileSection.EMERGENCY to SectionUi(R.id.emergencyViewContainer, R.id.emergencyEditContainer),
        ProfileSection.LABORAL to SectionUi(R.id.laboralViewContainer, null)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getToolbar()
        enableToolbarBackNavigation(getString(R.string.my_profile_title))

        profileNameTV = findViewById(R.id.profileNameTV)
        profileCodeTV = findViewById(R.id.profileCodeTV)
        editModeBanner = findViewById(R.id.editModeBanner)
        editActionsLayout = findViewById(R.id.editActionsLayout)
        confirmChangesBtn = findViewById(R.id.confirmChangesBtn)
        cancelEditBtn = findViewById(R.id.cancelEditBtn)

        setupSectionHeaders()
        initFieldBindings()
        confirmChangesBtn.setOnClickListener { onConfirmChanges() }
        cancelEditBtn.setOnClickListener { exitEditMode(reload = true) }

        loadProfile()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_profile, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.actionRequestChanges -> {
                enterEditMode()
                true
            }
            R.id.actionChangePassword -> {
                startActivity(Intent(this, ChangePasswordActivity::class.java))
                true
            }
            R.id.actionPrivacyNotice -> {
                startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.profile_privacy_notice_url)))
                )
                true
            }
            R.id.actionLogout -> {
                confirmLogout()
                true
            }
            android.R.id.home -> {
                if (editMode) {
                    exitEditMode(reload = true)
                    true
                } else {
                    navigateUpOrFinish()
                    true
                }
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupSectionHeaders() {
        bindSectionHeader(R.id.personalHeader, R.drawable.ic_profile_person, R.string.profile_section_personal)
        bindSectionHeader(R.id.addressHeader, R.drawable.ic_profile_home, R.string.profile_section_address)
        bindSectionHeader(R.id.contactHeader, R.drawable.ic_profile_phone, R.string.profile_section_contact)
        bindSectionHeader(R.id.emergencyHeader, R.drawable.ic_profile_emergency, R.string.profile_section_emergency)
        bindSectionHeader(R.id.laboralHeader, R.drawable.ic_profile_work, R.string.profile_section_laboral)
    }

    private fun bindSectionHeader(headerId: Int, iconRes: Int, titleRes: Int) {
        val header = findViewById<View>(headerId)
        header.findViewById<ImageView>(R.id.sectionIconIV).setImageResource(iconRes)
        header.findViewById<TextView>(R.id.sectionTitleTV).setText(titleRes)
    }

    private fun initFieldBindings() {
        fieldBindings = listOf(
            FieldBinding("nombre", getString(R.string.profile_field_nombre), ProfileSection.PERSONAL, R.id.nombreET),
            FieldBinding("primerApellido", getString(R.string.profile_field_primer_apellido), ProfileSection.PERSONAL, R.id.primerApellidoET),
            FieldBinding("segundoApellido", getString(R.string.profile_field_segundo_apellido), ProfileSection.PERSONAL, R.id.segundoApellidoET),
            FieldBinding("sexo", getString(R.string.profile_field_sexo), ProfileSection.PERSONAL, R.id.sexoET),
            FieldBinding("fechaNacimiento", getString(R.string.profile_field_fecha_nacimiento), ProfileSection.PERSONAL, R.id.fechaNacimientoET),
            FieldBinding("nss", getString(R.string.profile_field_nss), ProfileSection.PERSONAL, R.id.nssET),
            FieldBinding("tipoSanguineo", getString(R.string.profile_field_tipo_sanguineo), ProfileSection.PERSONAL, R.id.tipoSanguineoET),
            FieldBinding("estadoCivil", getString(R.string.profile_field_estado_civil), ProfileSection.PERSONAL, R.id.estadoCivilET),
            FieldBinding("rfc", getString(R.string.profile_field_rfc), ProfileSection.PERSONAL, R.id.rfcET),
            FieldBinding("curp", getString(R.string.profile_field_curp), ProfileSection.PERSONAL, R.id.curpET),
            FieldBinding("calle", getString(R.string.profile_field_calle), ProfileSection.ADDRESS, R.id.calleET),
            FieldBinding("noExterior", getString(R.string.profile_field_no_exterior), ProfileSection.ADDRESS, R.id.noExteriorET),
            FieldBinding("noInterior", getString(R.string.profile_field_no_interior), ProfileSection.ADDRESS, R.id.noInteriorET),
            FieldBinding("codigoPostal", getString(R.string.profile_field_codigo_postal), ProfileSection.ADDRESS, R.id.codigoPostalET),
            FieldBinding("pais", getString(R.string.profile_field_pais), ProfileSection.ADDRESS, R.id.paisET),
            FieldBinding("estado", getString(R.string.profile_field_estado), ProfileSection.ADDRESS, R.id.estadoET),
            FieldBinding("ciudad", getString(R.string.profile_field_ciudad), ProfileSection.ADDRESS, R.id.ciudadET),
            FieldBinding("colonia", getString(R.string.profile_field_colonia), ProfileSection.ADDRESS, R.id.coloniaET),
            FieldBinding("telefonoCasa", getString(R.string.profile_field_telefono_casa), ProfileSection.CONTACT, R.id.telefonoCasaET),
            FieldBinding("telefonoOficina", getString(R.string.profile_field_telefono_oficina), ProfileSection.CONTACT, R.id.telefonoOficinaET),
            FieldBinding("extensionOficina", getString(R.string.profile_field_extension), ProfileSection.CONTACT, R.id.extensionOficinaET),
            FieldBinding("telefonoCelular", getString(R.string.profile_field_telefono_celular), ProfileSection.CONTACT, R.id.telefonoCelularET),
            FieldBinding("correoElectronico", getString(R.string.profile_field_correo), ProfileSection.CONTACT, R.id.correoElectronicoET),
            FieldBinding("contactoEmergencia", getString(R.string.profile_field_contacto_emergencia), ProfileSection.EMERGENCY, R.id.contactoEmergenciaET),
            FieldBinding("telefonoContacto", getString(R.string.profile_field_telefono_contacto), ProfileSection.EMERGENCY, R.id.telefonoContactoET),
            FieldBinding("relacionContacto", getString(R.string.profile_field_relacion), ProfileSection.EMERGENCY, R.id.relacionContactoET),
            FieldBinding("puesto", getString(R.string.profile_field_puesto), ProfileSection.LABORAL, editable = false),
            FieldBinding("departamento", getString(R.string.profile_field_departamento), ProfileSection.LABORAL, editable = false),
            FieldBinding("fechaIngreso", getString(R.string.profile_field_fecha_ingreso), ProfileSection.LABORAL, editable = false),
            FieldBinding("turno", getString(R.string.profile_field_turno), ProfileSection.LABORAL, editable = false)
        )
    }

    private fun loadProfile() {
        isLoading()
        ApiInvetek.getProfile(this, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                val data = response?.asJsonObject?.get("data") ?: return
                profile = Gson().fromJson(data, EmployeeProfile::class.java)
                bindProfile(profile!!)
            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
                Utils.buildOkDialog(
                    this@ProfileActivity,
                    error ?: getString(R.string.general_error_msg)
                )
            }
        })
    }

    private fun bindProfile(data: EmployeeProfile) {
        profileNameTV.text = data.nombreCompleto
        profileCodeTV.text = data.codigoEmpleado
        originalValues.clear()

        fieldBindings.forEach { binding ->
            originalValues[binding.key] = profileValue(data, binding.key)
            if (binding.editViewId != 0) {
                findViewById<TextInputEditText>(binding.editViewId)?.setText(originalValues[binding.key])
            }
        }

        populateAllViewSections()
        setEditMode(false)
    }

    private fun populateAllViewSections() {
        ProfileSection.values().forEach { section ->
            populateViewSection(section)
        }
    }

    private fun populateViewSection(section: ProfileSection) {
        val container = findViewById<LinearLayout>(sectionUi[section]!!.viewContainerId)
        container.removeAllViews()

        fieldBindings.filter { it.section == section }.forEach { binding ->
            val row = layoutInflater.inflate(R.layout.item_profile_info_row, container, false)
            row.findViewById<TextView>(R.id.labelTV).text = binding.label
            row.findViewById<TextView>(R.id.valueTV).text = displayValue(originalValues[binding.key])
            container.addView(row)
        }

        hideLastDivider(container)
    }

    private fun hideLastDivider(container: LinearLayout) {
        if (container.childCount == 0) return
        val lastRow = container.getChildAt(container.childCount - 1)
        lastRow.findViewById<View>(R.id.rowDivider)?.visibility = View.GONE
    }

    private fun displayValue(value: String?): String {
        val trimmed = value?.trim().orEmpty()
        return trimmed.ifBlank { "—" }
    }

    private fun profileValue(data: EmployeeProfile, key: String): String {
        return when (key) {
            "nombre" -> data.nombre
            "primerApellido" -> data.primerApellido
            "segundoApellido" -> data.segundoApellido
            "sexo" -> data.sexo
            "fechaNacimiento" -> data.fechaNacimiento
            "nss" -> data.nss
            "tipoSanguineo" -> data.tipoSanguineo
            "estadoCivil" -> data.estadoCivil
            "rfc" -> data.rfc
            "curp" -> data.curp
            "calle" -> data.calle
            "noExterior" -> data.noExterior
            "noInterior" -> data.noInterior
            "codigoPostal" -> data.codigoPostal
            "pais" -> data.pais
            "estado" -> data.estado
            "ciudad" -> data.ciudad
            "colonia" -> data.colonia
            "telefonoCasa" -> data.telefonoCasa
            "telefonoOficina" -> data.telefonoOficina
            "extensionOficina" -> data.extensionOficina
            "telefonoCelular" -> data.telefonoCelular
            "correoElectronico" -> data.correoElectronico
            "contactoEmergencia" -> data.contactoEmergencia
            "telefonoContacto" -> data.telefonoContacto
            "relacionContacto" -> data.relacionContacto
            "puesto" -> data.puesto
            "departamento" -> data.departamento
            "fechaIngreso" -> data.fechaIngreso
            "turno" -> data.turno
            else -> ""
        }
    }

    private fun enterEditMode() {
        if (profile == null) {
            Utils.buildOkDialog(this, getString(R.string.profile_not_loaded_error))
            return
        }
        setEditMode(true)
    }

    private fun exitEditMode(reload: Boolean) {
        if (reload && profile != null) {
            bindProfile(profile!!)
        } else {
            setEditMode(false)
        }
    }

    private fun setEditMode(enabled: Boolean) {
        editMode = enabled
        editModeBanner.visibility = if (enabled) View.VISIBLE else View.GONE
        editActionsLayout.visibility = if (enabled) View.VISIBLE else View.GONE

        sectionUi.forEach { (section, ui) ->
            findViewById<View>(ui.viewContainerId).visibility =
                if (enabled && ui.editContainerId != null) View.GONE else View.VISIBLE

            ui.editContainerId?.let { editId ->
                findViewById<View>(editId).visibility = if (enabled) View.VISIBLE else View.GONE
            }
        }
    }

    private fun collectChanges(): List<ProfileChange> {
        val changes = mutableListOf<ProfileChange>()
        fieldBindings.filter { it.editable && it.editViewId != 0 }.forEach { binding ->
            val field = findViewById<TextInputEditText>(binding.editViewId) ?: return@forEach
            val nuevo = field.text?.toString()?.trim().orEmpty()
            val anterior = originalValues[binding.key].orEmpty()
            if (nuevo != anterior) {
                changes.add(
                    ProfileChange(
                        campo = binding.key,
                        label = binding.label,
                        anterior = anterior,
                        nuevo = nuevo
                    )
                )
            }
        }
        return changes
    }

    private fun onConfirmChanges() {
        val changes = collectChanges()
        if (changes.isEmpty()) {
            Utils.buildOkDialog(this, getString(R.string.profile_no_changes_error))
            return
        }

        val summary = buildString {
            append(getString(R.string.profile_changes_summary_intro))
            append("\n\n")
            append(getString(R.string.profile_changes_summary_title))
            append("\n\n")
            changes.forEach { change ->
                append("• ")
                append(change.label)
                append(": ")
                append(change.anterior.ifBlank { "—" })
                append(" → ")
                append(change.nuevo)
                append("\n")
            }
            append("\n")
            append(getString(R.string.profile_changes_confirm_question))
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.profile_changes_confirm_title)
            .setMessage(summary)
            .setNegativeButton(R.string.general_cancel_lbl) { dialog, _ -> dialog.dismiss() }
            .setPositiveButton(R.string.profile_changes_confirm_send) { dialog, _ ->
                dialog.dismiss()
                submitChanges(changes)
            }
            .show()
    }

    private fun showChangesSentDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.profile_changes_sent_title)
            .setMessage(R.string.profile_changes_sent_success)
            .setCancelable(false)
            .setPositiveButton(R.string.general_ok_lbl) { dialog, _ ->
                dialog.dismiss()
                exitEditMode(reload = true)
                loadProfile()
            }
            .show()
    }

    private fun submitChanges(changes: List<ProfileChange>) {
        isLoading()
        ApiInvetek.submitProfileChanges(this, changes, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                showChangesSentDialog()
            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
                Utils.buildOkDialog(
                    this@ProfileActivity,
                    error ?: getString(R.string.profile_changes_sent_error)
                )
            }
        })
    }

    override fun onSupportNavigateUp(): Boolean {
        if (editMode) {
            exitEditMode(reload = true)
            return true
        }
        navigateUpOrFinish()
        return true
    }
}
