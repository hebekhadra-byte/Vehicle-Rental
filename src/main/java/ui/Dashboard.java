package ui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import vehiclerental.*;

/** Dashboard + statistics panel (tests T21 - T25). Refreshes every time the window is activated. */
public class Dashboard extends javax.swing.JFrame {

    private final JLabel lblTotal = value(), lblAvailable = value(), lblRented = value(), lblMaintenance = value();
    private final JLabel lblCustomers = value(), lblActive = value(), lblCompleted = value(), lblRevenue = value();
    private final JLabel lblCars = value(), lblMotos = value(), lblTrucks = value();

    public Dashboard() {
        initComponents();
        refresh();
    }

    private static JLabel value() {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 28));
        return l;
    }

    private JPanel card(String title, JLabel val) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(val, BorderLayout.CENTER);
        return p;
    }

    private void initComponents() {
        setTitle("Dashboard");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 520);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new GridLayout(2, 3, 12, 12));
        top.setBorder(BorderFactory.createTitledBorder("Overview"));
        top.add(card("Total vehicles", lblTotal));
        top.add(card("Available vehicles", lblAvailable));
        top.add(card("Rented vehicles", lblRented));
        top.add(card("In maintenance", lblMaintenance));
        top.add(card("Customers", lblCustomers));
        top.add(card("Active rentals", lblActive));

        JPanel stats = new JPanel(new GridLayout(1, 5, 12, 12));
        stats.setBorder(BorderFactory.createTitledBorder("Statistics"));
        stats.add(card("Cars", lblCars));
        stats.add(card("Motorcycles", lblMotos));
        stats.add(card("Trucks", lblTrucks));
        stats.add(card("Completed rentals", lblCompleted));
        stats.add(card("Revenue (DA)", lblRevenue));

        JPanel center = new JPanel(new GridLayout(2, 1, 10, 10));
        center.add(top);
        center.add(stats);
        add(center, BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refresh());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(btnRefresh);
        add(south, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                refresh();
            }
        });
    }

    public final void refresh() {
        VehicleRentalManager m = StartFrame.vehicleRentalManager;
        if (m == null) {
            return;
        }
        int avail = 0, rented = 0, maint = 0, cars = 0, motos = 0, trucks = 0;
        for (Vehicle v : m.getAllVehicles()) {
            switch (v.getStatus()) {
                case AVAILABLE:
                    avail++;
                    break;
                case RENTED:
                    rented++;
                    break;
                default:
                    maint++;
            }
            if (v instanceof Car) {
                cars++;
            } else if (v instanceof Motorcycle) {
                motos++;
            } else if (v instanceof Truck) {
                trucks++;
            }
        }
        int completed = 0;
        double revenue = 0;
        for (Rental r : m.getAllRentals()) {
            if (r.getStatus() == RentalStatus.COMPLETED) {
                completed++;
                revenue += r.getTotalCost();
            }
        }
        lblTotal.setText(String.valueOf(m.getAllVehicles().size()));
        lblAvailable.setText(String.valueOf(avail));
        lblRented.setText(String.valueOf(rented));
        lblMaintenance.setText(String.valueOf(maint));
        lblCustomers.setText(String.valueOf(m.getAllCustomers().size()));
        lblActive.setText(String.valueOf(m.getActiveRentals().size()));
        lblCars.setText(String.valueOf(cars));
        lblMotos.setText(String.valueOf(motos));
        lblTrucks.setText(String.valueOf(trucks));
        lblCompleted.setText(String.valueOf(completed));
        lblRevenue.setText(String.format("%.2f", revenue));
    }
}
