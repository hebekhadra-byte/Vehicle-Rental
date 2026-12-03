package ui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Comparator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import ui.Sub_Frame.Add_Customer_Frame;
import vehiclerental.*;

/** Customer management: add / edit / delete / search (tests T06 - T10). */
public class Customer_Managment extends javax.swing.JFrame {

    public static JTable CustomerTable;
    private static Customer_Managment current;

    private final JTextField txtSearch = new JTextField(16);
    private final JLabel lblCount = new JLabel(" ");

    public Customer_Managment() {
        initComponents();
        current = this;
        displayCustomers();
    }

    private void initComponents() {
        setTitle("Customer Management");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(860, 500);
        setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnAdd = new JButton("Add Customer");
        JButton btnEdit = new JButton("Edit Customer");
        JButton btnDelete = new JButton("Delete Customer");
        for (JButton b : new JButton[]{btnAdd, btnEdit, btnDelete}) {
            b.setPreferredSize(new Dimension(150, 40));
        }
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttons.add(btnAdd);
        buttons.add(btnEdit);
        buttons.add(btnDelete);

        JButton btnSearch = new JButton("Search");
        JButton btnReset = new JButton("Reset");
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        tools.add(new JLabel("Search (ID / name / license):"));
        tools.add(txtSearch);
        tools.add(btnSearch);
        tools.add(btnReset);

        JPanel north = new JPanel(new GridLayout(2, 1));
        north.add(buttons);
        north.add(tools);
        add(north, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Full Name", "Phone", "Email", "Driving License Num.", "Loyalty Points"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        CustomerTable = new JTable(model);
        CustomerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        CustomerTable.setRowHeight(22);
        add(new JScrollPane(CustomerTable), BorderLayout.CENTER);
        add(lblCount, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> {
            Add_Customer_Frame f = new Add_Customer_Frame();
            f.setLocationRelativeTo(this);
            f.setVisible(true);
        });
        btnEdit.addActionListener(e -> editCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnSearch.addActionListener(e -> refreshTable());
        txtSearch.addActionListener(e -> refreshTable());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            refreshTable();
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                refreshTable();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                if (current == Customer_Managment.this) {
                    current = null;
                }
            }
        });
    }

    /** Refreshes the customer table from the VehicleRentalManager. */
    public static void displayCustomers() {
        if (current != null) {
            current.refreshTable();
        }
    }

    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) CustomerTable.getModel();
        model.setRowCount(0);
        String q = txtSearch.getText().trim().toLowerCase();
        ArrayList<Customer> list = new ArrayList<>(StartFrame.vehicleRentalManager.getAllCustomers());
        list.sort(Comparator.comparing(Customer::getId));
        for (Customer c : list) {
            String text = (c.getId() + " " + c.getFullName() + " " + c.getDrivingLicenseNumber()).toLowerCase();
            if (!q.isEmpty() && !text.contains(q)) {
                continue;
            }
            model.addRow(new Object[]{c.getId(), c.getFullName(), c.getPhone(), c.getEmail(),
                c.getDrivingLicenseNumber(), c.getLoyaltyPoints()});
        }
        lblCount.setText("  Showing " + model.getRowCount() + " of "
                + StartFrame.vehicleRentalManager.getAllCustomers().size() + " customer(s)");
    }

    private Customer selectedCustomer() {
        int row = CustomerTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer in the table first.",
                    "No selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return StartFrame.vehicleRentalManager.searchCustomer((String) CustomerTable.getValueAt(row, 0));
    }

    private void editCustomer() {
        Customer c = selectedCustomer();
        if (c == null) {
            return;
        }
        JTextField name = new JTextField(c.getFullName());
        JTextField phone = new JTextField(c.getPhone());
        JTextField email = new JTextField(c.getEmail());
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("Customer ID:"));
        p.add(new JLabel(c.getId()));
        p.add(new JLabel("Full Name:"));
        p.add(name);
        p.add(new JLabel("Phone:"));
        p.add(phone);
        p.add(new JLabel("Email:"));
        p.add(email);
        p.add(new JLabel("Driving License:"));
        p.add(new JLabel(c.getDrivingLicenseNumber()));

        int ok = JOptionPane.showConfirmDialog(this, p, "Edit Customer", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        if (name.getText().trim().isEmpty() || phone.getText().trim().isEmpty()
                || !email.getText().contains("@")) {
            JOptionPane.showMessageDialog(this, "Name and phone are required, and the email must be valid.",
                    "Invalid data", JOptionPane.ERROR_MESSAGE);
            return;
        }
        c.setFullName(name.getText().trim());
        c.setPhone(phone.getText().trim()); // requires Person.setPhone (it is in the UML diagram)
        c.setEmail(email.getText().trim());
        refreshTable();
        JOptionPane.showMessageDialog(this, "Customer updated successfully.");
    }

    private void deleteCustomer() {
        Customer c = selectedCustomer();
        if (c == null) {
            return;
        }
        for (Rental r : StartFrame.vehicleRentalManager.getActiveRentals()) {
            if (r.getCustomer() == c) {
                JOptionPane.showMessageDialog(this,
                        "This customer has an active rental and cannot be deleted.",
                        "Cannot delete", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        int ok = JOptionPane.showConfirmDialog(this, "Delete customer " + c.getFullName() + " (" + c.getId() + ")?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            // getAllCustomers() is the HashMap's values() view: removing from it removes from the map
            StartFrame.vehicleRentalManager.getAllCustomers().remove(c);
            refreshTable();
        }
    }
}
