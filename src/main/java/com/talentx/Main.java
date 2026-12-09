package com.talentx;

import com.talentx.service.ProfileService;
import com.talentx.service.QuestionPractice;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        QuestionPractice questionPractice = new QuestionPractice();

        while (true) {

            System.out.println("\n========== TALENTX ==========");
            System.out.println("1. Question Practice");
            System.out.println("0. Exit");
            System.out.print("Choose option: ");

            String choice = sc.nextLine();

            switch (choice) {

                case "1":
                    questionPractice.startPractice();
                    break;

                case "0":
                    System.out.println("Thank you for using TalentX!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}