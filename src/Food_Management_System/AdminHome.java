package Food_Management_System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.util.ArrayList;

public class AdminHome extends JFrame {
    private JComboBox<String> userTypeBox;
    private JTextField usernameField, topUpField;
    private JTextArea notificationArea;
    private JPanel topUpRequestPanel; // To display top-up requests with buttons
    private final File newOrdersFile = new File("new_orders.txt");
    private final File topUpRequestsFile = new File("topup_requests.txt");
    private final File customerBalancesFile = new File("customer_balances.txt");

    AdminHome() {
        setTitle("Admin Home - Food Management System");
        setSize(450, 600);  // Increased size to fit top-up requests area
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(3, 45, 48));
        setLayout(null);

        JLabel titleLabel = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Tahomas", Font.BOLD, 20));
        titleLabel.setBounds(70, 20, 300, 30);
        add(titleLabel);

        JLabel regLabel = new JLabel("User Registration:");
        regLabel.setBounds(50, 70, 150, 20);
        regLabel.setFont(new Font("Tahomas", Font.BOLD, 16));
        regLabel.setForeground(Color.WHITE);
        add(regLabel);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        userLabel.setBounds(50, 110, 100, 20);
        userLabel.setFont(new Font("Tahomas", Font.BOLD, 15));
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(150, 110, 230, 25);
        usernameField.setBackground(new Color(26, 104, 110));
        usernameField.setForeground(Color.WHITE);
        usernameField.setFont(new Font("Thomas", Font.BOLD, 14));
        add(usernameField);

        JLabel typeLabel = new JLabel("User Type:");
        typeLabel.setForeground(Color.WHITE);
        typeLabel.setBounds(50, 140, 100, 20);
        typeLabel.setFont(new Font("Tahomas", Font.BOLD, 14));
        add(typeLabel);

        String[] userTypes = {"Customer", "Vendor", "Delivery"};
        userTypeBox = new JComboBox<>(userTypes);
        userTypeBox.setBounds(150, 140, 230, 25);
        userTypeBox.setBackground(new Color(26, 104, 110));
        userTypeBox.setForeground(Color.WHITE);
        userTypeBox.setFont(new Font("Tahomas", Font.BOLD, 14));
        add(userTypeBox);

        JButton registerButton = new JButton("Register");
        registerButton.setBounds(150, 180, 100, 30);
        registerButton.setBackground(Color.BLACK);
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Tahomas", Font.BOLD, 14));
        add(registerButton);

        JButton addButton = new JButton("Add User");
        addButton.setBounds(270, 180, 100, 30);addButton.setFont(new Font("Tahomas", Font.BOLD, 14));
        addButton.setBackground(Color.BLACK);
        addButton.setForeground(Color.WHITE);
        add(addButton);

        JLabel topUpLabel = new JLabel("Top-Up Customer:");
        topUpLabel.setForeground(Color.WHITE);
        topUpLabel.setBounds(50, 230, 150, 20);
        topUpLabel.setFont(new Font("Tahomas", Font.BOLD, 16));
        add(topUpLabel);

        JButton topupRequestButton = new JButton("Top-Up Requests");
        topupRequestButton.setBackground(new Color(26,104,110));
        topupRequestButton.setBounds(50, 260, 200, 30);
        topupRequestButton.setForeground(Color.WHITE);
        add(topupRequestButton);

        JButton back_to_home = new JButton("Back");
        back_to_home.setBounds(50,500,100,25);
        back_to_home.setBackground(Color.black);
        back_to_home.setForeground(Color.WHITE);
//        back_to_home.addActionListener(this);
        add(back_to_home);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddUser();
            }
        });

        topupRequestButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                displayTopUpRequests();  // Display top-up requests when button is clicked
            }
        });
       back_to_home.addActionListener(new ActionListener() {
           @Override
           public void actionPerformed(ActionEvent e) {
               new Entry();
           }
       });

        JLabel notificationLabel = new JLabel("New Orders Notifications:");
        notificationLabel.setForeground(Color.WHITE);
        notificationLabel.setBounds(50, 340, 200, 20);
        notificationLabel.setFont(new Font("Tahomas", Font.BOLD, 14));
        add(notificationLabel);

        notificationArea = new JTextArea();
        notificationArea.setEditable(false);
        notificationArea.setBackground(new Color(26, 104, 110));
        notificationArea.setForeground(Color.WHITE);
        notificationArea.setFont(new Font("Tahoma", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(notificationArea);
        scrollPane.setBounds(50, 370, 350, 120);
        scrollPane.getViewport().setBackground(new Color(26, 104, 110));
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        add(scrollPane);

        // Panel to hold top-up request buttons
        topUpRequestPanel = new JPanel();
        topUpRequestPanel.setLayout(new BoxLayout(topUpRequestPanel, BoxLayout.Y_AXIS));
        topUpRequestPanel.setBackground(new Color(26, 104, 110));

        setVisible(true);
    }

    // Method to display orders
    private void displayOrders() {
        List<String> orders = readFile(newOrdersFile);
        if (!orders.isEmpty()) {
            StringBuilder orderText = new StringBuilder();
            for (String order : orders) {
                orderText.append(order).append("\n");
            }
            notificationArea.setText(orderText.toString());
        } else {
            notificationArea.setText("No new orders.");
        }
    }

    // Method to display top-up requests
    private void displayTopUpRequests() {
        List<String> requests = readFile(topUpRequestsFile);
        topUpRequestPanel.removeAll();  // Clear the panel before adding updated buttons

        if (!requests.isEmpty()) {
            for (String request : requests) {
                String[] parts = request.split(" - ");
                String username = parts[0];
                double topUpAmount = Double.parseDouble(parts[1]);

                // Create a panel for each request with Accept and Decline buttons
                JPanel requestPanel = new JPanel();
                requestPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
                requestPanel.setBackground(new Color(26, 104, 110));

                JLabel requestLabel = new JLabel("User: " + username + " - Amount: $" + topUpAmount);
                requestLabel.setForeground(Color.WHITE);
                requestPanel.add(requestLabel);

                // Accept Button
                JButton acceptButton = new JButton("Accept");
                acceptButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        acceptTopUpRequest(request);  // Pass the full request string here
                    }
                });
                requestPanel.add(acceptButton);

                // Decline Button
                JButton declineButton = new JButton("Decline");
                declineButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        declineTopUpRequest(request);  // Pass the full request string here
                    }
                });
                requestPanel.add(declineButton);

                topUpRequestPanel.add(requestPanel);
            }
        } else {
            JLabel noRequestsLabel = new JLabel("No top-up requests.");
            noRequestsLabel.setForeground(Color.WHITE);
            topUpRequestPanel.add(noRequestsLabel);
        }

        topUpRequestPanel.revalidate();  // Revalidate and repaint to reflect the changes
        topUpRequestPanel.repaint();
    }

    // Method to accept a top-up request and update the balance
    private void acceptTopUpRequest(String requestMessage) {
        String[] parts = requestMessage.split(" - ");
        String username = parts[0];
        double topUpAmount = Double.parseDouble(parts[1]);

        // Read current customer balances from the file
        List<String> balances = readFile(customerBalancesFile);
        boolean updated = false;

        for (int i = 0; i < balances.size(); i++) {
            String balanceRecord = balances.get(i);
            if (balanceRecord.startsWith(username)) {
                String[] balanceParts = balanceRecord.split(" - ");
                double currentBalance = Double.parseDouble(balanceParts[1]);
                balances.set(i, username + " - " + (currentBalance + topUpAmount));
                updated = true;
                break;
            }
        }

        if (!updated) {
            balances.add(username + " - " + topUpAmount);
        }

        writeFile(customerBalancesFile, balances);  // Update the balance file

        // Now, remove the request from the top-up requests file
        declineTopUpRequest(requestMessage);  // Automatically decline the request after accepting it

        JOptionPane.showMessageDialog(this, "Top-Up Request accepted for " + username);
    }

    // Method to decline a top-up request
    private void declineTopUpRequest(String requestToRemove) {
        List<String> requests = readFile(topUpRequestsFile);
        requests.remove(requestToRemove);  // Remove the request from the list
        writeFile(topUpRequestsFile, requests);  // Update the top-up requests file
        displayTopUpRequests();  // Refresh the top-up request panel
    }

    // Read the content of a file into a List of Strings
    private List<String> readFile(File file) {
        try {
            return Files.readAllLines(file.toPath());
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    // Write content to a file
    private void writeFile(File file, List<String> content) {
        try {
            Files.write(file.toPath(), content);
        } catch (IOException ignored) {}
    }


    public static void main(String[] args) {
        new AdminHome();
    }
}
