# Security policy

DastLauncher is a strictly offline Android launcher: it declares no
`INTERNET` permission, has no accounts, and sends no telemetry. That
removes whole classes of network vulnerabilities, but local issues
still matter — for example anything that could leak notification
content, usage data, contacts matched in search, or Private Space
apps to another app or to a backup/log the user did not choose.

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

There is intentionally no security contact email address in this
document: none has been designated. If private vulnerability
reporting is not enabled on the repository when you read this, that
is a maintainer setup step still to do, not a reason to disclose
publicly — please wait for it or ask the maintainer through a
non-sensitive channel how to report.

Useful reports include: the app version or commit, the Android
version and device, the exact steps to reproduce, and what data or
boundary you believe is exposed. Reports about the absence of
network access, or about features working as documented in
`docs/privacy.md`, are not vulnerabilities.

## Supported versions

No public release has been made yet, so there is currently no
supported-version table to publish honestly. Until the maintainer
designates a first release and a support policy, assume only the
latest code on the default branch receives security fixes, and older
or internal builds do not.

<!-- Maintainer: replace this section at first release with the real
     supported versions and end-of-support terms. Do not invent them
     before that decision exists. -->

## Scope notes

- The launcher cannot protect data from a compromised operating
  system, a rooted device, or someone who can unlock the phone.
  Private Space support is about not surfacing private-profile apps
  and content in the launcher UI; it is not a vault.
- Backups are user-controlled files. Their protection depends on the
  password the user sets and where the user stores the file; see
  `docs/privacy.md`.
- Signing keys and release credentials are never stored in this
  repository. A report claiming to have found one here is welcome
  via the private channel above.
