package aoc;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

/** Talks to adventofcode.com. */
public final class AocClient {

    private static final String BASE = "https://adventofcode.com/";
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(30);

    private final HttpClient http;
    private final AocConfig config;

    public AocClient(AocConfig config) {
        this.config = config;
        this.http = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public String fetchInput(Puzzle puzzle) {
        HttpRequest request = requestBuilder(inputUri(puzzle)).GET().build();
        HttpResponse<String> response = send(request);
        requireSuccess(response, "input for " + puzzle);
        String body = response.body();
        requireLoggedIn(body, puzzle);
        if (body == null || body.isBlank()) {
            throw new AocException("Advent of Code returned an empty input for " + puzzle + ".");
        }
        return body;
    }

    public Submission submit(Puzzle puzzle, int level, String answer) {
        String form = "level=" + level + "&answer=" + URLEncoder.encode(answer, StandardCharsets.UTF_8);
        HttpRequest request = requestBuilder(answerUri(puzzle))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = send(request);
        requireSuccess(response, "answer submission for " + puzzle);
        String body = response.body();
        requireLoggedIn(body, puzzle);
        return Submission.parse(answer, body);
    }

    private HttpRequest.Builder requestBuilder(URI uri) {
        return HttpRequest.newBuilder(uri)
                .timeout(REQUEST_TIMEOUT)
                .header("Cookie", "session=" + config.requireSession())
                .header("User-Agent", config.userAgent());
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new AocException("Network error while contacting adventofcode.com: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AocException("Interrupted while contacting adventofcode.com.", e);
        }
    }

    private static void requireSuccess(HttpResponse<String> response, String what) {
        int status = response.statusCode();
        if (status == 200) {
            return;
        }
        if (status == 404) {
            throw new AocException("Advent of Code returned 404 for the " + what
                    + ". The puzzle may not be unlocked yet.");
        }
        if (status == 429) {
            throw new AocException("Advent of Code rate-limited the request (HTTP 429). Wait a few minutes.");
        }
        if (status == 400 || status >= 500) {
            throw new AocException("Advent of Code returned HTTP " + status + " for the " + what
                    + ". Try again later.");
        }
        throw new AocException("Advent of Code returned HTTP " + status + " for the " + what + ".");
    }

    private static void requireLoggedIn(String body, Puzzle puzzle) {
        if (body == null) {
            return;
        }
        String text = body.toLowerCase(Locale.ROOT);
        if (text.contains("please log in") || text.contains("log in to advent of code")) {
            throw new AocException("Advent of Code returned a login page for " + puzzle
                    + ". Your session cookie is missing or expired.");
        }
    }

    private static URI inputUri(Puzzle puzzle) {
        return URI.create(BASE + puzzle.year() + "/day/" + puzzle.day() + "/input");
    }

    private static URI answerUri(Puzzle puzzle) {
        return URI.create(BASE + puzzle.year() + "/day/" + puzzle.day() + "/answer");
    }
}
