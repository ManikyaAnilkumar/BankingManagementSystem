package com.bankingproject;

import java.sql.Connection;
import java.util.Scanner;

public class BankingApp {
    public static void main(String[] args) {
        Connection connection = DBConnection.getConnection();
        if (connection == null) {
            System.out.println("Database Connection Failed. Exiting...");
            return;
        }

        Scanner scanner = new Scanner(System.in);
        User user = new User(connection, scanner);
        Accounts accounts = new Accounts(connection, scanner);
        AccountManager accountManager = new AccountManager(connection, scanner);

        String email;
        long account_number;

        while (true) {
            System.out.println("\n*** WELCOME TO BANKING SYSTEM ***");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            int choice1 = scanner.nextInt();

            switch (choice1) {
                case 1:
                    user.register();
                    break;
                case 2:
                    email = user.login();
                    if (email != null) {
                        System.out.println("\nUser Logged In!");

                        if (!accounts.account_exist(email)) {
                            System.out.println("1. Open a new Bank Account\n2. Exit");
                            int opt = scanner.nextInt();
                            if (opt == 1) {
                                account_number = accounts.open_account(email);
                                System.out.println("Account Created! Account Number: " + account_number);
                            } else {
                                break;
                            }
                        }

                        account_number = accounts.getAccount_number(email);
                        int choice2 = 0;
                        while (choice2 != 5) {
                            System.out.println("\n--- Banking Menu ---");
                            System.out.println("1. Debit Money");
                            System.out.println("2. Credit Money");
                            System.out.println("3. Transfer Money");
                            System.out.println("4. Check Balance");
                            System.out.println("5. Log Out");
                            System.out.print("Enter choice: ");
                            choice2 = scanner.nextInt();

                            switch (choice2) {
                                case 1:
                                    accountManager.debit_money(account_number);
                                    break;
                                case 2:
                                    accountManager.credit_money(account_number);
                                    break;
                                case 3:
                                    accountManager.transfer_money(account_number);
                                    break;
                                case 4:
                                    accountManager.getBalance(account_number);
                                    break;
                                case 5:
                                    System.out.println("Logging Out...");
                                    break;
                                default:
                                    System.out.println("Enter Valid Choice!");
                            }
                        }

                    } else {
                        System.out.println("Incorrect Email or Password!");
                    }
                    break;
                case 3:
                    System.out.println("THANK YOU FOR USING BANKING SYSTEM!");
                    return;
                default:
                    System.out.println("Enter Valid Choice");
            }
        }
    }
}
