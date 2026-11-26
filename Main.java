package attackmap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Main entry point. Just run this file.
 *
 * What it does:
 *   1. Loads ATT&CK from data/raw/enterprise-attack.json (or uses a tiny demo set if missing).
 *   2. Evaluates the baselines on your annotations (data/annotations/annotations.csv),
 *      or on built-in demo passages if you have none yet.
 *   3. Lets you paste threat-report text and shows ranked techniques with supporting sentences.
 *
 * Options: --attack <json> --annotations <csv> --split <train|dev|test>
 *          --no-subtechniques --text "<passage>" --no-interactive
 */
public class Main {
    public static void main(String[] args) throws IOException {
        String attack = "data/raw/enterprise-attack.json";
        String annotations = "data/annotations/annotations.csv";
        String split = "dev";
        String text = null;
        boolean subtechniques = true;
        boolean interactive = true;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--attack": attack = args[++i]; break;
                case "--annotations": annotations = args[++i]; break;
                case "--split": split = args[++i]; break;
                case "--text": text = args[++i]; interactive = false; break;
                case "--no-subtechniques": subtechniques = false; break;
                case "--no-interactive": interactive = false; break;
                default: throw new IllegalArgumentException("Unknown option: " + args[i]);
            }
        }

        System.out.println("=== ATT&CK Technique Mapper ===\n");

        // 1. Techniques
        List<Technique> techniques;
        boolean demo = !Files.exists(Path.of(attack));
        if (demo) {
            techniques = DemoData.techniques();
            System.out.println("[DEMO MODE] " + attack + " not found.");
            System.out.println("Using " + techniques.size() + " built-in techniques. "
                + "Download the ATT&CK STIX file to use the full matrix (see README).\n");
        } else {
            techniques = AttackLoader.load(Path.of(attack), subtechniques);
            System.out.println("Loaded " + techniques.size() + " techniques from " + attack + "\n");
        }

        // 2. Evaluation
        List<String> texts = new ArrayList<>();
        List<String> gold = new ArrayList<>();
        String label;
        String saveAs = null;
        if (!demo && Files.exists(Path.of(annotations))) {
            for (Annotation a : Csv.readAnnotations(Path.of(annotations))) {
                if (a.split().equals(split) && !a.techniqueId().equals("none")) {
                    texts.add(a.text());
                    gold.add(a.techniqueId());
                }
            }
            label = "your annotations, split '" + split + "'";
            saveAs = "baselines_" + split + ".csv";
        } else {
            texts.addAll(DemoData.texts());
            gold.addAll(DemoData.gold());
            label = "built-in demo passages (not your data)";
            if (!demo) System.out.println("No annotations file at " + annotations + " yet.");
        }
        System.out.println("Evaluating on " + gold.size() + " passages: " + label);
        Evaluator.run(techniques, texts, gold, saveAs);

        // 3. Evidence mapping
        EvidenceMapper mapper = new EvidenceMapper(new TfidfRetriever(techniques), techniques, 0.05);
        if (text != null) {
            show(mapper, text);
        }
        if (interactive) {
            System.out.println("\nPaste a passage from a threat report and press Enter "
                + "(just press Enter on an empty line to quit).");
            Scanner in = new Scanner(System.in);
            while (true) {
                System.out.print("\n> ");
                if (!in.hasNextLine()) break;
                String line = in.nextLine();
                if (line.isBlank()) break;
                show(mapper, line);
            }
        }
        System.out.println("\nDone.");
    }

    private static void show(EvidenceMapper mapper, String passage) {
        List<Mapping> result = mapper.map(passage, 5);
        if (result.isEmpty()) {
            System.out.println("No technique found above the score threshold.");
            return;
        }
        int n = 1;
        for (Mapping m : result) {
            System.out.printf("%d. %s  %s  (score %.2f)%n   Evidence: \"%s\"%n",
                n++, m.attackId(), m.name(), m.score(), m.evidence());
        }
    }
}
