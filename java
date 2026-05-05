import java.io.*;
import java.util.*;

class User {
    private String name;
    private String email;
    private String password;
    private double balance;

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.balance = 0;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public double getBalance() {
        return balance;
    }

    public void addIncome(double amount) {
        balance += amount;
    }

    public void addExpense(double amount) {
        balance -= amount;
    }

    @Override
    public String toString() {
        return name + "," + email + "," + password + "," + balance;
    }
}

class Transaction {
    String userEmail;
    String type;
    double amount;
    String category;

    public Transaction(String userEmail, String type, double amount, String category) {
        this.userEmail = userEmail;
        this.type = type;
        this.amount = amount;
        this.category = category;
    }

    @Override
    public String toString() {
        return userEmail + "," + type + "," + amount + "," + category;
    }
}

class Budget {
    String userEmail;
    String category;
    double limit;
    double spent;

    public Budget(String userEmail, String category, double limit, double spent) {
        this.userEmail = userEmail;
        this.category = category;
        this.limit = limit;
        this.spent = spent;
    }

    public void updateSpent(double amount) {
        spent += amount;
    }

    public void showStatus() {
        System.out.println("Category: " + category);
        System.out.println("Limit: " + limit);
        System.out.println("Spent: " + spent);

        if (spent > limit) {
            System.out.println("ALERT: Budget Exceeded!");
        } else if (spent >= limit * 0.75) {
            System.out.println("WARNING: Near Budget Limit!");
        } else {
            System.out.println("Status: On Track");
        }
    }

    @Override
    public String toString() {
        return userEmail + "," + category + "," + limit + "," + spent;
    }
}

class Goal {
    String userEmail;
    String name;
    double target;
    double current;

    public Goal(String userEmail, String name, double target, double current) {
        this.userEmail = userEmail;
        this.name = name;
        this.target = target;
        this.current = current;
    }

    public void addSaving(double amount) {
        current += amount;
    }

    public void showProgress() {
        double progress = (current / target) * 100;
        System.out.println("Goal: " + name);
        System.out.println("Saved: " + current + " / " + target);
        System.out.println("Progress: " + progress + "%");
    }

    @Override
    public String toString() {
        return userEmail + "," + name + "," + target + "," + current;
    }
}

public class BudgetManagementSystem {

    static Scanner input = new Scanner(System.in);

    static ArrayList<User> users = new ArrayList<>();
    static ArrayList<Transaction> transactions = new ArrayList<>();
    static ArrayList<Budget> budgets = new ArrayList<>();
    static ArrayList<Goal> goals = new ArrayList<>();

    static User currentUser = null;

    static final String USERS_FILE = "users.txt";
    static final String TRANSACTIONS_FILE = "transactions.txt";
    static final String BUDGETS_FILE = "budgets.txt";
    static final String GOALS_FILE = "goals.txt";

    public static void main(String[] args) {

        loadAllData();

        int choice;
        do {
            System.out.println("\n===== Personal Budgeting System =====");
            System.out.println("1. Sign Up");
            System.out.println("2. Login");
            System.out.println("3. Add Transaction");
            System.out.println("4. Create Budget");
            System.out.println("5. View Budget Alerts");
            System.out.println("6. Create Financial Goal");
            System.out.println("7. View Reports");
            System.out.println("8. Exit");
            System.out.print("Choose: ");

            choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1 -> signUp();
                case 2 -> login();
                case 3 -> addTransaction();
                case 4 -> createBudget();
                case 5 -> showBudgets();
                case 6 -> createGoal();
                case 7 -> showReport();
                case 8 -> {
                    saveAllData();
                    System.out.println("System Closed Successfully.");
                }
                default -> System.out.println("Invalid Choice.");
            }

        } while (choice != 8);
    }

    // ===== SIGN UP =====
    static void signUp() {
        System.out.print("Enter Name: ");
        String name = input.nextLine();

        System.out.print("Enter Email: ");
        String email = input.nextLine();

        System.out.print("Enter Password: ");
        String password = input.nextLine();

        users.add(new User(name, email, password));
        saveUsers();

        System.out.println("Account Created Successfully.");
    }

    // ===== LOGIN =====
    static void login() {
        System.out.print("Enter Email: ");
        String email = input.nextLine();

        System.out.print("Enter Password: ");
        String password = input.nextLine();

        for (User user : users) {
            if (user.getEmail().equals(email)) {
                currentUser = user;
                System.out.println("Login Successful. Welcome " + user.getName());
                return;
            }
        }

        System.out.println("Invalid Credentials.");
    }

    // ===== ADD TRANSACTION =====
    static void addTransaction() {
        if (currentUser == null) {
            System.out.println("Please Login First.");
            return;
        }

        System.out.print("Type (Income/Expense): ");
        String type = input.nextLine();

        System.out.print("Amount: ");
        double amount = input.nextDouble();
        input.nextLine();

        System.out.print("Category: ");
        String category = input.nextLine();

        transactions.add(new Transaction(currentUser.getEmail(), type, amount, category));

        if (type.equalsIgnoreCase("Income")) {
            currentUser.addIncome(amount);
        } else {
            currentUser.addExpense(amount);

            for (Budget b : budgets) {
                if (b.userEmail.equals(currentUser.getEmail())
                        && b.category.equalsIgnoreCase(category)) {
                    b.updateSpent(amount);
                }
            }
        }

        saveTransactions();
        saveUsers();
        saveBudgets();

        System.out.println("Transaction Added.");
    }

    // ===== CREATE BUDGET =====
    static void createBudget() {
        if (currentUser == null) return;

        System.out.print("Category: ");
        String category = input.nextLine();

        System.out.print("Limit: ");
        double limit = input.nextDouble();
        input.nextLine();

        budgets.add(new Budget(currentUser.getEmail(), category, limit, 0));

        saveBudgets();
        System.out.println("Budget Created.");
    }

    // ===== SHOW BUDGETS =====
    static void showBudgets() {
        for (Budget b : budgets) {
            if (b.userEmail.equals(currentUser.getEmail())) {
                b.showStatus();
                System.out.println("------");
            }
        }
    }

    // ===== GOAL =====
    static void createGoal() {
        if (currentUser == null) return;

        System.out.print("Goal Name: ");
        String name = input.nextLine();

        System.out.print("Target: ");
        double target = input.nextDouble();

        System.out.print("Initial Saving: ");
        double current = input.nextDouble();
        input.nextLine();

        goals.add(new Goal(currentUser.getEmail(), name, target, current));

        saveGoals();
        System.out.println("Goal Created.");
    }

    // ===== REPORT =====
    static void showReport() {
        if (currentUser == null) return;

        System.out.println("\n===== REPORT =====");
        System.out.println("User: " + currentUser.getName());
        System.out.println("Balance: " + currentUser.getBalance());

        for (Transaction t : transactions) {
            if (t.userEmail.equals(currentUser.getEmail())) {
                System.out.println(t.type + " - " + t.amount + " - " + t.category);
            }
        }
    }

    // ===== FILE HANDLING (with FIX) =====
    static void saveUsers() {
        try (PrintWriter w = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User u : users) w.println(u);
        } catch (Exception e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    static void saveTransactions() {
        try (PrintWriter w = new PrintWriter(new FileWriter(TRANSACTIONS_FILE))) {
            for (Transaction t : transactions) w.println(t);
        } catch (Exception e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        }
    }

    static void saveBudgets() {
        try (PrintWriter w = new PrintWriter(new FileWriter(BUDGETS_FILE))) {
            for (Budget b : budgets) w.println(b);
        } catch (Exception e) {
            System.out.println("Error saving budgets: " + e.getMessage());
        }
    }

    static void saveGoals() {
        try (PrintWriter w = new PrintWriter(new FileWriter(GOALS_FILE))) {
            for (Goal g : goals) w.println(g);
        } catch (Exception e) {
            System.out.println("Error saving goals: " + e.getMessage());
        }
    }

    static void loadAllData() {
        users.clear();
        transactions.clear();
        budgets.clear();
        goals.clear();

        loadUsers();
        loadTransactions();
        loadBudgets();
        loadGoals();
    }

    static void saveAllData() {
        saveUsers();
        saveTransactions();
        saveBudgets();
        saveGoals();
    }

    static void loadUsers() {
        try (Scanner f = new Scanner(new File(USERS_FILE))) {
            while (f.hasNextLine()) {
                String[] d = f.nextLine().split(",");
                users.add(new User(d[0], d[1], d[2]));
            }
        } catch (Exception ignored) {}
    }

    static void loadTransactions() {
        try (Scanner f = new Scanner(new File(TRANSACTIONS_FILE))) {
            while (f.hasNextLine()) {
                String[] d = f.nextLine().split(",");
                transactions.add(new Transaction(d[0], d[1],
                        Double.parseDouble(d[2]), d[3]));
            }
        } catch (Exception ignored) {}
    }

    static void loadBudgets() {
        try (Scanner f = new Scanner(new File(BUDGETS_FILE))) {
            while (f.hasNextLine()) {
                String[] d = f.nextLine().split(",");
                budgets.add(new Budget(d[0], d[1],
                        Double.parseDouble(d[2]),
                        Double.parseDouble(d[3])));
            }
        } catch (Exception ignored) {}
    }

    static void loadGoals() {
        try (Scanner f = new Scanner(new File(GOALS_FILE))) {
            while (f.hasNextLine()) {
                String[] d = f.nextLine().split(",");
                goals.add(new Goal(d[0], d[1],
                        Double.parseDouble(d[2]),
                        Double.parseDouble(d[3])));
            }
        } catch (Exception ignored) {}
    }
}
