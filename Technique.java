package attackmap;

/** One ATT&CK technique or sub-technique. */
public record Technique(String attackId, String name, String description) {
    public String text() {
        return name + ". " + description;
    }
}
