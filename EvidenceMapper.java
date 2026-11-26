package attackmap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Core tool of the project: given a passage, return ranked ATT&CK techniques,
 * each with the supporting sentence so an analyst can verify the mapping.
 */
public class EvidenceMapper {
    private final Ranker ranker;
    private final Map<String, String> names = new HashMap<>();
    private final double minScore;

    public EvidenceMapper(Ranker ranker, List<Technique> techniques, double minScore) {
        this.ranker = ranker;
        this.minScore = minScore;
        for (Technique t : techniques) names.put(t.attackId(), t.name());
    }

    public static List<String> sentences(String passage) {
        List<String> out = new ArrayList<>();
        for (String s : passage.trim().split("(?<=[.!?])\\s+")) {
            if (!s.isBlank()) out.add(s.trim());
        }
        return out;
    }

    public List<Mapping> map(String passage, int k) {
        Map<String, Mapping> best = new HashMap<>();
        for (String sentence : sentences(passage)) {
            for (Scored sc : ranker.rank(sentence, 3)) {
                if (sc.score() < minScore) continue;
                Mapping old = best.get(sc.attackId());
                if (old == null || sc.score() > old.score()) {
                    best.put(sc.attackId(),
                        new Mapping(sc.attackId(), names.get(sc.attackId()), sc.score(), sentence));
                }
            }
        }
        List<Mapping> out = new ArrayList<>(best.values());
        out.sort(Comparator.comparingDouble(Mapping::score).reversed());
        return out.size() > k ? new ArrayList<>(out.subList(0, k)) : out;
    }
}
