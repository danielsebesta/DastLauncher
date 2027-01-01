# Security policy

## Supported versions

Only the [latest release](https://github.com/danielsebesta/DastLauncher/releases/latest) gets security fixes. Fixes ship in a new release, and older versions are not patched.

## Reporting a vulnerability

Please do not open a public issue. [Report it privately on GitHub](https://github.com/danielsebesta/DastLauncher/security/advisories/new) instead. Only you and the maintainer can see the report.

Include:

- the app version or commit
- your device and Android version
- the steps to reproduce the problem
- the data or permission that is exposed

Use made-up data in your example. Leave out real notifications, contacts and screenshots of a Private Space.

## What counts

DastLauncher has no internet permission, no accounts and no telemetry, so most reports will be about data on the phone. We want to hear about anything that leaks notification content, usage data, contacts or Private Space apps to another app, a log or a backup the user did not choose. Signing keys or release credentials found in this repository count too.

These are not vulnerabilities in DastLauncher:

- Data exposed by a rooted or compromised system, or by someone who can unlock the phone. DastLauncher keeps Private Space apps out of sight, but it can't protect them from someone who has access to the phone.
- A backup that someone else can read because it has no password or a weak one. See the [privacy policy](docs/privacy.md).
- Behavior described in the privacy policy.
