package fmi;

public class MainClass {
    public static void main(String[] args) throws Exception {
        // Initialize the database (only once)
        DBConnection.initializeDatabase();

        // Check if the database file exists
        DBConnection.databaseFileExists();

        // Start your application
        MyFrame frame = new MyFrame();
    }
}