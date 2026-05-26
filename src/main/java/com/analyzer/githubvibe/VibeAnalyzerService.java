package com.analyzer.githubvibe;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class VibeAnalyzerService {

    @Value("${github.token}")
    private String githubToken;

    @Value("${gemini.apikey}")
    private String geminiApiKey;

    private final CommitLogRepository repository;
    private final HttpClient httpClient;

    public VibeAnalyzerService(CommitLogRepository repository) {
        this.repository = repository;
        this.httpClient = HttpClient.newHttpClient();
    }

    public CommitLog analyzeUser(String username) throws Exception {
        // 1. Fetch from GitHub (simplified for speed: grabbing recent events)
        HttpRequest gitRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://api.github.com/users/" + username + "/events/public"))
                .header("Authorization", "Bearer " + githubToken)
                .header("Accept", "application/vnd.github.v3+json")
                .GET()
                .build();

        HttpResponse<String> gitResponse = httpClient.send(gitRequest, HttpResponse.BodyHandlers.ofString());
        String commits = extractCommitsFromJson(gitResponse.body());

        if (commits.isEmpty()) {
            commits = "No recent commits found or API limit reached.";
        }

        // 2. Ask Gemini to write the Code Poem
        String prompt = "Analyze these git commits: " + commits + ". " +
                "Write a highly emotional, 4-line poem about the author's coding journey. " +
                "Make it resonate with deep feelings, perhaps capturing the quiet, ride-or-die dedication of late-night coding. " +
                "Format as plain text.";

        String geminiPayload = """
            {
              "contents": [{
                "parts": [{"text": "%s"}]
              }]
            }
            """.formatted(prompt.replace("\"", "\\\""));

        HttpRequest aiRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + geminiApiKey))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(geminiPayload))
                .build();

        HttpResponse<String> aiResponse = httpClient.send(aiRequest, HttpResponse.BodyHandlers.ofString());
        String poem = extractTextFromGemini(aiResponse.body());

        // 3. Save to SQL Database
        CommitLog log = new CommitLog();
        log.setTargetUser(username);
        log.setCommitsAnalyzed(commits);
        log.setPoeticVibe(poem);
        
        return repository.save(log);
    }

    // Quick regex parsers to avoid heavy JSON libraries for a 1-day build
    private String extractCommitsFromJson(String json) {
        StringBuilder sb = new StringBuilder();
        Pattern pattern = Pattern.compile("\"message\":\"(.*?)\"");
        Matcher matcher = pattern.matcher(json);
        int count = 0;
        while (matcher.find() && count < 10) {
            sb.append(matcher.group(1)).append(" | ");
            count++;
        }
        return sb.toString();
    }

    private String extractTextFromGemini(String json) {
        Pattern pattern = Pattern.compile("\"text\": \"(.*?)\"");
        Matcher matcher = pattern.matcher(json.replace("\n", "\\n"));
        if (matcher.find()) {
            return matcher.group(1).replace("\\n", "\n").replace("\\\"", "\"");
        }
        return "The muse was silent today.";
    }
}