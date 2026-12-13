# Easy install: download page on GitHub Releases (approved 2026-12-13)

Intent: put the app on other Windows PCs, Android phones and Android TVs with one link.

Goals: one command builds and publishes; fixed file names; Android updates itself from our releases.
Non-goals: iPhone, Samsung/LG TVs, app stores. Anti-goal: any key, login or playlist in a published file.
Constraint: our signature differs from the original app's, so Android will not install over it.

Approaches: (1) public GitHub Releases, picked: one link, updater can use it. (2) shared Drive folder:
private, but every update is copied by hand.

Plan
1. Updater reads cryptomonkeh/nuviomobile releases.
2. scripts/release.ps1: refuses if any build-embedded key is set; version 1.1.<commit count>;
   builds APKs (arm64-v8a, armeabi-v7a) and the Windows MSI; publishes release v<version>.
3. Check: signatures, versions, and that the published links download.
