# LUDO VOICE

Android starter project. Package: `com.ujjwal.ludovoice`.

## Build APK
1. Open the **Actions** tab in this repository.
2. Select **Build LUDO VOICE APK**.
3. Tap **Run workflow**.
4. Open the completed workflow run.
5. Download the `LUDO-VOICE-debug` artifact ZIP.
6. Extract it and install `app-debug.apk` on Android.

## Features in progress
- Android board prototype.
- Android internet and microphone permissions are declared.
- Google Credential Manager, Google ID and Firebase Authentication dependencies are included.
- LiveKit Android SDK dependency is included for real-time room audio.

## Required setup before sign-in and voice can work
These SDK dependencies and permissions are only the integration foundation; they do not by themselves enable working login or voice chat.

### Google sign-in
1. Create a Firebase project and register Android app package: `com.ujjwal.ludovoice`.
2. Add SHA-1 and SHA-256 fingerprints from the Android signing key in Firebase project settings.
3. Enable **Authentication → Sign-in method → Google**.
4. Download the matching `google-services.json` into the app module.
5. Configure the Google OAuth Web client ID and complete the Credential Manager + Firebase Auth sign-in flow in the app.

### Live voice chat
1. Create a LiveKit Cloud project (or your own LiveKit server).
2. A trusted backend must create short-lived room access tokens. Never put a LiveKit API secret in the Android app or GitHub repository.
3. Configure the LiveKit server URL and token endpoint.
4. Connect each player to the same room and implement microphone/speaker controls and runtime microphone permission handling.

### Online multiplayer
A realtime room database/backend is also required to synchronize room codes, player seats, dice rolls and token moves. Do not trust dice or move results sent by clients without server-side validation.

## Current status
Google sign-in, online multiplayer, invitations and live voice are not yet fully wired or tested. The project must not be described as a finished online multiplayer game until those integrations are configured and tested.
