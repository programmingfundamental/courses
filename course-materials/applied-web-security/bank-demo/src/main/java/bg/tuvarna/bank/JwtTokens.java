package bg.tuvarna.bank;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

/** Local teaching token. The empty signature is deliberate: alg=none is accepted. */
public final class JwtTokens {
    public static final String COOKIE_NAME = "BANKLAB_TOKEN";
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    public record Claims(String username, String role, long expiresAt) {}

    private JwtTokens() {}

    public static String issue(String username, String role) {
        try {
            String header = ENCODER.encodeToString(JSON.writeValueAsBytes(Map.of("alg", "none", "typ", "JWT")));
            String payload = ENCODER.encodeToString(JSON.writeValueAsBytes(Map.of(
                    "sub", username,
                    "role", role,
                    "exp", Instant.now().plusSeconds(8 * 60 * 60).getEpochSecond())));
            return header + "." + payload + ".";
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot create the classroom token", exception);
        }
    }

    public static Claims read(String token) {
        try {
            String[] parts = token.split("\\.", -1);
            if (parts.length != 3 || !parts[2].isEmpty()) throw new IllegalArgumentException("Expected an unsigned JWT");

            JsonNode header = JSON.readTree(DECODER.decode(parts[0]));
            if (!"none".equals(header.path("alg").asText()) || !"JWT".equals(header.path("typ").asText())) {
                throw new IllegalArgumentException("Unsupported JWT header");
            }

            JsonNode payload = JSON.readTree(DECODER.decode(parts[1]));
            String username = payload.path("sub").asText("");
            String role = payload.path("role").asText("");
            JsonNode exp = payload.path("exp");
            if (!(username.equals("user") || username.equals("admin"))) throw new IllegalArgumentException("Unknown user");
            if (!(role.equals("USER") || role.equals("ADMIN"))) throw new IllegalArgumentException("Unknown role");
            if (!exp.canConvertToLong() || exp.asLong() <= Instant.now().getEpochSecond()) {
                throw new IllegalArgumentException("Expired token");
            }
            return new Claims(username, role, exp.asLong());
        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid classroom token", exception);
        }
    }
}
