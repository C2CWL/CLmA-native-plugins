# CLmA native plugins

Small, dependency-free native plugins for CLmA. Every plugin is a standalone Android APK with `assets/clma-plugin.json` and is compiled against a compile-only copy of CLmA's `plugin-api` contract.

Plugins:

- text-kit: text transform and statistics.
- hash-kit: SHA-256 / MD5 / Base64.
- json-kit: JSON pretty-print and key read.
- uuid-kit: UUID v4 and timestamp conversion.
- regex-kit: regex match and replace.
- unit-kit: length, mass and temperature conversion.
- color-kit: hex/RGB/HSL conversion.
- fetch-kit: HTTP fetch and POST requests.
- qr-kit: QR generation and decoding.
- image-kit: image info, resize and compression.

All plugins are pure computation: no permissions, no network, no storage, no external apps.
