package site.baltygram.vpn

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.view.View
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var sni: EditText
    private lateinit var dns: EditText
    private lateinit var status: TextView
    private val selectedPackages = linkedSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 20, 36)
        window.navigationBarColor = Color.rgb(12, 20, 36)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(12, 20, 36))
        }
        fun text(value: String, size: Float, color: Int = Color.WHITE) = TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
        }
        root.addView(text("BALTYVPN", 26f))
        root.addView(text("Private networking • split tunnelling", 13f, Color.LTGRAY))
        root.addView(space(18))
        root.addView(text("TLS server name (SNI)", 14f))
        sni = EditText(this).apply { hint = "vpn.example.com"; setSingleLine(); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY) }
        root.addView(sni)
        root.addView(text("DNS resolver", 14f))
        dns = EditText(this).apply { hint = "1.1.1.1"; setSingleLine(); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY) }
        root.addView(dns)
        root.addView(Button(this).apply { text = "Choose apps that may use the VPN"; setOnClickListener { showApps() } })
        root.addView(space(8))
        status = text("Tunnel engine not configured. No traffic is being routed.", 13f, 0xFFFFCC80.toInt())
        root.addView(status)
        root.addView(Button(this).apply {
            text = "CHECK VPN PERMISSION"
            setOnClickListener {
                val permission = VpnService.prepare(this@MainActivity)
                if (permission != null) startActivityForResult(permission, 41)
                else status.text = "VPN permission granted. Add a supported tunnel transport before connecting."
            }
        })
        root.addView(text("SNI is a TLS hostname setting, not an internet connection. Use a server and account you are authorised to access. This starter build does not bypass carrier restrictions.", 12f, Color.LTGRAY))
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, height) }

    private fun showApps() {
        val pm = packageManager
        val apps = pm.getInstalledApplications(0).filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }
        val labels = apps.map { pm.getApplicationLabel(it).toString() + "  (" + it.packageName + ")" }.toTypedArray()
        val checked = BooleanArray(apps.size) { selectedPackages.contains(apps[it].packageName) }
        AlertDialog.Builder(this).setTitle("Per-app routing")
            .setMultiChoiceItems(labels, checked) { _, which, isChecked ->
                val pkg = apps[which].packageName
                if (isChecked) selectedPackages.add(pkg) else selectedPackages.remove(pkg)
            }
            .setPositiveButton("Save") { _, _ ->
                status.text = if (selectedPackages.isEmpty()) "No apps selected. Choose apps to prepare a split-tunnel profile."
                else selectedPackages.size.toString() + " app(s) selected for the split-tunnel profile. Transport engine still required."
            }.setNegativeButton("Cancel", null).show()
    }

    @Deprecated("Deprecated by Android but retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 41) status.text =
            if (resultCode == RESULT_OK) "VPN permission granted. No tunnel is active until a transport backend is installed."
            else "VPN permission denied."
    }
}
