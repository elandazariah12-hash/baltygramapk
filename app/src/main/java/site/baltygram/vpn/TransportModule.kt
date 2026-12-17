package site.baltygram.vpn

/**
 * Transport registry keeps protocol-specific implementations separate.
 * Only WireGuard is enabled in this build; the other adapters remain explicitly unavailable.
 */
enum class TransportModule(
    val displayName: String,
    val description: String,
    val isAvailable: Boolean
) {
    WIREGUARD("WireGuard", "Encrypted tunnel using a WireGuard client profile", true),
    OPENVPN("OpenVPN", "OpenVPN-compatible server profile", false),
    SOCKS_TUN("SOCKS + tun2socks", "Forward traffic through an authorised SOCKS proxy", false),
    TLS_SNI("TLS / SNI", "TLS transport for a compatible authorised server", false)
}
