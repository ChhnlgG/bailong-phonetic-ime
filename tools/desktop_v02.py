#!/usr/bin/env python3
"""Copy generated shared assets into the opt-in Rime scheme, keeping v0.1 separate."""
from pathlib import Path
import json, shutil
s=Path(__file__).resolve().parents[1]
r=s/'desktop'/'rime'
d=r/'bailong_ipa_v02_data'
d.mkdir(exist_ok=True)
for name in ['lexicon.bin','contexts.tsv','fuzzy-pairs.txt','NOTICE.txt','LICENSE-DATA.txt','CONTEXT-NOTICE.md']:
 shutil.copyfile(s/'android'/'assets'/name,d/name)
rows=json.loads((s/'desktop'/'keys.json').read_text())
(d/'keys.tsv').write_text(''.join(f'{k}\t{symbol}\n' for row in rows for _,symbol,k in row),encoding='utf-8')
