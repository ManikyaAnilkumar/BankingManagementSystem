package com.bankingproject;

import java.sql.*;
import java.util.Scanner;

public class AccountManager {
    private Connection connection;
    private Scanner scanner;

    public AccountManager(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    public void credit_money(long account_number) {
        try {
            scanner.nextLine();
            System.out.print("Enter Amount: ");
            double amount = scanner.nextDouble();
            scanner.nextLine();
            System.out.print("Enter Security Pin: ");
            String pin = scanner.nextLine();

            connection.setAutoCommit(false);

            String selectQuery = "SELECT * FROM Accounts WHERE account_number = ? AND security_pin = ?";
            PreparedStatement ps = connection.prepareStatement(selectQuery);
            ps.setLong(1, account_number);
            ps.setString(2, pin);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String creditQuery = "UPDATE Accounts SET balance = balance + ? WHERE account_number = ?";
                PreparedStatement ps2 = connection.prepareStatement(creditQuery);
                ps2.setDouble(1, amount);
                ps2.setLong(2, account_number);
                int rows = ps2.executeUpdate();
                if (rows > 0) {
                    System.out.println("Rs." + amount + " credited successfully");
                    connection.commit();
                } else {
                    System.out.println("Transaction Failed!");
                    connection.rollback();
                }
            } else System.out.println("Invalid Security Pin!");

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { connection.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    public void debit_money(long account_number) {
        try {
            scanner.nextLine();
            System.out.print("Enter Amount: ");
            double amount = scanner.nextDouble();
            scanner.nextLine();
            System.out.print("Enter Security Pin: ");
            String pin = scanner.nextLine();

            connection.setAutoCommit(false);

            String selectQuery = "SELECT * FROM Accounts WHERE account_number = ? AND security_pin = ?";
            PreparedStatement ps = connection.prepareStatement(selectQuery);
            ps.setLong(1, account_number);
            ps.setString(2, pin);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");
                if (amount <= balance) {
                    String debitQuery = "UPDATE Accounts SET balance = balance - ? WHERE account_number = ?";
                    PreparedStatement ps2 = connection.prepareStatement(debitQuery);
                    ps2.setDouble(1, amount);
                    ps2.setLong(2, account_number);
                    int rows = ps2.executeUpdate();
                    if (rows > 0) {
                        System.out.println("Rs." + amount + " debited successfully");
                        connection.commit();
                    } else {
                        System.out.println("Transaction Failed!");
                        connection.rollback();
                    }
                } else System.out.println("Insufficient Balance!");
            } else System.out.println("Invalid Pin!");

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { connection.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    public void transfer_money(long sender_account_number) {
        try {
            scanner.nextLine();
            System.out.print("Enter Receiver Account Number: ");
            long receiver_account_number = scanner.nextLong();
            System.out.print("Enter Amount: ");
            double amount = scanner.nextDouble();
            scanner.nextLine();
            System.out.print("Enter Security Pin: ");
            String pin = scanner.nextLine();

            connection.setAutoCommit(false);

            String selectQuery = "SELECT * FROM Accounts WHERE account_number = ? AND security_pin = ?";
            PreparedStatement ps = connection.prepareStatement(selectQuery);
            ps.setLong(1, sender_account_number);
            ps.setString(2, pin);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");
                if (amount <= balance) {
                    String debitQuery = "UPDATE Accounts SET balance = balance - ? WHERE account_number = ?";
                    String creditQuery = "UPDATE Accounts SET balance = balance + ? WHERE account_number = ?";

                    PreparedStatement psDebit = connection.prepareStatement(debitQuery);
                    PreparedStatement psCredit = connection.prepareStatement(creditQuery);

                    psDebit.setDouble(1, amount);
                    psDebit.setLong(2, sender_account_number);
                    psCredit.setDouble(1, amount);
                    psCredit.setLong(2, receiver_account_number);

                    int rows1 = psDebit.executeUpdate();
                    int rows2 = psCredit.executeUpdate();

                    if (rows1 > 0 && rows2 > 0) {
                        System.out.println("Transaction Successful! Rs." + amount + " transferred");
                        connection.commit();
                    } else {
                        System.out.println("Transaction Failed!");
                        connection.rollback();
                    }
                } else System.out.println("Insufficient Balance!");
            } else System.out.println("Invalid Security Pin!");

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { connection.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    public void getBalance(long account_number) {
        try {
            scanner.nextLine();
            System.out.print("Enter Security Pin: ");
            String pin = scanner.nextLine();

            String query = "SELECT balance FROM Accounts WHERE account_number = ? AND security_pin = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, account_number);
            ps.setString(2, pin);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Balance: Rs." + rs.getDouble("balance"));
            } else System.out.println("Invalid Pin!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
