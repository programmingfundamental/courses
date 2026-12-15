import java.io.IOException;
import java.net.InetAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/**
 * Small, bounded demonstration for the local BankLab instance only.
 * Run from the project directory with: java tools/PasswordGuessingDemo.java
 */
public final class PasswordGuessingDemo {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 9020;
    private static final String BASE = "http://" + HOST + ":" + PORT;
    private static final int MAX_ATTEMPTS = 5;
    private static final List<String> CANDIDATES = List.of(
            "password", "admin", "qwerty", "123456", "letmein");

    private PasswordGuessingDemo() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 0) {
            System.err.println("Тази учебна демонстрация няма параметър за отдалечен адрес.");
            System.exit(2);
        }
        if (!InetAddress.getByName(HOST).isLoopbackAddress()) {
            System.err.println("Отказ: адресът не е локален.");
            System.exit(2);
        }

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        URI healthUri = URI.create(BASE + "/health");
        HttpResponse<String> health;
        try {
            health = client.send(HttpRequest.newBuilder(healthUri)
                    .timeout(Duration.ofSeconds(3)).GET().build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.err.println("BankLab не отговаря на " + BASE + ". Стартирайте го локално първо.");
            return;
        }
        if (health.statusCode() != 200 || !health.body().contains("UP")) {
            System.err.println("На локалния адрес не беше потвърден работещ BankLab; няма изпратени опити за вход.");
            return;
        }

        System.out.println("Учебна проверка само на " + BASE + "; максимум " + MAX_ATTEMPTS + " опита.");
        int limit = Math.min(MAX_ATTEMPTS, CANDIDATES.size());
        for (int i = 0; i < limit; i++) {
            String password = CANDIDATES.get(i);
            HttpResponse<String> response = client.send(loginRequest(password),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int attempt = i + 1;

            if (response.statusCode() == 302
                    && response.headers().firstValue("location").orElse("").startsWith("/profile")) {
                System.out.printf("Успешен вход след %d опита. Паролата съвпадна с кандидат №%d.%n", attempt, attempt);
                return;
            }
            if (response.statusCode() == 401) {
                System.out.printf("Опит %d/%d: отказан.%n", attempt, limit);
            } else if (response.statusCode() == 423 || response.statusCode() == 429) {
                System.out.println("Сървърът сигнализира ограничаване на опитите; демонстрацията спира.");
                return;
            } else {
                System.out.println("Неочакван HTTP отговор " + response.statusCode() + "; демонстрацията спира.");
                return;
            }

            if (i + 1 < limit) Thread.sleep(400);
        }
        System.out.println("Няма съвпадение в краткия учебен списък.");
    }

    private static HttpRequest loginRequest(String password) {
        String form = "username=" + enc("user")
                + "&password=" + enc(password)
                + "&faculty=" + enc("23621801")
                + "&studentName=" + enc("Учебна демонстрация");
        return HttpRequest.newBuilder(URI.create(BASE + "/login"))
                .timeout(Duration.ofSeconds(3))
                .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(form, StandardCharsets.UTF_8))
                .build();
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
