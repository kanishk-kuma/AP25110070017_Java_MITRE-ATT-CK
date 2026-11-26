package attackmap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

/** Baseline 1: a technique matches if its name appears in the text. Longer names score higher. */
public class KeywordMatcher implements Ranker {
    private final List<String> ids = new ArrayList<>();
    private final List<Pattern> patterns = new ArrayList<>();
    private final List<Integer> lengths = new ArrayList<>();

    public KeywordMatcher(List<Technique> techniques) {
        for (Technique t : techniques) {
            ids.add(t.attackId());
            patterns.add(Pattern.compile("\\b" + Pattern.quote(t.name().toLowerCase()) + "\\b"));
            lengths.add(t.name().length());
        }
    }

    @Override
    public List<Scored> rank(String text, int k) {
        String lower = text.toLowerCase();
        List<Scored> hits = new ArrayList<>();
        for (int j = 0; j < ids.size(); j++) {
            if (patterns.get(j).matcher(lower).find()) {
                hits.add(new Scored(ids.get(j), lengths.get(j)));
            }
        }
        hits.sort(Comparator.comparingDouble(Scored::score).reversed());
        return hits.size() > k ? new ArrayList<>(hits.subList(0, k)) : hits;
    }
}
