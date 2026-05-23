# Edge Scribe for Android

Edge Scribe is a local-first Android dictation app for people whose thoughts move faster than a phone keyboard. Speak naturally, capture the thought, and let an on-device AI model turn it into clean, usable text.

[Download the APK for Android](https://github.com/thefuturrjfhejh/EdgeScribe-Android/releases/latest/download/EdgeScribe-v0.1.0-debug.apk)

> Public test build: this APK is debug-signed. Android may ask you to allow installation from your browser or file manager.

<p align="center">
  <img src="docs/images/edgescribe-home.jpg" alt="Edge Scribe live whiteboard home screen" width="360">
  <img src="docs/images/edgescribe-models.jpg" alt="Edge Scribe model import and permissions screen" width="360">
</p>

## What It Does

- Local voice dictation with an on-device LiteRT-LM model
- Live Whiteboard for captured speech and polished text
- Floating dictation island that can stay above other apps
- Local Polish for cleanup, spacing, punctuation, and readability
- Model Library with import, status, and delete/retry controls
- Output language options: Auto, English, Bangla, Hindi, Arabic, and Spanish
- Transcript history for previous captures
- Accessibility paste support so dictated text can be inserted into other apps
- Privacy-first workflow: the selected local model runs on the phone

## Install Edge Scribe

1. Open this page on your Android device.
2. Tap [Download the APK](https://github.com/thefuturrjfhejh/EdgeScribe-Android/releases/latest/download/EdgeScribe-v0.1.0-debug.apk).
3. If Android warns about unknown apps, allow installs from your browser or file manager.
4. Install Edge Scribe and open it.

## Download The Required Model

Edge Scribe does not bundle the model because the file is large. Download this exact model file:

[Download gemma-4-E2B-it.litertlm](https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/resolve/main/gemma-4-E2B-it.litertlm?download=true)

Model page:

[litert-community/gemma-4-E2B-it-litert-lm](https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm)

The model is about 2.4 GB. Use Wi-Fi and keep enough free storage on your phone.

## Import The Model

1. Download `gemma-4-E2B-it.litertlm` on your Android device.
2. Open Edge Scribe.
3. Go to the Models screen.
4. Tap the model import option.
5. Pick `gemma-4-E2B-it.litertlm` from your Downloads or model folder.
6. Wait for the import to finish.
7. The Model Library should show the model as imported locally.

Once imported, tap the mic once to start listening, speak, then tap again to stop and transcribe.

## Enable Paste Into Other Apps

Edge Scribe can paste dictated text into the active field using Android Accessibility.

1. In Edge Scribe, open Models or Settings.
2. Tap Open accessibility settings.
3. Enable the Edge Scribe accessibility service.

If Android says "Restricted setting":

1. Open Android Settings.
2. Go to Apps.
3. Open Edge Scribe.
4. Tap the three-dot menu.
5. Tap Allow restricted settings.
6. Return to Accessibility and enable Edge Scribe again.

This Android restriction appears for sideloaded APKs. It is expected.

## Notes

- The first local run can take longer while the model initializes.
- Local inference can warm the phone, especially with a 2.4 GB model.
- The app was tested on a Redmi/Xiaomi Android device with `gemma-4-E2B-it.litertlm`.
- The current Android runtime uses LiteRT-LM `0.11.0-rc1` for this model path.

## Build From Source

Open this folder in Android Studio or build with Gradle:

```bash
gradle :app:assembleDebug
```

The app package is:

```text
com.edgescribe.app
```

## License

MIT License.
