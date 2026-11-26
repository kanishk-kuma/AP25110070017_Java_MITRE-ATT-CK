package attackmap;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Small CSV reader: handles quoted fields, "" escapes and newlines inside quotes. */
public final class Csv {
    private Csv() {}

    public static List<String[]> read(Path file) throws IOException {
        String s = Files.readString(file, StandardCharsets.UTF_8);
        List<String[]> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (quoted) {
                if (c == '"') {
                    if (i + 1 < s.length() && s.charAt(i + 1) == '"') { cur.append('"'); i++; }
                    else quoted = false;
                } else cur.append(c);
            } else if (c == '"') {
                quoted = true;
            } else if (c == ',') {
                row.add(cur.toString()); cur.setLength(0);
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < s.length() && s.charAt(i + 1) == '\n') i++;
                row.add(cur.toString()); cur.setLength(0);
                if (!(row.size() == 1 && row.get(0).isEmpty())) rows.add(row.toArray(new String[0]));
                row = new ArrayList<>();
            } else cur.append(c);
        }
        if (cur.length() > 0 || !row.isEmpty()) {
            row.add(cur.toString());
            rows.add(row.toArray(new String[0]));
        }
        return rows;
    }

    /** Reads annotations with header: report_id,passage_id,text,evidence_span,technique_id,confidence,split */
    public static List<Annotation> readAnnotations(Path file) throws IOException {
        List<String[]> rows = read(file);
        List<Annotation> out = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) { // row 0 is the header
            String[] r = rows.get(i);
            if (r.length < 7) continue;
            out.add(new Annotation(r[0], r[1], r[2], r[3], r[4], r[5], r[6]));
        }
        return out;
    }
}
