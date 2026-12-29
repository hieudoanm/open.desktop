# Development setup

## Requirements

- JDK 21.
- Android SDK with API 37.0 platform and build tools.
- Gradle wrapper included in the repository.
- Optional: Android device or emulator for runtime validation.

Point Gradle at the SDK using `ANDROID_HOME` or a gitignored `local.properties` file.

## Commands

```bash
make format                      # auto-format Kotlin sources and Gradle scripts
make lint                        # Kotlin formatting checks and Android static analysis
make test                        # all local unit tests
make build                       # build debug APK
make verify                      # lint, test and build
cd packages/apps/native/mobile/android
./gradlew :core:common:test      # fast pure-JVM tests
make assets                      # regenerate branding PNG assets
./scripts/install.sh             # build and install on a connected Android device
./scripts/install.sh --launch    # build, install and launch
```

## Branching and commits

- Keep changes focused.
- Use Conventional Commits.
- Do not rewrite or force-push published history without explicit approval.
- Prefer rebase-first integration when incorporating remote changes.

## Repository layout

- `app/` — Android application.
- `core/common/` — pure Kotlin domain logic.
- `docs/development/` — phase specifications and engineering docs.
- `docs/architecture/` — architecture and compatibility.
- `docs/research/` — platform, competitive and system-integration research.
- `docs/design/` — UX specifications.
- `docs/testing/` — test strategy.
- `.github/` — CI and community templates.
