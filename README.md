# PocketPilot AI

A lightweight, mobile-first personal AI workspace designed to run on Android and Termux.

## Features
- Chat UI for a local `llama.cpp` OpenAI-compatible server.
- Connection test using `/v1/models`.
- Quick prompt starters for writing, planning, summarizing and coding.
- Website launcher (opens the site in the device browser; it does not automate sign-in or posting).
- Local task board saved in browser storage.
- Installable PWA shell with basic offline caching.

## Run on Android / Termux

1. Start your local model server. Example:

   ```bash
   cd ~/llama.cpp
   ./build-termux/bin/llama-server \
     -m ~/AI-Models/Qwen-Coder/qwen2.5-coder-1.5b-instruct-q4_k_m.gguf \
     --host 127.0.0.1 --port 8080 -c 2048 -t 4
   ```

2. In another Termux session, serve this folder:

   ```bash
   cd /path/to/apps-builder
   python -m http.server 8000 --bind 127.0.0.1
   ```

3. Open `http://127.0.0.1:8000` in Android Chrome and tap **Test connection**.

The browser must be allowed to send requests from the page origin to the local llama.cpp server. If your llama.cpp build blocks cross-origin requests, enable its supported CORS option or serve the UI through a same-origin reverse proxy. Do not expose the model server to a public network.

## GitHub Pages
The UI files are static and can be hosted with GitHub Pages, but the AI chat still expects a local server at `http://127.0.0.1:8080` on the same device. A hosted page may be blocked by browser mixed-content/CORS or private-network restrictions. Local hosting is the recommended first run.

## Important limitations
This is a working starter PWA, not a native APK. It does not control other apps, click through authenticated websites, or publish Facebook posts automatically. Those features need explicit permissions, a secure automation layer, and platform-compliant integrations. Never paste passwords or access tokens into the chat.

## Project structure
- `index.html` — app interface
- `styles.css` — responsive dark-green UI
- `app.js` — local chat, website launcher and task board
- `manifest.json`, `sw.js` — PWA installation and cache

## License
MIT
