# CLmA native plugins

Small, dependency-free native plugins for CLmA. Every plugin is a standalone Android APK with `assets/clma-plugin.json` and is compiled against a compile-only copy of CLmA's `plugin-api` contract.

Plugins:

- text-kit: text transform and statistics.
- hash-kit: SHA-256 / MD5 / Base64.
- json-kit: JSON pretty-print and key read.

All plugins are pure computation: no permissions, no network, no storage, no external apps.
