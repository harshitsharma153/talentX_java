
package com.talentx.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.talentx.model.Job;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class JobAPI {

    private static final String API_URL =
            "https://www.arbeitnow.com/api/job-board-api";

    private final HttpClient client = HttpClient.newHttpClient();

    public List<Job> fetchJobs() {

        List<Job> jobs = new ArrayList<>();

        try {

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                System.out.println("API request failed. Status: "
                        + response.statusCode());
                return jobs;
            }

            JsonObject root = JsonParser.parseString(response.body())
                    .getAsJsonObject();

            JsonArray jobArray = root.getAsJsonArray("data");

            int jobId = 1;

            for (int i = 0; i < jobArray.size(); i++) {

                JsonObject jobData = jobArray.get(i).getAsJsonObject();

                String title = getString(jobData, "title");

                // Only engineering-related jobs
                if (!isEngineeringJob(title)) {
                    continue;
                }

                String company = getString(jobData, "company_name");
                String location = getString(jobData, "location");
                String description = getString(jobData, "description");
                String applyLink = getString(jobData, "url");

                String requiredSkills = "";

                if (jobData.has("tags") && jobData.get("tags").isJsonArray()) {
                    requiredSkills = jobData.get("tags").getAsJsonArray().toString();
                }

                Job job = new Job(
                        jobId++,
                        title,
                        company,
                        location,
                        description,
                        requiredSkills,
                        applyLink
                );

                jobs.add(job);
            }

        } catch (Exception e) {
            System.out.println("Error fetching jobs: " + e.getMessage());
        }

        return jobs;
    }

    private boolean isEngineeringJob(String title) {

        String t = title.toLowerCase();

        String[] keywords = {
                "software engineer",
                "software developer",
                "java developer",
                "backend developer",
                "back-end developer",
                "frontend developer",
                "front-end developer",
                "full stack",
                "full-stack",
                "web developer",
                "android developer",
                "ios developer",
                "mobile developer",
                "data engineer",
                "devops",
                "qa engineer",
                "test engineer",
                "automation engineer",
                "machine learning engineer",
                "ai engineer",
                "cloud engineer",
                "security engineer",
                "system engineer",
                "programmer",
                "developer",
                "engineer"
        };

        for (String keyword : keywords) {
            if (t.contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    private String getString(JsonObject object, String key) {

        if (object.has(key) && !object.get(key).isJsonNull()) {
            return object.get(key).getAsString();
        }

        return "";
    }
}
