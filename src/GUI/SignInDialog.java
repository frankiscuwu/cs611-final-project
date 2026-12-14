package GUI;

import BookingSystem.BookingSystem;
import BookingSystem.customer.Customer;

import javax.swing.*;
import java.awt.*;

/** Dialog for signing in or registering a customer. */
public class SignInDialog extends JDialog {

    private final BookingSystem system;
    private final JTextField nameField = new JTextField(18);
    private final JLabel errorLabel = new JLabel(" ", SwingConstants.CENTER);
    private Customer result; // stays null if the dialog is closed with the X


    public SignInDialog(Window owner, BookingSystem system) {
        super(owner, "Sign In", ModalityType.DOCUMENT_MODAL); // must sign in before any other action is taken.
        this.system = system;

        JLabel title = new JLabel("Welcome to the Online Booking System", SwingConstants.CENTER);
        title.putClientProperty("FlatLaf.styleClass", "h3");
        JLabel hint = new JLabel("Sign in with your name, or register as a new customer.", SwingConstants.CENTER);

        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        nameRow.add(new JLabel("Name:"));
        nameRow.add(nameField);

        errorLabel.setForeground(Theme.SCARLET);

        JButton signIn = new JButton("Sign In");
        Theme.primary(signIn);
        signIn.addActionListener(e -> signIn());
        JButton register = new JButton("Register");
        register.addActionListener(e -> register());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonRow.add(signIn);
        buttonRow.add(register);

        JPanel content = new JPanel(new GridLayout(0, 1, 0, 4));
        content.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));
        content.add(title);
        content.add(hint);
        content.add(nameRow);
        content.add(errorLabel);
        content.add(buttonRow);
        setContentPane(content);

        getRootPane().setDefaultButton(signIn); // Enter signs in
        setDefaultCloseOperation(DISPOSE_ON_CLOSE); // closing with the X leaves result null
        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }

    private void signIn() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            errorLabel.setText("Enter your name.");
            return;
        }
        Customer customer = system.findCustomer(name);
        if (customer == null) {
            errorLabel.setText("No customer named \"" + name + "\". Register instead?");
            return;
        }
        finish(customer);
    }

    private void register() {
        try {
            finish(system.createCustomer(nameField.getText())); // throws if blank or already taken
        } catch (RuntimeException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    private void finish(Customer customer) {
        result = customer;
        dispose(); // close the popup;
    }

    public Customer getResult() {
        return result;
    }
}
