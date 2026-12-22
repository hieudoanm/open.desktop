# Technology decisions

## Summary

| Area | Decision | Rationale |
| --- | --- | --- |
| Android implementation | Kotlin | Official Android language, strong coroutine support, type safety |
| UI | Jetpack Compose + Material 3 | Modern declarative UI, desktop-responsive layouts, input semantics |
| Shared logic | Pure Kotlin/JVM module | Fast unit tests and reuse outside Android UI |
| Build | Gradle Kotlin DSL + version catalog | Reproducible dependency management |
| Preferences | Preferences DataStore | Structured simple preferences without a database migration burden |
| Structured storage | SQLite only when needed | Current state does not justify a relational schema |
| File access | Storage Access Framework + DocumentFile | Respects Android scoped storage and explicit user consent |
| Async work | Kotlin coroutines + Flow | Lifecycle-aware streams and cancellation |
| Native code | None currently | No current feature justifies Rust/NDK complexity |
| CI | GitHub Actions | Standard public-repository automation |
| DI framework | None currently | `AppContainer` is small and explicit; avoid unnecessary dependency |

## Kotlin

Kotlin is used for all application and shared-module code. It is the primary language for modern Android development and interoperates with all required platform APIs.

## Jetpack Compose

Compose is appropriate for OpenDesktop because desktop shell interfaces are highly state-driven: launcher visibility, taskbar state, workspaces, display changes, settings and file browsing all benefit from declarative state rendering.

Compose also provides pointer input, keyboard input, accessibility semantics and adaptive layouts. These are necessary for a keyboard/mouse desktop interface.

Material 3 is used as a baseline design system, but OpenDesktop does not simply stretch a mobile layout across a monitor. Desktop-specific components are implemented in the shell.

## Pure Kotlin core module

`core:common` deliberately has no Android dependency. This provides:

- fast JVM tests;
- clear separation of policy from platform integration;
- a reusable foundation for future privileged components;
- fewer Compose/UI dependencies in business logic.

## DataStore

Preferences DataStore is used for settings and small collections. It is suitable for the current shape of the data and avoids maintaining SQLite migrations prematurely.

SQLite should be introduced only when a feature requires relational querying, large indexes or transactional structured data — for example, persistent file indexing after explicit user consent.

## Rust

Rust is not currently used.

Rust may become appropriate for a future low-level service, parser or performance-sensitive component. At present it would add NDK build complexity without a measurable user benefit. If introduced, the integration boundary must be documented and reproducible.

## Notifications

`NotificationListenerService` is the official Android mechanism for observing notifications. It requires explicit user approval and is not treated as silently available functionality.

## External display

`DisplayManager` is used for discovery. `Presentation` is used for application-controlled external-display content.

Android desktop windowing and manufacturer desktop modes are platform capabilities. OpenDesktop detects and adapts where possible but does not claim to replace the system window manager.

## Version policy

Dependency versions are pinned in `gradle/libs.versions.toml`. Floating versions are not used. Dependency updates should be reviewed rather than automatically merged without verification.
