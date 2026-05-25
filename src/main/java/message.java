/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Student
 */
package com.mycompany.quickchat;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Message {
    
    // ── Fields ────────────────────────────────────────────────────────────────
    private String messageID;
    private int messageNumber;
    private String recipient;
    private String messageText;
    private String messageHash;
    private static int totalMessagesSent = 0;
    private static ArrayList<Message> sentMessages = new ArrayList<>(); // ADD THIS

    // ── Constructor ───────────────────────────────────────────────────────────
    public Message(int messageNumber, String recipient, String messageText) {
        this.messageNumber = messageNumber;
        this.recipient = recipient;
        this.messageText = messageText;
        this.messageID = generateMessageID();
        this.messageHash = createMessageHash();
    }

    // ── Validate message length ───────────────────────────────────────────────
    // RENAMED from checkMessageLength to validateMessage
    public String validateMessage() {
        if (messageText.length() <= 250) {
            return "Message ready to send.";
        } else {
            int excess = messageText.length() - 250;
            return "Message exceeds 250 characters by " + excess +
                   "; please reduce the size.";
        }
    }

    // ── Validate recipient number ─────────────────────────────────────────────
    // FIXED to also accept numbers starting with 0
    public String checkRecipientCell() {
        if (recipient.startsWith("+") && recipient.length() <= 12) {
            return "Cell phone number successfully captured.";
        } else if (recipient.startsWith("0") && recipient.length() <= 10) {
            return "Cell phone number successfully captured.";
        }
        return "Cell phone number is incorrectly formatted or does not contain " +
               "an international code. Please correct the number and try again.";
    }

    // ── Create message hash ───────────────────────────────────────────────────
    public String createMessageHash() {
        String firstTwo = messageID.substring(0, 2);
        String msgNum = String.valueOf(messageNumber);
        String[] words = messageText.split(" ");

        if (words.length == 0) {
            return firstTwo + ":" + msgNum + ":EMPTY";
        }

        String firstWord = words[0];
        String lastWord = words[words.length - 1];
        lastWord = lastWord.replaceAll("[^a-zA-Z0-9]", ""); // REMOVES punctuation

        String hash = firstTwo + ":" + msgNum + ":" + firstWord + lastWord;
        return hash.toUpperCase();
    }

    // ── Generate message ID ───────────────────────────────────────────────────
    private String generateMessageID() {
        Random rand = new Random();
        long id = 1000000000L + (long)(rand.nextDouble() * 9000000000L);
        return String.valueOf(id);
    }

    // ── Check message ID length ───────────────────────────────────────────────
    public boolean checkMessageID() {
        return messageID != null && messageID.length() <= 10;
    }

    // ── Send / Disregard / Store ──────────────────────────────────────────────
    // CHANGED: now takes int choice as parameter instead of asking again
    public String sentMessage(int choice) {
        if (choice == 1) {
            totalMessagesSent++;
            sentMessages.add(this);
            return "Message successfully sent";
        } else if (choice == 0) {
            return "Press 0 to delete the message";
        } else if (choice == 2) {
            sentMessages.add(this);
            return "Message successfully stored";
        } else {
            return "Invalid option.";
        }
    }

    // ── Full details in required order ────────────────────────────────────────
    // NEW METHOD
    public String getFullDetails() {
        return "Message ID: " + messageID + "\n" +
               "Message Hash: " + messageHash + "\n" +
               "Recipient: " + recipient + "\n" +
               "Message: " + messageText;
    }

    // ── Print all messages ────────────────────────────────────────────────────
    // FIXED: was printMessage(), now printMessages()
    public String printMessages() {
        if (sentMessages.isEmpty()) {
            return "No messages sent yet.";
        }
        String result = "";
        for (Message m : sentMessages) {
            result += "Message ID: " + m.messageID + "\n";
            result += "Message Hash: " + m.messageHash + "\n";
            result += "Recipient: " + m.recipient + "\n";
            result += "Message: " + m.messageText + "\n";
            result += "---\n";
        }
        return result;
    }

    // ── Store to JSON ─────────────────────────────────────────────────────────
    public void storeMessage() {
        try {
            String jsonContent = "{\n";
            jsonContent += "  \"messageID\": \"" + messageID + "\",\n";
            jsonContent += "  \"messageNumber\": " + messageNumber + ",\n";
            jsonContent += "  \"recipient\": \"" + recipient + "\",\n";
            jsonContent += "  \"messageText\": \"" + messageText + "\",\n";
            jsonContent += "  \"messageHash\": \"" + messageHash + "\"\n";
            jsonContent += "},\n";

            java.io.FileWriter writer = new java.io.FileWriter("messages.json", true);
            writer.write(jsonContent);
            writer.close();
            System.out.println("Message stored to messages.json");
        } catch (Exception e) {
            System.out.println("Error storing message: " + e.getMessage());
        }
    }

    // ── Reset session ─────────────────────────────────────────────────────────
    // NEW METHOD
    public static void resetSession() {
        sentMessages.clear();
        totalMessagesSent = 0;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public static ArrayList<Message> getSentMessages() { return sentMessages; }
    public static int returnTotalMessages() { return totalMessagesSent; }
    public String getMessageID() { return messageID; }
    public String getMessageHash() { return messageHash; }
}