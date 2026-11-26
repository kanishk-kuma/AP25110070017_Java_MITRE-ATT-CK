package attackmap;

import java.util.List;

/** Quick sanity checks. Run this first to confirm your Java setup works. */
public class SelfCheck {
    private static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError("FAILED: " + msg);
        System.out.println("ok - " + msg);
    }

    public static void main(String[] args) {
        // Metrics
        List<List<String>> ranked = List.of(List.of("T1", "T2"), List.of("T3", "T4"));
        List<String> gold = List.of("T2", "T9");
        check(Metrics.topK(ranked, gold, 1) == 0.0, "top-1 accuracy");
        check(Metrics.topK(ranked, gold, 2) == 0.5, "top-2 accuracy");
        check(Metrics.mrr(ranked, gold) == 0.25, "MRR");

        // Baselines on two toy techniques
        List<Technique> techs = List.of(
            new Technique("T1566.001", "Spearphishing Attachment",
                "Adversaries send emails with malicious attachments."),
            new Technique("T1059.001", "PowerShell",
                "Adversaries abuse PowerShell commands and scripts."));
        check(new TfidfRetriever(techs).rank("emails with malicious Word attachments", 2)
                  .get(0).attackId().equals("T1566.001"), "TF-IDF ranks phishing first");
        check(new KeywordMatcher(techs).rank("they used PowerShell", 2)
                  .get(0).attackId().equals("T1059.001"), "keyword finds PowerShell");

        // Evidence mapper returns the supporting sentence
        EvidenceMapper em = new EvidenceMapper(new TfidfRetriever(techs), techs, 0.05);
        List<Mapping> mp = em.map("Nothing special happened. The group sent emails with malicious Word attachments.", 2);
        check(!mp.isEmpty() && mp.get(0).attackId().equals("T1566.001")
              && mp.get(0).evidence().startsWith("The group sent emails"), "evidence sentence returned");

        // JSON parser
        Object o = Json.parse("{\"a\":[1,2,{\"b\":\"x\\u0041\"}],\"c\":true,\"d\":null}");
        check(o.toString().equals("{a=[1.0, 2.0, {b=xA}], c=true, d=null}"), "JSON parser");
        System.out.println("\nAll checks passed.");
    }
}
