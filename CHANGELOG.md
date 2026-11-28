# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses
[Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.1.2] - 2026-11-28

This is likely the final release of the standalone Silora Updater. We may release another update
if a critical bug comes up. The updater built into Silora is now the preferred way to update.

### Fixed
- Keep Silora installs from being marked as canceled while Android finishes the installation
  after you approve the system prompt.

## [1.1.1] - 2026-11-22

### Changed
- Verify Silora and Updater downloads against GitHub's published file size and SHA-256 when
  available. This also covers APKs downloaded again from Past installs.
- Retry a verified download when playback blocks an automatic install, starting after 15 minutes
  with up to three checks. An unexpected Android confirmation gets one delayed install retry if
  the device still qualifies. Your regular check schedule keeps its cadence.

### Fixed
- Keep downloaded updates ready if Android's install prompt is interrupted. Recover unfinished
  Standard or Shizuku installs and record successful installs without letting an older callback
  interrupt a newer attempt.
- Check Android's silent-install requirements before starting a Standard background install,
  and avoid repeatedly attempting a build that Android permanently rejected.
- Retry update checks after temporary network failures, respect GitHub rate limits, and continue
  checking public releases if a saved GitHub token is rejected.
- Show the download-ready prompt once per Silora build. The dashboard still offers Install update
  after you choose Later.

## [1.1.0] - 2026-11-21

### Changed
- Document support for Android phones and tablets alongside Android TV, Google TV, and Fire TV.
  All devices use the same Silora Updater APK.

## [1.0.8] - 2026-11-14

### Added
- Change background checks, automatic installation, and the installation method directly
  from Make it effortless. Schedule and installer pickers include the same setup options as Settings.

### Fixed
- Keep the selected Past installs entry's date and description visible when TV remote focus
  scrolls a long history list to its Restore button.

## [1.0.7] - 2026-11-11

### Added
- Add a saved Wait until playback stops setting, enabled by default, under automatic installation.
  Turning it off skips playback checks for automatic Silora installs; manual installs still proceed.
- Show when a downloaded update was deferred for playback, including a separate message when
  playback could not be checked. Deferred updates retry at the next scheduled check.
- Show Last Updated beneath the installed and latest versions, using Silora's actual installation
  timestamp from Android and the device's local date and time format.

## [1.0.6] - 2026-11-11

### Added
- Automatic Silora installs read its existing media session and defer while playback is active
  or buffering. Paused/idle playback allows installation; connection failures defer safely.
  Downloaded APKs remain ready for the next scheduled check or explicit manual installation.
  Applies to Standard and Shizuku installation without extra notification access or player changes.

## [1.0.5] - 2026-11-09

### Fixed
- Keep the remote selection on Install/Update Silora as it changes to Open Silora after installation.

## [1.0.4] - 2026-11-09

### Added
- First-open welcome walks through the existing install-permission setup and optional update
  notifications. Granted permissions are skipped, setup progress survives Android restarts,
  and completing or skipping setup prevents it from appearing on later opens.
- Silora Updater now checks its own GitHub releases alongside Silora. The existing automatic
  installation setting and Standard Android / Shizuku installer choice apply to both apps.
  If confirmation is needed, the downloaded updater stays ready to install, including offline.
- Background checks resume after the updater replaces itself, without reopening the app.
  Saved schedules and settings survive, and completed self-updates clear their pending download.
- Settings includes a manual updater check. Self-updates accept only the dedicated updater APK
  with the expected package and a newer Android version matching its release.

### Changed
- Automatic update installation is enabled by default. Saved on/off choices are preserved;
  choosing manual-only checks still disables automatic installation.

## [1.0.3] - 2026-11-09

### Fixed
- Default TV remote focus to Check for updates when opening the dashboard, returning
  from dialogs or permission setup, and finishing an update check.

### Added
- Custom daily update checks: choose Custom in Settings, then pick an hour of the day
  with the remote-friendly time controls. The saved schedule follows the device's local
  time and appears on the home screen. Android may delay checks while asleep or offline.

## [1.0.2] - 2026-11-08

First Silora Updater release. The download was originally listed for Android TV and Google TV.
The same APK also supports Android phones and tablets. Older entries describe upstream App
Downloader history.

### Added
- Latest-release and direct APK links in the README, with the original
  `SiloraUpdater-tv.apk` release asset name and SHA-256 checksums.
- Past installs beside Settings lists recorded builds and restores a saved APK or that exact
  GitHub release on demand, without scanning or polling release history. APKs are prepared and
  checked before an explicit uninstall/reinstall confirmation warning that local Silora data,
  sign-in, settings and downloads will be deleted. Cancelled/blocked uninstalls never install;
  interrupted installs retain the APK and restore progress for retry. Successful restores turn
  automatic installation off so they are not immediately replaced by an update.
- Versioned cached APK retention when download cleanup is off, plus SHA-256 fingerprints for
  newly recorded installs to detect changed release files before restoring.
- Optional Shizuku installation with saved installer selection, authorization, live readiness,
  and TV-friendly setup actions. Supports unattended updates on older Android / Android TV
  while Shizuku is running and authorized, without requiring unknown-apps permission.
- Retains downloaded updates when Shizuku is unavailable or installation needs retrying.
  Android 5.1 continues using the Standard Android installer.

### Fixed
- Returns to install-permission setup on Android TV when Android restarts the updater after
  changing install access. Remembers whether you were installing Silora or only setting up
  permission, and still waits for Continue before starting an install.
- Restored Settings for check intervals, automatic installation, notifications, install permissions,
  appearance, downloaded-APK cleanup, and update history. Checks default to every 12 hours;
  automatic installation is opt-in and follows the selected check interval.
- Requests notification permission on Android 13+ and provides a recovery action when alerts
  are disabled. Failed notification delivery no longer suppresses future update alerts.
- Automatic updates retain a downloaded build when system confirmation or install permission is
  required. Opening the updater offers to finish it, including when the network is unavailable.
- Disabling background checks also disables automatic installation. Downloaded APKs are validated
  against the published version on the automatic path as well as manual installs.

### Changed
- Added a small upward-arrow upload badge to the updater's launcher icon so it is easy
  to distinguish from the Silora player while retaining the same prism branding.
- Silora branding throughout: split-prism launcher and notification icons, a named TV banner,
  violet light/dark themes, clearer release status and version details, and a responsive
  update dashboard with visible remote focus. Appearance still follows the saved theme choice.
- Dedicated Silora Updater with one permanent Silora entry and no source setup, editing,
  removal, standalone uninstall, or configuration backup/restore controls. Selects the phone or TV APK automatically.
- Recognizes existing `org.silora.app` installs and compares the published Android version code
  instead of date-based release tags. Prevents reinstalling the same or an older build.
- Uses its own `org.silora.updater` identity. Upstream App Downloader self-updates are disabled.
- `./build.sh` builds, checks, and verifies a release APK using the existing Silora signing key
  from `../silora-signing`, then saves `dist/SiloraUpdater.apk` and its SHA-256 checksum.

## [1.7.0] - 2026-11-06

### Added
- "Update history" in each app's ⋮ menu shows the date and time of every install and update and
  which version it went to, for example "Updated 1.2.0 → 1.3.0". Scheduled updates are marked
  "automatic". Updates made outside App Downloader (for example by the Play Store) are noticed
  when you open the app. Apps added before this version start with the version currently installed.

### Added
- Choose Follow system, Light, or Dark under Appearance in Settings. Changes apply immediately,
  and your choice is saved and included in backups.

## [1.6.0] - 2026-11-05

### Added
- Opening App Downloader now checks every app in your list for a new version.
- Apps with an update get a gold star, and their button changes to "Update".
- An "Update all" button appears at the top of the list when updates are found. It updates
  every starred app, one after another.

## [1.5.0] - 2026-11-05

### Added
- Back up & restore in Settings: save your list of apps and your settings to a file, and restore
  them later or on another device. Choose whether to add to your current list or replace it.
- Copy everything to another device with a QR code: "Show QR code" on one device, then
  "Scan QR code" on a phone. Your GitHub token is never put in a QR code.
- "Restore from link or aftv.news code" loads a backup file from the internet, which is handy on
  TVs: type the code with the remote.
- On TVs without a file picker, backups are saved to and restored from the Downloads folder.

## [1.4.3] - 2026-11-05

### Changed
- "Check for App Downloader updates each time it's opened" is now a tick box in Settings (on by
  default). When ticked, every time you open App Downloader it checks for a new version and asks
  whether you want to install it.

## [1.4.2] - 2026-11-05

### Fixed
- App Downloader now checks for its own updates every time you open it, including when it was
  still running in the background (the usual case on TVs). Before, it only checked after a restart.
  It also retries if the network isn't ready yet, for example right after the TV wakes up.

## [1.4.1] - 2026-11-05

### Changed
- The schedule now asks for a day of the week ("Today", "Tomorrow", "Saturday"…) instead of a
  calendar date, and only for one-off and weekly schedules. Daily and hourly schedules just need a time.

## [1.4.0] - 2026-11-05

### Added
- Scheduled updates can now also repeat throughout the day: every 1, 2, 4, 8 or 12 hours,
  starting from the date and time you pick.

## [1.3.0] - 2026-11-05

### Added
- Plain links and aftv.news codes now show whether the file on the website has changed since
  you installed it ("Changed on the website" / "No change"), checked without downloading it.
  The ⟳ button and "Check for update" now cover these apps too, and you get notified about changes.
- New setting "Only update links whose file has changed" (on by default) for scheduled updates and
  "Update all now". If a website doesn't say whether its file changed, it is still downloaded and
  compared, so no update is missed.

## [1.2.0] - 2026-11-05

### Added
- Scheduled updates: pick a date and time in Settings (once, every day or every week) and
  App Downloader updates all your apps at that time.
- Each app now has an "Auto-update" tick box, so you choose which apps are included.
- "Update all now" in Settings updates every ticked app straight away.
- If Android needs you to confirm an install, the update is downloaded in advance and waits
  for you. Next time you open App Downloader it offers to install it with one click.

## [App Downloader 1.1.0] - 2026-11-03

### Added
- App Downloader now checks for its own updates when you open it and offers to install them.
  You can turn this off in Settings, or check right away with "Check for app update now".
- Settings shows which version of App Downloader you have.

### Changed
- Much easier to use with a TV remote: the selected button is outlined and slightly enlarged,
  and the app you're on is outlined too.
- Extra space around the edges on TVs, so nothing gets cut off.
- Clearer help for allowing installs on Android TV and Google TV, not just Fire TV.
- Options that need a web browser are hidden on TVs that don't have one.

## [1.0.0] - 2026-11-03

### Added
- Save and install APKs from direct URLs, aftv.news codes and GitHub repositories.
- Web-page links are scanned for an `.apk` link when they don't point at an APK directly.
- GitHub release monitoring with ABI-aware asset selection, optional asset filter and pre-release
  opt-in per repository.
- Background update checks (3/6/12/24 h or manual) with notifications.
- Installation of plain APKs and split bundles (`.xapk`, `.apks`) via PackageInstaller.
- Open, uninstall, re-download, edit and remove actions per app; share-to-add from other apps.
- Settings for GitHub token, check interval and deleting APKs after install.
- Fire TV / Android TV support (leanback launcher, D-pad navigation).
- CI workflow that tests, builds and publishes APKs on version tags.
