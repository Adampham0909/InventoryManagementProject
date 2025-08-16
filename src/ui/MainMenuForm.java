package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

public class MainMenuForm extends JFrame {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JButton btnSupplier, btnInventory, btnSales, btnRevenue, btnExit;

    public MainMenuForm() {
        setTitle("Inventory Management - Main Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 400);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(6, 1, 10, 10));

        // Create all function buttons
        btnSupplier = new JButton("Manage Suppliers");
        btnInventory = new JButton("Inventory List");
        btnSales = new JButton("Sales");
        btnRevenue = new JButton("Revenue & Profit");
        btnExit = new JButton("Exit");

        // Make font
        Font buttonFont = new Font("Arial", Font.BOLD, 16);
        btnSupplier.setFont(buttonFont);
        btnInventory.setFont(buttonFont);
        btnSales.setFont(buttonFont);
        btnRevenue.setFont(buttonFont);
        btnExit.setFont(buttonFont);

        // Add all buttons into form
        add(btnSupplier);
        add(btnInventory);
        add(btnSales);
        add(btnRevenue);
        add(new JLabel("")); // Blank
        add(btnExit);

        // Event for the buttons
        btnSupplier.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    new SupplierForm().setVisible(true);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Error opening Supplier Form: " + ex.getMessage());
                }
            }
        });

        btnInventory.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new InventoryForm().setVisible(true);
            }
        });

        btnSales.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new SalesForm().setVisible(true);
            }
        });

        btnRevenue.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new RevenueForm().setVisible(true);
            }
        });

        btnExit.addActionListener(e -> System.exit(0));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ui.LoginForm(username -> {
                // Possible to save username into Session if user want
                new MainMenuForm().setVisible(true);
            }).setVisible(true);
        });
    }
}