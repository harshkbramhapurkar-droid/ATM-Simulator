package model;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class Transaction {
private String type; // DEPOSIT, WITHDRAW
private double amount;
private String timestamp;


public Transaction(String type, double amount) {
this.type = type;
this.amount = amount;
this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
}


public String getType() { return type; }
public double getAmount() { return amount; }
public String getTimestamp() { return timestamp; }


@Override
public String toString() {
return String.format("%s: %.2f on %s", type, amount, timestamp);
}
}