package com.talentx.dao;

import com.talentx.database.DatabaseConnection;
import com.talentx.model.Job;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class JobDAO {

    // Save or update a job (avoid duplicate job IDs)
    public void saveJob(Job job) {

        String sql = "INSERT INTO jobs (job_id, title, company, location, description, required_skills, apply_link) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE title = VALUES(title), company = VALUES(company), " +
                     "location = VALUES(location), description = VALUES(description), " +
                     "required_skills = VALUES(required_skills), apply_link = VALUES(apply_link)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, job.getJobId());
            pstmt.setString(2, job.getTitle());
            pstmt.setString(3, job.getCompany());
            pstmt.setString(4, job.getLocation());
            pstmt.setString(5, job.getDescription());
            pstmt.setString(6, job.getRequiredSkills());
            pstmt.setString(7, job.getApplyLink());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Retrieve all cached jobs
    public List<Job> getAllJobs() {

        List<Job> jobs = new ArrayList<>();

        String sql = "SELECT * FROM jobs";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                Job job = new Job(
                        rs.getInt("job_id"),
                        rs.getString("title"),
                        rs.getString("company"),
                        rs.getString("location"),
                        rs.getString("description"),
                        rs.getString("required_skills"),
                        rs.getString("apply_link")
                );

                jobs.add(job);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return jobs;
    }

    // Delete all cached jobs
    public void clearJobs() {

        String sql = "DELETE FROM jobs";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Get the last time jobs were fetched
    public Timestamp getLastFetchedTime() {

        String sql = "SELECT last_fetched FROM job_cache WHERE cache_id = 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                return rs.getTimestamp("last_fetched");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Update the cache timestamp
    public void updateLastFetchedTime() {

        String sql = "INSERT INTO job_cache (cache_id, last_fetched) VALUES (1, CURRENT_TIMESTAMP) " +
                     "ON DUPLICATE KEY UPDATE last_fetched = CURRENT_TIMESTAMP";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}