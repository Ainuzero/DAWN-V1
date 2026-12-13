# OpenUtauMobile Feasibility & Build Notes

Source inspected: `vocoder712/OpenUtauMobile` at commit `11a8cf62bbaec7c8317a228121318be2a0c3d73d`
- `.github/workflows/build-all-platforms.yml`
- `README.md`

---

## 1. Branch Status (`dev` vs `master`)

Per `README.md`:
- **`master` branch**: Considered **legacy mode**.
- **`dev` branch**: Active development has moved here for a major **V2 rewrite**:
  - New architecture & redesigned UI system
  - Improved platform abstraction
  - Agent-assisted development workflow
  - Ongoing large-scale refactoring (project structure and internal implementations change frequently)
- Clone command for active development:
  ```bash
  git clone -b dev https://github.com/vocoder712/OpenUtauMobile.git
  ```
- Nightly builds for `dev` are available via `https://nightly.link/vocoder712/OpenUtauMobile/workflows/main/dev`.

---

## 2. Android Build Requirements

From `.github/workflows/build-all-platforms.yml` (Android job):

### Toolchain & Workloads
- **OS**: `ubuntu-latest`
- **.NET SDK**: Configured via `global.json` (`actions/setup-dotnet@v4`)
- **Target Framework**: `net10.0-android36.0` (`OpenUtauMobile.Android/OpenUtauMobile.Android.csproj`)
- **Java**: Temurin JDK 17 (`actions/setup-java@v4`, `distribution: temurin`, `java-version: 17`)
- **.NET Workload**:
  ```bash
  dotnet workload install android
  ```
  *(Note: `README.md` still references `.NET 9.0 SDK` and `dotnet workload install maui` in its iOS/MAUI guide, whereas the CI workflow at this commit targets `net10.0-android36.0` with the `android` workload.)*

### Supported Architectures / RIDs
- `arm64` (`android-arm64`)
- `armhf` (`android-arm`)
- `x64` (`android-x64`)

### Build & Memory Notes
- **Swap space**: The CI workflow allocates a **6 GB swap file** (`/runner-swapfile`) before running `dotnet publish`, indicating high memory usage during Release APK builds.
- **Publish command**:
  ```bash
  dotnet publish OpenUtauMobile.Android/OpenUtauMobile.Android.csproj \
    -c Release \
    -f net10.0-android36.0 \
    -r <rid> \
    -p:AndroidPackageFormat=apk \
    -p:AndroidKeyStore=true \
    -p:AndroidSigningKeyStore="<path>/signing.keystore" \
    -p:AndroidSigningStorePass="$KEYSTORE_PASSWORD" \
    -p:AndroidSigningKeyAlias="$KEY_ALIAS" \
    -p:AndroidSigningKeyPass="$KEY_PASSWORD"
  ```
- **Output**: `OpenUtauMobile.Android/bin/Release/net10.0-android36.0/<rid>/publish/*-signed.apk`

---

## 3. USTX, DiffSinger & Runtime Notes

From `README.md`:
- **Core & USTX Support**: Based on `OpenUtau.Core` (`stakira/OpenUtau`) with patches applied. Fully supports OpenUtau `.ustx` project files (can be opened directly from the home screen `Open` button).
- **Crash Recovery**: Generates `.autosave.ustx` recovery files in the same directory as the project file.
- **Supported Singer Types**:
  - **DiffSinger**
  - **UTAU**
  - **Vogen**
  - Other untested singer types are not guaranteed to work.
- **Voicebank Installation**: Voicebanks are typically packaged as `.zip` files and installed in-app via `Singer` → `+` → select ZIP.
- **Platform Compatibility**: Android 5.0+ (and iOS 15.0+, self-build required).
- **Stability**: Marked as very unstable due to framework memory management issues; users are advised to save often.
- **License**: Apache 2.0 (not the official OpenUtau application).
