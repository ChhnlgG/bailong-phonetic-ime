#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
TEST="../build/testclasses"
mkdir -p "$TEST"
java com.sun.tools.javac.Main -encoding UTF-8 -d "$TEST" android/src/org/bailong/phonime/{Composer,ContextModel,Fuzzy,Keys,Lexicon}.java tests/{Ranker02Test,PrefixCutoffTest,CoreTest,FullIndexTest}.java
java -cp "$TEST" Ranker02Test android/assets
java -cp "$TEST" PrefixCutoffTest
java -cp "$TEST" CoreTest android/assets/lexicon.bin
java -cp "$TEST" FullIndexTest android/assets/lexicon.bin desktop/rime/bailong_ipa.dict.yaml
