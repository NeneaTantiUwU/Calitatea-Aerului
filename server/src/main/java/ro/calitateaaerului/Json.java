package ro.calitateaaerului;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Scrie JSON din hărți, liste, texte, numere, ore și null. */
final class Json {

    private Json() {
    }

    static String write(Object value) {
        return switch (value) {
            case null -> "null";
            case Map<?, ?> map -> map.entrySet().stream()
                    .map(entry -> text(entry.getKey().toString()) + ":" + write(entry.getValue()))
                    .collect(Collectors.joining(",", "{", "}"));
            case List<?> list -> list.stream().map(Json::write).collect(Collectors.joining(",", "[", "]"));
            case BigDecimal number -> number.toPlainString();
            case Integer number -> number.toString();
            case Boolean bool -> bool.toString();
            case String text -> text(text);
            case Instant time -> text(time.toString());
            default -> throw new IllegalArgumentException("Nu știu să scriu în JSON: " + value.getClass());
        };
    }

    private static String text(String value) {
        var json = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> json.append("\\\"");
                case '\\' -> json.append("\\\\");
                default -> {
                    if (c < ' ') {
                        json.append(String.format("\\u%04x", (int) c));
                    } else {
                        json.append(c);
                    }
                }
            }
        }
        return json.append('"').toString();
    }
}
