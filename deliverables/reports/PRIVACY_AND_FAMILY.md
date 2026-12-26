# Data use and family safety

## Draft player disclosure

Puzzlevado stores your player names, edited photo copies, albums, settings, results and unfinished puzzles on the device. The original selected image is read without modifying it. The Android system picker can show cloud providers. A selected provider may fetch an image at your request. Camera capture uses a temporary private file shared with the chosen camera application.

Use a nickname. Profiles on a shared tablet are visible to other players and have no passwords. Use Family albums to delete a photo and its puzzles. In More, open Privacy to remove local games, pictures and settings. Removing a local copy does not remove your original photo, external backups or store purchase history.

A backup contains private pictures, names and saved games in a readable format. Use trusted storage. A cloud destination may upload the exported file. Restoring replaces the local photo and game database. Purchases are separate and are restored through Amazon.

The microphone is optional. The installed speech service may process speech online, even when offline recognition is preferred. Spoken feedback uses the installed speech engine. You can use touch instead. Voice commands do not make purchases, delete data or transfer backups.

Amazon handles payment and may process account and purchase data. The app keeps a local entitlement and account identifier for access. It includes no ad network, chat, external analytics, public profile, location tracking or photo upload feature.

## Engineering review

The manifest disables Android backup and cleartext traffic. It requests no broad storage access or direct Internet permission. WorkManager adds wake, boot, network-state and foreground service permissions. Speech providers, document providers, camera apps and Amazon services have independent permissions. Inspect the merged release manifest and network behaviour on hardware before making public privacy claims.

The shared-device child switch protects purchase navigation, profile changes, new picture selection, camera, destructive actions, backup and voice configuration with an arithmetic challenge. It is not identity verification. Confirm Amazon parental controls, audience classification, child privacy obligations and local law with qualified reviewers. Reassess camera temporary files after crashes, deletion of entitlement identifiers, backup integrity and encryption, and speech services before release. No legal compliance claim is made.

## Amazon privacy labels — 26 December 2026

The UK Test 1 listing for 0.1.3 links to the [hosted privacy policy](https://lanray07.github.io/Puzzlevado/). The app-level questionnaire was saved and reopened. All 39 data types matched the edited draft. Twelve disclose collection, including saved gameplay interactions for functionality and personalization and specific installed-app checks for billing functionality. The app checks whether Amazon Appstore or App Tester is available. It does not inventory installed apps. The voice disclosure includes transfer for speech processing.

All 39 categories now have collection and transfer answers. Twenty-seven have negative responses to both questions. The final four categories and purposes were checked again after reloading the console.

| Data type | Collection | Basis in Build 4 |
| --- | --- | --- |
| Device or other ID | Yes, functionality and fraud prevention/security | Amazon Appstore SDK 3.0.9 reads DeviceId in the receipt processing path. |
| Diagnostics | Yes, functionality and analytics | Amazon billing metrics include timed command events, request and session identifiers, fulfillment results and error reports. These are SDK metrics, separate from gameplay analytics. |
| Crash logs | No | No crash reporting dependency or app crash handler was identified. Handled billing errors are included under diagnostics. |
| Other app performance data | No | No additional user-linked performance collection was identified beyond the diagnostics above. External development measurements are separate from the release. |

The four transfer answers are No under the [Amazon privacy label definitions](https://developer.amazon.com/docs/app-submission/appstore-privacy-labels). This treats Amazon's operation of the billing service as service-provider processing. It does not imply that the SDK sends no data to Amazon. This assessment covers the app source, bundled SDK and observed Fire billing behavior. It cannot independently establish Amazon's internal retention or secondary uses. Recheck the service-provider classification and policy wording before release, including controller details, retention, regional rights and support procedures.

The console showed “Saved for review”. The UK test page still showed “Information not provided by the developer” after the save. [Amazon's label guide](https://developer.amazon.com/docs/app-submission/appstore-privacy-labels) describes display after publication. No independent label editor appeared in Test 1. Recheck the storefront after authorized publication and contact Amazon if the label is still missing.
