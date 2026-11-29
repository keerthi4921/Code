import java.sql.*;
import java.util.*;

class Order {
    int id;
    String customer;
    String product;
    double amount;
    String status;

    Order(int id, String customer, String product,
          double amount, String status) {
        this.id = id;
        this.customer = customer;
        this.product = product;
        this.amount = amount;
        this.status = status;
    }

    void display() {
        System.out.println(
            id + " | " + customer + " | " + product
            + " | " + amount + " | " + status
        );
    }
}

public class OnlineOrderManagement {

    static LinkedHashMap<Integer, Order> orders =
        new LinkedHashMap<>();

    static LinkedList<Order> pendingOrders =
        new LinkedList<>();

    static void loadOrders(Connection con) throws SQLException {
        String sql = "SELECT * FROM orders ORDER BY order_id";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Order o = new Order(
                    rs.getInt("order_id"),
                    rs.getString("customer_name"),
                    rs.getString("product_name"),
                    rs.getDouble("total_amount"),
                    rs.getString("order_status")
                );

                orders.put(o.id, o);

                if ("Pending".equalsIgnoreCase(o.status)) {
                    pendingOrders.add(o);
                }
            }
        }
    }

    static void displayAll() {
        System.out.println("\nAll Orders:");
        for (Order o : orders.values()) {
            o.display();
        }
    }

    static void displayPending() {
        System.out.println("\nPending Orders:");

        if (pendingOrders.isEmpty()) {
            System.out.println("No pending orders");
        }

        for (Order o : pendingOrders) {
            o.display();
        }
    }

    static void processFirstOrder(Connection con)
            throws SQLException {

        if (pendingOrders.isEmpty()) {
            System.out.println("No pending orders");
            return;
        }

        Order first = pendingOrders.getFirst();

        String sql = "UPDATE orders SET order_status = ? "
                   + "WHERE order_id = ? AND order_status = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "Processed");
            ps.setInt(2, first.id);
            ps.setString(3, "Pending");

            if (ps.executeUpdate() > 0) {
                Order processed = pendingOrders.removeFirst();
                processed.status = "Processed";

                System.out.println("Processed order:");
                processed.display();
            } else {
                System.out.println("Order was not updated");
            }
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String url = "jdbc:mysql://localhost:3306/order_db";
        String user = "root";
        String password = "mysql@123";

        try (Connection con =
                DriverManager.getConnection(url, user, password)) {

            loadOrders(con);
            System.out.println("Database connected!");

            while (true) {
                System.out.println("\n===== ORDER MANAGEMENT =====");
                System.out.println("1. Display all orders");
                System.out.println("2. Display pending orders");
                System.out.println("3. Process first pending order");
                System.out.println("4. Display remaining pending orders");
                System.out.println("0. Exit");

                System.out.print("Enter choice: ");
                int choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1:
                        displayAll();
                        break;
                    case 2:
                        displayPending();
                        break;
                    case 3:
                        processFirstOrder(con);
                        displayPending();
                        break;
                    case 4:
                        displayPending();
                        break;
                    case 0:
                        return;
                    default:
                        System.out.println("Invalid choice");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        } finally {
            sc.close();
        }
    }
}