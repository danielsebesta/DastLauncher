# Releasing

The same text describes a release in all places: the stores, the GitHub release and the "What's new" sheet in the app.

1. Raise `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Write `fastlane/metadata/android/<locale>/changelogs/<versionCode>.txt` for every locale folder. `en-US` is
   required: it is the fallback in the app and the text of the GitHub release.
3. Move the entries of `CHANGELOG.md` from Unreleased to the new version. It is the full record for developers;
   the Fastlane file is the short one for users.
4. Merge, then push the tag `v<versionName>`. `.github/workflows/release.yml` builds, signs and publishes the APK with
   the English changelog as its notes.

   The same run publishes the release to Zapstore when the `ZAPSTORE_SIGN_WITH` secret holds the key of a delegate
   named in the app's Zapstore claim. Without the secret, Zapstore's indexer picks up the release later. Run the
   Zapstore workflow by hand to publish the latest release again.

## Format of a changelog

```markdown
## New
- **Setup guide** with live demos.

## Improved
- The alphabet rail follows your finger.

## Fixed
- Connected Bluetooth devices are found.
```

- Headings in Czech are Novinky, Vylepšení and Opravy. Leave out a heading that has no entry.
- The app understands headings (`##`), entries (`-`) and bold text (`**`). Nothing else is formatted.
- Stores cut the text at 500 characters, Markdown included. `ChangelogAssetsTest` checks the length, the headings and
  that every locale has the same versions.
