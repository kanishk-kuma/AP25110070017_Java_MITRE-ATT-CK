package attackmap;

/** A technique suggested for a passage, with the sentence that supports it. */
public record Mapping(String attackId, String name, double score, String evidence) {}
