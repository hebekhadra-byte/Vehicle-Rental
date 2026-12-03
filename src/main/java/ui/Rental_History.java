package ui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import vehiclerental.*;

/** Read-only history of all rentals with status filter and search. */
public class Rental_History extends javax.swing.JFrame {

    private JTable HistoryTable;
    private final JTextField txtSearch = new JTextField(14);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"All", "ACTIVE", "COMPLETED", "CANCELLED"});
    private final JLabel lblSummary = new JLabel(" ");

    public Rental_History() {
        initComponents();
        displayHistory();
    }

    private void initComponents() {
        setTitle("Rental History");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(980, 500);
        setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnSearch = new JButton("Search");
        JButton btnReset = new JButton("Reset");
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        tools.add(new JLabel("Search (rental / customer / vehicle):"));
        tools.add(txtSearch);
        tools.add(btnSearch);
        tools.add(new JLabel("Status:"));
        tools.add(cmbStatus);
        tools.add(btnReset);
        add(tools, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Rental ID", "Customer", "Vehicle", "Type", "Start Date", "End Date", "Days",
                    "Total Cost", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        HistoryTable = new JTable(model);
        HistoryTable.setRowHeight(22);
        add(new JScrollPane(HistoryTable), BorderLayout.CENTER);
        add(lblSummary, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> displayHistory());
        txtSearch.addActionListener(e -> displayHistory());
        cmbStatus.addActionListener(e -> displayHistory());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbStatus.setSelectedIndex(0);
            displayHistory();
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                displayHistory();
            }
        });
    }

    public void displayHistory() {
        DefaultTableModel model = (DefaultTableModel) HistoryTable.getModel();
        model.setRowCount(0);
        String q = txtSearch.getText().trim().toLowerCase();
        String status = (String) cmbStatus.getSelectedItem();
        double revenue = 0;
        for (Rental r : StartFrame.vehicleRentalManager.getAllRentals()) {
            if (!status.equals("All") && !r.getStatus().name().equals(status)) {
                continue;
            }
            Vehicle v = r.getVehicle();
            String text = (r.getRentalId() + " " + r.getCustomer().getFullName() + " "
                    + v.getRegistrationNumber() + " " + v.getBrand() + " " + v.getModel()).toLowerCase();
            if (!q.isEmpty() && !text.contains(q)) {
                continue;
            }
            if (r.getStatus() == RentalStatus.COMPLETED) {
                revenue += r.getTotalCost();
            }
            model.addRow(new Object[]{r.getRentalId(), r.getCustomer().getFullName(),
                v.getBrand() + " " + v.getModel() + " (" + v.getRegistrationNumber() + ")",
                v.getClass().getSimpleName(), r.getStartDate(), r.getEndDate(), r.getNumberOfDays(),
                r.getTotalCost(), r.getStatus()});
        }
        lblSummary.setText("  " + model.getRowCount() + " rental(s) shown  |  Completed revenue in this list: "
                + String.format("%.2f DA", revenue));
    }
}
