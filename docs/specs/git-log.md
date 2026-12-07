# Git Log screen

## Summary
A screen that displays the list of commits of the Git repository that holds the currently opened database.
The user can tap a commit to see its details in a dialog.

## Entry point
- Groups screen menu item **Git Log**, placed next to **Synchronize**.
- Visible only when:
  - the currently opened database's file system is `FSType.GIT`, and
  - the app mode is `ApplicationLaunchMode.NORMAL` (hidden in `AUTOFILL_SELECTION`).
- Implementation: new `GroupsMenuItem.GIT_LOG` in `GroupsViewModel`, added in `getVisibleMenuItems()`.

## Data
- The log is read from the **local clone only**: no fetch, no pull, no network access.
  Updating the clone remains the job of the existing **Synchronize** action.
- Add a local-only way to open the repository:
  - find the `GitRoot` (via `GitRootDao`) for the opened database's `FSAuthority`;
  - call `GitRepository.open(dir)` (no SSH key needed for reading).
  - If there is no `GitRoot` or the clone directory is missing, return an error (do not clone).
- Commits: all commits reachable from local `HEAD` (plain `git log`), newest first.
  This is the log of the whole repository, not filtered by the database file path.
- Load all commits at once, no pagination.

## Git Log screen
- Compose UI with Cicerone navigation, following the structure of the `diffViewer` screen
  (`GitLogFragment`, `GitLogViewModel`, `GitLogInteractor`, `GitLogScreenArgs`, `GitLogScreen`, cells).
- Commit list row:
  - title: first line of the commit message;
  - subtitle: author name and commit date/time (app's existing date/time formatter);
  - trailing: short hash (7 characters).
- States:
  - loading;
  - data;
  - empty: repository has no commits;
  - error: failed to open repository or read the log, shows the error message.
- No pull-to-refresh.
- Screen closes when the database is locked, like other database screens.

## Commit dialog
- Follows the `ReportErrorDialog` pattern: `BaseComposeDialog` with Args, ViewModel and Compose Screen.
- Read-only. Content:
  - full commit hash with a copy action (copies to clipboard, shows a toast);
  - author name and email;
  - committer name and email, only if different from the author;
  - date/time;
  - full commit message;
  - list of changed file paths (paths only, no change type, no diff).
- Changed files are computed when the dialog opens (loading indicator while computing):
  - regular commit: diff against its parent;
  - merge commit: diff against the first parent;
  - initial commit (no parent): all files in the commit's tree.
- Close button.

## Out of scope
- Marking commits that are not pushed yet.
- Pagination.
- Diff view or restoring the database from a commit.
- Highlighting the opened database file in the changed files list.
- Filtering the log by the database file path.
