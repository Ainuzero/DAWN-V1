# UAPMD Android Build Feasibility

Source inspected: `atsushieno/uapmd` `.github/workflows/android.yml` at commit `09988339bdf0d8bb0b6f1d5959b83a35bfedb40b`.

## Exact Android Build Steps

1. **Checkout `atsushieno/uapmd`** with `submodules: recursive`.
2. **Checkout `atsushieno/aap-core`** (with `submodules: recursive`) into `android/external/aap-core` (because `android/.gitmodules` is not fetched by top-level checkout).
3. **Checkout `atsushieno/aap-ara`** (with `submodules: recursive`) into `android/external/aap-ara`.
4. **Set up JDK 17** (`temurin` distribution).
5. **Cache Gradle & CPM**:
   - Gradle: `~/.gradle/caches`, `~/.gradle/wrapper`
   - CPM (CMake Package Manager): `~/.cache/CPM/uapmd`
6. **Publish `aap-core` to `mavenLocal`**:
   - `working-directory: android/external/aap-core`
   - `./gradlew --no-daemon publishToMavenLocal`
7. **Publish `aap-ara` to `mavenLocal`**:
   - `working-directory: android/external/aap-ara`
   - `./gradlew --no-daemon :androidaudioplugin-ara:publishToMavenLocal`
8. **Build `uapmd-app`**:
   - `working-directory: android`
   - `CPM_SOURCE_CACHE=/home/runner/.cache/CPM/uapmd`
   - `./gradlew --no-daemon assembleDebug bundleRelease` (or `assembleDebug` for un-signed proof-of-build).
9. **Sign & Upload (upstream)**:
   - Upstream bumps `versionCode` in `android/app/build.gradle.kts` and signs `android/app/build/outputs/bundle/release` using `SIGNING_KEY_*` secrets.

## NDK / Gradle / SDK / Runner Requirements

- **Runner**: `ubuntu-24.04` (pre-installed Android SDK/NDK on GitHub-hosted runner).
- **JDK**: Java 17 (`temurin`).
- **Gradle**: Uses repository `./gradlew` wrapper with `--no-daemon`.
- **Native Build**: CMake invoked via Gradle `externalNativeBuild`; pulls C++ dependencies via CPM (`CPM_SOURCE_CACHE`).
- **Unpublished Dependencies**: `aap-core` and `aap-ara` are not published to Maven Central; they must be checked out and published to `mavenLocal` before building `uapmd-app`.

## Proof-of-Build Workflow

Created at `.github/workflows/uapmd-proof-build.yml` to validate `assembleDebug` on `ubuntu-24.04` without requiring release signing secrets.
