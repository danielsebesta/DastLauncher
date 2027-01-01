# Folders among favorites

This spec says what home does with folders: the folder row, and how the Folder sheet and the folder picker of the App
sheet reach the library. It narrows [app-popup.md](app-popup.md) section 2.7 (rules 33–40) and
[home-and-rail.md](home-and-rail.md) rule 12. Where they differ, those two win.

## 1. Purpose

A folder groups apps into one named favorites row, so a set of related apps takes one line of the column.

## 2. Behavior

1. **The row.** A folder is a favorites row in the user's order, drawn like an app row (home design brief 1):
   - the icons of its first four apps in a two-by-two grid in the icon's place;
   - its name, and "N apps" under it;
   - no card and no border.

   It dims and scrubs with the other favorites.
2. **Opening.** Tapping the row, long-pressing it, or swiping it to either side opens the Folder sheet of
   `:feature:apppopup` (app-popup rule 35). A side whose row swipe is bound to Nothing does nothing. A folder has no Row popup and no App sheet of its own. The sheet is the
   centered card of the Row popup: 28 dp corners on `surfaceContainerHigh`, equal margins, at most 360 dp wide. The rail
   moves out of the way while the sheet is open.
3. **Folder sheet.** It has a header with the name and member count, the member rows, and **Rename**, **Edit apps**
   and **Delete folder** (app-popup rules 36–39). Every change applies at once. The home host handles the sheet's
   events:
   - A tap on a member launches it and closes the sheet.
   - A long-press opens that app's App sheet on top. Closing it returns to the folder.
   - A row swipe on a member works as on home (rule 7).
   - Rename trims the name and refuses a blank one (up to 30 characters).
   - A member moves to the place where it is dropped among the members the sheet shows.
   - Add apps opens the same picker as Add favorites, with real icons, letters and a search field. It lists every
     personal and work app, with the members checked.
   - Removing the last member, or confirming Delete folder, deletes the folder and closes the sheet. The apps stay
     installed and in the app list. After Delete folder, a snackbar offers Undo.
4. **Creating and joining.** The App sheet of a personal or work app offers **Folder**: a picker with every folder
   (checked where the app is a member) and "New folder".
   - Checking applies at once.
   - "New folder" creates a folder with this app as its first member and adds its row at the end of the favorites.
   - An app may be a favorite and a member of any number of folders.
   - A Private Space app is not offered the Folder action and is never written.
5. **When apps come and go.** A folder with no app that the index still has is not a row; it stays stored. A folder
   with one app is still a folder row. Hidden members stay in the folder and are marked hidden in the sheet.
7. **Member swipe.** A row swipe on an app member opens its Row popup on top of the sheet, exactly as on home
   (app-popup rule 53).
   - It opens while the finger moves, at 32 dp from the touch, with one light tick, and the row springs back.
   - Moving back to 70 % folds it. A canceled gesture also folds it.
   - Either side opens it, unless the row swipe for that side is bound to Nothing. The folder has no other row actions,
     so a side bound to another action also opens the popup.
   - The card grows out of the member row. It folds back into the row on Back, predictive back, a tap or swipe outside,
     and "More options".
   - The folder is dimmed while the card is over it, so that the two never look like one.
   - The sheet stays open, unchanged and at the same scroll position. It is hidden from accessibility while the popup
     is on top.
   - Launching anything from the popup leaves both (app-popup rule 37).
   - A swipe on a pinned shortcut member opens its Shortcut sheet on release at 72 dp.
   - A vertical drag scrolls the sheet, and a long-press keeps its App sheet.
   - In Edit apps the swipe does nothing.
   - Home and the sheet share one definition of the swipe's distances and bias (`RowSwipeRule` in `:core:ui`).
8. **Storage.** `:data:library` keeps folders with the favorites (`FolderDao`, `LibraryStore.createFolder` and the
   other folder calls, including `moveFolderMember`). So folders survive a restart and are wiped on a fresh install
   with the rest of the library. A pinned shortcut as a member has its own icon, in the closed folder and in the sheet ([icon-packs.md](icon-packs.md) rule 35b).

## 3. Accessibility

- The row is a button labeled "Open folder" whose state description is the member count. Its long-press and swipe
  are shortcuts to the same sheet, so nothing needs a gesture.
- An app member row has the same "Notifications and shortcuts" custom action as the home rows. It opens the member's
  Row popup.
- In Edit apps, each row has a drag handle with the TalkBack actions "Move up" and "Move down". On a keyboard, the up and
  down arrows move the focused handle's row. Nothing needs a drag.

## 4. Acceptance criteria

1. A folder row shows the icons of its first apps, its name and "N apps", among the favorites in the stored order.
2. Tap, long-press and a swipe to either side each open that folder's sheet and nothing else.
3. Rename, move, add, remove, delete and launch from the sheet change the library and the sheet at once. Removing the
   last member or deleting the folder closes the sheet. Undo after Delete folder brings back the folder, its members and
   its place.
4. "New folder" from an App sheet adds a folder that holds that app. The picker checks and unchecks membership.
5. A Private Space app has no Folder action and never becomes a member.
6. Swiping an app member opens its Row popup while the finger moves. Moving back or a cancel folds it. Closing it
   leaves the sheet open and unchanged. In Edit apps the swipe does nothing. TalkBack offers the same as an action.

## 5. Not built yet

- Undo after the last member is removed in Edit apps (app-popup rule 39): the sheet closes without one.
- Folders in the app list.
