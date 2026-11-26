# Evidence-Grounded MITRE ATT&CK Technique Mapping (Java)

Author: Kanishk Kumar

Maps passages from threat reports to ranked MITRE ATT&CK technique IDs and returns
the supporting sentence as evidence so an analyst can verify each mapping.

## Research questions
- RQ1: Does embedding-based retrieval beat the strongest simple baseline (top-1 / top-5)?
- RQ2: How does performance change under source or temporal shift?
- RQ3: Which pipeline component contributes most (cleaning, descriptions, re-ranking)?

## Requirements
- JDK 17 or newer (JDK 21 recommended)
- VS Code with the "Extension Pack for Java" (Microsoft)
- No Maven, Gradle or external libraries needed

## Run it (no terminal needed)

**Easiest: double-click a run file**
- Windows: double-click `run.bat`
- macOS: double-click `run.command` (if macOS blocks it, right-click > Open)
It compiles the code and starts the program. Needs only a JDK (17+), https://adoptium.net

**Or in VS Code**
1. Install the "Extension Pack for Java". File > Open Folder > `attack-technique-mapping-java`.
2. Open `src/attackmap/Main.java` and click **Run** above `main`
   (or press F5 and pick **Run program (Main)**).

## What the program does
1. Loads ATT&CK from `data/raw/enterprise-attack.json`. If the file is missing it runs in
   **demo mode** with 8 built-in techniques, so it works right away. Demo scores are NOT results:
   the demo passages are written to match the demo techniques.
2. Evaluates keyword and TF-IDF baselines on `data/annotations/annotations.csv` (split `dev` by default).
   Change the split by editing the args in `.vscode/launch.json` or running with `--split test`.
3. Interactive mode: paste a threat-report passage, get ranked technique IDs with the supporting sentence.

## Use your own data
1. Download the Enterprise ATT&CK STIX file from https://github.com/mitre-attack/attack-stix-data,
   save as `data/raw/enterprise-attack.json`, and record the version in DATA.md.
2. Copy `data/annotations/annotations_template.csv` to `annotations.csv` and add your rows.
3. Run again.

## Options (optional)
`--split dev|test|train`, `--attack <json>`, `--annotations <csv>`, `--no-subtechniques`,
`--text "<passage>"` (one passage, then exit), `--no-interactive`.
Example: `run.bat --split test`

## Other entry points
`SelfCheck.java` (sanity tests), `RunBaselines.java` (evaluation only).

## Layout
```
src/attackmap/   Main (start here), EvidenceMapper, KeywordMatcher, TfidfRetriever, Evaluator,
                 Metrics, AttackLoader, Json, Csv, DemoData, RunBaselines, SelfCheck
run.bat / run.command   double-click launchers
data/raw/        ATT&CK STIX JSON (not committed)
data/annotations/ your annotated passages (CSV)
results/         metric tables, error-analysis examples
.vscode/         launch and settings for VS Code
DATA.md          sources, versions, licences, annotation guidelines
```

## Annotation format
`report_id,passage_id,text,evidence_span,technique_id,confidence,split`
Use `none` as technique_id for passages with no technique. Split by report, not by sentence.

## TODO (your work)
- [ ] Annotate at least 150 passages from at least 10 reports (3+ sources or years)
- [ ] Embedding-based retrieval baseline (for example call a sentence-embedding model through a small service, or use an ONNX model with a Java library)
- [ ] Stronger method (re-ranker or fine-tuned embeddings)
- [ ] Shift experiment (RQ2) and ablation (RQ3)
- [ ] Error analysis: 20 false positives, 10 ambiguous cases
- [ ] Report (6-8 pages)
