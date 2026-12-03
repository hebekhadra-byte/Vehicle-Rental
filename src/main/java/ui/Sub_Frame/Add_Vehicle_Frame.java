package ui.Sub_Frame;

import java.awt.*;
import javax.swing.*;
import ui.StartFrame;
import ui.Vehicle_Managment;
import vehiclerental.*;

/** Form used to register a Car, Motorcycle or Truck. */
public class Add_Vehicle_Frame extends javax.swing.JFrame {

    private final JTextField RegistrationField = new JTextField(15);
    private final JTextField BrandField = new JTextField(15);
    private final JTextField ModelField = new JTextField(15);
    private final JSpinner yearInput = new JSpinner(new SpinnerNumberModel(2024, 1950, 2100, 1));
    private final JSpinner dailyRateField = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 1000000.0, 5.0));
    private final JComboBox<String> Type_ComboBox = new JComboBox<>(new String[]{"Car", "Motorcycle", "Truck"});
    private final JComboBox<FuelType> fuelCombobox = new JComboBox<>(FuelType.values());
    private final JComboBox<VehicleStatus> statusCombo
            = new JComboBox<>(new VehicleStatus[]{VehicleStatus.AVAILABLE, VehicleStatus.MAINTENANCE});

    // Car
    private final JSpinner nbrDoorField = new JSpinner(new SpinnerNumberModel(4, 2, 8, 1));
    private final JCheckBox chkAirConditioning = new JCheckBox("Included");
    // Truck
    private final JTextField LoadCapacityField = new JTextField("0", 10);
    private final JTextField txtExtraKgRate = new JTextField("0", 10);
    // Motorcycle
    private final JSpinner spnEngineCapacity = new JSpinner(new SpinnerNumberModel(500, 50, 3000, 10));
    private final JCheckBox chkHelmetIncluded = new JCheckBox("Included");

    private JPanel carPanel, truckPanel, motoPanel;

    public Add_Vehicle_Frame() {
        initComponents();
        updateTypePanels();
    }

    private JPanel field(String label, JComponent c) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private JPanel group(String title, JPanel a, JPanel b) {
        JPanel p = new JPanel(new GridLayout(1, 2, 12, 0));
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(a);
        p.add(b);
        return p;
    }

    private void initComponents() {
        setTitle("Add Vehicle");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel common = new JPanel(new GridLayout(0, 2, 14, 8));
        common.add(field("Registration Number", RegistrationField));
        common.add(field("Vehicle Type", Type_ComboBox));
        common.add(field("Brand", BrandField));
        common.add(field("Model", ModelField));
        common.add(field("Year", yearInput));
        common.add(field("Daily Rate (DZD)", dailyRateField));
        common.add(field("Fuel Type", fuelCombobox));
        common.add(field("Status", statusCombo));

        carPanel = group("Car Specific Attributes",
                field("Number of Doors", nbrDoorField), field("Air Conditioning", chkAirConditioning));
        truckPanel = group("Truck Specific Attributes",
                field("Load Capacity", LoadCapacityField), field("Price per extra Kg", txtExtraKgRate));
        motoPanel = group("Motorcycle Specific Attributes",
                field("Engine Capacity", spnEngineCapacity), field("Helmet is included", chkHelmetIncluded));

        JPanel specific = new JPanel(new GridLayout(3, 1, 0, 6));
        specific.add(carPanel);
        specific.add(truckPanel);
        specific.add(motoPanel);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.add(common, BorderLayout.NORTH);
        center.add(specific, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JButton btnCancel = new JButton("Cancel");
        JButton btnSave = new JButton("Save");
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        south.add(btnCancel);
        south.add(btnSave);
        add(south, BorderLayout.SOUTH);

        Type_ComboBox.addActionListener(e -> updateTypePanels());
        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> saveVehicle());

        pack();
        setMinimumSize(getSize());
    }

    private void setPanelEnabled(JPanel p, boolean enabled) {
        for (Component c : p.getComponents()) {
            if (c instanceof JPanel) {
                setPanelEnabled((JPanel) c, enabled);
            }
            c.setEnabled(enabled);
        }
        p.setEnabled(enabled);
    }

    private void updateTypePanels() {
        String type = Type_ComboBox.getSelectedItem().toString();
        setPanelEnabled(carPanel, type.equals("Car"));
        setPanelEnabled(truckPanel, type.equals("Truck"));
        setPanelEnabled(motoPanel, type.equals("Motorcycle"));
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void saveVehicle() {
        String registration = RegistrationField.getText().trim();
        String brand = BrandField.getText().trim();
        String model = ModelField.getText().trim();
        if (registration.isEmpty() || brand.isEmpty() || model.isEmpty()) {
            error("Registration number, brand and model are required.");
            return;
        }
        int year = (int) yearInput.getValue();
        double dailyRate = ((Number) dailyRateField.getValue()).doubleValue();
        if (dailyRate <= 0) {
            error("Daily rate must be greater than 0.");
            return;
        }
        FuelType fuel = (FuelType) fuelCombobox.getSelectedItem();
        String type = Type_ComboBox.getSelectedItem().toString();

        Vehicle vehicle = null;
        try {
            if (type.equals("Car")) {
                int doors = (int) nbrDoorField.getValue();
                boolean ac = chkAirConditioning.isSelected();
                vehicle = new Car(registration, brand, model, year, dailyRate, fuel, doors, ac);
            } else if (type.equals("Truck")) {
                double load = Double.parseDouble(LoadCapacityField.getText().trim());
                double extra = Double.parseDouble(txtExtraKgRate.getText().trim());
                if (load < 0 || extra < 0) {
                    error("Load capacity and price per extra kg cannot be negative.");
                    return;
                }
                vehicle = new Truck(registration, brand, model, year, dailyRate, fuel, load, extra);
            } else if (type.equals("Motorcycle")) {
                int capacity = (int) spnEngineCapacity.getValue();
                boolean helmet = chkHelmetIncluded.isSelected();
                vehicle = new Motorcycle(registration, brand, model, year, dailyRate, fuel, helmet, capacity);
            }
        } catch (NumberFormatException ex) {
            error("Load capacity and price per extra kg must be valid numbers.");
            return;
        }
        vehicle.setStatus((VehicleStatus) statusCombo.getSelectedItem());

        boolean addVehicle = StartFrame.vehicleRentalManager.addVehicle(vehicle);
        if (addVehicle == true) {
            JOptionPane.showMessageDialog(this, "Vehicle added successfully.");
            Vehicle_Managment.displayVehicles();
            this.dispose();
        } else {
            error("A vehicle with registration number \"" + registration + "\" already exists.");
        }
    }
}
