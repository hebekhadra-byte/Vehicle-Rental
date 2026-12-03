package ui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import ui.Sub_Frame.Add_Vehicle_Frame;
import vehiclerental.*;

/** Vehicle management: add / edit / delete / search / filter / sort (tests T01 - T05, T18 - T20). */
public class Vehicle_Managment extends javax.swing.JFrame {

    public static JTable VihicleTable;
    private static Vehicle_Managment current;

    private final JTextField txtSearch = new JTextField(14);
    private final JComboBox<String> cmbType = new JComboBox<>(new String[]{"All", "Car", "Motorcycle", "Truck"});
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"All", "AVAILABLE", "RENTED", "MAINTENANCE"});
    private final JLabel lblCount = new JLabel(" ");

    public Vehicle_Managment() {
        initComponents();
        current = this;
        displayVehicles();
    }

    private void initComponents() {
        setTitle("Vehicle Management");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(960, 560);
        setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---- buttons
        JButton btnAdd = new JButton("Add Vehicle");
        JButton btnEdit = new JButton("Edit Vehicle");
        JButton btnDelete = new JButton("Delete Vehicle");
        for (JButton b : new JButton[]{btnAdd, btnEdit, btnDelete}) {
            b.setPreferredSize(new Dimension(150, 40));
        }
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttons.add(btnAdd);
        buttons.add(btnEdit);
        buttons.add(btnDelete);

        // ---- search / filter / sort
        JButton btnSearch = new JButton("Search");
        JButton btnReset = new JButton("Reset");
        JButton btnSortRate = new JButton("Sort by Daily Rate");
        JButton btnSortBrand = new JButton("Sort by Brand");
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        tools.add(new JLabel("Search:"));
        tools.add(txtSearch);
        tools.add(btnSearch);
        tools.add(new JLabel("Type:"));
        tools.add(cmbType);
        tools.add(new JLabel("Status:"));
        tools.add(cmbStatus);
        tools.add(btnReset);
        tools.add(btnSortRate);
        tools.add(btnSortBrand);

        JPanel north = new JPanel(new GridLayout(2, 1));
        north.add(buttons);
        north.add(tools);
        add(north, BorderLayout.NORTH);

        // ---- table
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Registration N°", "Vehicle type", "Brand", "Model", "Year", "Daily Rate", "Fuel Type", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        VihicleTable = new JTable(model);
        VihicleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        VihicleTable.setRowHeight(22);
        add(new JScrollPane(VihicleTable), BorderLayout.CENTER);
        add(lblCount, BorderLayout.SOUTH);

        // ---- listeners
        btnAdd.addActionListener(e -> {
            Add_Vehicle_Frame f = new Add_Vehicle_Frame();
            f.setLocationRelativeTo(this);
            f.setVisible(true);
        });
        btnEdit.addActionListener(e -> editVehicle());
        btnDelete.addActionListener(e -> deleteVehicle());
        btnSearch.addActionListener(e -> refreshTable());
        txtSearch.addActionListener(e -> refreshTable());
        cmbType.addActionListener(e -> refreshTable());
        cmbStatus.addActionListener(e -> refreshTable());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbType.setSelectedIndex(0);
            cmbStatus.setSelectedIndex(0);
            refreshTable();
        });
        btnSortRate.addActionListener(e -> {
            StartFrame.vehicleRentalManager.sortVehiclesByDailyRate();
            refreshTable();
        });
        btnSortBrand.addActionListener(e -> {
            StartFrame.vehicleRentalManager.sortVehiclesByBrand();
            refreshTable();
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                refreshTable();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                if (current == Vehicle_Managment.this) {
                    current = null;
                }
            }
        });
    }

    /** Refreshes the vehicle table (also applies the current search / filters). */
    public static void displayVehicles() {
        if (current != null) {
            current.refreshTable();
        }
    }

    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) VihicleTable.getModel();
        model.setRowCount(0);
        String q = txtSearch.getText().trim().toLowerCase();
        String type = (String) cmbType.getSelectedItem();
        String status = (String) cmbStatus.getSelectedItem();
        int total = StartFrame.vehicleRentalManager.getAllVehicles().size();
        for (Vehicle v : StartFrame.vehicleRentalManager.getAllVehicles()) {
            if (!type.equals("All") && !v.getClass().getSimpleName().equals(type)) {
                continue;
            }
            if (!status.equals("All") && !v.getStatus().name().equals(status)) {
                continue;
            }
            String text = (v.getRegistrationNumber() + " " + v.getBrand() + " " + v.getModel()).toLowerCase();
            if (!q.isEmpty() && !text.contains(q)) {
                continue;
            }
            model.addRow(new Object[]{
                v.getRegistrationNumber(),
                v.getClass().getSimpleName(),
                v.getBrand(),
                v.getModel(),
                v.getYear(),
                v.getDailyRate(),
                v.getFuelType(),
                v.getStatus()
            });
        }
        lblCount.setText("  Showing " + model.getRowCount() + " of " + total + " vehicle(s)");
    }

    private Vehicle selectedVehicle() {
        int row = VihicleTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle in the table first.",
                    "No selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return StartFrame.vehicleRentalManager.searchVehicle((String) VihicleTable.getValueAt(row, 0));
    }

    private boolean hasActiveRental(Vehicle v) {
        for (Rental r : StartFrame.vehicleRentalManager.getActiveRentals()) {
            if (r.getVehicle() == v) {
                return true;
            }
        }
        return false;
    }

    private void editVehicle() {
        Vehicle v = selectedVehicle();
        if (v == null) {
            return;
        }
        boolean rented = v.getStatus() == VehicleStatus.RENTED;
        JSpinner rate = new JSpinner(new SpinnerNumberModel(v.getDailyRate(), 0.0, 1000000.0, 5.0));
        JComboBox<VehicleStatus> st = new JComboBox<>(new VehicleStatus[]{VehicleStatus.AVAILABLE, VehicleStatus.MAINTENANCE});
        st.setSelectedItem(v.getStatus());
        st.setEnabled(!rented);

        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("Registration N°:"));
        p.add(new JLabel(v.getRegistrationNumber()));
        p.add(new JLabel("Vehicle:"));
        p.add(new JLabel(v.getBrand() + " " + v.getModel()));
        p.add(new JLabel("Daily rate (DA):"));
        p.add(rate);
        p.add(new JLabel(rented ? "Status (rented):" : "Status:"));
        p.add(st);

        int ok = JOptionPane.showConfirmDialog(this, p, "Edit Vehicle", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        double r = ((Number) rate.getValue()).doubleValue();
        if (r <= 0) {
            JOptionPane.showMessageDialog(this, "Daily rate must be greater than 0.", "Invalid data",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        v.setDailyRate(r);
        if (!rented) {
            v.setStatus((VehicleStatus) st.getSelectedItem());
        }
        refreshTable();
        JOptionPane.showMessageDialog(this, "Vehicle updated successfully.");
    }

    private void deleteVehicle() {
        Vehicle v = selectedVehicle();
        if (v == null) {
            return;
        }
        if (hasActiveRental(v)) {
            JOptionPane.showMessageDialog(this, "This vehicle has an active rental and cannot be deleted.",
                    "Cannot delete", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int c = JOptionPane.showConfirmDialog(this,
                "Delete vehicle " + v.getRegistrationNumber() + " (" + v.getBrand() + " " + v.getModel() + ")?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            StartFrame.vehicleRentalManager.removeVehicle(v.getRegistrationNumber());
            refreshTable();
        }
    }
}
