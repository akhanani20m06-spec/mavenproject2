/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */


package com.mycompany.quickchat;

import java.util.ArrayList;
import java.util.Random;

public class Message {

    private String messageID;
    private int messageNumber;
    private String recipient;
    private String messageText;
    private String messageHash;

    private static int totalMessagesSent = 0;

    private static ArrayList<Message> sentMessages = new ArrayList<>();
    private static ArrayList<Message> storedMessages = new ArrayList<>();
    private static ArrayList<Message> disregardedMessages = new ArrayList<>();
    private static ArrayList<String> messageHashes = new ArrayList<>();
    private static ArrayList<String> messageIDs = new ArrayList<>();

    public Message(int messageNumber, String recipient, String messageText) {
        this.messageNumber = messageNumber;
        this.recipient = recipient;
        this.messageText = messageText;
        this.messageID = generateMessageID();
        this.messageHash = createMessageHash();

        messageHashes.add(this.messageHash);
        messageIDs.add(this.messageID);
    }

    public static void main(String[] args) {
        Message.resetSession();

        Message msg1 = new Message(1, "+27834557896", "Did you get the cake?");
        msg1.sentMessage(1);

        Message msg2 = new Message(2, "+27838884567",
                "Where are you? You are late! I have asked you to be on time.");
        msg2.sentMessage(2);

        Message msg3 = new Message(3, "+27834484567", "Yohoooo, I am at your gate.");
        msg3.sentMessage(0);

        Message msg4 = new Message(4, "0838884567", "It is dinner time !");
        msg4.sentMessage(1);

        Message msg5 = new Message(5, "+27838884567", "Ok, I am leaving without you.");
        msg5.sentMessage(2);

        System.out.println("Sent Messages:");
        System.out.println(msg1.printMessages());

        System.out.println("Stored Messages:");
        System.out.println(Message.displayStoredMessages());

        System.out.println("Longest Message:");
        System.out.println(Message.getLongestMessage());

        System.out.println("\nSearch by Message ID:");
        System.out.println("Message 4 ID is: " + msg4.getMessageID());
        System.out.println(Message.searchByMessageID(msg4.getMessageID()));

        System.out.println("\nSearch by Recipient:");
        System.out.println(Message.searchByRecipient("+27838884567"));

        System.out.println("\nDelete by Hash:");
        System.out.println("Message 2 hash is: " + msg2.getMessageHash());
        System.out.println(Message.deleteByHash(msg2.getMessageHash()));

        System.out.println("\nDisplay Report:");
        System.out.println(Message.displayReport());
    }

    public String validateMessage() {
        if (messageText.length() <= 250) {
            return "Message ready to send.";
        }

        int excess = messageText.length() - 250;
        return "Message exceeds 250 characters by " + excess +
                "; please reduce the size.";
    }

    public String checkRecipientCell() {
        if (recipient.startsWith("+") && recipient.length() <= 12) {
            return "Cell phone number successfully captured.";
        } else if (recipient.startsWith("0") && recipient.length() <= 10) {
            return "Cell phone number successfully captured.";
        }

        return "Cell phone number is incorrectly formatted or does not contain " +
                "an international code. Please correct the number and try again.";
    }

    public String createMessageHash() {
        String firstTwo = messageID.substring(0, 2);
        String msgNum = String.valueOf(messageNumber);
        String[] words = messageText.split(" ");

        if (words.length == 0) {
            return firstTwo + ":" + msgNum + ":EMPTY";
        }

        String firstWord = words[0];
        String lastWord = words[words.length - 1].replaceAll("[^a-zA-Z0-9]", "");

        return (firstTwo + ":" + msgNum + ":" + firstWord + lastWord).toUpperCase();
    }

    private String generateMessageID() {
        Random rand = new Random();
        long id = 1000000000L + (long) (rand.nextDouble() * 9000000000L);
        return String.valueOf(id);
    }

    public boolean checkMessageID() {
        return messageID != null && messageID.length() <= 10;
    }

    public String sentMessage(int choice) {
        if (choice == 1) {
            totalMessagesSent++;
            sentMessages.add(this);
            return "Message successfully sent";
        } else if (choice == 0) {
            disregardedMessages.add(this);
            return "Press 0 to delete the message";
        } else if (choice == 2) {
            storedMessages.add(this);
            storeMessage();
            return "Message successfully stored";
        }

        return "Invalid option.";
    }

    public String getFullDetails() {
        return "Message ID: " + messageID + "\n" +
                "Message Hash: " + messageHash + "\n" +
                "Recipient: " + recipient + "\n" +
                "Message: " + messageText;
    }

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

    public static String getLongestMessage() {
        if (storedMessages.isEmpty() && sentMessages.isEmpty()) {
            return "No messages available.";
        }

        String longest = "";

        for (Message m : sentMessages) {
            if (m.messageText.length() > longest.length()) {
                longest = m.messageText;
            }
        }

        for (Message m : storedMessages) {
            if (m.messageText.length() > longest.length()) {
                longest = m.messageText;
            }
        }

        return longest;
    }

    public static String searchByMessageID(String id) {
        for (Message m : sentMessages) {
            if (m.messageID.equals(id)) {
                return m.messageText;
            }
        }

        for (Message m : storedMessages) {
            if (m.messageID.equals(id)) {
                return m.messageText;
            }
        }

        return "Message not found.";
    }

    public static String searchByRecipient(String number) {
        String result = "";

        for (Message m : sentMessages) {
            if (m.recipient.equals(number)) {
                result += "\"" + m.messageText + "\"\n";
            }
        }

        for (Message m : storedMessages) {
            if (m.recipient.equals(number)) {
                result += "\"" + m.messageText + "\"\n";
            }
        }

        if (result.isEmpty()) {
            return "No messages found for " + number;
        }

        return result;
    }

    public static String deleteByHash(String hash) {
        for (int i = 0; i < storedMessages.size(); i++) {
            if (storedMessages.get(i).messageHash.equals(hash)) {
                String msg = storedMessages.get(i).messageText;
                storedMessages.remove(i);
                messageHashes.remove(hash);
                return "Message: \"" + msg + "\" successfully deleted.";
            }
        }

        for (int i = 0; i < sentMessages.size(); i++) {
            if (sentMessages.get(i).messageHash.equals(hash)) {
                String msg = sentMessages.get(i).messageText;
                sentMessages.remove(i);
                messageHashes.remove(hash);
                return "Message: \"" + msg + "\" successfully deleted.";
            }
        }

        return "Message not found.";
    }

    public static String displayReport() {
        if (sentMessages.isEmpty()) {
            return "No messages to display.";
        }

        String result = "=== FULL REPORT ===\n";

        for (Message m : sentMessages) {
            result += "Hash: " + m.messageHash + "\n";
            result += "Recipient: " + m.recipient + "\n";
            result += "Message: " + m.messageText + "\n---\n";
        }

        return result;
    }

    public static String displayStoredMessages() {
        if (storedMessages.isEmpty()) {
            return "No stored messages to display.";
        }

        String result = "";

        for (Message m : storedMessages) {
            result += "Sender: QuickChat User\n";
            result += "Recipient: " + m.recipient + "\n---\n";
        }

        return result;
    }

    public static void resetSession() {
        sentMessages.clear();
        storedMessages.clear();
        disregardedMessages.clear();
        messageHashes.clear();
        messageIDs.clear();
        totalMessagesSent = 0;
    }

    public static ArrayList<Message> getSentMessages() {
        return sentMessages;
    }

    public static ArrayList<Message> getStoredMessages() {
        return storedMessages;
    }

    public static ArrayList<Message> getDisregardedMessages() {
        return disregardedMessages;
    }

    public static ArrayList<String> getMessageHashes() {
        return messageHashes;
    }

    public static ArrayList<String> getMessageIDs() {
        return messageIDs;
    }

    public static int returnTotalMessages() {
        return totalMessagesSent;
    }

    public String getMessageID() {
        return messageID;
    }

    public String getMessageHash() {
        return messageHash;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getMessageText() {
        return messageText;
    }
}
