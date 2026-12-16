package site.baltygram.vpn

import android.net.VpnService

/** Does not create a TUN interface until a real transport backend is integrated.
 * An unhandled TUN interface would silently break selected apps' connectivity. */
class BaltyVpnService : VpnService()
