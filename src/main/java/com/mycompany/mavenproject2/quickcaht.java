/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject2;

/**
 *
 * @author Student
 */
 package quickchat;

import java.util.Scanner;

/**
 * QuickChat - Main Application
 * PROGS121 - Part 2: Sending Messages
 *
 * Features:
 * - Login validation
 * - Numeric menu (Send, Recent, Quit)
 * - While loop keeps app running until user quits
 * - For loop controls number of messages entered
 */
public class QuickChat {

    private static Scanner scanner = new Scanner(System.in);
    private static boolean loggedIn = false;
    private static String currentUser = "";

    public static void main(String[] args) {

        // ── Login ──────────────────────────────────────────────────────────────
        System.out.println("==========================================");
        System.out.println("        Welcome to QuickChat");
        System.out.println("==========================================");

        loggedIn = login();

        if (!loggedIn) {
            System.out.println("Login failed. Exiting application.");
            return;
        }

        // ── Display welcome message after successful login ──────────────────────
        System.out.println("\nWelcome to QuickChat.");

        // ── Main menu loop — runs until user selects Quit ──────────────────────
        int menuChoice = 0;

        while (menuChoice != 3) {
            printMenu();

            try {
                menuChoice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number (1, 2, or 3).");
                continue;
            }

            switch (menuChoice) {
                case 1:
                    sendMessagesFlow();
                    break;
                case 2:
                    showRecentMessages();
                    break;
                case 3:
                    System.out.println("Goodbye! Thanks for using QuickChat.");
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1, 2, or 3.");
            }
        }

        scanner.close();
    }

    // ── Login ──────────────────────────────────────────────────────────────────

    /**
     * Handles user login. Users can only send messages if logged in successfully.
     * @return true if login successful
     */
    private static boolean login() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        // Basic validation — extend with real auth as needed
        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Username and password cannot be empty.");
            return false;
        }

        // Simulate successful login (real app would check against a database)
        currentUser = username;
        System.out.println("\nLogin successful! Hello, " + currentUser + ".");
        return true;
    }

    // ── Menu ───────────────────────────────────────────────────────────────────

    private static void printMenu() {
        System.out.println("\n------------------------------------------");
        System.out.println("  MENU");
        System.out.println("------------------------------------------");
        System.out.println("  1. Send Messages");
        System.out.println("  2. Show recently sent messages");
        System.out.println("  3. Quit");
        System.out.println("------------------------------------------");
        System.out.print("Choose an option: ");
    }

    // ── Send Messages Flow ─────────────────────────────────────────────────────

    /**
     * Handles the full message sending flow.
     * User defines how many messages to send; a for loop controls entry.
     */
    private static void sendMessagesFlow() {
        // Reset session counters
        Message.resetSession();

        System.out.print("\nHow many messages do you want to send? ");
        int numMessages;

        try {
            numMessages = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Returning to menu.");
            return;
        }

        if (numMessages < 1) {
            System.out.println("Please enter at least 1.");
            return;
        }

        // ── For loop: iterate through each message ─────────────────────────────
        for (int i = 1; i <= numMessages; i++) {
            System.out.println("\n==========================================");
            System.out.println("  Message " + i + " of " + numMessages);
            System.out.println("==========================================");

            // ── Recipient ──────────────────────────────────────────────────────
            String recipient = "";
            boolean validRecipient = false;

            while (!validRecipient) {
                System.out.print("Enter recipient cell number: ");
                recipient = scanner.nextLine().trim();

                // Temporarily create message to use validation method
                Message tempMsg = new Message(i, recipient, "temp");
                String recipientCheck = tempMsg.checkRecipientCell();

                System.out.println(recipientCheck);

                if (recipientCheck.equals("Cell phone number successfully captured.")) {
                    validRecipient = true;
                }
            }

            // ── Message text ───────────────────────────────────────────────────
            String messageText = "";
            boolean validMessage = false;

            while (!validMessage) {
                System.out.print("Enter your message (max 250 characters): ");
                messageText = scanner.nextLine().trim();

                Message tempMsg = new Message(i, recipient, messageText);
                String msgCheck = tempMsg.validateMessage();
                System.out.println(msgCheck);

                if (msgCheck.equals("Message ready to send.")) {
                    validMessage = true;
                }
            }

            // ── Create the message object ──────────────────────────────────────
            Message msg = new Message(i, recipient, messageText);

            // Check and display Message ID
            if (msg.checkMessageID()) {
                System.out.println("Message ID generated: " + msg.getMessageID());
            }

            // Display Message Hash
            System.out.println("Message Hash: " + msg.createMessageHash());

            // ── Send / Disregard / Store ───────────────────────────────────────
            System.out.println("\nWhat would you like to do?");
            System.out.println("  1. Send Message");
            System.out.println("  0. Disregard Message (Press 0 to delete)");
            System.out.println("  2. Store Message to send later");
            System.out.print("Choice: ");

            int sendChoice;
            try {
                sendChoice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Disregarding message.");
                sendChoice = 0;
            }

            String result = msg.sentMessage(sendChoice);
            System.out.println(result);

            // ── Display full message details after send ─────────────────────────
            if (sendChoice == 1 || sendChoice == 2) {
                System.out.println("\n-- Message Details --");
                System.out.println(msg.getFullDetails());
            }
        }

        // ── Display total messages sent ────────────────────────────────────────
        Message summaryRef = new Message(0, "+00000", "placeholder");
        System.out.println("\n==========================================");
        System.out.println("Total messages sent: " + summaryRef.returnTotalMessages());
        System.out.println("==========================================");

        // ── Print all messages ─────────────────────────────────────────────────
        System.out.println("\n-- All Messages This Session --");
        System.out.println(summaryRef.printMessages());

        // ── Store to JSON ──────────────────────────────────────────────────────
        summaryRef.storeMessage();
    }

    // ── Recent Messages ────────────────────────────────────────────────────────

    /**
     * Shows recently sent messages (still in development).
     */
    private static void showRecentMessages() {
        if (Message.getSentMessages().isEmpty()) {
            System.out.println("\nComing Soon.");
        } else {
            Message ref = new Message(0, "+00000", "placeholder");
            System.out.println("\n-- Recently Sent Messages --");
            System.out.println(ref.printMessages());
        }
    }
}