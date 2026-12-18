#!/bin/bash
# AI4Bharat Indic-TTS (open checkpoints, no login) — Marathi female voice
set -e
mkdir -p out
while IFS=$'\t' read -r key text; do
  [ -z "$key" ] && continue
  python -m TTS.bin.synthesize --text "$text" \
    --model_path mr/fastpitch/best_model.pth --config_path mr/fastpitch/config.json \
    --vocoder_path mr/hifigan/best_model.pth --vocoder_config_path mr/hifigan/config.json \
    --speakers_file_path mr/fastpitch/speakers.pth --speaker_idx female \
    --out_path "out/$key.wav" 2>&1 | tail -25; test -f "out/$key.wav"
done < audio/mantras.txt
