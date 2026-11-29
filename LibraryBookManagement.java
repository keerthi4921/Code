import java.sql.*;
import java.util.*;

class Book {
    int id;
    String name;
    String author;
    String category;
    int copies;

    Book(int id, String name, String author,
         String category, int copies) {
        this.id = id;
        this.name = name;
        this.author = author;
        this.category = category;
        this.copies = copies;
    }

    void display() {
        System.out.println(id + " | " + name + " | "
                + author + " | " + category
                + " | Copies: " + copies);
    }
}

public class LibraryBookManagement {

    static ArrayList<Book> books = new ArrayList<>();
    static HashSet<String> authors = new HashSet<>();

    static void refreshCollections(Connection con)
            throws SQLException {

        books.clear();
        authors.clear();

        String sql = "SELECT * FROM books";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Book b = new Book(
                    rs.getInt("book_id"),
                    rs.getString("book_name"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getInt("available_copies")
                );

                books.add(b);
                authors.add(b.author);
            }
        }
    }

    static Book findBook(int id) {
        for (Book b : books) {
            if (b.id == id) {
                return b;
            }
        }
        return null;
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String url = "jdbc:mysql://localhost:3306/library_db";
        String user = "root";
        String password = "YOUR_MYSQL_PASSWORD";

        try (Connection con =
                DriverManager.getConnection(url, user, password)) {

            refreshCollections(con);
            System.out.println("Database connected!");

            while (true) {
                System.out.println("\n===== LIBRARY MANAGEMENT =====");
                System.out.println("1. Display all books");
                System.out.println("2. Display unique authors");
                System.out.println("3. Search book by ID");
                System.out.println("4. Display books by category");
                System.out.println("5. Update available copies");
                System.out.println("6. Delete book");
                System.out.println("7. Add book");
                System.out.println("0. Exit");

                int choice = Integer.parseInt(sc.nextLine());

                if (choice == 0) {
                    break;
                }

                switch (choice) {
                    case 1:
                        for (Book b : books) {
                            b.display();
                        }
                        break;

                    case 2:
                        System.out.println("Unique authors:");
                        for (String author : authors) {
                            System.out.println(author);
                        }
                        break;

                    case 3: {
                        System.out.print("Enter book ID: ");
                        int id = Integer.parseInt(sc.nextLine());
                        Book b = findBook(id);

                        if (b != null) {
                            b.display();
                        } else {
                            System.out.println("Book not found");
                        }
                        break;
                    }

                    case 4: {
                        System.out.print("Enter category: ");
                        String category = sc.nextLine();
                        boolean found = false;

                        for (Book b : books) {
                            if (b.category.equalsIgnoreCase(category)) {
                                b.display();
                                found = true;
                            }
                        }

                        if (!found) {
                            System.out.println("No books found");
                        }
                        break;
                    }

                    case 5: {
                        System.out.print("Enter book ID: ");
                        int id = Integer.parseInt(sc.nextLine());
                        Book b = findBook(id);

                        if (b == null) {
                            System.out.println("Book not found");
                            break;
                        }

                        System.out.print("Enter available copies: ");
                        int copies = Integer.parseInt(sc.nextLine());

                        if (copies < 0) {
                            System.out.println("Invalid copies");
                            break;
                        }

                        String sql = "UPDATE books SET "
                                + "available_copies = ? WHERE book_id = ?";

                        try (PreparedStatement ps =
                                con.prepareStatement(sql)) {
                            ps.setInt(1, copies);
                            ps.setInt(2, id);

                            if (ps.executeUpdate() > 0) {
                                b.copies = copies;
                                System.out.println("Copies updated");
                            }
                        }
                        break;
                    }

                    case 6: {
                        System.out.print("Enter book ID: ");
                        int id = Integer.parseInt(sc.nextLine());
                        Book b = findBook(id);

                        if (b == null) {
                            System.out.println("Book not found");
                            break;
                        }

                        String sql =
                            "DELETE FROM books WHERE book_id = ?";

                        try (PreparedStatement ps =
                                con.prepareStatement(sql)) {
                            ps.setInt(1, id);

                            if (ps.executeUpdate() > 0) {
                                refreshCollections(con);
                                System.out.println("Book deleted");
                            }
                        }
                        break;
                    }

                    case 7: {
                        System.out.print("Enter book ID: ");
                        int id = Integer.parseInt(sc.nextLine());

                        System.out.print("Enter book name: ");
                        String name = sc.nextLine();

                        System.out.print("Enter author: ");
                        String author = sc.nextLine();

                        System.out.print("Enter category: ");
                        String category = sc.nextLine();

                        System.out.print("Enter copies: ");
                        int copies = Integer.parseInt(sc.nextLine());

                        if (copies < 0 || findBook(id) != null) {
                            System.out.println("Invalid copies or duplicate ID");
                            break;
                        }

                        String sql =
                            "INSERT INTO books VALUES (?, ?, ?, ?, ?)";

                        try (PreparedStatement ps =
                                con.prepareStatement(sql)) {
                            ps.setInt(1, id);
                            ps.setString(2, name);
                            ps.setString(3, author);
                            ps.setString(4, category);
                            ps.setInt(5, copies);

                            if (ps.executeUpdate() > 0) {
                                refreshCollections(con);
                                System.out.println("Book added");
                            }
                        }
                        break;
                    }

                    default:
                        System.out.println("Invalid choice");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }

        sc.close();
    }
}