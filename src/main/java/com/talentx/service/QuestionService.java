package com.talentx.service;

import com.talentx.dao.QuestionDAO;
import com.talentx.model.Question;

import java.util.ArrayList;

public class QuestionService {

    private QuestionDAO questionDAO = new QuestionDAO();

    public ArrayList<Question> getQuestions(String topic) {
        return questionDAO.getRandomQuestions(topic);
    }

    public boolean checkAnswer(Question question, char userAnswer) {
        return Character.toUpperCase(userAnswer) ==
                Character.toUpperCase(question.getCorrectOption());
    }

    public char getCorrectAnswer(Question question) {
        return question.getCorrectOption();
    }

    public String getExplanation(Question question) {
        return question.getExplanation();
    }
}