package com.talentx.service;

import com.talentx.model.Question;

import java.util.ArrayList;
import java.util.Scanner;

public class QuestionPractice {

    private QuestionService questionService = new QuestionService();
    private Scanner sc = new Scanner(System.in);

    public void startPractice() {

        System.out.println("\n===== QUESTION PRACTICE =====");
        System.out.println("1. Java");
        System.out.println("2. String");
        System.out.println("3. Array");
        System.out.println("4. OOPs");
        System.out.println("5. Multithreading");
        System.out.println("0. Back to Dashboard");

        System.out.print("Choose a topic: ");
        String choice = sc.nextLine();

        String topic;

        switch (choice) {
            case "1":
                topic = "Java";
                break;
            case "2":
                topic = "String";
                break;
            case "3":
                topic = "Array";
                break;
            case "4":
                topic = "OOPs";
                break;
            case "5":
                topic = "Multithreading";
                break;
            case "0":
                return;
            default:
                System.out.println("Invalid choice!");
                return;
        }

        ArrayList<Question> questions = questionService.getQuestions(topic);

        if (questions.isEmpty()) {
            System.out.println("No questions found for this topic.");
            return;
        }

        int score = 0;

        for (int i = 0; i < questions.size(); i++) {

            Question q = questions.get(i);

            System.out.println("\n--------------------------------");
            System.out.println("Question " + (i + 1) + " of " + questions.size());
            System.out.println(q.getQuestionText());

            System.out.println("A. " + q.getOptionA());
            System.out.println("B. " + q.getOptionB());
            System.out.println("C. " + q.getOptionC());
            System.out.println("D. " + q.getOptionD());

            System.out.println("Enter A/B/C/D or 0 to exit practice:");
            String answer = sc.nextLine().trim().toUpperCase();

            if (answer.equals("0")) {
                System.out.println("\nPractice stopped.");
                break;
            }

            if (!answer.matches("[ABCD]")) {
                System.out.println("Invalid answer! Please enter A, B, C, D or 0.");

                i--;
                continue;
            }

            if (questionService.checkAnswer(q, answer.charAt(0))) {
                System.out.println("Correct answer!");
                score++;
            } else {
                System.out.println("Wrong answer!");
                System.out.println("Correct answer: " +
                        questionService.getCorrectAnswer(q));
            }

            if (q.getExplanation() != null && !q.getExplanation().isBlank()) {
                System.out.println("Explanation: " +
                        questionService.getExplanation(q));
            }
        }

        System.out.println("\n===== PRACTICE RESULT =====");
        System.out.println("Topic: " + topic);
        System.out.println("Score: " + score + "/" + questions.size());
        System.out.println("==========================");
    }
}

//completed