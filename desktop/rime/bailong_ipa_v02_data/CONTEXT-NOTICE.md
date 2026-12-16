# Bailong Phonetic 0.2 left-context data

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
- Jane Austen, Pride and Prejudice: https://www.gutenberg.org/ebooks/1342 (input SHA-256: 3f6bb9d6f78e0293b56acd4714dd68cb7d6d1d293402031ce9d5a216bcaf9d75)
- Arthur Conan Doyle, The Adventures of Sherlock Holmes: https://www.gutenberg.org/ebooks/1661 (input SHA-256: 922e2a12ccb43a4c9544c260b2166c6ad2097aeb5957faeee113f173bb857cd0)
- Lewis Carroll, Alice’s Adventures in Wonderland: https://www.gutenberg.org/ebooks/11 (input SHA-256: 01b38ea4c710a84bc18d0bd41271a5a1a92b94e97b2812f4dece97d4a694725e)
- Mark Twain, Adventures of Huckleberry Finn: https://www.gutenberg.org/ebooks/76 (input SHA-256: d617a37aa7ae1e1a93dcde2634db2bccb86824e31e29a55230bdbf77d6872d59)
- Mary Shelley, Frankenstein; Or, The Modern Prometheus: https://www.gutenberg.org/ebooks/84 (input SHA-256: 2b97b7f8aad508649481d8dd4f6b54f9b965ddb3ba634e9151c815f537b49e42)
- Charlotte Brontë, Jane Eyre: https://www.gutenberg.org/ebooks/1260 (input SHA-256: 13414dee2951c3ee731d76d2ffd822016b2479c892162760c5d0eb2aa5fa7631)
- Robert Louis Stevenson, Treasure Island: https://www.gutenberg.org/ebooks/120 (input SHA-256: 5bc08275eacea8640b1aa185c645283bb8c564d7b23df6b03437d229b4fc6ebd)
- Mark Twain, The Adventures of Tom Sawyer: https://www.gutenberg.org/ebooks/74 (input SHA-256: 74d77384b123a6360db9ab58463cff8b38df8525fbdc6000c81ee388e1f3cf10)
- Herman Melville, Moby-Dick; or, The Whale: https://www.gutenberg.org/ebooks/2701 (input SHA-256: b5e88b71a1cda068e9ab1d94344c9d932338ba6da1a66def97a1aecd9cfcc87d)
- Jack London, The Call of the Wild: https://www.gutenberg.org/ebooks/215 (input SHA-256: 30f569c5671bba7bbc4a92ab6d8ee01a0d3be00f994819c77da62c28041eb8a2)
- Charles Dickens, Oliver Twist: https://www.gutenberg.org/ebooks/730 (input SHA-256: 6c37f41a8a253e95eba0f990f61cf60ac2e6d625c306c13027672d67885a6b6a)
- H. G. Wells, The Time Machine: https://www.gutenberg.org/ebooks/35 (input SHA-256: 2892e919000e17c83e1dac51b30f4675db50536b644d7579fe8a89bb399a9bdc)
- Oscar Wilde, The Picture of Dorian Gray: https://www.gutenberg.org/ebooks/174 (input SHA-256: 38f36b510417177aa87a6a24c968e3ec63a447b7df36a9c1a7c5a3f2d9e51547)
- Bram Stoker, Dracula: https://www.gutenberg.org/ebooks/345 (input SHA-256: 96cd16eacdbfebae8fdda5591f66e0cc8ee76be18e0cd1aca02bc00615782d28)
- Charles Dickens, Great Expectations: https://www.gutenberg.org/ebooks/1400 (input SHA-256: 9a637118af8e953e9764ec603d9b0a032883384d465acac2e27966a80cf1c6f8)
- William Shakespeare, The Complete Works: https://www.gutenberg.org/ebooks/100 (input SHA-256: eb61e33cab23dbe712ad57091ded6c7292ba91ac3bb2764f51a3223ec0068fe5)
