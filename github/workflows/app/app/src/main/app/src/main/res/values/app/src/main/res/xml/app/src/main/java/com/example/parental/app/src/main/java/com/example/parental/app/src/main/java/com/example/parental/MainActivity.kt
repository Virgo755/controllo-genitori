package com.example.parental

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var list: ListView

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        root.addView(Button(this).apply {
            text = "1) Consenti accesso ai dati d'uso"
            setOnClickListener { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "2) Attiva servizio di accessibilità"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "Report di oggi"
            setOnClickListener { showReport() }
        })
        list = ListView(this)
        root.addView(list)
        setContentView(root)
        loadApps()
    }

    private fun loadApps() {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(intent, 0)
            .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }
            .distinctBy { it.first }
            .filter { it.first != packageName }
            .sortedBy { it.second.lowercase() }

        fun labels() = apps.map { (p, n) ->
            val l = Prefs.getLimits(this)[p]
            n + when (l) { null -> ""; 0 -> "  [bloccata]"; else -> "  [$l min/giorno]" }
        }
        list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, labels())

        list.setOnItemClickListener { _, _, i, _ ->
            val (pkg, name) = apps[i]
            val input = EditText(this).apply {
                inputType = InputType.TYPE_CLASS_NUMBER
                hint = "Minuti al giorno (0 = blocca sempre)"
            }
            AlertDialog.Builder(this)
                .setTitle(name).setView(input)
                .setPositiveButton("Salva") { _, _ ->
                    val m = input.text.toString().toIntOrNull() ?: return@setPositiveButton
                    Prefs.setLimit(this, pkg, m); loadApps()
                }
                .setNeutralButton("Rimuovi limite") { _, _ ->
                    Prefs.removeLimit(this, pkg); loadApps()
                }
                .setNegativeButton("Annulla", null).show()
        }
    }

    private fun showReport() {
        val pm = packageManager
        val text = Usage.topAppsToday(this).take(15).joinToString("\n") { (p, m) ->
            val n = try {
                pm.getApplicationLabel(pm.getApplicationInfo(p, 0))
            } catch (e: PackageManager.NameNotFoundException) { p }
            "$n: $m min"
        }.ifEmpty { "Nessun dato (hai dato il permesso d'uso?)" }
        AlertDialog.Builder(this).setTitle("Uso di oggi").setMessage(text)
            .setPositiveButton("OK", null).show()
    }
}
