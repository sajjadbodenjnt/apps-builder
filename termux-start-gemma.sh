#!/data/data/com.termux/files/usr/bin/bash
set -e
echo "PocketPilot AI — Gemma 1B launcher"
echo "GGUF model path (example: $HOME/AI-Models/gemma-1b-q4.gguf)"
read -r -p "Enter full path to your Gemma 1B GGUF file: " MODEL
if [ ! -f "$MODEL" ]; then echo "Model file not found: $MODEL"; exit 1; fi
BIN="$HOME/llama.cpp/build-termux/bin/llama-server"
if [ ! -x "$BIN" ]; then echo "llama-server not found at $BIN"; exit 1; fi
echo "Starting local server on 127.0.0.1:8080"
exec "$BIN" -m "$MODEL" --host 127.0.0.1 --port 8080 -c 2048 -t 4
