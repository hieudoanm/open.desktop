# OpenDesktop roadmap

Status date: 22 December 2026.

Legend: **implemented foundation** means real code exists but still requires device validation; **partial** means some visible behaviour exists but the milestone is incomplete; **planned** means no implementation claim is made.

## Phase 0 — Research, feasibility and architecture

| Item | Status |
| --- | --- |
| Android platform capability classification | Implemented foundation |
| Competitive analysis | Implemented foundation — requires periodic re-verification |
| System architecture | Implemented foundation |
| Technology decisions | Implemented foundation |
| Compatibility matrix structure | Implemented foundation — no physical results yet |
| Design and interface specification | Implemented foundation |
| Testing strategy | Implemented foundation |

## Phase 1 — Desktop shell MVP

| Item | Status |
| --- | --- |
| Android application foundation | Implemented foundation |
| Compose desktop home screen | Implemented foundation |
| Application discovery and launching | Implemented foundation |
| Launcher search/sorting/categories | Implemented foundation |
| Favourites/pinned/desktop shortcuts | Implemented foundation |
| Draggable grid-based icon positions | Implemented foundation — requires device validation |
| Taskbar and clock/status indicators | Implemented foundation |
| Settings and DataStore persistence | Implemented foundation |
| Workspaces foundation | Implemented foundation |
| Keyboard/mouse interaction | Partial |
| Accessibility audit | Planned |
| Screenshot/documentation refresh | Planned |

## Phase 2 — External display and desktop sessions

| Item | Status |
| --- | --- |
| Display discovery and listener lifecycle | Implemented foundation |
| Display settings information | Implemented foundation |
| Shell scaling preference | Implemented foundation |
| External display `Presentation` | Implemented foundation — requires compatible hardware validation |
| Session deduplication/cleanup | Implemented foundation — requires stress testing |
| Independent third-party app hosting on displays | Not available to ordinary app — documented limitation |
| Physical device validation | Planned |

## Phase 3 — Desktop interaction and window management

| Item | Status |
| --- | --- |
| Escape/Meta/Ctrl+K shell shortcuts | Implemented foundation |
| Shortcut domain model and conflict detection | Implemented foundation in `core:common` |
| Shortcut customisation UI | Planned |
| Secondary click/context menus | Implemented foundation |
| Desktop drag interactions | Implemented foundation |
| Trackpad-specific preferences | Planned |
| Real Android desktop-window integration | Platform dependent — not claimed |
| Window switching/snapping/workspaces for third-party windows | Requires platform/system integration — not claimed |

## Phase 4 — Productivity and desktop applications

| Item | Status |
| --- | --- |
| SAF file manager | Implemented foundation |
| Open/create/rename/delete | Implemented foundation |
| Copy/cut/paste within granted storage | Implemented foundation |
| File search in granted tree | Implemented foundation |
| Multi-selection and drag/drop | Planned |
| Notification centre foundation | Implemented foundation — requires explicit user permission |
| Clipboard manager | Implemented foundation — optional memory-only foreground-visible history |
| Global search | Implemented foundation |
| Expanded settings | Implemented foundation |
| Productivity utilities | Under evaluation; not implemented merely for feature count |

## Phase 5 — Advanced system integration and AOSP

| Item | Status |
| --- | --- |
| System integration gap analysis | Implemented foundation |
| AOSP feasibility report | Implemented foundation |
| Custom SystemUI/window-manager implementation | Not started |
| Security assessment for privileged APIs | Initial documentation only |
| Hardware proof-of-concept plan | Initial documentation only |
| AOSP fork | Explicitly deferred |

## Phase 6 — Production readiness

| Item | Status |
| --- | --- |
| CI build/test/lint pipeline | Implemented foundation |
| Project documentation | Implemented foundation |
| Licence | Implemented — MIT License |
| Contribution/security/community files | Implemented foundation |
| Release signing/checksum process | Planned |
| Physical compatibility report | Planned — required before release claims |
| Accessibility audit | Planned |
| Performance profiling | Planned |
| Public release | Not ready |

## Immediate priorities

1. Run the application on physical hardware and record real behaviour.
2. Validate external display presentation on at least one compatible device.
3. Add Compose UI regression tests and stable test tags.
4. Improve workspace management UI (rename/delete/reorder).
5. Add shortcut customisation persistence and conflict UI.
6. Build a foreground-only clipboard utility with transparent privacy behaviour.
7. Measure startup, input latency, memory and recomposition before optimisation.
8. Expand file-manager multi-selection and provider compatibility tests.

## Explicit non-goals for the standard app

- Root requirement.
- Fake third-party window representations.
- Secret clipboard monitoring.
- Unrestricted filesystem claims.
- Universal hardware compatibility claims.
- System-wide window-manager claims.
