package attackmap;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Loads techniques from an ATT&CK STIX 2.x bundle (enterprise-attack.json). */
public final class AttackLoader {
    private AttackLoader() {}

    @SuppressWarnings("unchecked")
    public static List<Technique> load(Path file, boolean includeSubtechniques) throws IOException {
        String text = Files.readString(file, StandardCharsets.UTF_8);
        Map<String, Object> bundle = (Map<String, Object>) Json.parse(text);
        List<Technique> out = new ArrayList<>();
        for (Object o : (List<Object>) bundle.get("objects")) {
            Map<String, Object> obj = (Map<String, Object>) o;
            if (!"attack-pattern".equals(obj.get("type"))) continue;
            if (Boolean.TRUE.equals(obj.get("revoked"))) continue;
            if (Boolean.TRUE.equals(obj.get("x_mitre_deprecated"))) continue;

            String id = null;
            Object refs = obj.get("external_references");
            if (refs instanceof List) {
                for (Object r : (List<Object>) refs) {
                    Map<String, Object> ref = (Map<String, Object>) r;
                    if ("mitre-attack".equals(ref.get("source_name"))) {
                        id = (String) ref.get("external_id");
                        break;
                    }
                }
            }
            if (id == null) continue;
            if (!includeSubtechniques && id.contains(".")) continue;

            String name = obj.get("name") == null ? "" : (String) obj.get("name");
            String desc = obj.get("description") == null ? "" : (String) obj.get("description");
            out.add(new Technique(id, name, desc));
        }
        return out;
    }
}
