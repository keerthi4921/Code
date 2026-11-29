import java.sql.*;
import java.util.*;

public class StudentNameManagement {

    static LinkedHashSet<String> names = new LinkedHashSet<>();
    static Scanner sc = new Scanner(System.in);
    static Connection con;

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/college";
        String user = "root";
        String password = "YOUR_MYSQL_PASSWORD";

        try (Connection connection =
                DriverManager.getConnection(url, user, password)) {

            con = connection;
            System.out.println("Database connected!");

            loadNames();

            while (true) {
                System.out.println("\n===== STUDENT NAME MANAGEMENT =====");
                System.out.println("1. Display All Names");
                System.out.println("2. Search Student Name");
                System.out.println("3. Add Student Name");
                System.out.println("4. Remove Student Name");
                System.out.println("5. Display Total Unique Names");
                System.out.println("6. Exit");

                System.out.print("Enter choice: ");
                String choice = sc.nextLine();

                try {
                    switch (choice) {
                        case "1":
                            displayNames();
                            break;

                        case "2":
                            searchName();
                            break;

                        case "3":
                            addName();
                            break;

                        case "4":
                            removeName();
                            break;

                        case "5":
                            System.out.println(
                                "Total unique names: " + names.size());
                            break;

                        case "6":
                            System.out.println("Program ended.");
                            return;

                        default:
                            System.out.println("Invalid choice.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Enter a valid numeric student ID.");
                } catch (SQLException e) {
                    System.out.println("Database error: " + e.getMessage());
                }
            }

        } catch (SQLException e) {
            System.out.println("Connection error: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
    static void loadNames() throws SQLException {
        String sql = "SELECT student_name FROM students "
                   + "ORDER BY student_id";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                String name = rs.getString("student_name");
                names.add(name);
            }
        }
    }
    static void displayNames() {
        if (names.isEmpty()) {
            System.out.println("No student names found.");
            return;
        }

        System.out.println("Student Names:");

        for (String name : names) {
            System.out.println(name);
        }
    }
    static void searchName() {
        System.out.print("Enter student name: ");
        String name = sc.nextLine().trim();

        if (names.contains(name)) {
            System.out.println("Student name found.");
        } else {
            System.out.println("Student name not found.");
        }
    }
    static void addName() throws SQLException {
        System.out.print("Enter student ID: ");
        int id = Integer.parseInt(sc.nextLine());

        System.out.print("Enter student name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        if (names.contains(name)) {
            System.out.println("Name already exists.");
            return;
        }

        System.out.print("Enter department: ");
        String department = sc.nextLine().trim();

        String sql = "INSERT INTO students "
                   + "(student_id, student_name, department) "
                   + "VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, department);

            if (ps.executeUpdate() > 0) {
                names.add(name);
                System.out.println("Student added successfully.");
            }
        }
    }
    static void removeName() {
        System.out.print("Enter student name to remove: ");
        String name = sc.nextLine().trim();

        if (names.remove(name)) {
            System.out.println("Name removed from the set.");
        } else {
            System.out.println("Name not found.");
        }
    }
}