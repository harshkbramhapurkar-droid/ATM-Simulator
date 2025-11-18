package service;


import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;


import model.Account;
import org.json.JSONArray;
import org.json.JSONObject;


public class Bank {
private List<Account> accounts;
private String dataPath;


public Bank(String dataPath) {
this.dataPath = dataPath;
this.accounts = new ArrayList<>();
loadAccounts();
}


public void loadAccounts() {
try {
File f = new File(dataPath);
if (!f.exists()) {
// create empty file
f.getParentFile().mkdirs();
try (FileWriter fw = new FileWriter(f)) {
fw.write("[]");
}
}
String content = new String(Files.readAllBytes(Paths.get(dataPath)));
JSONArray arr = new JSONArray(content);
accounts.clear();
for (int i = 0; i < arr.length(); i++) {
JSONObject obj = arr.getJSONObject(i);
accounts.add(new Account(obj));
}
} catch (Exception e) {
System.out.println("Error loading accounts: " + e.getMessage());
e.printStackTrace();
}
}


public void saveAccounts() {
try {
JSONArray arr = new JSONArray();
for (Account a : accounts) arr.put(a.toJSON());
try (FileWriter fw = new FileWriter(dataPath)) {
fw.write(arr.toString(4));
}
} catch (Exception e) {
System.out.println("Error saving accounts: " + e.getMessage());
e.printStackTrace();
}
}


public Account findByAccountNumber(long accNo) {
for (Account a : accounts) if (a.getAccountNumber() == accNo) return a;
return null;
}


public void addAccount(Account acc) {
accounts.add(acc);
saveAccounts();
}


public List<Account> getAccounts() { return accounts; }
}