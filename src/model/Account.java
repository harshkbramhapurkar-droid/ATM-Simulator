package model;

import java.util.LinkedList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

public class Account {
	private long accountNumber;
	private String name;
	private int pin;
	private double balance;
	private LinkedList<Transaction> transactions; // keep as linkedlist to manage size easily
	private final int MAX_TX = 5;

	public Account(long accountNumber, String name, int pin, double balance) {
		this.accountNumber = accountNumber;
		this.name = name;
		this.pin = pin;
		this.balance = balance;
		this.transactions = new LinkedList<>();
	}

// JSON constructor
	public Account(JSONObject obj) {
		this.accountNumber = obj.getLong("accountNumber");
		this.name = obj.getString("name");
		this.pin = obj.getInt("pin");
		this.balance = obj.getDouble("balance");
		this.transactions = new LinkedList<>();
		if (obj.has("transactions")) {
			JSONArray arr = obj.getJSONArray("transactions");
			for (int i = 0; i < arr.length(); i++) {
				JSONObject t = arr.getJSONObject(i);
				Transaction tx = new Transaction(t.getString("type"), t.getDouble("amount"));
// Overwrite timestamp by reflection? We'll accept current timestamp in Transaction.
				this.transactions.add(tx);
			}
		}
	}

	public JSONObject toJSON() {
		JSONObject obj = new JSONObject();
		obj.put("accountNumber", accountNumber);
		obj.put("name", name);
		obj.put("pin", pin);
		obj.put("balance", balance);
		JSONArray arr = new JSONArray();
		for (Transaction t : transactions) {
			JSONObject to = new JSONObject();
			to.put("type", t.getType());
			to.put("amount", t.getAmount());
			to.put("timestamp", t.getTimestamp());
			arr.put(to);
		}
		obj.put("transactions", arr);
		return obj;
	}

// Getters & Setters
	public long getAccountNumber() {
		return accountNumber;
	}

	public String getName() {
		return name;
	}

	public int getPin() {
		return pin;
	}

	public void setPin(int newPin) {
		this.pin = newPin;
	}

	public double getBalance() {
		return balance;
	}

// Operations
	public void deposit(double amount) {
		if (amount <= 0)
			throw new IllegalArgumentException("Deposit amount must be positive");
		balance += amount;
		addTransaction(new Transaction("DEPOSIT", amount));
	}

	public boolean withdraw(double amount) {
		if (amount <= 0)
			throw new IllegalArgumentException("Withdraw amount must be positive");
		if (amount > balance)
			return false;
		balance -= amount;
		addTransaction(new Transaction("WITHDRAW", amount));
		return true;
	}

	private void addTransaction(Transaction t) {
		transactions.addFirst(t);
		if (transactions.size() > MAX_TX)
			transactions.removeLast();
	}

	public List<Transaction> getMiniStatement() {
		return transactions;
	}
}