package attackmap;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Evaluation only (no interactive part).
 * Arguments: --attack <json> --annotations <csv> --split <train|dev|test> [--no-subtechniques]
 */
public class RunBaselines {
    public static void main(String[] args) throws IOException {
        String attack = "data/raw/enterprise-attack.json";
        String annotations = "data/annotations/annotations.csv";
        String split = "dev";
        boolean subtechniques = true;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--attack": attack = args[++i]; break;
                case "--annotations": annotations = args[++i]; break;
                case "--split": split = args[++i]; break;
                case "--no-subtechniques": subtechniques = false; break;
                default: throw new IllegalArgumentException("Unknown argument: " + args[i]);
            }
        }
        List<Technique> techniques = AttackLoader.load(Path.of(attack), subtechniques);
        System.out.println("Loaded " + techniques.size() + " techniques");
        List<String> texts = new ArrayList<>();
        List<String> gold = new ArrayList<>();
        for (Annotation a : Csv.readAnnotations(Path.of(annotations))) {
            if (a.split().equals(split) && !a.techniqueId().equals("none")) {
                texts.add(a.text());
                gold.add(a.techniqueId());
            }
        }
        System.out.println("Evaluating " + gold.size() + " passages from split '" + split + "'\n");
        Evaluator.run(techniques, texts, gold, "baselines_" + split + ".csv");
    }
}
