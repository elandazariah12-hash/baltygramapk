# BaltyVPN

An Android VPN client starter focused on explicit, user-controlled split-tunnel profiles.

## Included in this first build
- Native Android/Kotlin project.
- SNI and DNS profile fields.
- Installed-app picker for per-app routing profiles.
- Android VPN permission flow.
- GitHub Actions debug APK build.

## Important status
This first build is a compiling client foundation, **not yet a working traffic tunnel**. The VPN service intentionally does not create a TUN interface until a real transport backend is integrated. A TUN interface without packet forwarding would blackhole selected apps' traffic.

SNI is the TLS Server Name Indication hostname; it does not create connectivity or provide free data. Use only VPN/proxy servers and credentials you are authorised to use. This project does not implement carrier-billing circumvention or domain-fronting to evade network access controls.

## Build
Run `gradle assembleDebug`, or push to `main` and download the `BaltyVPN-debug` artifact from GitHub Actions.

## Next engineering milestone
Integrate a maintained VPN transport (for example, a WireGuard-compatible backend) and connect Android's per-app allowlist to that backend. Add persistent profiles, DNS routing, connection state and traffic counters only when they reflect the actual tunnel state.
