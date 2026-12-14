package GUI;

import BookingSystem.BookingListener;
import BookingSystem.Movie;
import BookingSystem.Showing;
import BookingSystem.Ticket;
import BookingSystem.customer.Customer;
import TheaterSystem.food.MenuItem;
import TheaterSystem.theater.Theater;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import BookingSystem.BookingSystem;

/**
 * Main window. Layout:
 *   [ title + genre + release date filters ]
 *   [ city + night filters ]
 *   [ movie list ] | [ movie details + city search + showings table + "Book..." button ]
 * plus a tab showing the user's bookings and a tab listing concessions.
 * Nothing can be used until someone signs in through SignInDialog.
 */
public class MainFrame extends JFrame {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US);
    private static final DateTimeFormatter NIGHT_FORMAT = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US);
    private static final DateTimeFormatter RELEASE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private final BookingSystem system;

    private final JTextField searchField = new JTextField(20); // 20 columns wide
    private final JComboBox<String> genreBox = new JComboBox<>(); // drop down
    private final JTextField releaseField = new JTextField(8); // release date, e.g. "2019" or "2019-04-26"
    private final JList<Movie> movieList = new JList<>(); // the list itself; filled by refreshMovieList()

    private static final String ALL_CITIES = "All cities";
    private static final String ANY_NIGHT = "Any night";
    private final JComboBox<String> cityBox = new JComboBox<>(); // narrows movies and showings to one city
    private final JComboBox<String> nightBox = new JComboBox<>(); // narrows movies and showings to one night
    private List<LocalDate> nights = Collections.emptyList(); // nightBox item i + 1 is nights.get(i); item 0 is "Any night"

    private final JLabel detailsLabel = new JLabel("Select a movie");
    private final DefaultTableModel showingModel =
            new DefaultTableModel(new String[]{"Theater", "City", "Type", "Date", "Time", "Double Feature", "Food"}, 0) { // default to zero rows when movie not selected
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable showingTable = new JTable(showingModel); // the table itself; filled by showMovie()
    private List<Showing> currentShowings = Collections.emptyList(); // get the showings for the currently selected movie.

    private Customer customer; // who is signed in to this window
    private final JLabel accountLabel = new JLabel();
    private final MyBookingsPanel bookingsPanel;
    // keeps the account bar's membership up to date, e.g. after an upgrade
    private final BookingListener membershipWatcher = new BookingListener() {
        @Override
        public void membershipChanged(Customer c) {
            if (c == customer) updateAccountLabel();
        }
    };

    // constructor
    public MainFrame(BookingSystem system) {
        super("Online Booking System"); // window title
        this.system = system;

        bookingsPanel = new MyBookingsPanel(system);
        JTabbedPane tabs = new JTabbedPane(); // at the top
        tabs.addTab("Movies", buildMoviesTab()); // movies tab, renders movies JPanel
        tabs.addTab("My Bookings", bookingsPanel); // the signed-in customer's current tickets & food
        tabs.addTab("Concessions", buildFoodTab()); 
        add(buildAccountBar(), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER); // add the tabbed pane to the main frame
        system.addListener(membershipWatcher);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE); // the program exits once every window is closed
        setSize(1000, 550); // size of window
        setLocationRelativeTo(null); // center on screen
    }

    // Sign in 
    
    public void showAndSignIn() {
        setVisible(true);
        SwingUtilities.invokeLater(this::promptSignIn);
    }

    // signed in as (name) (membership) | (Signout)
    private JPanel buildAccountBar() {
        JButton signOut = new JButton("Sign Out");
        signOut.addActionListener(e -> signOut());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bar.add(accountLabel);
        bar.add(signOut);
        return bar;
    }

    private void promptSignIn() {
        SignInDialog dialog = new SignInDialog(this, system);
        dialog.setVisible(true); // modal: waits here until the dialog closes
        Customer c = dialog.getResult();
        if (c == null) {
            dispose(); // closed without signing in
        } else {
            signIn(c);
        }
    }

    private void signIn(Customer c) {
        customer = c;
        bookingsPanel.setCustomer(c);
        updateAccountLabel();
    }

    private void signOut() {
        customer = null;
        bookingsPanel.setCustomer(null);
        updateAccountLabel();
        promptSignIn();
    }

    private void updateAccountLabel() {
        accountLabel.setText(customer == null ? "Not signed in"
                : "Signed in as " + customer.getName() + " (" + customer.getMembership().getName() + ")");
    }

    
    @Override
    public void dispose() {
        system.removeListener(membershipWatcher);
        bookingsPanel.stopListening();
        super.dispose();
    }

    // ---------------- Movies tab ----------------

    private JPanel buildMoviesTab() {
        // Top: search bar
        genreBox.addItem("All genres");
        system.getGenres().forEach(genreBox::addItem); // add all genres to the drop down 

        cityBox.addItem(ALL_CITIES);
        system.getCities().forEach(cityBox::addItem);
        nightBox.addItem(ANY_NIGHT);
        nights = system.getUpcomingNights();
        for (LocalDate night : nights) nightBox.addItem(night.format(NIGHT_FORMAT));

        // row 1: what movie; row 2: where and when
        JPanel movieFilters = new JPanel(new FlowLayout(FlowLayout.CENTER));
        movieFilters.add(new JLabel("Search:"));
        movieFilters.add(searchField); // to the right of label
        movieFilters.add(new JLabel("Genre:"));
        movieFilters.add(genreBox); // to the right of label
        movieFilters.add(new JLabel("Released:"));
        movieFilters.add(releaseField);

        JPanel placeFilters = new JPanel(new FlowLayout(FlowLayout.CENTER));
        placeFilters.add(new JLabel("City:"));
        placeFilters.add(cityBox);
        placeFilters.add(new JLabel("Night:"));
        placeFilters.add(nightBox);

        JPanel searchBar = new JPanel(new GridLayout(2, 1));
        searchBar.add(movieFilters);
        searchBar.add(placeFilters);
        releaseField.setToolTipText("Year, year-month or full date, e.g. 2019, 2019-04 or 2019-04-26");
        releaseField.putClientProperty("JTextField.placeholderText", "yyyy-mm-dd");

        searchField.getDocument().addDocumentListener(
            new SimpleDocListener(this::refreshMovieList)
        ); // every keystroke updates the movie list
        genreBox.addActionListener(e -> refreshMovieList()); // when the user picks a genre, Swing runs this lambda, which updates the movie list
        releaseField.getDocument().addDocumentListener(
            new SimpleDocListener(this::refreshMovieList)
        ); // filters by release date as the user types
        cityBox.addActionListener(e -> refreshMovieList()); // only movies playing in that city
        nightBox.addActionListener(e -> refreshMovieList()); // only movies playing that night

        // Left: movie list
        movieList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // only one movie can be selected
        movieList.addListSelectionListener(e -> showMovie(movieList.getSelectedValue()));

        // set the size of the movies list
        JScrollPane listScroll = new JScrollPane(movieList);
        listScroll.setPreferredSize(new Dimension(260, 0)); // width 260, height fills the window

        // Right: details + showings
        showingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // only one showing can be selected
        showingTable.setRowSorter(buildShowingSorter()); // click a column label to sort by it
        
        JButton bookButton = new JButton("Book Showing...");
        Theme.primary(bookButton); // make this button scarlet button.
        bookButton.addActionListener(e -> openBooking()); // will go at the bottom of the details panel

        JPanel rightSide = new JPanel(new BorderLayout(5,5)); // a panel with 5px gaps between components

        // right side has three parts: top = movie details, middle = showings table, bottom = book button
        detailsLabel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        rightSide.add(detailsLabel, BorderLayout.NORTH); // put the movie details at the top
        rightSide.add(new JScrollPane(showingTable), BorderLayout.CENTER); // put the showings table in the middle, scrollable
        JPanel bookRow = new JPanel(new FlowLayout(FlowLayout.CENTER)); // keeps the button its natural width
        bookRow.add(bookButton);
        rightSide.add(bookRow, BorderLayout.SOUTH);

        /*
            ---------
            |   title    |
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

    // the city picked in the City box, or null for all cities
    private String selectedCity() {
        String city = (String) cityBox.getSelectedItem();
        return city == null || city.equals(ALL_CITIES) ? null : city;
    }

    // the night picked in the Night box, or null for any night
    private LocalDate selectedNight() {
        int i = nightBox.getSelectedIndex();
        return i <= 0 ? null : nights.get(i - 1);
    }

    // edits JList to show the movies matching every filter; the search itself is done by BookingSystem
    private void refreshMovieList() {
        String genre = (String) genreBox.getSelectedItem();
        if ("All genres".equals(genre)) genre = null;
        List<Movie> matches = system.search(searchField.getText(), genre, releaseField.getText());
        // keep only movies with a showing in the chosen city and night (any, if not chosen)
        matches.retainAll(system.getMoviesPlaying(selectedCity(), selectedNight()));

        Movie selected = movieList.getSelectedValue();
        movieList.setListData(matches.toArray(new Movie[0])); // replaces everything shown in the list
        if (selected != null && matches.contains(selected)) {
            movieList.setSelectedValue(selected, true); // keep the same movie open if it still matches
        }
        showMovie(movieList.getSelectedValue()); // city/night may have changed its showings
    }

    // populate the details and showings table for the selected movie.
    private void showMovie(Movie m) {
        showingModel.setRowCount(0); // default to empty table if no movie is selected
        // none
        if (m == null) {
            detailsLabel.setText("Select a movie");
            currentShowings = Collections.emptyList();
            return;
        }
        //set label
        String release = m.getReleaseDate() == null ? "" : ", released " + m.getReleaseDate().format(RELEASE_FORMAT);
        detailsLabel.setText(m.getTitle() + "  —  " + m.getGenre() + ", " + m.getRuntimeMinutes() + " min" + release);

        // fill the showings table with this movie's showings in the chosen city and night
        // must line up with the table model's rows, since openBooking() looks up by row
        currentShowings = system.getShowings(m, selectedCity(), selectedNight());
        for (Showing s : currentShowings) {
            Theater t = s.getTheater();
            // double features run both movies in order, so list them to explain the longer time
            String doubleFeature = s.getMovies().size() < 2 ? ""
                    : s.getMovies().stream().map(Movie::getTitle).collect(Collectors.joining(" + "));
            // Polymorphism: each Theater subclass answers these in its own way
            showingModel.addRow(new Object[]{t.getName(), t.getCity(), t.getTheaterType(),
                    formatDate(s), formatTime(s),
                    doubleFeature,
                    t.getFoodService().describeService()});
        }
    }

    // ex Fri, Dec 18, 2026
    public static String formatDate(Showing s) {
        return s.getStartTime().format(DATE_FORMAT);
    }

    // ex: 8:45 PM - 11:15 PM
    public static String formatTime(Showing s) {
        return s.getStartTime().format(TIME_FORMAT) + " - " + s.getEndTime().format(TIME_FORMAT);
    }

    // clicking on a column header sorts by that column
    private TableRowSorter<DefaultTableModel> buildShowingSorter() {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(showingModel);
        // the cells are text, so turn them back into dates/times to sort by real order
        
        // Fri, Dec 18, 2026 -> LocalDate for comparison
        Comparator<String> byDate = new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                LocalDate dateA = LocalDate.parse(a, DATE_FORMAT);
                LocalDate dateB = LocalDate.parse(b, DATE_FORMAT);
                return dateA.compareTo(dateB);
            }
        };

        Comparator<String> byStartTime = new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                LocalTime startA = LocalTime.parse(a.split(" - ")[0], TIME_FORMAT);
                LocalTime startB = LocalTime.parse(b.split(" - ")[0], TIME_FORMAT);
                return startA.compareTo(startB);
            }
        };
        // blank cells go last (false sorts before true)
        Comparator<String> doubleFeaturesFirst = new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Boolean.compare(a.isEmpty(), b.isEmpty());
            }
        };
        sorter.setComparator(showingModel.findColumn("Date"), byDate);
        sorter.setComparator(showingModel.findColumn("Time"), byStartTime);
        sorter.setComparator(showingModel.findColumn("Double Feature"), doubleFeaturesFirst);
        sorter.setMaxSortKeys(1); // only the last clicked column counts, so ties fall back to date order
        return sorter;
    }

    private void openBooking() {
        int row = showingTable.getSelectedRow();
        if (row < 0) { // nothing selected
            JOptionPane.showMessageDialog(this, "Pick a showing first."); // show pop-up dialog box
            return;
        }
        Showing showing = currentShowings.get(showingTable.convertRowIndexToModel(row)); // sorting changes the row order on screen

        if (showing.getTheater().getReservables().isEmpty()) {
            bookGeneralAdmission(showing);   // outdoor: nothing to pick, book a ticket directly.
        } else {
            new SeatSelectionDialog(this, system, showing, customer).setVisible(true); // open a separate window
        }
    }

    // since outdoor showings have no seats, just confirm and the ticket goes under GA
    private void bookGeneralAdmission(Showing showing) {
        int choice = JOptionPane.showConfirmDialog(this,
                showing + "\n\nOutdoor showing: general admission, no seat selection.\nBook a ticket for "
                        + customer.getName() + String.format(" ($%.2f)?", system.quoteGeneralAdmission(customer))
                        + SeatSelectionDialog.discountNote(customer),
                "Book general admission", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            Ticket ticket = system.book(customer, showing);
            // pop ups
            JOptionPane.showMessageDialog(this, "Ticket booked for " + customer.getName()
                    + String.format("!\nTotal: $%.2f", ticket.getPricePaid())
                    + SeatSelectionDialog.discountNote(customer));
        } catch (RuntimeException ex) { // ex: "No seats available" or "No showings available"
            JOptionPane.showMessageDialog(this, "Could not book: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- Concessions tab ----------------

    private JPanel buildFoodTab() {
        JLabel hint = new JLabel("To order, pick a ticket in My Bookings and press \"Order Food...\"", SwingConstants.CENTER);
        hint.setBorder(BorderFactory.createEmptyBorder(12, 0, 4, 0)); 

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS)); // stack the sections top to bottom
        menu.add(buildMenuSection("Food", "food"));
        menu.add(buildMenuSection("Drinks", "drink"));

        // NORTH keeps the cards their natural height instead of stretching to fill the window
        JPanel top = new JPanel(new BorderLayout()); // no args means flex
        top.add(menu, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(top);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(hint, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // builds one section of the tab, food & drinks. header + grid of cards.
    private JPanel buildMenuSection(String title, String category) {
        JLabel heading = new JLabel(title);
        heading.putClientProperty("FlatLaf.styleClass", "h2"); // bigger, bold font

        JPanel cards = new JPanel(new GridLayout(0, 4, 12, 12)); // 4 per row, 12px gaps
        for (MenuItem item : system.getMenu()) {
            if (item.getCategory().equals(category)) {
                cards.add(buildMenuCard(item));
            }
        }

        JPanel section = new JPanel(new BorderLayout(0, 8)); // 8px gap between heading and cards
        section.setBorder(BorderFactory.createEmptyBorder(8, 20, 12, 20));
        section.add(heading, BorderLayout.NORTH);
        section.add(cards, BorderLayout.CENTER);
        return section;
    }

    // indiv item cards
    private JPanel buildMenuCard(MenuItem item) {
        JLabel name = new JLabel(item.getName());
        name.putClientProperty("FlatLaf.styleClass", "h4"); // smaller, bold font

        JLabel price = new JLabel(String.format("$%.2f", item.getPrice()));
        price.setForeground(Theme.SCARLET); // text color

        JPanel card = new JPanel(new BorderLayout(0, 6)); // 6px gap between name and price
        Theme.card(card);
        card.add(name, BorderLayout.NORTH);
        card.add(price, BorderLayout.SOUTH);
        return card;
    }

    // helper to listen for keystrokes in a JTextField and run a Runnable when the text changes.
    public static class SimpleDocListener implements javax.swing.event.DocumentListener {
        private final Runnable onChange;
        
        SimpleDocListener(Runnable onChange) {
            this.onChange = onChange;
        }

        public void insertUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
    }
}
