package ui;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import vehiclerental.*;

/** Rental form: create a rental, show rentals, return a vehicle (tests T11 - T17). */
public class Rental_Management extends javax.swing.JFrame {

    private ArrayList<Vehicle> availableVehicles = new ArrayList<>();
    private ArrayList<Customer> availableCustomers = new ArrayList<>();

    private final JComboBox<String> cmbCustomer = new JComboBox<>();
    private final JComboBox<String> cmbAvailableVehicle = new JComboBox<>();
    private final JTextField txtStartDate = new JTextField(LocalDate.now().toString());
    private final JSpinner spnDays = new JSpinner(new SpinnerNumberModel(1, 1, 365, 1));
    private final JLabel lblEstimatedCost = new JLabel("0.00 DA", SwingConstants.CENTER);
    private JTable RentalTable;

    public Rental_Management() {
        initComponents();
        loadCustomers();
        loadAvailableVehicles();
        displayRentals();
        updateRentalCost();
    }

    private JPanel field(String label, JComponent c) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private void initComponents() {
        setTitle("Rental Management");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1050, 520);
        setLayout(new BorderLayout(12, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---------- left: form
        JLabel title = new JLabel("Create a New Rental");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel dates = new JPanel(new GridLayout(1, 2, 10, 0));
        dates.add(field("Start Date (yyyy-MM-dd)", txtStartDate));
        dates.add(field("Number of Days", spnDays));

        lblEstimatedCost.setFont(new Font("SansSerif", Font.BOLD, 24));
        JPanel cost = field("Estimated rental cost", lblEstimatedCost);

        JButton btnConfirm = new JButton("Confirm Rental");
        btnConfirm.setPreferredSize(new Dimension(100, 45));

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        form.add(title);
        form.add(field("Customer", cmbCustomer));
        form.add(field("Available Vehicle", cmbAvailableVehicle));
        form.add(dates);
        form.add(cost);
        form.add(btnConfirm);
        JPanel left = new JPanel(new BorderLayout());
        left.setPreferredSize(new Dimension(340, 0));
        left.add(form, BorderLayout.NORTH);
        add(left, BorderLayout.WEST);

        // ---------- right: table
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Rental ID", "Customer", "Vehicle R.", "Vehicle Ty.", "Start Date", "End Date",
                    "Days", "Total Cost", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        RentalTable = new JTable(model);
        RentalTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        RentalTable.setRowHeight(22);

        JButton btnReturn = new JButton("Return Vehicle");
        btnReturn.setPreferredSize(new Dimension(160, 40));
        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topRight.add(btnReturn);
        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.add(topRight, BorderLayout.NORTH);
        right.add(new JScrollPane(RentalTable), BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);

        // ---------- listeners
        cmbAvailableVehicle.addActionListener(e -> updateRentalCost());
        spnDays.addChangeListener(e -> updateRentalCost());
        btnConfirm.addActionListener(e -> confirmRental());
        btnReturn.addActionListener(e -> returnVehicle());
    }

    private void loadCustomers() {
        availableCustomers = new ArrayList<>(StartFrame.vehicleRentalManager.getAllCustomers());
        availableCustomers.sort((a, b) -> a.getId().compareTo(b.getId()));
        cmbCustomer.removeAllItems();
        for (Customer customer : availableCustomers) {
            cmbCustomer.addItem(customer.getFullName() + " (" + customer.getId() + ")");
        }
    }

    private void loadAvailableVehicles() {
        availableVehicles = StartFrame.vehicleRentalManager.listAvailableVehicles();
        cmbAvailableVehicle.removeAllItems();
        for (Vehicle v : availableVehicles) {
            cmbAvailableVehicle.addItem(v.getBrand() + " " + v.getModel() + " (" + v.getRegistrationNumber() + ")");
        }
        updateRentalCost();
    }

    public void displayRentals() {
        DefaultTableModel model = (DefaultTableModel) RentalTable.getModel();
        model.setRowCount(0);
        for (Rental r : StartFrame.vehicleRentalManager.getAllRentals()) {
            model.addRow(new Object[]{
                r.getRentalId(),
                r.getCustomer().getFullName(),
                r.getVehicle().getRegistrationNumber(),
                r.getVehicle().getClass().getSimpleName(),
                r.getStartDate(),
                r.getEndDate(),
                r.getNumberOfDays(),
                r.getTotalCost(),
                r.getStatus()
            });
        }
    }

    public void updateRentalCost() {
        int idx = cmbAvailableVehicle.getSelectedIndex();
        if (idx < 0 || idx >= availableVehicles.size()) {
            lblEstimatedCost.setText("0.00 DA");
            return;
        }
        int days = (int) spnDays.getValue();
        try {
            double cost = availableVehicles.get(idx).calculateRentalCost(days);
            lblEstimatedCost.setText(String.format("%.2f DA", cost));
        } catch (IllegalArgumentException ex) {
            lblEstimatedCost.setText("0.00 DA");
        }
    }

    private String generateRentalId() {
        int n = StartFrame.vehicleRentalManager.getAllRentals().size() + 1;
        String id;
        boolean exists;
        do {
            id = String.format("R%03d", n++);
            exists = false;
            for (Rental r : StartFrame.vehicleRentalManager.getAllRentals()) {
                if (r.getRentalId().equals(id)) {
                    exists = true;
                    break;
                }
            }
        } while (exists);
        return id;
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void confirmRental() {
        // 1. selected customer & vehicle
        int ci = cmbCustomer.getSelectedIndex();
        int vi = cmbAvailableVehicle.getSelectedIndex();
        if (ci < 0 || ci >= availableCustomers.size()) {
            error("Please select a customer.");
            return;
        }
        if (vi < 0 || vi >= availableVehicles.size()) {
            error("No available vehicle selected.");
            return;
        }
        // 2. start date & days
        LocalDate start;
        try {
            start = LocalDate.parse(txtStartDate.getText().trim());
        } catch (DateTimeParseException ex) {
            error("Invalid start date. Use the format yyyy-MM-dd (e.g. 2026-12-05).");
            return;
        }
        int days = (int) spnDays.getValue();
        Customer customer = availableCustomers.get(ci);
        Vehicle vehicle = availableVehicles.get(vi);

        // 3. create the Rental with a unique id
        Rental rental;
        try {
            rental = new Rental(generateRentalId(), customer, vehicle, start, days);
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
            return;
        }
        // 4. save it
        boolean created = StartFrame.vehicleRentalManager.createRental(rental);
        if (created) {
            // 5, 6, 7
            JOptionPane.showMessageDialog(this, "Rental " + rental.getRentalId() + " created.\nTotal cost: "
                    + String.format("%.2f DA", rental.getTotalCost()));
            displayRentals();
            loadAvailableVehicles();
            Vehicle_Managment.displayVehicles();
            this.dispose();
        } else {
            error("The rental could not be created (vehicle unavailable, unknown customer/vehicle or duplicate id).");
            loadAvailableVehicles();
        }
    }

    private void returnVehicle() {
        int row = RentalTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a rental in the table first.",
                    "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) RentalTable.getValueAt(row, 0);
        if (StartFrame.vehicleRentalManager.closeRental(id)) {
            JOptionPane.showMessageDialog(this, "Rental " + id + " completed. The vehicle is available again.");
            displayRentals();
            loadAvailableVehicles();
            Vehicle_Managment.displayVehicles();
        } else {
            error("This rental is not active and cannot be returned.");
        }
    }
}
