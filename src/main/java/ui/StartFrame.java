package ui;

import java.awt.*;
import javax.swing.*;
import vehiclerental.*;

/**
 * Main window: 6 navigation buttons + Exit.
 * Holds the static VehicleRentalManager shared by the whole application.
 */
public class StartFrame extends javax.swing.JFrame {

    public static VehicleRentalManager vehicleRentalManager;

    private JButton btnDashboard, btnVehicle, btnCustomer, btnRental, btnHistory, btnAbout, btnExit;

    public StartFrame() {
        initComponents();
        vehicleRentalManager = new VehicleRentalManager();
        seedData(); // sample data for testing - delete this line if you want an empty start
    }

    private void initComponents() {
        setTitle("Vehicle Rental Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(760, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(25, 25, 20, 25));

        JLabel title = new JLabel("Vehicle Rental Management System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        btnDashboard = makeButton("Dashboard");
        btnVehicle = makeButton("Vehicle");
        btnCustomer = makeButton("Customer");
        btnRental = makeButton("Rental");
        btnHistory = makeButton("Rental History");
        btnAbout = makeButton("About");

        JPanel grid = new JPanel(new GridLayout(2, 3, 20, 20));
        grid.add(btnDashboard);
        grid.add(btnVehicle);
        grid.add(btnCustomer);
        grid.add(btnRental);
        grid.add(btnHistory);
        grid.add(btnAbout);
        add(grid, BorderLayout.CENTER);

        btnExit = new JButton("Exit");
        btnExit.setPreferredSize(new Dimension(180, 36));
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(btnExit);
        add(south, BorderLayout.SOUTH);

        btnDashboard.addActionListener(e -> open(new Dashboard()));
        btnVehicle.addActionListener(e -> open(new Vehicle_Managment()));
        btnCustomer.addActionListener(e -> open(new Customer_Managment()));
        btnRental.addActionListener(e -> open(new Rental_Management()));
        btnHistory.addActionListener(e -> open(new Rental_History()));
        btnAbout.addActionListener(e -> open(new AboutFrame()));
        btnExit.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Exit the application?", "Exit",
                    JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
    }

    private JButton makeButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 15));
        return b;
    }

    private void open(JFrame f) {
        f.setLocationRelativeTo(this);
        f.setVisible(true);
    }

    private void seedData() {
        vehicleRentalManager.addVehicle(new Car("V001", "Toyota", "Corolla", 2023, 50.0, FuelType.GASOLINE, 4, true));
        vehicleRentalManager.addVehicle(new Car("V002", "Hyundai", "Tucson", 2024, 75.0, FuelType.HYBRID, 5, true));
        vehicleRentalManager.addVehicle(new Motorcycle("V003", "Honda", "CB500", 2022, 30.0, FuelType.GASOLINE, true, 500));
        vehicleRentalManager.addVehicle(new Motorcycle("V004", "Yamaha", "MT-07", 2023, 45.0, FuelType.GASOLINE, false, 689));
        vehicleRentalManager.addVehicle(new Truck("V005", "Ford", "Transit", 2021, 90.0, FuelType.DIESEL, 1500, 0.5));
        vehicleRentalManager.addVehicle(new Truck("V006", "Mercedes", "Sprinter", 2023, 120.0, FuelType.DIESEL, 2000, 0.6));

        vehicleRentalManager.addCustomer(new Customer("C001", "Alice Martin", "0551234567", "alice@mail.com", "DL12345"));
        vehicleRentalManager.addCustomer(new Customer("C002", "John Smith", "0661234567", "john@mail.com", "DL67890"));
        vehicleRentalManager.addCustomer(new Customer("C003", "Sarah Wilson", "0771234567", "sarah@mail.com", "DL11223"));
        vehicleRentalManager.addCustomer(new Customer("C004", "Michael Brown", "0559876543", "michael@mail.com", "DL44556"));
        vehicleRentalManager.addCustomer(new Customer("C005", "Emma Davis", "0668876543", "emma@mail.com", "DL77889"));
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }
        java.awt.EventQueue.invokeLater(() -> new StartFrame().setVisible(true));
    }
}
