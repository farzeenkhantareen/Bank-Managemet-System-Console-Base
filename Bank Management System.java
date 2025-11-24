import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.time.format.DateTimeFormatter;

// Using constants instead of enums for account types
class AccountType {
    public static final String SAVINGS = "SAVINGS";
    public static final String CHECKING = "CHECKING";
}

// Using constants instead of enums for transaction types
class TransactionType {
    public static final String DEPOSIT = "DEPOSIT";
    public static final String WITHDRAWAL = "WITHDRAWAL";
    public static final String TRANSFER = "TRANSFER";
    public static final String FEE = "FEE";
    public static final String ZAKAT = "ZAKAT";
    public static final String INTEREST = "INTEREST";
}

// Encapsulation: Customer data is private and accessed through public methods
class Customer {
    private String name;
    private String address;
    private String phone_number;
    private String customer_id;

    // Constructor for initializing customer object
    public Customer(String customer_id, String name, String address, String phone_number) {
        this.customer_id = customer_id;
        this.name = name;
        this.address = address;
        this.phone_number = phone_number;
    }

    // Getter methods provide controlled access to private fields
    public String get_customer_id() {
        return customer_id;
    }
    public String get_name() {
        return name;
    }
    public String get_address() {
        return address;
    }
    public String get_phone_number() {
        return phone_number;
    }

    // Polymorphism: Overriding toString() method from Object class
    @Override
    public String toString() {
        return String.format("Customer ID: %s\nName: %s\nAddress: %s\nPhone: %s", customer_id, name, address, phone_number);
    }
}

// Transaction class representing a single financial transaction
class Transaction {
    private String transaction_id;
    private LocalDateTime date_time;
    private String type;
    private double amount;
    private double balance_after;

    // Constructor to initialize transaction details
    public Transaction(String transaction_id, LocalDateTime date_time, String type, double amount, double balance_after) {
        this.transaction_id = transaction_id;
        this.date_time = date_time;
        this.type = type;
        this.amount = amount;
        this.balance_after = balance_after;
    }

    // Polymorphism: Custom string representation of transaction
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("%s | %s | %s | $%.2f | $%.2f", transaction_id, date_time.format(formatter), type, amount, balance_after);
    }
}

// Abstraction: Abstract class defining common account behavior
abstract class Account {
    private String account_number;
    private double balance;
    private LocalDateTime creation_date;
    private Customer customer;
    protected List<Transaction> transactions; // Protected for subclass access
    private static int transaction_id_counter = 1; // Static variable for unique IDs

    // Constructor initializes account with customer and default values
    public Account(String account_number, Customer customer) {
        this.account_number = account_number;
        this.customer = customer;
        this.balance = 0.0;
        this.creation_date = LocalDateTime.now();
        this.transactions = new ArrayList<>();
    }

    // Getter methods for account properties
    public String get_account_number() {
        return account_number;
    }
    public double get_balance() {
        return balance;
    }
    public Customer get_customer() {
        return customer;
    }
    public LocalDateTime get_creation_date() {
        return creation_date;
    }

    // Helper method to record transactions
    protected void add_transaction(String type, double amount) {
        String transaction_id = "TXN" + transaction_id_counter++;
        transactions.add(new Transaction(transaction_id, LocalDateTime.now(), type, amount, balance));
    }

    // Concrete method for deposit functionality
    public void make_deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Deposit amount must be positive.");
            return;
        }
        balance += amount;
        add_transaction(TransactionType.DEPOSIT, amount);
        System.out.printf("Deposited: $%.2f%n", amount);
    }

    // Abstract method - must be implemented by subclasses (Abstraction)
    public abstract void make_withdrawal(double amount);

    // Display current account balance
    public void check_balance() {
        System.out.printf("Current Balance: $%.2f%n", balance);
    }

    // Generate and display account statement with all transactions
    public void print_statement() {
        System.out.println("\n=== ACCOUNT STATEMENT ===");
        System.out.println("Account Number: " + account_number);
        System.out.println("Customer: " + customer.get_name());
        System.out.println("Transaction History:");
        System.out.println("ID | Date | Type | Amount | Balance After");
        for (Transaction t : transactions) {
            System.out.println(t);
        }
        System.out.println("=== END STATEMENT ===\n");
    }

    // Transfer funds between accounts
    public void transfer_amount(Account to_account, double amount) {
        if (amount <= 0) {
            System.out.println("Transfer amount must be positive.");
            return;
        }
        if (this.get_balance() < amount) {
            System.out.println("Insufficient balance for transfer.");
            return;
        }
        this.balance -= amount;
        to_account.balance += amount;
        this.add_transaction(TransactionType.TRANSFER, -amount);
        to_account.add_transaction(TransactionType.TRANSFER, amount);
        System.out.printf("Transferred $%.2f to account %s%n", amount, to_account.get_account_number());
    }

    // Abstract methods for subclass-specific implementations
    public abstract double calculate_zakat();
    public abstract void display_all_deductions();
    public abstract String get_account_type();

    // Protected setter for balance manipulation by subclasses
    protected void set_balance(double balance) { this.balance = balance; }
}

// Inheritance: CheckingAccount extends Account and adds specific functionality
class CheckingAccount extends Account {
    private int transaction_count;
    private YearMonth current_month;

    // Constructor calls parent constructor using super()
    public CheckingAccount(String account_number, Customer customer) {
        super(account_number, customer);
        transaction_count = 0;
        current_month = YearMonth.now();
    }

    // Polymorphism: Overriding deposit method to add fee logic
    @Override
    public void make_deposit(double amount) {
        update_transaction_count();
        super.make_deposit(amount); // Reuse parent class functionality
        apply_fee_if_needed();
    }

    // Polymorphism: Overriding withdrawal with checking account specific rules
    @Override
    public void make_withdrawal(double amount) {
        if (amount <= 0) {
            System.out.println("Withdrawal amount must be positive.");
            return;
        }
        double potential_balance = get_balance() - amount;
        // Checking account allows overdraft up to $5000
        if (potential_balance < -5000) {
            System.out.println("Withdrawal denied. Exceeds overdraft limit ($5000).");
            return;
        }
        update_transaction_count();
        set_balance(get_balance() - amount);
        add_transaction(TransactionType.WITHDRAWAL, -amount);
        apply_fee_if_needed();
        System.out.printf("Withdrawn: $%.2f%n", amount);
    }

    // Reset transaction count at month change
    private void update_transaction_count() {
        YearMonth now = YearMonth.now();
        if (!now.equals(current_month)) {
            transaction_count = 0;
            current_month = now;
        }
        transaction_count++;
    }

    // Apply transaction fee after first 2 free transactions per month
    private void apply_fee_if_needed() {
        if (transaction_count > 2) {
            set_balance(get_balance() - 10);
            add_transaction(TransactionType.FEE, -10);
            System.out.println("Transaction fee charged: $10.00");
        }
    }

    // Zakat not applicable for checking accounts
    @Override
    public double calculate_zakat() {
        return 0;
    }

    // Display only fee deductions for checking account
    @Override
    public void display_all_deductions() {
        System.out.println("\n=== TRANSACTION FEES ===");
        for (Transaction t : transactions) {
            if (t.toString().contains(TransactionType.FEE)) {
                System.out.println(t);
            }
        }
    }

    @Override
    public String get_account_type() {
        return AccountType.CHECKING;
    }
}

// Inheritance: SavingsAccount extends Account with interest and zakat features
class SavingsAccount extends Account {
    private static double interest_rate = 0.0; // Static variable shared by all savings accounts

    public SavingsAccount(String account_number, Customer customer) {
        super(account_number, customer);
    }

    // Static method to set interest rate for all savings accounts
    public static void set_interest_rate(double rate) {
        interest_rate = rate;
    }

    // Calculate and add monthly interest to balance
    public void calculate_interest() {
        double interest = get_balance() * interest_rate / 100;
        set_balance(get_balance() + interest);
        add_transaction(TransactionType.INTEREST, interest);
        System.out.printf("Interest added: $%.2f%n", interest);
    }

    // Polymorphism: Overriding withdrawal with savings account rules (no overdraft)
    @Override
    public void make_withdrawal(double amount) {
        if (amount <= 0) {
            System.out.println("Withdrawal amount must be positive.");
            return;
        }
        if (get_balance() < amount) {
            System.out.println("Insufficient balance.");
            return;
        }
        set_balance(get_balance() - amount);
        add_transaction(TransactionType.WITHDRAWAL, -amount);
        System.out.printf("Withdrawn: $%.2f%n", amount);
    }

    // Calculate zakat if balance meets minimum requirement
    public double calculate_zakat() {
        if (get_balance() >= 20000) {
            return (get_balance() * 2.5) / 100;
        }
        return 0;
    }

    // Display zakat deductions for savings account
    @Override
    public void display_all_deductions() {
        System.out.println("\n=== ZAKAT DEDUCTIONS ===");
        double total_zakat = 0;
        for (Transaction t : transactions) {
            if (t.toString().contains(TransactionType.ZAKAT)) {
                System.out.println(t);
                total_zakat += Math.abs(t.toString().contains(TransactionType.ZAKAT) ?
                        Double.parseDouble(t.toString().split("\\|")[3].trim()) : 0);
            }
        }
        System.out.printf("Total Zakat deducted: $%.2f%n", total_zakat);
    }

    // Deduct zakat from account if applicable
    public void deduct_zakat() {
        double zakat = calculate_zakat();
        if (zakat > 0) {
            set_balance(get_balance() - zakat);
            add_transaction(TransactionType.ZAKAT, -zakat);
            System.out.printf("Zakat deducted: $%.2f%n", zakat);
        } else {
            System.out.println("Zakat not applicable. Balance must be at least $20,000.");
        }
    }

    @Override
    public String get_account_type() {
        return AccountType.SAVINGS;
    }
}

// Bank class manages all customers and accounts - demonstrates Composition
class Bank {
    private List<Customer> customers;       // Bank has customers
    private List<Account> accounts;         // Bank has accounts
    private int customer_id_counter;        // Counter for unique customer IDs
    private int account_number_counter;     // Counter for unique account numbers

    public Bank() {
        customers = new ArrayList<>();
        accounts = new ArrayList<>();
        customer_id_counter = 1;
        account_number_counter = 1;
    }

    // Open new account with validation and customer management
    public void open_account(String type, String name, String address, String phone) {
        String customer_id = find_customer_id_by_name_and_phone(name, phone);
        Customer customer;

        // Create new customer if not exists, otherwise use existing
        if (customer_id == null) {
            customer_id = "C" + customer_id_counter++;
            customer = new Customer(customer_id, name, address, phone);
            customers.add(customer);
        } else {
            customer = get_customer_by_id(customer_id);
        }

        // Prevent duplicate account types for same customer
        if (has_account_of_type(customer_id, type)) {
            System.out.println("Customer already has a " + type + " account.");
            return;
        }

        // Create appropriate account type based on user choice
        String account_number = "A" + account_number_counter++;
        Account account;
        if (type.equals(AccountType.SAVINGS)) {
            account = new SavingsAccount(account_number, customer);
        } else {
            account = new CheckingAccount(account_number, customer);
        }
        accounts.add(account);
        System.out.println("Account created successfully. Account Number: " + account_number);
    }

    // Find customer by name and phone number
    private String find_customer_id_by_name_and_phone(String name, String phone) {
        for (Customer customer : customers) {
            if (customer.get_name().equalsIgnoreCase(name) &&
                    customer.get_phone_number().equals(phone)) {
                return customer.get_customer_id();
            }
        }
        return null;
    }

    // Get customer by ID from the list
    private Customer get_customer_by_id(String customer_id) {
        for (Customer customer : customers) {
            if (customer.get_customer_id().equals(customer_id)) {
                return customer;
            }
        }
        return null;
    }

    // Check if customer already has specific account type
    private boolean has_account_of_type(String customer_id, String type) {
        for (Account account : accounts) {
            if (account.get_customer().get_customer_id().equals(customer_id) &&
                    account.get_account_type().equals(type)) {
                return true;
            }
        }
        return false;
    }

    // Close account by removing it from the accounts list
    public void close_account(String account_number) {
        Account account_to_remove = null;
        for (Account account : accounts) {
            if (account.get_account_number().equals(account_number)) {
                account_to_remove = account;
                break;
            }
        }
        if (account_to_remove != null) {
            accounts.remove(account_to_remove);
            System.out.println("Account closed successfully.");
        } else {
            System.out.println("Account not found.");
        }
    }

    // Login to account by account number
    public Account login(String account_number) {
        for (Account account : accounts) {
            if (account.get_account_number().equals(account_number)) {
                return account;
            }
        }
        return null;
    }

    // Set interest rate for all savings accounts
    public void set_interest_rate(double rate) {
        SavingsAccount.set_interest_rate(rate);
        System.out.println("Interest rate set to: " + rate + "%");
    }

    // Display all accounts in the bank
    public void display_all_accounts() {
        System.out.println("\n=== ALL ACCOUNTS ===");
        for (Account account : accounts) {
            Customer customer = account.get_customer();
            System.out.println("Account Number: " + account.get_account_number());
            System.out.println("Type: " + account.get_account_type());
            System.out.println("Balance: $" + account.get_balance());
            System.out.println(customer);
            System.out.println("------------------------");
        }
    }

    // Display all deductions across all accounts
    public void display_all_deductions() {
        System.out.println("\n=== ALL DEDUCTIONS ===");
        for (Account account : accounts) {
            account.display_all_deductions();
        }
    }
}

// Main class with user interface - demonstrates Object Interaction
public class AccountManagementSystem {
    private static Bank bank = new Bank();      // Single bank instance
    private static Scanner scanner = new Scanner(System.in); // Scanner for user input

    public static void main(String[] args) {
        System.out.println("=== WELCOME TO SIMPLE BANKING SYSTEM ===");
        while (true) {
            print_main_menu();
            int choice = get_int_input();
            switch (choice) {
                case 1: open_account(); break;
                case 2: close_account(); break;
                case 3: login_to_account(); break;
                case 4: set_interest_rate(); break;
                case 5: bank.display_all_accounts(); break;
                case 6: bank.display_all_deductions(); break;
                case 7:
                    System.out.println("Thank you for using our banking system!");
                    return;
                default: System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // Display main menu options
    private static void print_main_menu() {
        System.out.println("\nMain Menu:");
        System.out.println("1. Open New Account");
        System.out.println("2. Close Existing Account");
        System.out.println("3. Login to Account");
        System.out.println("4. Set Interest Rate (Savings Accounts)");
        System.out.println("5. View All Accounts");
        System.out.println("6. View All Deductions");
        System.out.println("7. Exit System");
        System.out.print("Please enter your choice: ");
    }

    // Validate integer input from user
    private static int get_int_input() {
        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input. Please enter a number.");
            scanner.next();
        }
        return scanner.nextInt();
    }

    // Validate double input from user
    private static double get_double_input() {
        while (!scanner.hasNextDouble()) {
            System.out.println("Invalid input. Please enter a valid amount.");
            scanner.next();
        }
        return scanner.nextDouble();
    }

    // Open account workflow
    private static void open_account() {
        System.out.print("Choose account type (1 for Savings, 2 for Checking): ");
        int type_choice = get_int_input();
        String type = (type_choice == 1) ? AccountType.SAVINGS : AccountType.CHECKING;
        scanner.nextLine(); // Clear buffer
        System.out.print("Enter full name: ");
        String name = scanner.nextLine();
        System.out.print("Enter address: ");
        String address = scanner.nextLine();
        System.out.print("Enter phone number: ");
        String phone = scanner.nextLine();
        bank.open_account(type, name, address, phone);
    }

    // Close account workflow
    private static void close_account() {
        System.out.print("Enter account number to close: ");
        String account_number = scanner.next();
        bank.close_account(account_number);
    }

    // Login to account workflow
    private static void login_to_account() {
        System.out.print("Enter your account number: ");
        String account_number = scanner.next();
        Account account = bank.login(account_number);
        if (account == null) {
            System.out.println("Account not found. Please check the account number.");
            return;
        }
        account_menu(account);
    }

    // Account operations menu after login
    private static void account_menu(Account account) {
        System.out.println("\nWelcome, " + account.get_customer().get_name() + "!");
        while (true) {
            print_account_menu(account.get_account_type());
            int choice = get_int_input();
            switch (choice) {
                case 1: account.check_balance(); break;
                case 2: account.print_statement(); break;
                case 3:
                    System.out.print("Enter deposit amount: $");
                    account.make_deposit(get_double_input());
                    break;
                case 4:
                    System.out.print("Enter withdrawal amount: $");
                    account.make_withdrawal(get_double_input());
                    break;
                case 5:
                    System.out.print("Enter recipient account number: ");
                    String target_account_number = scanner.next();
                    Account to_account = bank.login(target_account_number);
                    if (to_account == null) {
                        System.out.println("Target account not found.");
                    } else {
                        System.out.print("Enter transfer amount: $");
                        account.transfer_amount(to_account, get_double_input());
                    }
                    break;
                case 6:
                    if (account.get_account_type().equals(AccountType.SAVINGS)) {
                        double zakat = ((SavingsAccount) account).calculate_zakat();
                        System.out.printf("Calculable Zakat: $%.2f%n", zakat);
                    } else {
                        System.out.println("Zakat calculation only available for Savings accounts.");
                    }
                    break;
                case 7:
                    account.display_all_deductions();
                    break;
                case 8:
                    if (account.get_account_type().equals(AccountType.SAVINGS)) {
                        ((SavingsAccount) account).calculate_interest();
                    } else {
                        System.out.println("Interest calculation only for Savings accounts.");
                    }
                    break;
                case 9:
                    if (account.get_account_type().equals(AccountType.SAVINGS)) {
                        ((SavingsAccount) account).deduct_zakat();
                    } else {
                        System.out.println("Zakat deduction only for Savings accounts.");
                    }
                    break;
                case 10:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    // Display account-specific menu options
    private static void print_account_menu(String type) {
        System.out.println("\nAccount Services:");
        System.out.println("1. Check Balance");
        System.out.println("2. Print Statement");
        System.out.println("3. Deposit Funds");
        System.out.println("4. Withdraw Funds");
        System.out.println("5. Transfer Funds");
        System.out.println("6. Calculate Zakat");
        System.out.println("7. View Deductions");
        if (type.equals(AccountType.SAVINGS)) {
            System.out.println("8. Calculate Interest");
            System.out.println("9. Deduct Zakat");
        }
        System.out.println("10. Logout");
        System.out.print("Choose service: ");
    }

    // Set interest rate for savings accounts
    private static void set_interest_rate() {
        System.out.print("Enter new interest rate (%): ");
        double rate = get_double_input();
        bank.set_interest_rate(rate);
    }
}