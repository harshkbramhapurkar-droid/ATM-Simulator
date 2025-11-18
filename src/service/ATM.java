package service;

import java.util.List;
import java.util.Scanner;

import model.Account;
import model.Transaction;

public class ATM {
	private Bank bank;
	private Scanner sc;
	private final int MAX_ATTEMPTS = 3;
	private final double WITHDRAW_LIMIT = 10000.0; // per transaction limit

	public ATM(Bank bank) {
		this.bank = bank;
		this.sc = new Scanner(System.in);
	}

	public void start() {
		System.out.println("=== Welcome to Simple ATM Simulator ===");
		boolean run = true;
		while (run) {
			System.out.println("\n1. Login\n2. Exit");
			System.out.print("Choose: ");
			int c = readInt();
			switch (c) {
			case 1:
				handleLogin();
				break;
			case 2:
				run = false;
				bank.saveAccounts();
				System.out.println("Thank you for using ATM. Goodbye!");
				break;
			default:
				System.out.println("Invalid choice");
			}
		}
	}

	private void handleLogin() {
		System.out.print("Enter account number: ");
		long accNo = readLong();
		Account acc = bank.findByAccountNumber(accNo);
		if (acc == null) {
			System.out.println("Account not found!");
			return;
		}
		int attempts = 0;
		while (attempts < MAX_ATTEMPTS) {
			System.out.print("Enter PIN: ");
			int pin = readInt();
			if (pin == acc.getPin()) {
				System.out.println("Login successful. Welcome, " + acc.getName());
				showMenu(acc);
				return;
			} else {
				attempts++;
				System.out.println("Incorrect PIN. Attempts left: " + (MAX_ATTEMPTS - attempts));
			}
		}
		System.out.println("Too many wrong attempts. Returning to main menu.");
	}

	private void showMenu(Account acc) {
		boolean session = true;
		while (session) {
			System.out.println("\n--- ATM Menu ---");
			System.out.println("1. Check Balance");
			System.out.println("2. Deposit");
			System.out.println("3. Withdraw");
			System.out.println("4. Mini Statement");
			System.out.println("5. Change PIN");
			System.out.println("6. Logout");
			System.out.print("Choose: ");
			int ch = readInt();
			switch (ch) {
			case 1:
				System.out.printf("Current Balance: %.2f\n", acc.getBalance());
				break;
			case 2:
				handleDeposit(acc);
				break;
			case 3:
				handleWithdraw(acc);
				break;
			case 4:
				showMiniStatement(acc);
				break;
			case 5:
				handleChangePin(acc);
				break;
			case 6:
				bank.saveAccounts();
				session = false;
				System.out.println("Logged out.");
				break;
			default:
				System.out.println("Invalid option");
			}
		}
	}

	private void handleDeposit(Account acc) {
		System.out.print("Enter amount to deposit: ");
		double amt = readDouble();
		try {
			acc.deposit(amt);
			bank.saveAccounts();
			System.out.printf("Deposited %.2f. New Balance: %.2f\n", amt, acc.getBalance());
		} catch (IllegalArgumentException e) {
			System.out.println(e.getMessage());
		}
	}

	private void handleWithdraw(Account acc) {
		System.out.print("Enter amount to withdraw: ");
		double amt = readDouble();
		if (amt > WITHDRAW_LIMIT) {
			System.out.println("Amount exceeds per-transaction limit of " + WITHDRAW_LIMIT);
			return;
		}
		try {
			boolean ok = acc.withdraw(amt);
			if (ok) {
				bank.saveAccounts();
				System.out.printf("Withdrawn %.2f. New Balance: %.2f\n", amt, acc.getBalance());
			} else {
				System.out.println("Insufficient balance.");
			}
		} catch (IllegalArgumentException e) {
			System.out.println(e.getMessage());
		}
	}

	private void showMiniStatement(Account acc) {
		List<Transaction> txs = acc.getMiniStatement();
		if (txs.isEmpty()) {
			System.out.println("No recent transactions.");
			return;
		}
		System.out.println("Last transactions:");
		for (Transaction t : txs)
			System.out.println(t);
	}

	private void handleChangePin(Account acc) {
		System.out.print("Enter current PIN: ");
		int cur = readInt();
		if (cur != acc.getPin()) {
			System.out.println("Current PIN doesn't match.");
			return;
		}
		System.out.print("Enter new 4-digit PIN: ");
		int np = readInt();
		if (np < 1000 || np > 9999) {
			System.out.println("PIN must be 4 digits.");
			return;
		}
		acc.setPin(np);
		bank.saveAccounts();
		System.out.println("PIN changed successfully.");
	}

// Safe reading methods
	private int readInt() {
		while (true) {
			try {
				return Integer.parseInt(sc.nextLine().trim());
			} catch (Exception e) {
				System.out.print("Invalid input. Enter integer: ");
			}
		}
	}

	private long readLong() {
		while (true) {
			try {
				return Long.parseLong(sc.nextLine().trim());
			} catch (Exception e) {
				System.out.print("Invalid input. Enter number: ");
			}
		}
	}

	private double readDouble() {
		while (true) {
			try {
				return Double.parseDouble(sc.nextLine().trim());
			} catch (Exception e) {
				System.out.print("Invalid input. Enter decimal number: ");
			}
		}
	}
}