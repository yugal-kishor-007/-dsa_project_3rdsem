import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Simple Bank Account Manager (PS No. 29)
 * Console application using ArrayList, manual linear search, manual selection sort, and file handling.
 */
public class BankApp {
    private static final String FILE_NAME = "accounts.txt";
    private static final ArrayList<Account> accounts = new ArrayList<>();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        loadFromFile();
        showMenu();
    }

    /**
     * Displays the main menu in a loop until the user chooses 6 (Save and Exit).
     */
    static void showMenu() {
        while (true) {
            System.out.println("\n===== SIMPLE BANK ACCOUNT MANAGER =====");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Search by Name");
            System.out.println("5. Display Sorted by Balance (high to low)");
            System.out.println("6. Save and Exit");
            System.out.print("Enter your choice: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    createAccount();
                    break;
                case "2":
                    deposit();
                    break;
                case "3":
                    withdraw();
                    break;
                case "4":
                    searchByName();
                    break;
                case "5":
                    displaySortedByBalance();
                    break;
                case "6":
                    saveToFile();
                    System.out.println("Data saved to " + FILE_NAME + ". Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Please enter 1-6.");
            }
        }
    }

    /**
     * Loads existing account records from accounts.txt at program startup.
     */
    static void loadFromFile() {
        File f = new File(FILE_NAME);
        if (!f.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] p = line.split(",");
                if (p.length == 3) {
                    accounts.add(new Account(
                        p[0].trim(),
                        p[1].trim(),
                        Double.parseDouble(p[2].trim())
                    ));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    /**
     * Saves all account records to accounts.txt when the user exits.
     */
    static void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Account a : accounts) {
                pw.println(a.getId() + "," + a.getName() + "," + fmt(a.getBalance()));
            }
        } catch (IOException e) {
            System.out.println("Error writing file: " + e.getMessage());
        }
    }

    /**
     * Generates the next unique sequential account ID starting from A101.
     */
    static String generateId() {
        int max = 100;
        for (Account a : accounts) {
            int n = Integer.parseInt(a.getId().substring(1));
            if (n > max) {
                max = n;
            }
        }
        return "A" + (max + 1);
    }

    /**
     * Finds an account by its ID using linear search (case-insensitive).
     */
    static Account findById(String id) {
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            if (a.getId().equalsIgnoreCase(id)) {
                return a;
            }
        }
        return null;
    }

    /**
     * Reads a numeric amount safely from the console. Returns -1 if non-numeric.
     */
    static double readAmount(String prompt) {
        System.out.print(prompt);
        String input = sc.nextLine().trim();
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Formats whole numbers without trailing .0 (e.g., 5000 instead of 5000.0).
     */
    static String fmt(double val) {
        if (val == (long) val) {
            return String.valueOf((long) val);
        }
        return String.format("%.2f", val);
    }

    /**
     * Option 1: Creates a new bank account with validated name and opening balance.
     */
    static void createAccount() {
        System.out.print("Enter holder name: ");
        String name = sc.nextLine().replace(",", "").trim();
        if (name.isEmpty()) {
            System.out.println("Invalid name. Account not created.");
            return;
        }

        System.out.print("Enter opening balance: ");
        String balStr = sc.nextLine().trim();
        double bal;
        try {
            bal = Double.parseDouble(balStr);
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount. Opening balance must be a number.");
            return;
        }

        if (bal < 0) {
            System.out.println("Invalid amount. Opening balance cannot be negative.");
            return;
        }

        String id = generateId();
        Account acc = new Account(id, name, bal);
        accounts.add(acc);
        System.out.println("Account created. ID: " + id + " | " + name + " | Balance: " + fmt(bal));
    }

    /**
     * Option 2: Deposits a positive amount into an existing account.
     */
    static void deposit() {
        System.out.print("Enter account ID: ");
        Account a = findById(sc.nextLine().trim());
        if (a == null) {
            System.out.println("Account not found.");
            return;
        }

        double amt = readAmount("Enter amount to deposit: ");
        if (amt <= 0) {
            System.out.println("Invalid amount. Amount must be positive.");
            return;
        }

        a.setBalance(a.getBalance() + amt);
        System.out.println("Deposited " + fmt(amt) + ". New balance: " + fmt(a.getBalance()));
    }

    /**
     * Option 3: Withdraws a positive amount not exceeding the available balance.
     */
    static void withdraw() {
        System.out.print("Enter account ID: ");
        Account a = findById(sc.nextLine().trim());
        if (a == null) {
            System.out.println("Account not found.");
            return;
        }

        double amt = readAmount("Enter amount to withdraw: ");
        if (amt <= 0) {
            System.out.println("Invalid amount. Amount must be positive.");
            return;
        }

        if (amt > a.getBalance()) {
            System.out.println("Insufficient balance. Current balance: " + fmt(a.getBalance()));
            return;
        }

        a.setBalance(a.getBalance() - amt);
        System.out.println("Withdrawn " + fmt(amt) + ". New balance: " + fmt(a.getBalance()));
    }

    /**
     * Option 4: Searches accounts by holder name using manual linear search (case-insensitive).
     */
    static void searchByName() {
        System.out.print("Enter name to search: ");
        String key = sc.nextLine().trim().toLowerCase();
        boolean found = false;

        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            if (!key.isEmpty() && a.getName().toLowerCase().contains(key)) {
                System.out.println(a.getId() + " | " + a.getName() + " | Balance: " + fmt(a.getBalance()));
                found = true;
            }
        }

        if (!found) {
            System.out.println("No account found for: " + key);
        }
    }

    /**
     * Option 5: Displays all accounts sorted by balance (high to low) using manual selection sort.
     */
    static void displaySortedByBalance() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts available.");
            return;
        }

        // Sort a copy so the original list order is preserved
        ArrayList<Account> list = new ArrayList<>(accounts);
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            int maxIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (list.get(j).getBalance() > list.get(maxIdx).getBalance()) {
                    maxIdx = j;
                }
            }
            Account temp = list.get(i);
            list.set(i, list.get(maxIdx));
            list.set(maxIdx, temp);
        }

        for (int i = 0; i < n; i++) {
            Account a = list.get(i);
            System.out.println((i + 1) + ". " + a.getId() + " | " + a.getName() + " | " + fmt(a.getBalance()));
        }
    }
}

/**
 * Account record: represents one bank account with ID, holder name, and balance.
 */
class Account {
    private String id;
    private String name;
    private double balance;

    public Account(String id, String name, double balance) {
        this.id = id;
        this.name = name;
        this.balance = balance;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}