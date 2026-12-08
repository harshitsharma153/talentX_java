
package com.talentx.service;

import com.talentx.dao.SkillDAO;
import com.talentx.model.Job;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

public class JobMatchingService {

    private SkillDAO skillDAO = new SkillDAO();

    // Match jobs with user's selected skills with this match
    public List<JobMatch> findMatchingJobs(int userId, List<Job> jobs) {

        List<String> userSkills = skillDAO.getSkills(userId);

        List<JobMatch> matchedJobs = new ArrayList<>();

        if (userSkills.isEmpty()) {
            System.out.println("No skills found for this user!");
            return matchedJobs;
        }

        for (Job job : jobs) {

            List<String> matchedSkills = new ArrayList<>();

            String jobInformation =
                    job.getTitle() + " " +
                    job.getDescription() + " " +
                    job.getRequiredSkills();

            for (String skill : userSkills) {

                String regex = "(?i)(?<![a-z0-9])"
                        + Pattern.quote(skill)
                        + "(?![a-z0-9])";

                if (Pattern.compile(regex).matcher(jobInformation).find()) {
                    matchedSkills.add(skill);
                }
            }

            if (!matchedSkills.isEmpty()) {

                double percentage =
                        (matchedSkills.size() * 100.0) / userSkills.size();

                matchedJobs.add(
                        new JobMatch(job, matchedSkills, percentage)
                );
            }
        }

        // Sort jobs by highest match percentage 9highest match percentage)
        matchedJobs.sort(
                Comparator.comparingDouble(JobMatch::getMatchPercentage)
                        .reversed()
        );

        return matchedJobs;
    }

    // Display recommended job
    public void displayMatchingJobs(List<JobMatch> matchedJobs) {

        System.out.println("\n===== RECOMMENDED JOBS FOR YOU =====");

        if (matchedJobs.isEmpty()) {
            System.out.println("No matching jobs found.");
            return;
        }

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

    // Stores job and its matching information
    public static class JobMatch {

        private Job job;
        private List<String> matchedSkills;
        private double matchPercentage;

        public JobMatch(
                Job job,
                List<String> matchedSkills,
                double matchPercentage) {

            this.job = job;
            this.matchedSkills = matchedSkills;
            this.matchPercentage = matchPercentage;
        }

        public Job getJob() {
            return job;
        }

        public List<String> getMatchedSkills() {
            return matchedSkills;
        }

        public double getMatchPercentage() {
            return matchPercentage;
        }
    }
}
