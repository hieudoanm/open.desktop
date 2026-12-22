# Security policy

## Supported versions

OpenDesktop is in early development and has no supported stable release yet. Security fixes are applied to the default branch when possible.

## Reporting a vulnerability

Do not disclose a vulnerability in a public GitHub issue.

Please report privately through the repository owner's GitHub security advisory workflow when available, or contact the maintainer through the contact method listed on their GitHub profile.

Include:

- affected commit or build;
- Android version and device model;
- reproduction steps;
- expected and actual behaviour;
- whether notification, storage or accessibility permissions are involved;
- logs with secrets and personal data removed.

## Security posture

The standard application is designed around these constraints:

- no root requirement;
- no telemetry;
- no hidden clipboard monitoring;
- scoped storage access explicitly granted by the user;
- notification access only after explicit Android permission activation;
- no private signing keys in the repository;
- no unnecessary network dependency for core functionality.

## Sensitive areas

Extra review is required for changes involving:

- notification content;
- file deletion or movement;
- external display sessions;
- package launching;
- IPC or future privileged services;
- dependency updates;
- release signing.
