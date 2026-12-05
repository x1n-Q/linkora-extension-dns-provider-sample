# Linkora Community Subdomain Sample

A deliberately harmless community extension demonstrating Linkora module
discovery and narrow hostname-provider capabilities.

It never contacts an external service. `hostname.preview` returns a name below
the reserved `.invalid` top-level domain, so it cannot accidentally publish a
real project.

## Trust status

This project is a **Community Extension**. It is not Official Linkora and is not
Linkora Verified. Linkora should display its community warning before allowing
activation.

## Capabilities

- `network.hostname.provision`
- `network.tunnel.control`

The sample does not request project files, database access, Linkora account
tokens, runtime installation, or arbitrary command execution.

## Build for the Linkora QA app

```bash
./scripts/create-dev-keystore.sh
./gradlew testQaDebugUnitTest lintQaDebug assembleQaDebug
```

The APK is written to `app/build/outputs/apk/qa/debug/`. The generated sample
keystore is excluded from Git and intentionally differs from Linkora's debug
signer, allowing the QA app to classify the APK as Community.

The development key is only for local testing. Real publishers must protect a
stable release signing key because Linkora pins publisher certificate digests
across upgrades.
