package ofju.usuarios.util;

import ofju.usuarios.exception.ApiException;

import java.util.Arrays;
import java.util.Base64;

public final class RowVersion {

    private static final String BASE64 = "[A-Za-z0-9+/]+={0,2}";

    private RowVersion() {
    }

    public static String encode(byte[] rowVer) {
        return rowVer == null ? null : Base64.getEncoder().encodeToString(rowVer);
    }

    public static String etag(byte[] rowVer) {
        String v = encode(rowVer);
        return v == null ? null : "\"" + v + "\"";
    }

    public static void check(String ifMatch, byte[] current) {
        if (ifMatch == null || ifMatch.isBlank()) {
            throw ApiException.preconditionFailed("Falta la cabecera If-Match");
        }
        String value = ifMatch.trim();
        if (value.startsWith("W/")) {
            value = value.substring(2);
        }
        value = value.replace("\"", "");
        if (!value.matches(BASE64)) {
            throw ApiException.badRequest("La cabecera If-Match no tiene un rowVersion válido");
        }
        if (current == null || !Arrays.equals(Base64.getDecoder().decode(value), current)) {
            throw ApiException.preconditionFailed("El registro cambió desde que se leyó. Vuelva a consultarlo e intente de nuevo");
        }
    }
}
