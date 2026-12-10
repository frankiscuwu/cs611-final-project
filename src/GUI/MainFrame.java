package GUI;

import BookingSystem.Movie;
import BookingSystem.Showing;
import BookingSystem.Ticket;
import BookingSystem.customer.Customer;
import TheaterSystem.food.MenuItem;
import TheaterSystem.theater.Theater;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import BookingSystem.BookingSystem;

/**
 * Main window. Layout:
 *   [ search + genre filter ]
 *   [ movie list ] | [ movie details + showings table + "Book..." button ]
 * plus a second tab listing concessions.
 */
public class MainFrame extends JFrame {

    private final BookingSystem system;

    private final JTextField searchField = new JTextField(20); // 20 columns wide
    private final JComboBox<String> genreBox = new JComboBox<>(); // drop down
    private final JList<Movie> movieList = new JList<>(); // the list itself; filled by refreshMovieList()

    private final JLabel detailsLabel = new JLabel("Select a movie");
    private final DefaultTableModel showingModel =
            new DefaultTableModel(new String[]{"Theater", "Type", "Date", "Time", "Food"}, 0) { // default to zero rows when movie not selected
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable showingTable = new JTable(showingModel); // the table itself; filled by showMovie()
    private List<Showing> currentShowings = List.of(); // get the showings for the currently selected movie.

    // constructor
    public MainFrame(BookingSystem system) {
        super("Online Booking System"); // window title
        this.system = system;

        JTabbedPane tabs = new JTabbedPane(); // two tabs: movies and concessions
        tabs.addTab("Movies", buildMoviesTab()); // movies tab, renders movies JPanel
        tabs.addTab("Concessions", buildFoodTab()); // concessions tab, renders concessions JPanel
        add(tabs); // add the tabbed pane to the main frame

        setDefaultCloseOperation(EXIT_ON_CLOSE); // close the window to exit the program
        setSize(1000, 550); // size of window
        setLocationRelativeTo(null); // center on screen
    }

    // ---------------- Movies tab ----------------

    private JPanel buildMoviesTab() {
        // Top: search bar
        genreBox.addItem("All genres");
        system.getGenres().forEach(genreBox::addItem); // add all genres to the drop down 

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        searchBar.add(new JLabel("Search:"));
        searchBar.add(searchField); // to the right of label
        searchBar.add(new JLabel("Genre:"));
        searchBar.add(genreBox); // to the right of label

        searchField.getDocument().addDocumentListener(
            new SimpleDocListener(this::refreshMovieList)
        ); // every keystroke updates the movie list
        genreBox.addActionListener(e -> refreshMovieList()); // when the user picks a genre, Swing runs this lambda, which updates the movie list

        // Left: movie list
        movieList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // only one movie can be selected
        movieList.addListSelectionListener(e -> showMovie(movieList.getSelectedValue()));

        // set the size of the movies list
        JScrollPane listScroll = new JScrollPane(movieList);
        listScroll.setPreferredSize(new Dimension(260, 0)); // width 260, height fills the window

        // Right: details + showings
        showingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // only one showing can be selected
        
        JButton bookButton = new JButton("Book...");
        bookButton.addActionListener(e -> openBooking()); // will go at the bottom of the details panel

        JPanel rightSide = new JPanel(new BorderLayout(5,5)); // a panel with 5px gaps between components
        rightSide.add(detailsLabel, BorderLayout.NORTH); // put the movie details at the top
        rightSide.add(new JScrollPane(showingTable), BorderLayout.CENTER); // put the showings table in the middle, scrollable
        rightSide.add(bookButton, BorderLayout.SOUTH);

        /*
            ---------
            |  title     |
            ----------
            |  showings  |
            |            |
            |            |
            |------------|
            [   Book     ]
        */
        

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScroll, rightSide);
        // -> [ movie list | details + showings ]

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);

        // top: search bar/ genre at the very top
        // split is rest of the window, split into left and right halves

        refreshMovieList(); // fill the movie list with all movies at startup

        return panel; // return the whole movies tab
    }

    // edits JList to show filtered results based on search and drop down. 
    private void refreshMovieList() {
        String query = searchField.getText().trim().toLowerCase();
        String genre = (String) genreBox.getSelectedItem();
        List<Movie> matches = new ArrayList<>();
        for (Movie m : system.getAllMovies()) { // only show movies that have showings
            boolean matchesText = m.getTitle().toLowerCase().contains(query);
            boolean matchesGenre = genre == null || genre.equals("All genres") || m.getGenre().equals(genre);
            if (matchesText && matchesGenre) matches.add(m);
        }
        movieList.setListData(matches.toArray(new Movie[0])); // replaces everything shown in the list
    }

    // populate the details and showings table for the selected movie.
    private void showMovie(Movie m) {
        showingModel.setRowCount(0); // default to empty table if no movie is selected
        // none
        if (m == null) {
            detailsLabel.setText("Select a movie");
            currentShowings = List.of();
            return;
        }
        //set label
        detailsLabel.setText(m.getTitle() + "  —  " + m.getGenre() + ", " + m.getRuntimeMinutes() + " min");

        // fill the showings table with all showings for this movie in a specific city, if not specified, then show all 
        currentShowings = system.getShowings(m);
        for (Showing s : currentShowings) {
            Theater t = s.getTheater();
            // Polymorphism: each Theater subclass answers these in its own way
            showingModel.addRow(new Object[]{t.getName(), t.getTheaterType(), s.getStartTime(), s.getEndTime(),
                    t.getFoodService().describeService()});
        }
    }

    private void openBooking() {
        int row = showingTable.getSelectedRow();
        if (row < 0) { // nothing selected
            JOptionPane.showMessageDialog(this, "Pick a showing first."); // show pop-up dialog box
            return;
        }
        Showing showing = currentShowings.get(row);

        if (showing.getTheater().getReservables().isEmpty()) {
            bookGeneralAdmission(showing);   // outdoor: nothing to pick, book a ticket directly.
        } else {
            new SeatSelectionDialog(this, system, showing).setVisible(true); // open a separate window
        }
    }

    /** Outdoor theaters have no seats or parking to choose, so just book a ticket. */
    private void bookGeneralAdmission(Showing showing) {
        String name = JOptionPane.showInputDialog(this,
                showing + "\n\nOutdoor showing: general admission, no seat selection.\nYour name:");
        if (name == null || name.isBlank()) return;
        try {
            Customer customer = system.findCustomer(name);
            if (customer == null) customer = system.createCustomer(name);
            Ticket ticket = system.book(customer, showing);
            JOptionPane.showMessageDialog(this, "Ticket booked for " + customer.getName()
                    + String.format("!\nTotal: $%.2f", ticket.getPricePaid()));
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Could not book: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- Concessions tab ----------------

    private JPanel buildFoodTab() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Item", "Category", "Price"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (MenuItem item : system.getMenu()) {
            model.addRow(new Object[]{item.getName(), item.getCategory(), String.format("$%.2f", item.getPrice())});
        }
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        return panel;
    }

    /** Small helper so we can react to every keystroke in the search box. */
    private static class SimpleDocListener implements javax.swing.event.DocumentListener {
        private final Runnable onChange;

        
        SimpleDocListener(Runnable onChange) {
            this.onChange = onChange;
        }

        public void insertUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
    }
}
