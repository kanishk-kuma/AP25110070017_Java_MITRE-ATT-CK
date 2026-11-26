package attackmap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Baseline 2: TF-IDF retrieval with cosine similarity.
 * Techniques (name + description) are the "documents"; the passage is the query.
 * Uses unigrams and bigrams, sublinear TF and smoothed IDF.
 */
public class TfidfRetriever implements Ranker {
    private static final Set<String> STOP = Set.of(
        "a", "an", "and", "are", "as", "at", "be", "by", "can", "for", "from", "has", "have",
        "in", "is", "it", "its", "of", "on", "or", "that", "the", "their", "this", "to",
        "was", "were", "which", "with", "such", "may", "also", "they", "these", "been");

    private final List<String> ids = new ArrayList<>();
    private final List<Map<String, Double>> docVectors = new ArrayList<>();
    private final Map<String, Double> idf = new HashMap<>();

    public TfidfRetriever(List<Technique> techniques) {
        List<Map<String, Integer>> counts = new ArrayList<>();
        Map<String, Integer> df = new HashMap<>();
        for (Technique t : techniques) {
            ids.add(t.attackId());
            Map<String, Integer> c = termCounts(t.text());
            counts.add(c);
            for (String term : c.keySet()) df.merge(term, 1, Integer::sum);
        }
        int n = techniques.size();
        for (Map.Entry<String, Integer> e : df.entrySet()) {
            idf.put(e.getKey(), Math.log((1.0 + n) / (1.0 + e.getValue())) + 1.0);
        }
        for (Map<String, Integer> c : counts) docVectors.add(weigh(c));
    }

    private static List<String> tokens(String text) {
        List<String> out = new ArrayList<>();
        for (String w : text.toLowerCase().split("[^a-z0-9]+")) {
            if (w.length() > 1 && !STOP.contains(w)) out.add(w);
        }
        return out;
    }

    private static Map<String, Integer> termCounts(String text) {
        List<String> tk = tokens(text);
        Map<String, Integer> c = new HashMap<>();
        for (int j = 0; j < tk.size(); j++) {
            c.merge(tk.get(j), 1, Integer::sum);
            if (j + 1 < tk.size()) c.merge(tk.get(j) + " " + tk.get(j + 1), 1, Integer::sum);
        }
        return c;
    }

    /** Sublinear TF x IDF, L2-normalised. Terms unseen in the techniques are ignored. */
    private Map<String, Double> weigh(Map<String, Integer> counts) {
        Map<String, Double> v = new HashMap<>();
        double norm = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            Double w = idf.get(e.getKey());
            if (w == null) continue;
            double x = (1.0 + Math.log(e.getValue())) * w;
            v.put(e.getKey(), x);
            norm += x * x;
        }
        final double length = Math.sqrt(norm);
        if (length > 0) v.replaceAll((key, val) -> val / length);
        return v;
    }

    @Override
    public List<Scored> rank(String text, int k) {
        Map<String, Double> q = weigh(termCounts(text));
        List<Scored> all = new ArrayList<>();
        for (int j = 0; j < ids.size(); j++) {
            Map<String, Double> d = docVectors.get(j);
            double dot = 0;
            for (Map.Entry<String, Double> e : q.entrySet()) {
                Double w = d.get(e.getKey());
                if (w != null) dot += w * e.getValue();
            }
            all.add(new Scored(ids.get(j), dot));
        }
        all.sort(Comparator.comparingDouble(Scored::score).reversed());
        return all.size() > k ? new ArrayList<>(all.subList(0, k)) : all;
    }
}
