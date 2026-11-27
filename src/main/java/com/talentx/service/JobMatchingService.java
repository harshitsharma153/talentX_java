
package com.talentx.service;

import com.talentx.dao.SkillDAO;
import com.talentx.model.Job;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

public class JobMatchingService {

    // Object to fetch user's skills from the database
    private final SkillDAO skillDAO = new SkillDAO();

    // Find jobs that match the user's selected skills
    public List<JobMatch> findMatchingJobs(int userId, List<Job> jobs) {

        // Fetch skills added by the user
        List<String> userSkills = skillDAO.getSkills(userId);

        List<JobMatch> matchedJobs = new ArrayList<>();

        // Return an empty list if the user has not added any skills
        if (userSkills.isEmpty()) {
            System.out.println("No skills found for this user!");
            return matchedJobs;
        }

        // Check each job against the user's skills
        for (Job job : jobs) {

            List<String> matchedSkills = new ArrayList<>();

            // Combine job details into one string for skill matching
            String jobInformation =
                    job.getTitle() + " " +
                    job.getDescription() + " " +
                    job.getRequiredSkills();

            for (String skill : userSkills) {

                // Create a case-insensitive regex with word boundaries
                String regex = "(?i)(?<![a-z0-9])"
                        + Pattern.quote(skill)
                        + "(?![a-z0-9])";

                // Check whether the skill is present in job information
                if (Pattern.compile(regex).matcher(jobInformation).find()) {
                    matchedSkills.add(skill);
                }
            }

            // Add the job if at least one skill matches
            if (!matchedSkills.isEmpty()) {

                // Calculate match percentage based on user's total skills
                double percentage =
                        (matchedSkills.size() * 100.0) / userSkills.size();

                matchedJobs.add(
                        new JobMatch(job, matchedSkills, percentage)
                );
            }
        }

        // Sort jobs by highest match percentage
        matchedJobs.sort(
                Comparator.comparingDouble(JobMatch::getMatchPercentage)
                        .reversed()
        );

        return matchedJobs;
    }

    // Display recommended jobs along with their matching details
    public void displayMatchingJobs(List<JobMatch> matchedJobs) {

        System.out.println("\n===== RECOMMENDED JOBS FOR YOU =====");

        // Display a message if no matching jobs are found
        if (matchedJobs.isEmpty()) {
            System.out.println("No matching jobs found.");
            return;
        }

        // Display each matched job and its details
        for (int i = 0; i < matchedJobs.size(); i++) {

            JobMatch match = matchedJobs.get(i);
            Job job = match.getJob();

            System.out.println("\nJob " + (i + 1));

            System.out.println("Title: " + job.getTitle());
            System.out.println("Company: " + job.getCompany());
            System.out.println("Location: " + job.getLocation());

            System.out.println("Matched Skills: "
                    + match.getMatchedSkills());

            System.out.printf("Match Percentage: %.2f%%%n",
                    match.getMatchPercentage());

            System.out.println("Apply Link: " + job.getApplyLink());

            System.out.println("--------------------------------");
        }
    }

    // Inner class to store job details and matching information
    public static class JobMatch {

        private Job job;
        private List<String> matchedSkills;
        private double matchPercentage;

        // Initialize job matching details
        public JobMatch(
                Job job,
                List<String> matchedSkills,
                double matchPercentage) {

            this.job = job;
            this.matchedSkills = matchedSkills;
            this.matchPercentage = matchPercentage;
        }

        // Return the matched job
        public Job getJob() {
            return job;
        }

        // Return the list of matched skills
        public List<String> getMatchedSkills() {
            return matchedSkills;
        }

        // Return the job match percentage
        public double getMatchPercentage() {
            return matchPercentage;
        }
    }
}
