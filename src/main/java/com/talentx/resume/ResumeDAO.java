
package com.talentx.resume;

import com.talentx.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ResumeDAO {

    // Fetch skills from user's profile
    public List<String> fetchSkills(int userId) {

        List<String> skills = new ArrayList<>();

        String sql = "SELECT skill FROM user_skills WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    skills.add(rs.getString("skill"));
                }
            }

        } catch (SQLException e) {

            System.out.println("Error fetching profile skills!");
            e.printStackTrace();
        }

        return skills;
    }


    // Save resume in database
    public boolean saveResume(Resume resume) {

        String resumeSQL = "INSERT INTO resumes " +
                "(user_id, phone, city, linkedin, github, objective, template_name) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String educationSQL = "INSERT INTO resume_education " +
                "(resume_id, degree, university, passing_year, cgpa) " +
                "VALUES (?, ?, ?, ?, ?)";

        String projectSQL = "INSERT INTO resume_projects " +
                "(resume_id, project_name, description, technologies) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // 1. Save main resume
                int resumeId;

                try (PreparedStatement ps =
                             conn.prepareStatement(
                                     resumeSQL,
                                     PreparedStatement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, resume.getUserId());
                    ps.setString(2, resume.getPhone());
                    ps.setString(3, resume.getCity());
                    ps.setString(4, resume.getLinkedin());
                    ps.setString(5, resume.getGithub());
                    ps.setString(6, resume.getObjective());
                    ps.setString(7, resume.getTemplateName());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException("Resume ID not generated!");
                        }

                        resumeId = rs.getInt(1);
                    }
                }


                // 2. Save education records
                try (PreparedStatement ps =
                             conn.prepareStatement(educationSQL)) {

                    for (Education e : resume.getEducationList()) {

                        ps.setInt(1, resumeId);
                        ps.setString(2, e.getDegree());
                        ps.setString(3, e.getUniversity());
                        ps.setString(4, e.getPassingYear());
                        ps.setString(5, e.getCgpa());

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }


                // 3. Save project records
                try (PreparedStatement ps =
                             conn.prepareStatement(projectSQL)) {

                    for (Project p : resume.getProjectList()) {

                        ps.setInt(1, resumeId);
                        ps.setString(2, p.getProjectName());
                        ps.setString(3, p.getDescription());
                        ps.setString(4, p.getTechnologies());

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }


                // Commit transaction
                conn.commit();

                resume.setResumeId(resumeId);

                return true;

            } catch (SQLException e) {

                conn.rollback();

                System.out.println("Error saving resume!");
                e.printStackTrace();

                return false;
            }

        } catch (SQLException e) {

            System.out.println("Database connection error!");
            e.printStackTrace();

            return false;
        }
    }
}
