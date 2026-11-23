package com.talentx.console;

import java.util.Scanner;

import com.talentx.model.User;
import com.talentx.service.AuthService;
import com.talentx.util.PasswordUtil;

public class AuthMenu {

    private Scanner sc;
    private AuthService auth;

    public AuthMenu(Scanner sc, AuthService auth) {
        this.sc = sc;
        this.auth = auth;
    }

    public void signup() {

        System.out.println("\n===== TALENTX SIGNUP =====");

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        String hashedPassword = PasswordUtil.hashPassword(password);

        User user = new User(
                1,
                name,
                email,
                username,
                hashedPassword
        );

        auth.registerUser(user);
    }

    public User login() {

        System.out.println("\n===== TALENTX LOGIN =====");

        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        User user = auth.loginUser(username, password);

        if (user != null) {
            System.out.println("Welcome, " + user.getName() + "!");
        }

        return user;
    }
}