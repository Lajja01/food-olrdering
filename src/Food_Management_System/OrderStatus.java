package Food_Management_System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class OrderStatus extends JFrame {
    private JTextArea orderList;
    private JButton refreshButton, completeButton,back_to_home;

    OrderStatus() {
        setTitle("Vendor - Order Status");
        setSize(500, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(3, 45, 48));
        setLayout(new BorderLayout());

        // Order display area
        orderList = new JTextArea();
        orderList.setEditable(false);
        orderList.setBackground(new Color(26,104,110));
        orderList.setFont(new Font("Tahoma",Font.PLAIN,14));
        orderList.setForeground(Color.WHITE);
        add(new JScrollPane(orderList), BorderLayout.CENTER);


        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(3,45,48));
        refreshButton = new JButton("Refresh Orders");
        refreshButton.setBackground(new Color(26,104,110));
        refreshButton.setForeground(Color.WHITE);
        completeButton = new JButton("Mark as Completed");
        completeButton.setBackground(new Color(26,104,110));
        completeButton.setForeground(Color.WHITE);
        back_to_home = new JButton("Back");
        back_to_home.setBounds(50,300,100,25);
        back_to_home.setBackground(Color.black);
        back_to_home.setForeground(Color.WHITE);

        buttonPanel.add(back_to_home);
        buttonPanel.add(refreshButton);
        buttonPanel.add(completeButton);
        add(buttonPanel, BorderLayout.SOUTH);



        // Load orders initially
        loadOrders();

        back_to_home.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new VendorHome();
            }
        });

        // Refresh button action
        refreshButton.addActionListener(e -> loadOrders());

        // Mark order as completed
        completeButton.addActionListener(e -> markOrderCompleted());

        setVisible(true);
    }

    private void loadOrders() {
        List<String> orders = readOrdersFromFile("orders.txt");
        orderList.setText("");

        if (orders.isEmpty()) {
            orderList.append("No orders placed yet.");
        } else {
            for (String order : orders) {
                orderList.append(order + "\n");
            }
        }
    }

    private List<String> readOrdersFromFile(String filename) {
        List<String> orders = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                orders.add(line);
            }
        } catch (IOException e) {
            System.out.println("Error reading orders file: " + e.getMessage());
        }
        return orders;
    }

    private void markOrderCompleted() {
        List<String> orders = readOrdersFromFile("orders.txt");

        if (orders.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No orders to complete.");
            return;
        }

        String orderToComplete = JOptionPane.showInputDialog(this, "Enter Order ID to mark as completed:");
        if (orderToComplete == null || orderToComplete.trim().isEmpty()) {
            return;
        }

        boolean found = false;
        List<String> updatedOrders = new ArrayList<>();
        int revenueAmount = 5; // Fixed revenue per completed order

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("orders.txt"))) {
            for (String order : orders) {
                if (order.contains(orderToComplete) && order.contains("Pending")) {
                    order = order.replace("Pending", "Completed");
                    found = true;
                }
                updatedOrders.add(order);
                writer.write(order);
                writer.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating order status.");
        }

        if (found) {
            JOptionPane.showMessageDialog(this, "Order marked as completed! Revenue updated.");
            addRevenue(orderToComplete, revenueAmount);
        } else {
            JOptionPane.showMessageDialog(this, "Order ID not found or already completed.");
        }

        loadOrders();
    }

    private void addRevenue(String orderId, int amount) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("revenue.txt", true))) {
            writer.write(orderId + " - $" + amount);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error writing revenue file: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new OrderStatus();
    }
}
