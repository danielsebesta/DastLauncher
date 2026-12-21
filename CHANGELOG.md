# Changelog

All notable changes to DastLauncher are documented in this file. The format follows
[Keep a Changelog](https://keepachangelog.com/).

## [Unreleased]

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
