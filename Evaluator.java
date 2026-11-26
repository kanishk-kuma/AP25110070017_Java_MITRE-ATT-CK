package attackmap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Runs both baselines on labelled passages and prints top-1, top-5 and MRR. */
public final class Evaluator {
    private Evaluator() {}

    public static void run(List<Technique> techniques, List<String> texts, List<String> gold,
                           String saveAs) throws IOException {
        if (gold.isEmpty()) {
            System.out.println("No labelled passages to evaluate.");
            return;
        }
        Map<String, Ranker> methods = new LinkedHashMap<>();
        methods.put("keyword", new KeywordMatcher(techniques));
        methods.put("tfidf", new TfidfRetriever(techniques));

        StringBuilder csv = new StringBuilder("method,n,top1,top5,mrr\n");
        System.out.printf("%-10s %5s %8s %8s %8s%n", "method", "n", "top1", "top5", "mrr");
        for (Map.Entry<String, Ranker> m : methods.entrySet()) {
            List<List<String>> ranked = new ArrayList<>();
            for (String t : texts) {
                List<String> ids = new ArrayList<>();
                for (Scored s : m.getValue().rank(t, 5)) ids.add(s.attackId());
                ranked.add(ids);
            }
            double t1 = Metrics.topK(ranked, gold, 1);
            double t5 = Metrics.topK(ranked, gold, 5);
            double mrr = Metrics.mrr(ranked, gold);
            System.out.printf("%-10s %5d %8.3f %8.3f %8.3f%n", m.getKey(), gold.size(), t1, t5, mrr);
            csv.append(String.format("%s,%d,%.4f,%.4f,%.4f%n", m.getKey(), gold.size(), t1, t5, mrr));
        }
        if (saveAs != null) {
            Files.createDirectories(Path.of("results"));
            Files.writeString(Path.of("results/" + saveAs), csv.toString());
            System.out.println("Saved results/" + saveAs);
        }
    }
}
