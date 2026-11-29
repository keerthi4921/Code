import java.sql.*;
import java.util.*;
class Customer {
    int id;
    String name;
    String phone;
    String city;
    Customer(int id, String name, String phone, String city) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.city = city;
    }
    public String toString() {
        return id + " | " + name + " | " + phone + " | " + city;
    }
}
public class CustomerDirectory {
    static TreeMap<Integer, Customer> map = new TreeMap<>();
    static Scanner sc = new Scanner(System.in);
    static String url = "jdbc:mysql://localhost:3306/customer_directory";
    static String user = "root";
    static String password = "mysql@123";
    static Connection con;
    public static void main(String[] args) {
        try {
            con = DriverManager.getConnection(url, user, password);
            System.out.println("Database connected!");
            loadCustomers();
            while (true) {
                System.out.println("\n===== CUSTOMER DIRECTORY =====");
                System.out.println("1. Add Customer");
                System.out.println("2. Display All Customers");
                System.out.println("3. Search Customer");
                System.out.println("4. First and Last Customer");
                System.out.println("5. Update Phone Number");
                System.out.println("6. Total Customers");
                System.out.println("7. Exit");
                System.out.print("Enter choice: ");
                int choice = Integer.parseInt(sc.nextLine());
                switch (choice) {
                    case 1: addCustomer(); break;
                    case 2: displayCustomers(); break;
                    case 3: searchCustomer(); break;
                    case 4: firstLast(); break;
                    case 5: updatePhone(); break;
                    case 6:
                        System.out.println("Total customers: " + map.size());
                        break;
                    case 7:
                        con.close();
                        sc.close();
                        return;
                    default:
                        System.out.println("Invalid choice");
                }
            }
        } catch (SQLException | NumberFormatException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    static void loadCustomers() throws SQLException {
        String sql = "SELECT * FROM customers";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Customer c = new Customer(
                    rs.getInt("customer_id"),
                    rs.getString("customer_name"),
                    rs.getString("phone_number"),
                    rs.getString("city")
                );
                map.put(c.id, c);
            }
        }
    }
    static void addCustomer() throws SQLException {
        System.out.print("Enter customer ID: ");
        int id = Integer.parseInt(sc.nextLine());
        if (map.containsKey(id)) {
            System.out.println("Customer ID already exists.");
            return;
        }
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter phone number: ");
        String phone = sc.nextLine();
        System.out.print("Enter city: ");
        String city = sc.nextLine();
        String sql = "INSERT INTO customers VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, phone);
            ps.setString(4, city);
            if (ps.executeUpdate() > 0) {
                map.put(id, new Customer(id, name, phone, city));
                System.out.println("Customer added.");
            }
        }
    }
    static void displayCustomers() {
        if (map.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        for (Map.Entry<Integer, Customer> entry : map.entrySet()) {
            System.out.println(entry.getValue());
        }
    }
    static void searchCustomer() {
        System.out.print("Enter customer ID: ");
        int id = Integer.parseInt(sc.nextLine());
        Customer c = map.get(id);
        System.out.println(c == null ? "Customer not found." : c);
    }
    static void firstLast() {
        if (map.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        System.out.println("First customer: " + map.get(map.firstKey()));
        System.out.println("Last customer: " + map.get(map.lastKey()));
    }
    static void updatePhone() throws SQLException {
        System.out.print("Enter customer ID: ");
        int id = Integer.parseInt(sc.nextLine());
        if (!map.containsKey(id)) {
            System.out.println("Customer not found.");
            return;
        }
        System.out.print("Enter new phone number: ");
        String phone = sc.nextLine();
        String sql =
            "UPDATE customers SET phone_number = ? WHERE customer_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setInt(2, id);
            if (ps.executeUpdate() > 0) {
                map.get(id).phone = phone;
                System.out.println("Phone number updated.");
            } else {
                System.out.println("No database record updated.");
            }
        }
    }
}