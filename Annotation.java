package attackmap;

/** One annotated passage (a row of the annotations CSV). */
public record Annotation(String reportId, String passageId, String text,
                         String evidenceSpan, String techniqueId,
                         String confidence, String split) {}
