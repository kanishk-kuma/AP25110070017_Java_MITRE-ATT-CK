package attackmap;

import java.util.List;

/** Ranking metrics for technique mapping. */
public final class Metrics {
    private Metrics() {}

    /** Fraction of passages whose gold ID appears in the top k of the ranking. */
    public static double topK(List<List<String>> ranked, List<String> gold, int k) {
        if (gold.isEmpty()) return 0.0;
        int hits = 0;
        for (int j = 0; j < gold.size(); j++) {
            List<String> r = ranked.get(j);
            if (r.subList(0, Math.min(k, r.size())).contains(gold.get(j))) hits++;
        }
        return (double) hits / gold.size();
    }

    /** Mean reciprocal rank of the gold ID (0 if it is not ranked). */
    public static double mrr(List<List<String>> ranked, List<String> gold) {
        if (gold.isEmpty()) return 0.0;
        double total = 0;
        for (int j = 0; j < gold.size(); j++) {
            int pos = ranked.get(j).indexOf(gold.get(j));
            if (pos >= 0) total += 1.0 / (pos + 1);
        }
        return total / gold.size();
    }
}
