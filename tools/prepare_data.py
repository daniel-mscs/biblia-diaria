"""Gera assets/bible.js e assets/daily.txt a partir do JSON da Bíblia Livre (damarals/biblias)."""
import json, re, sys, os
src, out = sys.argv[1], sys.argv[2]
ORDER = "GEN EXO LEV NUM DEU JOS JDG RUT 1SA 2SA 1KI 2KI 1CH 2CH EZR NEH EST JOB PSA PRO ECC SNG ISA JER LAM EZK DAN HOS JOL AMO OBA JON MIC NAH HAB ZEP HAG ZEC MAL MAT MRK LUK JHN ACT ROM 1CO 2CO GAL EPH PHP COL 1TH 2TH 1TI 2TI TIT PHM HEB JAS 1PE 2PE 1JN 2JN 3JN JUD REV".split()
ORDER = [c if c != "NAH" else "NAM" for c in ORDER]
DAILY_BOOKS = set("PSA PRO ISA MAT MRK LUK JHN ROM 1CO 2CO GAL EPH PHP COL 1TH 1TI 2TI HEB JAS 1PE 2PE 1JN".split())
# Palavras que indicam versículos de encorajamento, bons para o "versículo do dia"
GOOD = re.compile(r"\b(amor|ama|amou|amado|paz|graça|fé|esperança|vida|salva|salvação|alegria|alegra|força|forte|confia|confiança|luz|misericórdia|bondade|verdade|consola|socorro|refúgio|bem-aventurad|ânimo|cuida|guarda|perdão|perdoa|sabedoria|fiel|fidelidade|descanso|eterna|coração)", re.I)
BAD = re.compile(r"\b(mat[ao]u|morrerá|destrui|ira|furor|maldi|espada|sangue|cadáver|queima|inimigos|ímpios|castig)", re.I)
def clean(t):
    t = re.sub(r"\s+", " ", t).strip()
    t = re.sub(r"\b([dn]) (o|a|os|as|um|uma|esta|este|estes|estas|aquele|aquela|aqueles|aquelas|entre|ele|ela)\b", r"\1\2", t)
    t = re.sub(r"\s+([,.;:!?])", r"\1", t)
    return re.sub(r"([,;:!?]|(?<![0-9])\.)(?=[A-Za-zÀ-ú])", r"\1 ", t)
books, daily = [], []
for i, code in enumerate(ORDER):
    b = json.load(open(os.path.join(src, code + ".json"), encoding="utf-8"))
    chapters = []
    for ch in b["chapters"]:
        vs = [clean(v["text"]) for v in sorted(ch["verses"], key=lambda v: v["number"])]
        chapters.append(vs)
        if code in DAILY_BOOKS:
            for n, t in enumerate(vs, 1):
                if 60 <= len(t) <= 220 and t[-1] in ".!?" and GOOD.search(t) and not BAD.search(t):
                    daily.append(f"{i}|{ch['number']}|{n}|{b['name']} {ch['number']}:{n}|{t}")
    books.append({"n": b["name"], "a": b["abbrev"], "c": chapters})
assert len(books) == 66
os.makedirs(out, exist_ok=True)
with open(os.path.join(out, "bible.js"), "w", encoding="utf-8") as f:
    f.write("window.BIBLE=" + json.dumps(books, ensure_ascii=False, separators=(",", ":")) + ";")
with open(os.path.join(out, "daily.txt"), "w", encoding="utf-8") as f:
    f.write("\n".join(daily) + "\n")
print(len(books), "livros,", sum(len(c) for b in books for c in b["c"]), "versículos,", len(daily), "no pool diário")
