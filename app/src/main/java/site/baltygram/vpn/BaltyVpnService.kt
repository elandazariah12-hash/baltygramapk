package site.baltygram.vpn

import com.wireguard.android.backend.GoBackend

/**
 * WireGuard's supported userspace backend owns the TUN interface and packet forwarding.
 * Do not replace this with a plain VpnService unless implementing a complete packet engine.
 */
class BaltyVpnService : GoBackend.VpnService()
