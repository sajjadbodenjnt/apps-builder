# PocketPilot AI

PocketPilot AI is a native Android workspace for a local OpenAI-compatible `llama.cpp` server.

## Current native Android features
- Native chat interface with conversation history during the app session.
- Connection check against `/v1/models`.
- Embedded WebView browser with address bar, back, forward and reload.
- Limited AI browser agent: reads page text and can attempt safe navigation, clicks, text-field filling and scrolling, with a six-step cap and Stop control.
- “Summarize” reads up to 12,000 characters of visible page text and sends it to the local model.
- Android image picker can attach/select a local image URI.

## Important limitations (do not mistake these for implemented features)
- The current Android chat sends text to the local model. The image picker selects an image but does not transmit image pixels to the model. Actual image understanding requires a vision-capable model and multimodal request support.
- Browser-agent actions are experimental and depend on the local model returning valid JSON. The agent does not sign in, submit forms, publish, send, buy, pay, delete, upload or confirm actions; the user must complete those manually. It is not guaranteed to work on every site.
- Facebook/Instagram publishing is not implemented. Publishing requires a platform-approved integration and the user's explicit authorization.
- Gemma weights are not packaged in the APK. The user must download a compatible GGUF model separately and run the llama.cpp server in Termux.
- A successful Gradle build proves compilation, not successful installation or runtime behavior on every phone. Device testing is still required.

## Start a local model server in Termux

Example for a compatible GGUF file:

```bash
cd ~/llama.cpp
./build-termux/bin/llama-server \
  -m ~/AI-Models/Gemma/gemma-1b-it-Q4_K_M.gguf \
  --host 127.0.0.1 --port 8080 -c 2048 -t 4
```

The model path above is an example; use the actual path and filename you downloaded. Keep the server bound to localhost; do not expose it to the public internet.

Open PocketPilot AI and keep the endpoint set to `http://127.0.0.1:8080`. The app requires Android Internet permission and allows cleartext localhost HTTP.

## Build

GitHub Actions builds a debug APK on pushes that modify Android project files. Open the Actions tab in this repository and download the `PocketPilotAI-debug-apk` artifact from a successful run.

## Web/PWA
The repository also contains the earlier PWA starter. It is separate from the native Android app.

## Roadmap
1. Add a structured agent/action loop with explicit user confirmation before risky browser actions.
2. Add true multimodal image input with a supported vision model.
3. Add safe file import/export and persistent task history.
4. Add instrumentation/UI tests and verify on a physical Android device.

## License
MIT
