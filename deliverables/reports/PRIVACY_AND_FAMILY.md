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

A public policy still needs an identified controller, retention commitments, territory-specific rights and verified contact details. No external hosting has been created.
