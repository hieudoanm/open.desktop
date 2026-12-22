# OpenDesktop — Master Development Instructions

## Project vision

Build OpenDesktop, a free and open-source desktop environment for Android smartphones.

The objective is to transform compatible Android smartphones into desktop computing devices when connected to an external monitor, keyboard and mouse.

The experience should be comparable to Samsung DeX, Motorola Smart Connect and conventional desktop environments such as KDE Plasma and macOS.

However, OpenDesktop should prioritise:

- Manufacturer independence.
- Open-source development.
- Modern desktop UX.
- Low resource consumption.
- Modular architecture.
- Hardware compatibility.
- Extensibility.
- Privacy and local-first operation.

This project should eventually consist of three architectural layers:

1. OpenDesktop Shell: the desktop user interface.
2. OpenDesktop Core: desktop services and integration.
3. OpenDesktop System: optional deeper AOSP integration.

## Fundamental technical constraint

Do not confuse a desktop launcher with an operating-system-level desktop environment.

A normal Android application cannot arbitrarily control other applications' windows or replace privileged Android System UI functionality.

Use Android's officially exposed APIs wherever possible.

Document functionality that requires:
- Android platform support.
- Manufacturer-specific capabilities.
- Privileged permissions.
- AOSP modifications.
- Root access.

The initial application should not require root.

## Development workflow

Work through the seven phases sequentially.

Do not skip phases or silently combine milestones.

At the beginning of each phase:

1. Inspect the repository.
2. Review existing documentation.
3. Review previous architectural decisions.
4. Identify implemented and missing functionality.
5. Check existing tests.
6. Produce a concise implementation plan.

During development:

- Preserve working functionality.
- Follow established project conventions.
- Avoid unnecessary dependencies.
- Prefer official Android APIs.
- Use Kotlin for Android integration.
- Use Jetpack Compose for the user interface.
- Use Rust only for functionality that benefits from native implementation.
- Avoid placeholder functionality presented as completed.
- Do not introduce mock data into production functionality.
- Maintain clear error handling.
- Add automated tests for important behaviour.
- Update documentation when architectural decisions change.

At the end of every phase:

1. Run relevant tests.
2. Run static analysis.
3. Run formatting checks.
4. Build the application.
5. Review the implementation.
6. Update documentation.
7. Update the roadmap.
8. Record known limitations.

Do not begin the next phase until the current phase meets its acceptance criteria, unless a documented dependency requires parallel investigation.

## Project structure

Use a modular structure that can evolve as the project grows.

Suggested structure:

- app/
- core/
- core:common/
- core:designsystem/
- core:configuration/
- core:platform/
- feature:desktop/
- feature:launcher/
- feature:taskbar/
- feature:settings/
- feature:files/
- feature:notifications/
- feature:workspaces/
- feature:display/
- feature:input/
- native/
- docs/
- scripts/

Adapt the actual structure to Gradle's module conventions.

Avoid creating empty modules simply to match this proposed structure.

## Design direction

The application should look like a modern desktop operating system.

Design references:
- Linear.
- macOS.
- KDE Plasma.
- Raycast.
- Modern Linux desktop environments.

Use:
- Clean typography.
- Restrained shadows.
- Subtle borders.
- Consistent spacing.
- Minimalist icons.
- Carefully designed animations.
- Light and dark themes.
- Responsive desktop layouts.

Avoid:
- Oversized mobile navigation.
- Excessive rounded cards.
- Unnecessary gradients.
- Visually noisy interfaces.
- Smartphone-style layouts stretched across a monitor.

The desktop interface must be designed for keyboard, mouse and touch interaction.

## Documentation requirements

Maintain:
- README.md
- CONTRIBUTING.md
- LICENSE
- CHANGELOG.md
- docs/architecture/
- docs/design/
- docs/research/
- docs/testing/
- docs/roadmap.md

Document architectural decisions using ADRs where appropriate.

## Completion principle

A feature is complete only when its implementation, testing, documentation and known limitations have been reviewed.

Never claim universal Android compatibility without physical device testing.

Prioritise a reliable, maintainable foundation over a large collection of partially functional features.
