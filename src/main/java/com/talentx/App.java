
package com.talentx;

import com.talentx.api.JobAPI;
import com.talentx.console.AuthMenu;
import com.talentx.dao.JobDAO;
import com.talentx.database.DatabaseConnection;
import com.talentx.model.Job;
import com.talentx.model.User;
import com.talentx.service.AuthService;
import com.talentx.service.QuestionPractice;
import com.talentx.service.ProfileService;
import com.talentx.service.JobMatchingService;
import com.talentx.service.JobMatchingService.JobMatch;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;
import com.talentx.resume.ResumeMenu;
import java.util.List;

public class App {

    private static final int JOB_LIMIT = 10;
    private static final long CACHE_DURATION_MINUTES = 30;

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        AuthService authService = new AuthService();
        AuthMenu authMenu = new AuthMenu(sc, authService);

        JobDAO jobDAO = new JobDAO();
        JobAPI jobAPI = new JobAPI();

        QuestionPractice questionPractice = new QuestionPractice();
        ProfileService profileService = new ProfileService();
        JobMatchingService matchingService = new JobMatchingService();
        ResumeMenu resumeMenu = new ResumeMenu();

        // Test database connection
        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn != null) {
                System.out.println("MySQL connected successfully!");
            }

        } catch (SQLException e) {
            System.out.println("MySQL connection failed!");
            e.printStackTrace();
            return;
        }

        // Welcome menu
        while (true) {

            System.out.println("\n========== TALENTX ==========");
            System.out.println("1. Signup");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            System.out.print("Choose option: ");

            String choice = sc.nextLine();

            switch (choice) {

                case "1":
                    authMenu.signup();
                    break;

                case "2":

                    User user = authMenu.login();

                    if (user != null) {
                        dashboard(
                                sc,
                                user,
                                jobDAO,
                                jobAPI,
                                questionPractice,
                                profileService,
                                matchingService,
                                resumeMenu);
                    }

                    break;

                case "0":
                    System.out.println("Thank you for using TalentX!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // Main dashboard
    private static void dashboard(
            Scanner sc,
            User user,
            JobDAO jobDAO,
            JobAPI jobAPI,
            QuestionPractice questionPractice,
            ProfileService profileService,
            JobMatchingService matchingService,
            ResumeMenu resumeMenu) {

        while (true) {

            System.out.println("\n========== TALENTX DASHBOARD ==========");
            System.out.println("Welcome, " + user.getName());
            System.out.println("1. Fetch All Jobs");
            System.out.println("2. Recommended Jobs (Based on My Skills)");
            System.out.println("3. Question Practice");
            System.out.println("4. My Profile");
            System.out.println("5. Resume Builder");
            System.out.println("6. Logout");
            System.out.print("Choose option: ");
            int tell = 5;


            String choice = sc.nextLine();

            switch (choice) {

                case "1":
                    fetchAndDisplayJobs(jobDAO, jobAPI);
                    break;

                case "2":
                    displayRecommendedJobs(
                            user,
                            jobDAO,
                            jobAPI,
                            matchingService);
                    break;

                case "3":
                    questionPractice.startPractice();
                    break;

                case "4":
                    profileService.manageProfile(sc, user);
                    break;

                case "5":
                    resumeMenu.showMenu(sc, user);
                    break;

                case "6":
                    System.out.println("Logged out successfully!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // Fetch jobs from cache or API
    private static List<Job> getAvailableJobs(
            JobDAO jobDAO,
            JobAPI jobAPI) {

        List<Job> jobs = jobDAO.getAllJobs();

        Timestamp lastFetched = jobDAO.getLastFetchedTime();

        boolean cacheExpired = true;

        if (lastFetched != null) {

            LocalDateTime lastFetchTime = lastFetched.toLocalDateTime();

            long minutesElapsed = Duration.between(
                    lastFetchTime,
                    LocalDateTime.now()).toMinutes();

            cacheExpired = minutesElapsed >= CACHE_DURATION_MINUTES;
        }

        // Refresh jobs if cache is empty or expired
        if (jobs.isEmpty() || cacheExpired) {

            System.out.println("Refreshing job listings from API...");

            List<Job> freshJobs = jobAPI.fetchJobs();

            if (!freshJobs.isEmpty()) {

                jobDAO.clearJobs();

                for (Job job : freshJobs) {
                    jobDAO.saveJob(job);
                }

                jobDAO.updateLastFetchedTime();

                jobs = jobDAO.getAllJobs();

                System.out.println("Jobs refreshed successfully!");

            } else {

                System.out.println("Unable to fetch new jobs.");

                if (jobs.isEmpty()) {
                    System.out.println("No jobs available.");
                    return jobs;
                }

                System.out.println("Showing previously cached jobs.");
            }

        } else {

            System.out.println("Using cached jobs.");
        }

        return jobs;
    }
    private static void fetchAndDisplayJobs(
            JobDAO jobDAO,
            JobAPI jobAPI) {

        System.out.println("\n===== ALL JOB OPPORTUNITIES =====");

        List<Job> jobs = getAvailableJobs(jobDAO, jobAPI);

        if (jobs.isEmpty()) {
            System.out.println("No jobs available.");
            return;
        }

        int limit = Math.min(JOB_LIMIT, jobs.size());

        System.out.println("Total jobs available: " + jobs.size());
        System.out.println("Showing " + limit + " jobs");

        for (int i = 0; i < limit; i++) {

            Job job = jobs.get(i);

            System.out.println("\nJob " + (i + 1));
            System.out.println("Title: " + job.getTitle());
            System.out.println("Company: " + job.getCompany());
            System.out.println("Location: " + job.getLocation());
            System.out.println("Apply Link: " + job.getApplyLink());

            System.out.println("----------------------------------------");
        }
    }

    // Display jobs matched with user's skills
    private static void displayRecommendedJobs(
            User user,
            JobDAO jobDAO,
            JobAPI jobAPI,
            JobMatchingService matchingService) {

        System.out.println("\n===== JOB RECOMMENDATIONS =====");

        // Get user's available jobs
        List<Job> jobs = getAvailableJobs(jobDAO, jobAPI);

        if (jobs.isEmpty()) {
            System.out.println("No jobs available for matching.");
            return;
        }

        // Match jobs with logged-in user's skills
        List<JobMatch> recommendations = matchingService.findMatchingJobs(
                user.getUserId(),
                jobs);

        if (recommendations.isEmpty()) {
            System.out.println("No matching jobs found.");
            System.out.println("Try adding more skills in My Profile.");
            return;
        }

        System.out.println("\nTotal matching jobs: " + recommendations.size());
        System.out.println("Showing top " +
                Math.min(JOB_LIMIT, recommendations.size()) +
                " recommendations.");

        // Display highest matching jobs first
        int limit = Math.min(JOB_LIMIT, recommendations.size());

        for (int i = 0; i < limit; i++) {

            JobMatch match = recommendations.get(i);
            Job job = match.getJob();

            System.out.println("\nRecommended Job " + (i + 1));

            System.out.println("Title: " + job.getTitle());
            System.out.println("Company: " + job.getCompany());
            System.out.println("Location: " + job.getLocation());

            System.out.println("Matched Skills: " +
                    match.getMatchedSkills());

            System.out.printf(
                    "Skill Match: %.2f%%%n",
                    match.getMatchPercentage());

            System.out.println("Apply Link: " + job.getApplyLink());

            System.out.println("----------------------------------------");
        }
    }
}
