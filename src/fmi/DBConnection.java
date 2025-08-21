package fmi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.File;

public class DBConnection {
    static Connection conn = null;

    // Method to establish a connection to the H2 database
    static Connection getConnection() {
        try {
            // Load the H2 JDBC driver
            Class.forName("org.h2.Driver");

            // Define the database URL (relative path to the database folder)
            String url = "jdbc:h2:./database/testdb";

            // Connect to the database
            conn = DriverManager.getConnection(url, "sa", "georgi25");
            System.out.println("Connected to database: " + url);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conn;
    }

    // Method to initialize the database (create tables and insert sample data)
    static void initializeDatabase() {
        Connection conn = getConnection();
        try (Statement stmt = conn.createStatement()) {
            // Drop existing tables (if they exist) to avoid conflicts
            stmt.execute("DROP TABLE IF EXISTS Albums;");
            stmt.execute("DROP TABLE IF EXISTS Artists;");
            stmt.execute("DROP TABLE IF EXISTS Genres;");

            // Create Artists Table
            stmt.execute("CREATE TABLE Artists (" +
                         "ArtistID INT PRIMARY KEY AUTO_INCREMENT, " +
                         "Name VARCHAR(100) NOT NULL, " +
                         "Country VARCHAR(50));");

            // Create Genres Table
            stmt.execute("CREATE TABLE Genres (" +
                         "GenreID INT PRIMARY KEY AUTO_INCREMENT, " +
                         "GenreName VARCHAR(50) NOT NULL);");

            // Create Albums Table
            stmt.execute("CREATE TABLE Albums (" +
                         "AlbumID INT PRIMARY KEY AUTO_INCREMENT, " +
                         "Title VARCHAR(100) NOT NULL, " +
                         "ReleaseYear INT, " +
                         "ArtistID INT, " +
                         "GenreID INT, " +
                         "FOREIGN KEY (ArtistID) REFERENCES Artists(ArtistID), " +
                         "FOREIGN KEY (GenreID) REFERENCES Genres(GenreID));");

            // Insert Sample Data into Artists
            stmt.execute("INSERT INTO Artists (Name, Country) VALUES ('Ariana Grande', 'USA');");
            stmt.execute("INSERT INTO Artists (Name, Country) VALUES ('Taylor Swift', 'USA');");
            stmt.execute("INSERT INTO Artists (Name, Country) VALUES ('Avril Lavigne', 'Canada');");
            stmt.execute("INSERT INTO Artists (Name, Country) VALUES ('Kylie Minogue', 'Australia');");

            // Insert Sample Data into Genres
            stmt.execute("INSERT INTO Genres (GenreName) VALUES ('Pop');");
            stmt.execute("INSERT INTO Genres (GenreName) VALUES ('Folk');");
            stmt.execute("INSERT INTO Genres (GenreName) VALUES ('R&B');");
            stmt.execute("INSERT INTO Genres (GenreName) VALUES ('Rock');");
            stmt.execute("INSERT INTO Genres (GenreName) VALUES ('Disco');");

            // Insert Sample Data into Albums
            stmt.execute("INSERT INTO Albums (Title, ReleaseYear, ArtistID, GenreID) VALUES ('Eternal Sunshine', 2024, 1, 1);");
            stmt.execute("INSERT INTO Albums (Title, ReleaseYear, ArtistID, GenreID) VALUES ('Midnights', 2022, 2, 1);");
            stmt.execute("INSERT INTO Albums (Title, ReleaseYear, ArtistID, GenreID) VALUES ('Folklore', 2020, 2, 2);");
            stmt.execute("INSERT INTO Albums (Title, ReleaseYear, ArtistID, GenreID) VALUES ('Thank U, Next', 2019, 1, 3);");
            stmt.execute("INSERT INTO Albums (Title, ReleaseYear, ArtistID, GenreID) VALUES ('The Best Damn Thing', 2007, 3, 4);");
            stmt.execute("INSERT INTO Albums (Title, ReleaseYear, ArtistID, GenreID) VALUES ('Disco', 2020, 4, 5);");

            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method to check if the database file exists
    static boolean databaseFileExists() {
        // Define the path to the database file
        String dbFilePath = "./database/testdb.mv.db";
        File dbFile = new File(dbFilePath);

        // Check if the file exists
        if (dbFile.exists()) {
            System.out.println("Database file exists: " + dbFilePath);
            return true;
        } else {
            System.out.println("Database file does NOT exist: " + dbFilePath);
            return false;
        }
    }
}