# PocketPilot AI Android + Gemma 1B

This Android APK is a native chat client for a Gemma 1B model served locally by llama.cpp on the same Android phone. The 806 MB GGUF model is **not bundled inside the APK**: keep the model as a separate file in Termux storage. This avoids an enormous APK and respects the model's own license/distribution terms.

## Build APK
GitHub Actions builds a debug APK on pushes to the Android project. Open the repository's Actions tab and download the `PocketPilotAI-debug-apk` artifact from a successful run.

## Run Gemma in Termux
1. Install/build llama.cpp and place the Gemma 1B GGUF model on the phone.
2. Run:
   ```bash
   chmod +x termux-start-gemma.sh
   ./termux-start-gemma.sh
   ```
3. Enter the exact path to the Gemma GGUF file when prompted.
4. Keep the Termux server session running on `127.0.0.1:8080`.
5. Install and open PocketPilot AI, tap **Test connection**, then chat.

Equivalent manual server command:
```bash
~/llama.cpp/build-termux/bin/llama-server -m "/full/path/to/gemma-1b.gguf" --host 127.0.0.1 --port 8080 -c 2048 -t 4
```

## Notes
- The app uses the OpenAI-compatible `/v1/models` and `/v1/chat/completions` endpoints.
- Model filename and chat template vary by Gemma GGUF distribution. Use a compatible Gemma 1B instruct GGUF.
- This implementation runs inference in the Termux llama.cpp process; the APK is its Android chat interface, not a standalone embedded inference runtime.
- Debug APKs are for testing. A release APK needs a signing key.
- No model file or personal data is uploaded to a cloud service by this app.
