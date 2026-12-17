# BaltyVPN

Android VPN client foundation with a modular transport plan and an embedded WireGuard userspace backend.

## Transport modules

| Transport | Status | Purpose |
| --- | --- | --- |
| WireGuard | Integrated dependency / first active backend | Encrypted VPN using a WireGuard profile from a server you are authorised to use |
| OpenVPN | Planned adapter | Compatibility with an OpenVPN server/profile |
| SOCKS + tun2socks | Planned adapter | Routes traffic through an authorised SOCKS proxy; not a full VPN protocol by itself |
| TLS/SNI transport | Planned adapter | TLS connection to a compatible server you control or are authorised to access |

The active backend uses the official com.wireguard.android:tunnel library. The app does not bundle arbitrary .so files: the library supplies its supported userspace implementation and native components.

## Current limits

- A valid WireGuard client configuration and a reachable, authorised WireGuard server are required.
- WireGuard does not use the SNI field. SNI belongs to a future compatible TLS transport module and does not create connectivity by itself.
- The OpenVPN, SOCKS/tun2socks, and TLS entries are architecture targets, not working transports yet.
- Per-app routing is not yet wired into the active backend. The app picker must not be treated as enforcing split tunnelling until that is implemented and tested.
- This app does not bypass carrier billing, data plans, network access controls, or service restrictions.

## Build

Run gradle assembleDebug, or use the GitHub Actions workflow and download the BaltyVPN-debug artifact.

## References

- WireGuard Android embedding documentation: https://www.wireguard.com/embedding/
- WireGuard Android tunnel library: https://central.sonatype.com/artifact/com.wireguard.android/tunnel
