#!/usr/bin/env python3
"""Build a small ambiguous-word 2/3-gram model. No network at runtime.
For a deterministic rebuild, provide the listed Gutenberg plain text files in CORPUS_DIR.
Public-domain body only: Project Gutenberg markings and OCR notes excluded.
Raw ebooks are not packaged or redistributed.
"""
from pathlib import Path
from collections import Counter, defaultdict
from hashlib import sha256
from math import log
import re, struct, sys
SRC=Path(__file__).resolve().parents[1]
DICT=SRC/'dictionary'
ASSETS=SRC/'android'/'assets'
CORPUS=Path(sys.argv[1])
BOOKS={
 1342:'Jane Austen, Pride and Prejudice',
 1661:'Arthur Conan Doyle, The Adventures of Sherlock Holmes',
 11:'Lewis Carroll, Alice’s Adventures in Wonderland',
 76:'Mark Twain, Adventures of Huckleberry Finn',
 84:'Mary Shelley, Frankenstein; Or, The Modern Prometheus',
 1260:'Charlotte Brontë, Jane Eyre',
 120:'Robert Louis Stevenson, Treasure Island',
 74:'Mark Twain, The Adventures of Tom Sawyer',
 2701:'Herman Melville, Moby-Dick; or, The Whale',
 215:'Jack London, The Call of the Wild',
 730:'Charles Dickens, Oliver Twist',
 35:'H. G. Wells, The Time Machine',
 174:'Oscar Wilde, The Picture of Dorian Gray',
 345:'Bram Stoker, Dracula',
 1400:'Charles Dickens, Great Expectations',
 100:'William Shakespeare, The Complete Works',
}
data=(ASSETS/'lexicon.bin').read_bytes()
magic,size,meta=struct.unpack_from('>4sII',data,0)
assert magic==b'BLI1'
offset=12+meta
d=defaultdict(set); ranks={}
for i in range(size):
 a,b,weight=struct.unpack_from('>BBH',data,offset)
 k=data[offset+4:offset+4+a].decode(); w=data[offset+4+a:offset+4+a+b].decode().lower()
 if weight>=245 and re.fullmatch("[a-z]+(?:'[a-z]+)?",w):
  d[k].add(w);ranks[w]=max(weight,ranks.get(w,0))
 offset+=4+a+b
amb=set().union(*(v for v in d.values() if len(v)>=2)); print('Ambiguous model outputs:',len(amb))
by2=Counter();by3=Counter();fr=Counter();spec=[]
tok=r"[a-z]+(?:'[a-z]+)?"
for id, name in BOOKS.items():
 path=CORPUS/f'pg{id}.txt'
 raw=path.read_bytes()
 txt=raw.decode('utf-8-sig').lower().replace('’',"'").replace('‘',"'")
 lines=txt.splitlines()
 a=next(i for i,s in enumerate(lines) if '*** start of' in s); b=next(i for i,s in enumerate(lines) if '*** end of' in s)
 clean='\n'.join(lines[a+1:b]);clean=re.sub(r'\[(?:illustration|transcriber|note|footnote).*?\]',' ',clean,flags=re.S)
 for span in re.split(r'[.!?;:\n]["\')\]]*(?:[ \t]|\n)+',clean):
  words=re.findall(tok,span)
  fr.update(words)
  for i,w in enumerate(words):
   if w not in amb or i==0:continue
   by2[words[i-1],w]+=1
   if i>1:by3[words[i-2]+' '+words[i-1],w]+=1
 spec.append(f'- {name}: https://www.gutenberg.org/ebooks/{id} (input SHA-256: {sha256(raw).hexdigest()})')
rows={}
for (pre,w),n in by2.items():
 if n<3: continue
 # Absolute and relative frequency mix. Weak data should trail strong curated cues.
 sizew=min(165,int(42*log(1+n)+18*max(0,log((n*300+1)/(fr[w]+1)))))
 rows[pre,w]=sizew
for (pre,w),n in by3.items():
 if n<2: continue
 rows[pre,w]=min(275,120+int(41*log(1+n)))
man=0
for line in (DICT/'context-examples.txt').read_text().splitlines():
 if not line.strip() or line.startswith('#'):continue
 pre,w=map(str.strip,line.split('>'))
 assert 1<=len(pre.split())<=2, line
 assert all(re.fullmatch(tok,t) for t in pre.split()+[w]), line
 rows[pre,w]=(840 if ' ' in pre else 470);man+=1
txt='# Bailong left-context v1; see CONTEXT-NOTICE.md. key<TAB>word<TAB>count-based boost.\n'
txt+='\n'.join(f'{p}\t{w}\t{v}' for (p,w),v in sorted(rows.items()))+'\n'
(ASSETS/'contexts.tsv').write_text(txt,encoding='utf-8')
(ASSETS/'fuzzy-pairs.txt').write_bytes((DICT/'fuzzy-pairs.txt').read_bytes())
notice='''# Bailong Phonetic 0.2 left-context data

The small ranked model combines independently written left-context examples with ambiguous-word
weighted counts for two/three-word sequences derived from the public-domain literary texts below.
Authors are listed for provenance. Raw books, headers, transcription notices and Project Gutenberg
licence text are not bundled. No full sentences or user data are contained in contexts.tsv.
The texts are available from Project Gutenberg and labeled non-restricted in the United States;
respect applicable territorial rights. This application is not affiliated with Project Gutenberg.
The ranked 0.1 pronunciation data has separate licensing in LICENSE-DATA.txt and NOTICE.txt.

Example rules are in dictionary/context-examples.txt and statistical construction is in
tools/context_model.py. English fiction has uneven coverage; this is short-context ranking,
not a large model, spellchecker, or long-sentence inference.

Inputs:
'''+"\n".join(spec)+'\n'
(DICT/'CONTEXT-NOTICE.md').write_text(notice,encoding='utf-8')
(ASSETS/'CONTEXT-NOTICE.md').write_text(notice,encoding='utf-8')
print('context rows',len(rows),'curated',man,'size',len(txt.encode()))
