# Changelog

All notable changes to this project will be documented in this file.

## [2.1.1] - 2026-11-04
### Added
- Added quick "Open Shizuku" and "Discard" action buttons directly in the foreground notification while waiting for Shizuku to start or reconnect.
- Added missing Italian translation for the Shizuku reconnection notification.

### Fixed
- Automatically send the Shizuku start broadcast during automatic recovery attempts when "Manage Shizuku" is enabled.

## [2.1.0] - 2026-11-03
### Added
- Rebased the custom fork on upstream `v2.0.0` while retaining the recordings management screen.
- Added recursive recording discovery, audio-file filtering, automatic cleanup, and Shizuku session recovery.
- Preserved pull-to-refresh on the recordings screen with a Material loading indicator and duplicate-load protection.
- Added the optional keep-screen-on setting for active call recording.

### Changed
- Reworked recovery and foreground-service behavior to use upstream `RecordingSession` instead of the removed legacy audio engine.
- Moved audio encoding and container finalization into the app process while keeping privileged capture and PCM processing in the Shizuku process.
- Processed PCM frames are now streamed over Binder so recovered recording segments remain playable after Shizuku reconnects.

### Fixed
- Fixed silent or unplayable recording segments created before an automatic Shizuku recovery.
- Ensured the app finalizes the active audio container even when the remote Shizuku binder is already dead.

## [1.4.2] - 2026-09-25
### Changed
- **Upstream Sync**: Synchronized upstream commits and features from `kitsumed/ShizuCallRecorder:main` (release 1.3.3).
- **Translations**: Updated localization strings from Hosted Weblate for Arabic, Bulgarian, Czech, Spanish, French, Slovak, and Simplified Chinese.
- **Dependencies**: Bumped `libphonenumber` to version `9.0.36`.
- **CI / Workflows**: Updated CodeQL security scanning workflows and added `--no-daemon` option to build CI.

## [1.4.1] - 2026-08-10
### Added
- **Automatic Shizuku Recovery**: Recording now waits for Shizuku to reconnect and automatically starts a new recording segment after a temporary binder disconnection.
- **Recovery Status Notification**: The foreground notification now clearly indicates when the service is waiting to reconnect to Shizuku.

### Changed
- **Smoother Interruption Handling**: Recoverable Shizuku disconnections no longer stop the recording service or require a manual "Resume" action.
- **Notification Management**: Transient recovery errors no longer create an additional error notification while the service is retrying.
- **Recording Lifecycle State**: Added an explicit recovery state to keep call metadata and service visibility consistent during reconnection.

### Fixed
- **Screen Lock/Unlock Interruptions**: Recording can resume automatically when Shizuku becomes available again after the device screen is locked or unlocked.
- **Partial Session Cleanup**: Interrupted audio sessions are finalized before recovery so the resumed recording starts cleanly in a separate segment.

## [1.4.0] - 2026-07-21
### Added
- **Interactive Resume Action**: Added a "Resume" button to error notifications when Shizuku disconnects mid-call, saving Part 1 and resuming in a separate file (Part 2).
- **Keep Screen On Option**: Added setting to keep display awake during active call recording sessions (`keep_screen_on_during_calls`).
- **Pull-To-Refresh**: Added pull-to-refresh swipe gesture support on the Recordings Screen.
- **Localization**: Full internationalization with English base strings and Italian translations (`values-it`).

## [1.3.0] - 2026-07-15
### Added
- **Recordings Management Screen**: A new dedicated screen to browse, play, rename, share, and delete audio recordings directly from the app.
- **Swipe Gestures**: Swipe left to delete, swipe right to rename recordings.
- **Multi-Selection Mode**: Long-press a recording to enter bulk selection for deleting or sharing multiple files at once.
- **In-App Media Player**: Minimalist audio player sliding up from the bottom to preview your recordings.
- **Search**: Real-time filtering of recordings by file name.

## [1.2.0] - 2026-07-05
### Added
- **Multi-language support**: Expanded localizations for strings across Arabic, German, Spanish, French, Hungarian, Italian, Japanese, Polish, Portuguese, Russian, Turkish, Vietnamese, and Chinese.
- **Background Recording Services & Workers**: Added robust background recording handling via foreground service and `RecordingActionReceiver` to manage active sessions.
- **Enhanced Settings Screen**: Redesigned layout with updated controls, sliders, and options.
- **Debug Build Customizations**: Distinct application name "ShizuCallRecorder Debug" to avoid conflicts with production releases.
- **Gradle and Dependency Upgrades**: Updated AGP and Kotlin compiler configurations, and added `androidx.work.runtime.ktx`.
