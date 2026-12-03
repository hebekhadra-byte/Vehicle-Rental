package ui;

import java.awt.*;
import javax.swing.*;

/** About window. Replace the placeholders below with your own information. */
public class AboutFrame extends javax.swing.JFrame {

    private static final String AUTHORS = "Your name(s) here";
    private static final String GROUP = "Your TD group here";

    public AboutFrame() {
        setTitle("About");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(480, 360);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Vehicle Rental Management System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        JTextArea info = new JTextArea(
                "OOP Mini-Project - Object-Oriented Programming (Java)\n"
                + "Technology: Java SE, Swing, Java Collections Framework\n\n"
                + "Features:\n"
                + "  - Manage cars, motorcycles and trucks\n"
                + "  - Register and manage customers\n"
                + "  - Create and complete rentals with automatic cost calculation\n"
                + "  - Search, filter and sort vehicles\n"
                + "  - Dashboard with statistics\n\n"
                + "Developed by: " + AUTHORS + "\n"
                + "Group: " + GROUP);
        info.setEditable(false);
        info.setOpaque(false);
        info.setFont(new Font("SansSerif", Font.PLAIN, 13));
        add(info, BorderLayout.CENTER);

        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(close);
        add(south, BorderLayout.SOUTH);
    }
}
