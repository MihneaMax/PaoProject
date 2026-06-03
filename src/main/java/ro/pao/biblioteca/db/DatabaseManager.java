package ro.pao.biblioteca.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {
    private static final String URL = "jdbc:h2:file:./data/biblioteca;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASS = "";

    private static DatabaseManager instance;

    private DatabaseManager() {
        initSchema();
        seedIfEmpty();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private void initSchema() {
        String[] ddl = {
                """
                CREATE TABLE IF NOT EXISTS categories (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL UNIQUE,
                    description VARCHAR(255)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS publishers (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(120) NOT NULL,
                    country VARCHAR(80)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS authors (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(120) NOT NULL,
                    email VARCHAR(120),
                    nationality VARCHAR(80),
                    birth_year INT
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS members (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(120) NOT NULL,
                    email VARCHAR(120) NOT NULL UNIQUE,
                    member_type VARCHAR(20) NOT NULL,
                    max_loans INT NOT NULL,
                    department VARCHAR(80)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS books (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    title VARCHAR(200) NOT NULL,
                    author_id INT NOT NULL,
                    category_id INT NOT NULL,
                    publisher_id INT NOT NULL,
                    publication_year INT,
                    format VARCHAR(20) NOT NULL,
                    available BOOLEAN DEFAULT TRUE,
                    isbn VARCHAR(20),
                    pages INT,
                    shelf_location VARCHAR(40),
                    file_format VARCHAR(20),
                    file_size_mb DOUBLE,
                    drm_protected BOOLEAN,
                    FOREIGN KEY (author_id) REFERENCES authors(id),
                    FOREIGN KEY (category_id) REFERENCES categories(id),
                    FOREIGN KEY (publisher_id) REFERENCES publishers(id)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS loans (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    member_id INT NOT NULL,
                    book_id INT NOT NULL,
                    loan_date DATE NOT NULL,
                    due_date DATE NOT NULL,
                    return_date DATE,
                    status VARCHAR(20) NOT NULL,
                    FOREIGN KEY (member_id) REFERENCES members(id),
                    FOREIGN KEY (book_id) REFERENCES books(id)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS reviews (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    book_id INT NOT NULL,
                    member_id INT NOT NULL,
                    rating INT NOT NULL,
                    comment VARCHAR(500),
                    review_date DATE NOT NULL,
                    FOREIGN KEY (book_id) REFERENCES books(id),
                    FOREIGN KEY (member_id) REFERENCES members(id)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS fines (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    loan_id INT NOT NULL,
                    member_id INT NOT NULL,
                    overdue_days INT NOT NULL,
                    paid BOOLEAN DEFAULT FALSE,
                    issued_date DATE NOT NULL,
                    FOREIGN KEY (loan_id) REFERENCES loans(id),
                    FOREIGN KEY (member_id) REFERENCES members(id)
                )
                """
        };

        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            for (String sql : ddl) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Nu s-a putut initializa schema BD: " + e.getMessage(), e);
        }
    }

    private void seedIfEmpty() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            var rs = st.executeQuery("SELECT COUNT(*) AS c FROM categories");
            rs.next();
            if (rs.getInt("c") > 0) {
                return;
            }

            st.execute("""
                INSERT INTO categories(name, description) VALUES
                ('Fictiune', 'Romane si povestiri'),
                ('Stiinta', 'Carti stiintifice'),
                ('Istorie', 'Lucrari istorice')
                """);
            st.execute("""
                INSERT INTO publishers(name, country) VALUES
                ('Humanitas', 'Romania'),
                ('Polirom', 'Romania')
                """);
            st.execute("""
                INSERT INTO authors(name, email, nationality, birth_year) VALUES
                ('Mircea Eliade', 'elade@ex.com', 'Romana', 1907),
                ('George Orwell', 'orwell@ex.com', 'Britanica', 1903)
                """);
            st.execute("""
                INSERT INTO members(name, email, member_type, max_loans, department) VALUES
                ('Ana Popescu', 'ana@mail.com', 'STANDARD', 3, NULL),
                ('Ion Librar', 'ion@biblio.ro', 'LIBRARIAN', 20, 'Circulatie')
                """);
            st.execute("""
                INSERT INTO books(title, author_id, category_id, publisher_id, publication_year, format,
                    available, isbn, pages, shelf_location, file_format, file_size_mb, drm_protected) VALUES
                ('Maitreyi', 1, 1, 1, 1933, 'PHYSICAL', TRUE, '978-973-50-0001', 250, 'A1-03', NULL, NULL, NULL),
                ('1984', 2, 1, 2, 1949, 'EBOOK', TRUE, NULL, NULL, NULL, 'EPUB', 1.2, FALSE)
                """);
        } catch (SQLException e) {
            throw new IllegalStateException("Nu s-au putut insera date demo: " + e.getMessage(), e);
        }
    }
}
