package com.talentx;

import com.talentx.api.JobAPI;
import com.talentx.console.AuthMenu;
import com.talentx.dao.JobDAO;
import com.talentx.database.DatabaseConnection;
import com.talentx.model.Job;
import com.talentx.model.User;
import com.talentx.service.AuthService;
import com.talentx.service.QuestionPractice;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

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
                                questionPractice
                        );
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

    private static void dashboard(
            Scanner sc,
            User user,
            JobDAO jobDAO,
            JobAPI jobAPI,
            QuestionPractice questionPractice) {

        while (true) {

            System.out.println("\n========== TALENTX DASHBOARD ==========");
            System.out.println("Welcome, " + user.getName());
            System.out.println("1. Fetch Jobs");
            System.out.println("2. Question Practice");
            System.out.println("3. Logout");
            System.out.print("Choose option: ");

            String choice = sc.nextLine();

            switch (choice) {

                case "1":
                    fetchAndDisplayJobs(jobDAO, jobAPI);
                    break;

                case "2":
                    questionPractice.startPractice();
                    break;

                case "3":
                    System.out.println("Logged out successfully!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void fetchAndDisplayJobs(
            JobDAO jobDAO,
            JobAPI jobAPI) {

        System.out.println("\n===== JOB OPPORTUNITIES =====");

        List<Job> jobs = jobDAO.getAllJobs();

        Timestamp lastFetched = jobDAO.getLastFetchedTime();

        boolean cacheExpired = true;

        if (lastFetched != null) {

            LocalDateTime lastFetchTime = lastFetched.toLocalDateTime();

            long minutesElapsed = Duration.between(
                    lastFetchTime,
                    LocalDateTime.now()
            ).toMinutes();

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
                    return;
                }

                System.out.println("Showing previously cached jobs.");
            }

        } else {

            System.out.println("Using cached jobs.");
        }

        if (jobs.isEmpty()) {
            System.out.println("No jobs available.");
            return;
        }

        int limit = Math.min(JOB_LIMIT, jobs.size());

        System.out.println("\nTotal jobs available: " + jobs.size());
        System.out.println("Showing " + limit + " jobs");
        System.out.println("----------------------------------------");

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
}