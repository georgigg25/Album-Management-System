package fmi;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;

public class MyFrame extends JFrame {
    Connection conn = null;
    PreparedStatement state = null;
    ResultSet result = null;

    // Tabs
    JTabbedPane tabbedPane = new JTabbedPane();

    // Albums Tab
    JPanel albumsPanel = new JPanel(new GridLayout(3, 1));
    JTable albumsTable = new JTable();
    JScrollPane albumsScroll = new JScrollPane(albumsTable);
    JTextField albumTitleTF = new JTextField();
    JTextField albumReleaseYearTF = new JTextField();
    JTextField albumArtistTF = new JTextField();
    JTextField albumGenreTF = new JTextField();
    JButton addAlbumBt = new JButton("Add Album");
    JButton updateAlbumBt = new JButton("Update Album");
    JButton deleteAlbumBt = new JButton("Delete Album");

    // Artists Tab
    JPanel artistsPanel = new JPanel(new GridLayout(3, 1));
    JTable artistsTable = new JTable();
    JScrollPane artistsScroll = new JScrollPane(artistsTable);
    JTextField artistNameTF = new JTextField();
    JTextField artistCountryTF = new JTextField();
    JButton addArtistBt = new JButton("Add Artist");
    JButton updateArtistBt = new JButton("Update Artist");
    JButton deleteArtistBt = new JButton("Delete Artist");

    // Searching Tab
    JPanel searchPanel = new JPanel(new GridLayout(3, 1));
    JTable searchTable = new JTable();
    JScrollPane searchScroll = new JScrollPane(searchTable);
    JTextField searchTF = new JTextField();
    JButton searchBt = new JButton("Search");

    public MyFrame() {
        this.setSize(800, 600);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setTitle("Album Management System");

        // Albums Tab
        setupAlbumsTab();
        tabbedPane.addTab("Albums", albumsPanel);

        // Artists Tab
        setupArtistsTab();
        tabbedPane.addTab("Artists", artistsPanel);

        // Searching Tab
        setupSearchTab();
        tabbedPane.addTab("Searching", searchPanel);

        this.add(tabbedPane);
        this.setVisible(true);

        // Refresh tables on startup
        refreshAlbumsTable();
        refreshArtistsTable();
    }

    // Setup Albums Tab
    private void setupAlbumsTab() {
        // Input fields
        JPanel albumsInputPanel = new JPanel(new GridLayout(4, 2));
        albumsInputPanel.add(new JLabel("Title:"));
        albumsInputPanel.add(albumTitleTF);
        albumsInputPanel.add(new JLabel("Release Year:"));
        albumsInputPanel.add(albumReleaseYearTF);
        albumsInputPanel.add(new JLabel("Artist:"));
        albumsInputPanel.add(albumArtistTF);
        albumsInputPanel.add(new JLabel("Genre:"));
        albumsInputPanel.add(albumGenreTF);

        // Buttons
        JPanel albumsButtonPanel = new JPanel();
        albumsButtonPanel.add(addAlbumBt);
        albumsButtonPanel.add(updateAlbumBt);
        albumsButtonPanel.add(deleteAlbumBt);

        // Add components to Albums Tab
        albumsPanel.add(albumsInputPanel);
        albumsPanel.add(albumsButtonPanel);
        albumsPanel.add(albumsScroll);

        // Add action listeners
        addAlbumBt.addActionListener(new AddAlbumAction());
        updateAlbumBt.addActionListener(new EditAlbumAction());
        deleteAlbumBt.addActionListener(new DeleteAlbumAction());
    }

    // Setup Artists Tab
    private void setupArtistsTab() {
        // Input fields
        JPanel artistsInputPanel = new JPanel(new GridLayout(2, 2));
        artistsInputPanel.add(new JLabel("Name:"));
        artistsInputPanel.add(artistNameTF);
        artistsInputPanel.add(new JLabel("Country:"));
        artistsInputPanel.add(artistCountryTF);

        // Buttons
        JPanel artistsButtonPanel = new JPanel();
        artistsButtonPanel.add(addArtistBt);
        artistsButtonPanel.add(updateArtistBt);
        artistsButtonPanel.add(deleteArtistBt);

        // Add components to Artists Tab
        artistsPanel.add(artistsInputPanel);
        artistsPanel.add(artistsButtonPanel);
        artistsPanel.add(artistsScroll);

        // Add action listeners
        addArtistBt.addActionListener(new AddArtistAction());
        updateArtistBt.addActionListener(new EditArtistAction());
        deleteArtistBt.addActionListener(new DeleteArtistAction());
    }

    // Setup Searching Tab
    private void setupSearchTab() {
        // Search field and button
        JPanel searchInputPanel = new JPanel(new GridLayout(1, 2));
        searchInputPanel.add(searchTF);
        searchInputPanel.add(searchBt);

        // Add components to Searching Tab
        searchPanel.add(searchInputPanel);
        searchPanel.add(searchScroll);

        // Add action listener
        searchBt.addActionListener(new SearchAction());
    }

    // Refresh Albums Table
   public void refreshAlbumsTable() {
        conn = DBConnection.getConnection();
        try {
            state = conn.prepareStatement("SELECT Albums.AlbumID, Albums.Title, Artists.Name, Genres.GenreName, Albums.ReleaseYear " +
                                         "FROM Albums " +
                                         "JOIN Artists ON Albums.ArtistID = Artists.ArtistID " +
                                         "JOIN Genres ON Albums.GenreID = Genres.GenreID");
            result = state.executeQuery();
            albumsTable.setModel(new MyModel(result));
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching albums: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Refresh Artists Table
    public void refreshArtistsTable() {
        conn = DBConnection.getConnection();
        try {
            state = conn.prepareStatement("SELECT ArtistID, Name, Country FROM Artists");
            result = state.executeQuery();
            artistsTable.setModel(new MyModel(result));
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching artists: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Action listener for adding an album
    class AddAlbumAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            conn = DBConnection.getConnection();
            String title = albumTitleTF.getText();
            int releaseYear = Integer.parseInt(albumReleaseYearTF.getText());
            String artistName = albumArtistTF.getText();
            String genreName = albumGenreTF.getText();

            try {
                // Insert Artist if not exists
                String artistSQL = "INSERT INTO Artists (Name) SELECT ? WHERE NOT EXISTS (SELECT 1 FROM Artists WHERE Name = ?)";
                state = conn.prepareStatement(artistSQL);
                state.setString(1, artistName);
                state.setString(2, artistName);
                state.executeUpdate();

                // Insert Genre if not exists
                String genreSQL = "INSERT INTO Genres (GenreName) SELECT ? WHERE NOT EXISTS (SELECT 1 FROM Genres WHERE GenreName = ?)";
                state = conn.prepareStatement(genreSQL);
                state.setString(1, genreName);
                state.setString(2, genreName);
                state.executeUpdate();

                // Get ArtistID and GenreID
                ResultSet artistResult = conn.createStatement().executeQuery("SELECT ArtistID FROM Artists WHERE Name = '" + artistName + "'");
                artistResult.next();
                int artistID = artistResult.getInt("ArtistID");

                ResultSet genreResult = conn.createStatement().executeQuery("SELECT GenreID FROM Genres WHERE GenreName = '" + genreName + "'");
                genreResult.next();
                int genreID = genreResult.getInt("GenreID");

                // Insert Album
                String albumSQL = "INSERT INTO Albums (Title, ReleaseYear, ArtistID, GenreID) VALUES (?, ?, ?, ?)";
                state = conn.prepareStatement(albumSQL);
                state.setString(1, title);
                state.setInt(2, releaseYear);
                state.setInt(3, artistID);
                state.setInt(4, genreID);
                state.executeUpdate();

                // Refresh table
                refreshAlbumsTable();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error adding album: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Action listener for editing an album
    class EditAlbumAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = albumsTable.getSelectedRow();
            if (selectedRow >= 0) {
                // Get the AlbumID from the selected row (first column)
                Object albumIDObj = albumsTable.getValueAt(selectedRow, 0);

                // Check if the value is not null and can be cast to Integer
                if (albumIDObj != null && albumIDObj instanceof Integer) {
                    int albumID = (Integer) albumIDObj; // Cast to Integer
                    String title = albumTitleTF.getText();
                    String releaseYearText = albumReleaseYearTF.getText();
                    String artistName = albumArtistTF.getText();
                    String genreName = albumGenreTF.getText();

                    // Validate release year
                    if (releaseYearText.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Release Year cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    int releaseYear;
                    try {
                        releaseYear = Integer.parseInt(releaseYearText);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(null, "Release Year must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    conn = DBConnection.getConnection();
                    try {
                        // Check if Artist exists
                        String artistCheckSQL = "SELECT ArtistID FROM Artists WHERE Name = ?";
                        PreparedStatement artistCheckStmt = conn.prepareStatement(artistCheckSQL);
                        artistCheckStmt.setString(1, artistName);
                        ResultSet artistResult = artistCheckStmt.executeQuery();
                        if (!artistResult.next()) {
                            JOptionPane.showMessageDialog(null, "Artist does not exist.", "Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        // Check if Genre exists
                        String genreCheckSQL = "SELECT GenreID FROM Genres WHERE GenreName = ?";
                        PreparedStatement genreCheckStmt = conn.prepareStatement(genreCheckSQL);
                        genreCheckStmt.setString(1, genreName);
                        ResultSet genreResult = genreCheckStmt.executeQuery();
                        if (!genreResult.next()) {
                            JOptionPane.showMessageDialog(null, "Genre does not exist.", "Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        // Update Album
                        String sql = "UPDATE Albums SET Title = ?, ReleaseYear = ?, ArtistID = (SELECT ArtistID FROM Artists WHERE Name = ?), GenreID = (SELECT GenreID FROM Genres WHERE GenreName = ?) WHERE AlbumID = ?";
                        state = conn.prepareStatement(sql);
                        state.setString(1, title);
                        state.setInt(2, releaseYear);
                        state.setString(3, artistName);
                        state.setString(4, genreName);
                        state.setInt(5, albumID);
                        state.executeUpdate();

                        // Refresh table
                        refreshAlbumsTable();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(null, "Error editing album: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid AlbumID. Please select a valid album to edit.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(null, "Please select an album to edit.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Action listener for deleting an album
    class DeleteAlbumAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = albumsTable.getSelectedRow();
            if (selectedRow >= 0) {
                // Get the AlbumID from the selected row (first column)
                Object albumIDObj = albumsTable.getValueAt(selectedRow, 0);

                // Check if the value is not null and can be cast to Integer
                if (albumIDObj != null && albumIDObj instanceof Integer) {
                    int albumID = (Integer) albumIDObj; // Cast to Integer
                    conn = DBConnection.getConnection();
                    try {
                        String sql = "DELETE FROM Albums WHERE AlbumID = ?";
                        state = conn.prepareStatement(sql);
                        state.setInt(1, albumID);
                        state.executeUpdate();
                        refreshAlbumsTable(); // Refresh the table after deletion
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(null, "Error deleting album: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid AlbumID. Please select a valid album to delete.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(null, "Please select an album to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Action listener for adding an artist
    class AddArtistAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            conn = DBConnection.getConnection();
            String name = artistNameTF.getText();
            String country = artistCountryTF.getText();

            try {
                String sql = "INSERT INTO Artists (Name, Country) VALUES (?, ?)";
                state = conn.prepareStatement(sql);
                state.setString(1, name);
                state.setString(2, country);
                state.executeUpdate();

                // Refresh table
                refreshArtistsTable();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error adding artist: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Action listener for editing an artist
    class EditArtistAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = artistsTable.getSelectedRow();
            if (selectedRow >= 0) {
                // Get the ArtistID from the selected row (first column)
                Object artistIDObj = artistsTable.getValueAt(selectedRow, 0);

                // Check if the value is not null and can be cast to Integer
                if (artistIDObj != null && artistIDObj instanceof Integer) {
                    int artistID = (Integer) artistIDObj; // Cast to Integer
                    String name = artistNameTF.getText();
                    String country = artistCountryTF.getText();

                    conn = DBConnection.getConnection();
                    try {
                        // Update Artist
                        String sql = "UPDATE Artists SET Name = ?, Country = ? WHERE ArtistID = ?";
                        state = conn.prepareStatement(sql);
                        state.setString(1, name);
                        state.setString(2, country);
                        state.setInt(3, artistID);
                        state.executeUpdate();

                        // Refresh table
                        refreshArtistsTable();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(null, "Error editing artist: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid ArtistID. Please select a valid artist to edit.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(null, "Please select an artist to edit.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Action listener for deleting an artist
    class DeleteArtistAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = artistsTable.getSelectedRow();
            if (selectedRow >= 0) {
                // Get the ArtistID from the selected row (first column)
                Object artistIDObj = artistsTable.getValueAt(selectedRow, 0);

                // Check if the value is not null and can be cast to Integer
                if (artistIDObj != null && artistIDObj instanceof Integer) {
                    int artistID = (Integer) artistIDObj; // Cast to Integer
                    conn = DBConnection.getConnection();
                    try {
                        String sql = "DELETE FROM Artists WHERE ArtistID = ?";
                        state = conn.prepareStatement(sql);
                        state.setInt(1, artistID);
                        state.executeUpdate();
                        refreshArtistsTable(); // Refresh the table after deletion
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(null, "Error deleting artist: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid ArtistID. Please select a valid artist to delete.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(null, "Please select an artist to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Action listener for searching albums
    class SearchAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String searchTerm = searchTF.getText().trim(); // Get the search term from the text field

            if (searchTerm.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please enter a search term.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            conn = DBConnection.getConnection();
            try {
                String sql = "SELECT Albums.AlbumID, Albums.Title, Artists.Name, Genres.GenreName, Albums.ReleaseYear " +
                             "FROM Albums " +
                             "JOIN Artists ON Albums.ArtistID = Artists.ArtistID " +
                             "JOIN Genres ON Albums.GenreID = Genres.GenreID " +
                             "WHERE LOWER(Albums.Title) LIKE LOWER(?) OR LOWER(Artists.Name) LIKE LOWER(?) OR LOWER(Genres.GenreName) LIKE LOWER(?) OR CAST(Albums.ReleaseYear AS VARCHAR) LIKE ?";
                state = conn.prepareStatement(sql);
                state.setString(1, "%" + searchTerm.toLowerCase() + "%");
                state.setString(2, "%" + searchTerm.toLowerCase() + "%");
                state.setString(3, "%" + searchTerm.toLowerCase() + "%");
                state.setString(4, "%" + searchTerm + "%");

                result = state.executeQuery();
                searchTable.setModel(new MyModel(result)); // Display search results in the JTable
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error searching albums: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "An unexpected error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}