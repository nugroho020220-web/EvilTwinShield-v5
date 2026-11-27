package com.eviltwinshield.app

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var statusText: TextView
    private lateinit var bssidInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val title = TextView(this).apply {
            text = "EVIL TWIN SHIELD v5.0"
            textSize = 24f
            gravity = Gravity.CENTER
        }

        statusText = TextView(this).apply {
            text = "Status: Perlindungan belum diaktifkan"
            textSize = 16f
            setPadding(0, 24, 0, 24)
        }

        bssidInput = EditText(this).apply {
            hint = "Masukkan BSSID tepercaya"
            singleLine = true
        }

        val saveButton = Button(this).apply {
            text = "Simpan BSSID Tepercaya"
            setOnClickListener {
                val bssid = bssidInput.text.toString().trim()
                if (isValidBssid(bssid)) {
                    ShieldStore.addTrustedBssid(this@MainActivity, bssid)
                    statusText.text = "BSSID tepercaya berhasil disimpan: $bssid"
                    bssidInput.text.clear()
                } else {
                    statusText.text = "Format BSSID tidak valid."
                }
            }
        }

        val listButton = Button(this).apply {
            text = "Lihat BSSID Tepercaya"
            setOnClickListener {
                val list = ShieldStore.getTrustedBssids(this@MainActivity)
                statusText.text = if (list.isEmpty()) {
                    "Belum ada BSSID tepercaya."
                } else {
                    "BSSID Tepercaya:\n" + list.joinToString("\n")
                }
            }
        }

        val startButton = Button(this).apply {
            text = "Aktifkan Isolasi VPN"
            setOnClickListener {
                val permissionIntent = VpnService.prepare(this@MainActivity)
                if (permissionIntent != null) {
                    @Suppress("DEPRECATION")
                    startActivityForResult(permissionIntent, VPN_REQUEST)
                } else {
                    startVpn()
                }
            }
        }

        val stopButton = Button(this).apply {
            text = "Hentikan Isolasi VPN"
            setOnClickListener {
                val intent = Intent(this@MainActivity, ShieldVpnService::class.java)
                intent.action = ShieldVpnService.ACTION_STOP
                startService(intent)
                statusText.text = "Permintaan penghentian isolasi dikirim."
            }
        }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(bssidInput)
        layout.addView(saveButton)
        layout.addView(listButton)
        layout.addView(startButton)
        layout.addView(stopButton)

        setContentView(layout)
    }

    private fun isValidBssid(value: String): Boolean {
        return Regex(
            "^[0-9A-Fa-f]{2}(:[0-9A-Fa-f]{2}){5}$"
        ).matches(value)
    }

    private fun startVpn() {
        val intent = Intent(this, ShieldVpnService::class.java)
        intent.action = ShieldVpnService.ACTION_START
        startForegroundService(intent)
        statusText.text = "Permintaan isolasi VPN dikirim."
    }

    @Deprecated("Deprecated by Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == VPN_REQUEST && resultCode == RESULT_OK) {
            startVpn()
        } else if (requestCode == VPN_REQUEST) {
            statusText.text = "Izin VPN tidak diberikan."
        }
    }

    companion object {
        private const val VPN_REQUEST = 100
    }
}
