# Changelog

All notable changes to DastLauncher are documented in this file. The format follows
[Keep a Changelog](https://keepachangelog.com/).

## [Unreleased]

## [0.1.2] - 2026-12-21

### Added
- Recently installed apps appear in the empty search view, beside eight suggestions, and follow the active mode.
- Turning on a feature asks for the permission it needs: the next event asks for the calendar, contact search for contacts, and the notification summary shows the access card when notification access is missing. The Dast Button's Lock screen action opens the accessibility disclosure instead of sitting disabled.

### Changed
- The alphabet rail has larger letters set closer together, a rounded pyramid wave under the thumb that dims letters away from it, and a bubble that moves aside only when the thumb reaches the edge. The digits and symbols section is drawn as "#".
- Back from an app opened from the app list or a folder returns to the same place within 6 s; the Home button or gesture, the screen turning off and later returns always land on Home at rest.
- Home no longer lists recently installed apps; they live in search.
- The Modes page uses the shared settings design.

### Fixed
- Home draws its finished state, icons included, as the first frame after a cold start instead of a loading spinner or letter placeholders.
- An app's name never falls back to its package or class name.

## [0.1.1] - 2026-12-21

### Added
- Home moves as one body: a pull past either end, or a swipe at rest, gives with rubber-band resistance and springs back. Lists, search and settings share the same pull.
- Themed icons fall back to a tonal version of the app's own icon instead of a generic category symbol.

### Changed
- The alphabet rail draws every letter at every text size, in portrait, landscape and split screen; it no longer thins to dots.
- The media card is one compact, translucent row tinted by the cover. A sideways swipe pauses and hides it instead of skipping the track, and the progress line runs the card's full width.
- Colours always come from the wallpaper.
- Every themed glyph is sized to the same share of the icon shape, weighted by how much it inks. A monochrome layer is no longer inset twice, so glyphs such as Google Drive's are no longer tiny.
- Lifting a logo off a legacy or adaptive icon handles gradient plates, drop shadows and plates inside plates.
- Returning to Home from the app list settles the favourites back in smoothly, and Home no longer fades in on every unlock.

### Removed
- Theme presets, manual accent colours, the colour picker and the `/theme` search command. Backups from 0.1.0 that name an accent still restore.

### Fixed
- Search could crash with a duplicate key for apps that have several launcher activities, for example when typing "wa".
- A row stayed highlighted after its long-press menu closed.
- Switching only between light and dark did not refresh themed icons.
- Icons cached by an earlier version kept their old glyphs after an update.

## [0.1.0] - 2026-12-20

First public development build.
