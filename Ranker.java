package attackmap;

import java.util.List;

/** Anything that can rank ATT&CK techniques for a passage of text. */
public interface Ranker {
    List<Scored> rank(String text, int k);
}
