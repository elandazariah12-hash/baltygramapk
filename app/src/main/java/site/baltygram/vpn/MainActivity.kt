package site.baltygram.vpn

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.VpnService
import android.os.Bundle
import android.view.View
import android.widget.*
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import java.io.ByteArrayInputStream
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var configInput: EditText
    private lateinit var transportPicker: Spinner
    private val worker = Executors.newSingleThreadExecutor()
    private var backend: GoBackend? = null

    private val wireGuardTunnel = object : Tunnel {
        override fun getName(): String = "baltyvpn"
        override fun onStateChange(newState: Tunnel.State) {
            runOnUiThread {
                status.text = when (newState) {
                    Tunnel.State.UP -> "WireGuard connected."
                    Tunnel.State.DOWN -> "WireGuard disconnected."
                    else -> "Changing tunnel state…"
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 20, 36)
        window.navigationBarColor = Color.rgb(12, 20, 36)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(12, 20, 36))
        }
        fun label(value: String, size: Float = 14f, color: Int = Color.WHITE) =
            TextView(this).apply { text = value; textSize = size; setTextColor(color) }

        root.addView(label("BALTYVPN", 27f))
        root.addView(label("Modular VPN client", 13f, Color.LTGRAY))
        root.addView(space(18))
        root.addView(label("Tunnel type"))
        transportPicker = Spinner(this)
        val options = TransportModule.entries.map {
            if (it.isAvailable) "${it.displayName} — available" else "${it.displayName} — coming later"
        }
        transportPicker.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, options)
        transportPicker.isEnabled = true
        transportPicker.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position != 0) {
                    Toast.makeText(this@MainActivity, "That transport module is not implemented yet.", Toast.LENGTH_SHORT).show()
                    transportPicker.setSelection(0)
                }
            }
        }
        root.addView(transportPicker)
        root.addView(space(12))
        root.addView(label("WireGuard configuration"))
        root.addView(label("Paste the client configuration supplied by your own VPN server. It contains private key material; do not share it.", 12f, Color.LTGRAY))
        configInput = EditText(this).apply {
            hint = "[Interface]\nPrivateKey = …\nAddress = …\nDNS = …\n\n[Peer]\nPublicKey = …\nEndpoint = host:port\nAllowedIPs = 0.0.0.0/0, ::/0"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setBackgroundColor(Color.rgb(24, 35, 55))
            minLines = 9
            maxLines = 15
            gravity = android.view.Gravity.TOP
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        }
        root.addView(configInput, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(space(10))
        status = label("Ready. No tunnel is active.", 13f, 0xFFFFCC80.toInt())
        root.addView(status)
        root.addView(Button(this).apply {
            text = "CONNECT WITH WIREGUARD"
            setOnClickListener { requestVpnPermissionAndConnect() }
        })
        root.addView(Button(this).apply {
            text = "DISCONNECT"
            setOnClickListener { disconnectWireGuard() }
        })
        root.addView(space(8))
        root.addView(label("OpenVPN, SOCKS/tun2socks and TLS/SNI are listed as future modules, not active transports yet. SNI is not a source of internet access. This app does not bypass carrier plans or network restrictions.", 12f, Color.LTGRAY))
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun requestVpnPermissionAndConnect() {
        val raw = configInput.text.toString().trim()
        if (raw.isEmpty()) {
            status.text = "Paste your authorised WireGuard client configuration first."
            return
        }
        val permissionIntent = VpnService.prepare(this)
        if (permissionIntent != null) {
            pendingConfig = raw
            startActivityForResult(permissionIntent, VPN_PERMISSION_REQUEST)
        } else {
            connectWireGuard(raw)
        }
    }

    private var pendingConfig: String? = null

    private fun connectWireGuard(raw: String) {
        status.text = "Starting WireGuard…"
        worker.execute {
            try {
                val parsed = Config.parse(ByteArrayInputStream(raw.toByteArray(Charsets.UTF_8)))
                val activeBackend = backend ?: GoBackend(applicationContext).also { backend = it }
                activeBackend.setState(wireGuardTunnel, Tunnel.State.UP, parsed)
                runOnUiThread { status.text = "WireGuard tunnel is active." }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "Could not start tunnel: ${e.message ?: e.javaClass.simpleName}"
                }
            }
        }
    }

    private fun disconnectWireGuard() {
        status.text = "Disconnecting…"
        worker.execute {
            try {
                backend?.setState(wireGuardTunnel, Tunnel.State.DOWN, null)
                runOnUiThread { status.text = "Disconnected." }
            } catch (e: Exception) {
                runOnUiThread { status.text = "Disconnect error: ${e.message ?: e.javaClass.simpleName}" }
            }
        }
    }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, height)
    }

    @Deprecated("Deprecated by Android but retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == VPN_PERMISSION_REQUEST) {
            val config = pendingConfig
            pendingConfig = null
            if (resultCode == RESULT_OK && config != null) connectWireGuard(config)
            else status.text = "VPN permission was not granted."
        }
    }

    override fun onDestroy() {
        worker.shutdown()
        super.onDestroy()
    }

    companion object {
        private const val VPN_PERMISSION_REQUEST = 41
    }
}
