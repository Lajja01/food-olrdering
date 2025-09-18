package Food_Management_System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;

public class VendorHome extends JFrame implements ActionListener {
    JComboBox<String> itemDropdown;
    JButton updateItem, orderStatus, customerReviews, revenueDashboard;

    VendorHome() {
        JLabel sectionTitle = new JLabel("Manage Items & Orders");
        sectionTitle.setBounds(10, 20, 250, 80);
        sectionTitle.setForeground(Color.WHITE);
        sectionTitle.setFont(new Font("Tahoma", Font.BOLD, 18));
        add(sectionTitle);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBounds(230,2,360,500);
        panel.setBackground(new Color(3,45,48));
        add(panel);

        JPanel panel1 = new JPanel();
        panel1.setLayout(null);
        panel1.setBounds(0,2,230,500);
        panel1.setBackground(new Color(3,45,48));
        add(panel1);

        setTitle("Vendor Home");
        setSize(600, 400);
        setLocation(400, 270);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);
        setLayout(null);

        // Update Item Button
        updateItem = new JButton("Update Item");
        updateItem.setBounds(20, 100, 180, 30);
        styleButton(updateItem);
        updateItem.setBackground(Color.black);
        updateItem.addActionListener(this);
        add(updateItem);

        // Order Status Button
        orderStatus = new JButton("Order Status");
        orderStatus.setBounds(20, 140, 180, 30);
        styleButton(orderStatus);
        orderStatus.setBackground(Color.black);
        orderStatus.addActionListener(this);
        add(orderStatus);

        // Customer Reviews Button
        customerReviews = new JButton("Customer Reviews");
        customerReviews.setBounds(20, 180, 180, 30);
        styleButton(customerReviews);
        customerReviews.setBackground(Color.black);
        customerReviews.addActionListener(this);
        add(customerReviews);

        // Revenue Dashboard Button
        revenueDashboard = new JButton("Revenue Dashboard");
        revenueDashboard.setBounds(20, 220, 180, 30);
        styleButton(revenueDashboard);
        revenueDashboard.setBackground(Color.BLACK);
        revenueDashboard.addActionListener(this);
        add(revenueDashboard);

        setVisible(true);
    }

    private void styleButton(JButton button) {
        button.setBackground(new Color(26, 104, 110));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Tahoma", Font.BOLD, 14));
        button.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == updateItem) {
            new UpdateItem();
            this.dispose();
        } else if (e.getSource() == orderStatus) {
            new OrderStatus();
            this.dispose();
        } else if (e.getSource() == customerReviews) {
            new CustomerReview();
            this.dispose();
        } else if (e.getSource() == revenueDashboard) {
            showRevenuePopup();
            this.dispose();
        }
    }

    private void showRevenuePopup() {
        String revenueDetails = getRevenueDetails();
        JOptionPane.showMessageDialog(this, revenueDetails, "Vendor Revenue", JOptionPane.INFORMATION_MESSAGE);

    }

    private String getRevenueDetails() {
        int total = 0;
        StringBuilder details = new StringBuilder("Revenue Details:\n\n");
        try (BufferedReader br = new BufferedReader(new FileReader("revenue.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(" - ");
                if (parts.length > 1) {
                    try {
                        int amount = Integer.parseInt(parts[1].replace("$", "").trim());
                        total += amount;
                        details.append(line).append("\n");
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (IOException e) {
            details.append("Error reading revenue file.");
        }
        details.append("\nTotal Revenue: $").append(total);
        return details.toString();
    }

    public static void main(String[] args) {
        new VendorHome();
    }
}