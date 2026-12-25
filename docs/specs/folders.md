# Folders among favourites

What home does with folders: the folder row, and how the Folder sheet and the App sheet's folder picker reach the
library. It narrows [app-popup.md](app-popup.md) section 2.7 (rules 33–40) and [home-and-rail.md](home-and-rail.md)
rule 12; where they differ, they win and this file is wrong.

## 1. Purpose

A folder groups apps into one named favourites row, so a set of related apps takes one line of the column.

## 2. Behaviour

1. **The row.** A folder is a favourites row in the user's order, drawn like an app row (home design brief 1): the
   icons of its first four apps in a two-by-two grid in the icon's place, its name, and "N apps" under it. No card and
   no border. It dims and scrubs with the other favourites.
2. **Opening.** Tapping the row, long-pressing it, or swiping it toward the thumb side opens the Folder sheet of
   `:feature:apppopup` (app-popup rule 35); a folder has no Row popup and no App sheet of its own. The sheet is the
   Row popup's centred card: 28 dp corners on `surfaceContainerHigh`, equal margins, at most 360 dp wide. The rail steps
   aside while it is open.
3. **Folder sheet.** Header with the name and member count, the member rows, and **Rename**, **Edit members** and
   **Delete folder** (app-popup rules 36–39). Every change applies at once. The home host handles the sheet's events:
   a tap on a member launches it and closes the sheet; a long-press opens that app's App sheet on top, and closing it
   returns to the folder; a member's row swipe works as on home (rule 7); Rename trims and refuses a blank name (up to
   30 characters); a member moves to the place where it is dropped among the members the sheet shows; Add apps opens
   the same picker as Add favorites, with real icons, letters and a search field, and lists every personal and work
   app with the members checked; removing the last member, or confirming Delete folder, deletes the folder and closes
   the sheet. The apps stay installed and in the app list.
4. **Creating and joining.** The App sheet of a personal or work app offers **Folder**: a picker with every folder
   (checked where the app is a member) and "New folder". Checking applies at once. "New folder" creates a folder with
   this app as its first member and appends its row to the end of the favourites. An app may be a favourite and a
   member of any number of folders. A Private Space app is not offered the Folder action and is never written.
5. **When apps come and go.** A folder with no app the index still has is not a row; it stays stored. A folder with one
   app is still a folder row. Hidden members stay in the folder and are marked hidden in the sheet.
7. **Member swipe.** A row swipe on an app member opens its Row popup on top of the sheet exactly as on home
   (app-popup rule 53): while the finger moves, at 32 dp from the touch, with one light tick, the row springing back,
   moving back to 70 % folding it, a cancelled gesture folding it. Either side opens it unless that side's row swipe is
   bound to Nothing; the folder has no other row actions, so a side bound to another action also opens the popup. The
   card grows out of the member row and folds back into it on Back, predictive back, a tap or swipe outside and "More
   options"; the folder is dimmed while the card is
   over it, so that the two never read as one; the sheet stays open, unchanged and at the same scroll position, and is hidden from accessibility while
   the popup is on top. Launching anything from the popup leaves both (app-popup rule 37). A pinned shortcut member's
   swipe opens its Shortcut sheet on release at 72 dp. A vertical drag scrolls the sheet, a long-press keeps its App
   sheet, and in Edit members the swipe does nothing. The swipe's distances and bias are one definition shared with
   home (`RowSwipeRule` in `:core:ui`).
8. **Storage.** `:data:library` keeps folders with the favourites (`FolderDao`, `LibraryStore.createFolder` and the
   other folder calls, including `moveFolderMember`), so folders survive a restart and are wiped on a fresh install
   with the rest of the library. Pinned shortcuts as members are stored but not drawn yet: home has no shortcut rows.

## 3. Accessibility

- The row is a button labelled "Open folder" whose state description is the member count. Its long-press and swipe
  are shortcuts to the same sheet, so nothing needs a gesture.
- An app member row has the home rows' "Notifications and shortcuts" custom action, which opens its Row popup.
- Reordering uses the sheet's "Move up" and "Move down" buttons; nothing needs a drag.

## 4. Acceptance criteria

1. A folder row shows its first apps' icons, its name and "N apps", among the favourites in the stored order.
2. Tap, long-press and swipe toward the thumb each open that folder's sheet and nothing else.
3. Rename, move, add, remove, delete and launch from the sheet change the library and the sheet at once; removing the
   last member or deleting the folder closes the sheet.
4. "New folder" from an App sheet appends a folder holding that app; the picker checks and unchecks membership.
5. A Private Space app has no Folder action and never becomes a member.
6. Swiping an app member opens its Row popup while the finger moves; moving back or a cancel folds it; closing it
   leaves the sheet open and unchanged; in Edit members the swipe does nothing; TalkBack offers the same as an action.

## 5. Not yet

- Undo after the last member is removed or the folder is deleted (app-popup rule 39): the sheet closes without one.
- Pinned shortcuts as members and as favourite rows, and folders in the app list (parity P11).
