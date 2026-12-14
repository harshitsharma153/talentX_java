package com.talentx.dao;

import com.talentx.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SkillDAO {

    // Save skills without inserting duplicates
    public boolean saveSkills(int userId, List<String> skills) {

        String sql = "INSERT IGNORE INTO user_skills (user_id, skill) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (String skill : skills) {
                ps.setInt(1, userId);
                ps.setString(2, skill.trim());
                ps.addBatch();
            }

            ps.executeBatch();
            return true;

        } catch (SQLException e) {
            System.out.println("Error saving skills: " + e.getMessage());
            return false;
        }
    }

    // Add more skills to an existing user's profile
    public boolean addSkills(int userId, List<String> skills) {

        if (skills == null || skills.isEmpty()) {
            return false;
        }

        return saveSkills(userId, skills);
    }

    // Retrieve skills of a user
    public List<String> getSkills(int userId) {

        List<String> skills = new ArrayList<>();

        String sql = "SELECT skill FROM user_skills WHERE user_id = ? ORDER BY skill";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String skill = rs.getString("skill");
                    skills.add(skill);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return skills;
    }
}
