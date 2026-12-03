package ui.Sub_Frame;

import java.awt.*;
import javax.swing.*;
import ui.Customer_Managment;
import ui.StartFrame;
import vehiclerental.Customer;

/** Form used to register a new customer. */
public class Add_Customer_Frame extends javax.swing.JFrame {

    private final JTextField txtCustomerId = new JTextField(15);
    private final JTextField txtFullName = new JTextField(15);
    private final JTextField txtPhone = new JTextField(15);
    private final JTextField txtEmail = new JTextField(15);
    private final JTextField txtDrivingLicense = new JTextField(15);
    private final JSpinner spnLoyalty = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));

    public Add_Customer_Frame() {
        initComponents();
    }

    private JPanel field(String label, JComponent c) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private void initComponents() {
        setTitle("Add Customer");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel title = new JLabel("Add Customer");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 2, 14, 8));
        form.add(field("Customer ID", txtCustomerId));
        form.add(field("Full Name", txtFullName));
        form.add(field("Phone Number", txtPhone));
        form.add(field("Email", txtEmail));
        form.add(field("Driving License Number", txtDrivingLicense));
        form.add(field("Loyalty Points", spnLoyalty));
        add(form, BorderLayout.CENTER);

        JButton btnCancel = new JButton("Cancel");
        JButton btnSave = new JButton("Save");
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        south.add(btnCancel);
        south.add(btnSave);
        add(south, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> saveCustomer());

        pack();
        setMinimumSize(getSize());
    }

    private void saveCustomer() {
        String id = txtCustomerId.getText().trim();
        String name = txtFullName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String license = txtDrivingLicense.getText().trim();

        if (id.isEmpty() || name.isEmpty() || phone.isEmpty() || email.isEmpty() || license.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create customer object
        Customer customer = new Customer(id, name, phone, email, license);
        int points = (int) spnLoyalty.getValue();
        if (points > 0) {
            customer.addLoyaltyPoints(points);
        }
        boolean added = StartFrame.vehicleRentalManager.addCustomer(customer);
        if (added == true) {
            JOptionPane.showMessageDialog(this, "Customer added successfully.");
            Customer_Managment.displayCustomers();
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "A customer with ID \"" + id + "\" already exists.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
