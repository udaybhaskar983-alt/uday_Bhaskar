
    import java.sql.*;
import java.util.Scanner;

public class  BankManagement {
    static final String URL = "jdbc:mysql://localhost:3306/bankdb";
    static final String USER = "root";
    static final String PASS = "yourpassword"; // change to your MySQL password

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n=== Bank Management System ===");
            System.out.println("1. Create Account");
            System.out.println("2. View Accounts");
            System.out.println("3. Deposit Money");
            System.out.println("4. Withdraw Money");
            System.out.println("5. Check Balance");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1 -> createAccount();
                case 2 -> viewAccounts();
                case 3 -> depositMoney();
                case 4 -> withdrawMoney();
                case 5 -> checkBalance();
                case 6 -> System.out.println("Thank you for using our bank system!");
                default -> System.out.println("Invalid choice, try again!");
            }
        } while (choice != 6);
    }

    public static void createAccount() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Scanner sc = new Scanner(System.in)) {

            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Account Number: ");
            String accNo = sc.nextLine();
            System.out.print("Enter Initial Deposit: ");
            double balance = sc.nextDouble();

            String query = "INSERT INTO accounts (name, account_number, balance) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, accNo);
            ps.setDouble(3, balance);
            ps.executeUpdate();

            System.out.println(" Account created successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void viewAccounts() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement st = con.createStatement()) {

            ResultSet rs = st.executeQuery("SELECT * FROM accounts");
            System.out.println("\nID\tName\tAccount Number\tBalance");
            System.out.println("----------------------------------------");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + "\t" + rs.getString("name") + "\t" +
                        rs.getString("account_number") + "\t" + rs.getDouble("balance"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void depositMoney() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Scanner sc = new Scanner(System.in)) {

            System.out.print("Enter Account Number: ");
            String accNo = sc.nextLine();
            System.out.print("Enter Deposit Amount: ");
            double amount = sc.nextDouble();

            String query = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setDouble(1, amount);
            ps.setString(2, accNo);
            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println(" Amount deposited successfully!");
            else
                System.out.println(" Account not found!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void withdrawMoney() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Scanner sc = new Scanner(System.in)) {

            System.out.print("Enter Account Number: ");
            String accNo = sc.nextLine();
            System.out.print("Enter Withdrawal Amount: ");
            double amount = sc.nextDouble();

            String checkQuery = "SELECT balance FROM accounts WHERE account_number = ?";
            PreparedStatement checkPs = con.prepareStatement(checkQuery);
            checkPs.setString(1, accNo);
            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");
                if (balance >= amount) {
                    String updateQuery = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
                    PreparedStatement updatePs = con.prepareStatement(updateQuery);
                    updatePs.setDouble(1, amount);
                    updatePs.setString(2, accNo);
                    updatePs.executeUpdate();
                    System.out.println(" Withdrawal successful!");
                } else {
                    System.out.println(" Insufficient balance!");
                }
            } else {
                System.out.println(" Account not found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void checkBalance() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Scanner sc = new Scanner(System.in)) {

            System.out.print("Enter Account Number: ");
            String accNo = sc.nextLine();

            String query = "SELECT name, balance FROM accounts WHERE account_number = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, accNo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Account Holder: " + rs.getString("name"));
                System.out.println("Current Balance: ₹" + rs.getDouble("balance"));
            } else {
                System.out.println(" Account not found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

