import java.sql.*;
import java.util.*;

public class Employee {
    private int employeeId;
    private String employeeName;
    private String department;
    private double salary;

    public Employee(int employeeId, String employeeName,
                    String department, double salary) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.department = department;
        this.salary = salary;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getDepartment() {
        return department;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public void display() {
        System.out.println("ID: " + employeeId);
        System.out.println("Name: " + employeeName);
        System.out.println("Department: " + department);
        System.out.println("Salary: " + salary);
        System.out.println("--------------------");
    }

    static HashMap<Integer, Employee> employees = new HashMap<>();

    static String url =
        "jdbc:mysql://localhost:3306/employee_hashmap_db";
    static String username = "root";
    static String password = "mysql@123";

    static Scanner sc = new Scanner(System.in);

    static int readInt(String message) {
        System.out.print(message);
        return Integer.parseInt(sc.nextLine().trim());
    }

    static double readSalary() {
        System.out.print("Enter salary: ");
        double salary = Double.parseDouble(sc.nextLine().trim());

        if (!Double.isFinite(salary) || salary < 0) {
            throw new IllegalArgumentException("Invalid salary");
        }
        return salary;
    }

    static void loadEmployees(Connection con) throws SQLException {
        HashMap<Integer, Employee> loaded = new HashMap<>();

        String sql = "SELECT * FROM employees";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Employee e = new Employee(
                    rs.getInt("employee_id"),
                    rs.getString("employee_name"),
                    rs.getString("department"),
                    rs.getDouble("salary")
                );

                loaded.put(e.getEmployeeId(), e);
            }
        }

        employees.clear();
        employees.putAll(loaded);
    }

    static void addEmployee(Connection con) throws SQLException {
        int id = readInt("Enter employee ID: ");

        if (employees.containsKey(id)) {
            System.out.println("Employee ID already exists");
            return;
        }

        System.out.print("Enter employee name: ");
        String name = sc.nextLine();

        System.out.print("Enter department: ");
        String department = sc.nextLine();

        double salary = readSalary();

        String sql = "INSERT INTO employees VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, department);
            ps.setDouble(4, salary);

            if (ps.executeUpdate() > 0) {
                employees.put(id,
                    new Employee(id, name, department, salary));
                System.out.println("Employee added");
            }
        }
    }

    static void displayAll() {
        if (employees.isEmpty()) {
            System.out.println("No employees found");
            return;
        }

        for (Map.Entry<Integer, Employee> entry
                : employees.entrySet()) {
            entry.getValue().display();
        }
    }

    static void searchEmployee() {
        int id = readInt("Enter employee ID: ");
        Employee e = employees.get(id);

        if (e == null) {
            System.out.println("Employee not found");
        } else {
            e.display();
        }
    }

    static void checkEmployee() {
        int id = readInt("Enter employee ID: ");

        if (employees.containsKey(id)) {
            System.out.println("Employee ID exists");
        } else {
            System.out.println("Employee ID does not exist");
        }
    }

    static void updateSalary(Connection con) throws SQLException {
        int id = readInt("Enter employee ID: ");
        Employee e = employees.get(id);

        if (e == null) {
            System.out.println("Employee not found");
            return;
        }

        double salary = readSalary();

        String sql =
            "UPDATE employees SET salary = ? WHERE employee_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, salary);
            ps.setInt(2, id);

            if (ps.executeUpdate() > 0) {
                e.setSalary(salary);
                System.out.println("Salary updated");
            }
        }
    }

    static void removeEmployee(Connection con) throws SQLException {
        int id = readInt("Enter employee ID: ");

        if (!employees.containsKey(id)) {
            System.out.println("Employee not found");
            return;
        }

        String sql = "DELETE FROM employees WHERE employee_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            if (ps.executeUpdate() > 0) {
                employees.remove(id);
                System.out.println("Employee removed");
            }
        }
    }

    static void displayDepartment() {
        System.out.print("Enter department: ");
        String department = sc.nextLine();
        boolean found = false;

        for (Map.Entry<Integer, Employee> entry
                : employees.entrySet()) {
            Employee e = entry.getValue();

            if (e.getDepartment().equalsIgnoreCase(department)) {
                e.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No employees in this department");
        }
    }

    public static void main(String[] args) {
        try (Connection con =
                DriverManager.getConnection(url, username, password)) {

            System.out.println("Database connected");
            loadEmployees(con);

            while (true) {
                System.out.println("\n===== EMPLOYEE MANAGEMENT =====");
                System.out.println("1. Add Employee");
                System.out.println("2. Display All Employees");
                System.out.println("3. Search Employee");
                System.out.println("4. Check Employee ID");
                System.out.println("5. Update Salary");
                System.out.println("6. Remove Employee");
                System.out.println("7. Display by Department");
                System.out.println("8. Exit");

                try {
                    int choice = readInt("Enter choice: ");

                    switch (choice) {
                        case 1: addEmployee(con); break;
                        case 2: displayAll(); break;
                        case 3: searchEmployee(); break;
                        case 4: checkEmployee(); break;
                        case 5: updateSalary(con); break;
                        case 6: removeEmployee(con); break;
                        case 7: displayDepartment(); break;
                        case 8:
                            System.out.println("Program ended");
                            return;
                        default:
                            System.out.println("Invalid choice");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid input");
                } catch (SQLException e) {
                    System.out.println("SQL error: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.out.println("Connection error: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}