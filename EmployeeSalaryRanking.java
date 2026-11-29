import java.sql.*;
import java.util.*;

public class EmployeeSalaryRanking {

    static TreeMap<Integer, Double> salaries = new TreeMap<>();

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String url = "jdbc:mysql://localhost:3306/company";
        String user = "root";
        String password = "mysql@123";

        try (Connection con =
                DriverManager.getConnection(url, user, password)) {

            System.out.println("Database connected!");

        
            String sql = "SELECT employee_id, salary FROM employees";

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("employee_id");
                    double salary = rs.getDouble("salary");

                    salaries.put(id, salary);
                }
            }


            System.out.println("\nAll Employee Salaries:");

            for (Map.Entry<Integer, Double> entry
                    : salaries.entrySet()) {

                System.out.println(
                    "ID: " + entry.getKey()
                    + " Salary: " + entry.getValue()
                );
            }

            System.out.print("\nEnter employee ID to search: ");
            int searchId = sc.nextInt();

            if (salaries.containsKey(searchId)) {
                System.out.println(
                    "Salary: " + salaries.get(searchId)
                );
            } else {
                System.out.println("Employee not found");
            }

        
            if (!salaries.isEmpty()) {

                double highest =
                    Collections.max(salaries.values());

                double lowest =
                    Collections.min(salaries.values());

                double total = 0;

                for (double salary : salaries.values()) {
                    total += salary;
                }

                double average = total / salaries.size();

                System.out.println("\nHighest Salary: " + highest);
                System.out.println("Lowest Salary: " + lowest);
                System.out.println("Average Salary: " + average);
            }

    
            System.out.println("\nEmployees earning above 50000:");

            for (Map.Entry<Integer, Double> entry
                    : salaries.entrySet()) {

                if (entry.getValue() > 50000) {
                    System.out.println(
                        "ID: " + entry.getKey()
                        + " Salary: " + entry.getValue()
                    );
                }
            }

    
            System.out.print("\nEnter employee ID to update: ");
            int updateId = sc.nextInt();

            if (salaries.containsKey(updateId)) {

                System.out.print("Enter new salary: ");
                double newSalary = sc.nextDouble();

                if (newSalary < 0) {
                    System.out.println("Invalid salary");
                } else {
                    String update =
                        "UPDATE employees SET salary = ? "
                        + "WHERE employee_id = ?";

                    try (PreparedStatement ps =
                            con.prepareStatement(update)) {

                        ps.setDouble(1, newSalary);
                        ps.setInt(2, updateId);

                        int rows = ps.executeUpdate();

                        if (rows > 0) {
                            salaries.put(updateId, newSalary);
                            System.out.println("Salary updated!");
                        } else {
                            System.out.println("No record updated");
                        }
                    }
                }
            } else {
                System.out.println("Employee not found");
            }

        
            System.out.println("\nFinal Employee Salary Records:");

            for (Map.Entry<Integer, Double> entry
                    : salaries.entrySet()) {

                System.out.println(
                    "ID: " + entry.getKey()
                    + " Salary: " + entry.getValue()
                );
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        sc.close();
    }
}