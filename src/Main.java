import service.Bank;
import service.ATM;

public class Main {
	public static void main(String[] args) {
		String dataPath = "data/accounts.json"; // relative path
		Bank bank = new Bank(dataPath);
		ATM atm = new ATM(bank);
		atm.start();
	}
}