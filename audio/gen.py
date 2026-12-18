import sys, os, torch, soundfile as sf
from parler_tts import ParlerTTSForConditionalGeneration
from transformers import AutoTokenizer
torch.manual_seed(7)
dev = "cpu"
name = "ai4bharat/indic-parler-tts"
model = ParlerTTSForConditionalGeneration.from_pretrained(name).to(dev)
tok = AutoTokenizer.from_pretrained(name)
dtok = AutoTokenizer.from_pretrained(model.config.text_encoder._name_or_path)
def desc(sp):
    return (f"{sp} speaks in a warm, soft and loving female voice, slowly and calmly, with a devotional tone. "
            "The recording is very clear and close-sounding, with no background noise.")
jobs = []
lines = [l.rstrip("\n").split("\t") for l in open("audio/mantras.txt", encoding="utf-8") if l.strip()]
# voice samples for the Datta mantra
for sp in ["Sunita", "Nikita", "Radha", "Isha"]:
    jobs.append((f"sample_{sp}", lines[-1][1], sp))
for key, text in lines:
    jobs.append((key, text, os.environ.get("VOICE", "Sunita")))
os.makedirs("out", exist_ok=True)
for key, text, sp in jobs:
    d = dtok(desc(sp), return_tensors="pt").to(dev)
    p = tok(text, return_tensors="pt").to(dev)
    with torch.no_grad():
        a = model.generate(input_ids=d.input_ids, attention_mask=d.attention_mask,
                           prompt_input_ids=p.input_ids, prompt_attention_mask=p.attention_mask)
    sf.write(f"out/{key}.wav", a.cpu().numpy().squeeze(), model.config.sampling_rate)
    print("done", key, flush=True)
