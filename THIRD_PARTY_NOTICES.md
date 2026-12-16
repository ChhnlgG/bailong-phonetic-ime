# Third-party notices and licenses

This project bundles a modified pronunciation lookup derived from the Carnegie
Mellon Pronouncing Dictionary (CMUdict). See [its original license](dictionary/LICENSE-CMUDICT.txt)
and [project source](https://github.com/cmusphinx/cmudict).

The lookup's ranked data derives from the statistical English rankings of Robyn
Speer's [wordfreq 3.1.1](https://github.com/rspeer/wordfreq). The derived data is
licensed under [Creative Commons Attribution-ShareAlike
4.0](desktop/LICENSE-DATA.txt); this refers to the *data*, not to the application
code. The upstream attributions, data-processing description and citations
are in [NOTICE.txt](desktop/NOTICE.txt) and included in both distributions.
The wordfreq implementation is not bundled. Its upstream license is
recorded [here](dictionary/LICENSE-WORDFREQ.txt) for rebuilders.

The build and test toolchains (Android SDK, librime, and Robolectric) are not
included. Reference endpoints are listed in [README.md](README.md).

No private key, developer token, or input history is distributed.
