package com.talentx.dao;

import com.talentx.database.DatabaseConnection;
import com.talentx.model.Question;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class QuestionDAO {

    public ArrayList<Question> getRandomQuestions(String topic) {

        ArrayList<Question> questions = new ArrayList<>();

        String sql = "SELECT * FROM talentx_250_mcqs WHERE topic = ? ORDER BY RAND() LIMIT 10";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, topic);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Question question = new Question(
                        0,
                        rs.getString("topic"),
                        rs.getString("question_text"),
                        rs.getString("option_a"),
                        rs.getString("option_b"),
                        rs.getString("option_c"),
                        rs.getString("option_d"),
                        rs.getString("correct_option").trim().charAt(0),
                        rs.getString("explanation")
                );

                questions.add(question);
            }

        } catch (Exception e) {
            System.out.println("Error fetching questions: " + e.getMessage());
        }

        return questions;
    }
}