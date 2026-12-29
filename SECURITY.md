# Security policy

DastLauncher is a strictly offline Android launcher: it declares no
`INTERNET` permission, has no accounts, and sends no telemetry. This
rules out many kinds of network vulnerabilities, but local issues
are still important. An example is anything that could leak
notification content, usage data, contacts matched in search, or
Private Space apps to another app, or to a backup or log the user did
not choose.

## Reporting a vulnerability

Please report security issues privately through GitHub's private
vulnerability reporting for this repository:

1. Open the repository on GitHub.
2. Go to the **Security** tab.
3. Choose **Report a vulnerability** and describe the issue there.

That creates a private advisory visible only to the reporter and the
maintainer. Please do not open a public issue for a security problem,
and do not include other people's personal data (notification text,
contact details, screenshots of a Private Space) in a report — a
minimal reproduction with dummy data is enough.

Useful reports include: the app version or commit, the Android
version and device, the exact steps to reproduce, and what data or
boundary you believe is exposed. Reports about the absence of
network access, or about features working as documented in
`docs/privacy.md`, are not vulnerabilities.

## Supported versions

Only the latest
[release](https://github.com/danielsebesta/DastLauncher/releases/latest)
gets security fixes. A fix ships in a new release; older versions are
not patched. If you can, check that the problem is still there in the
latest release before you report it.

## Scope notes

- The launcher cannot protect data from a compromised operating
  system, a rooted device, or someone who can unlock the phone.
  Private Space support is about not surfacing private-profile apps
  and content in the launcher UI. It does not protect them like a
  secure vault.
- Backups are user-controlled files. Their protection depends on the
  password the user sets and where the user stores the file; see
  `docs/privacy.md`.
- Signing keys and release credentials are never stored in this
  repository. A report claiming to have found one here is welcome
  via the private channel above.
