package Food_Management_System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.util.ArrayList;

public class CustomerHome extends JFrame {
    private DefaultListModel<String> foodListModel;
    private JList<String> foodList;
    private final File foodFile = new File("food_menu.txt");
    private final File orderHistoryFile = new File("order_history.txt");
    private final File transactionHistoryFile = new File("transaction_history.txt");
    private final File parcelHistoryFile = new File("parcel_history.txt");
    private final File deliveryTasksFile = new File("task_list.txt");
    private final File newOrdersFile = new File("new_orders.txt");
    private final File customerBalanceFile = new File("customer_balance.txt");
    private final File topUpRequestsFile = new File("topup_requests.txt");

    // Balance label
    private JLabel balanceLabel;

    // Constructor
    CustomerHome() {
        setTitle("Customer Home");
        setSize(600, 550);
        setLocation(400, 270);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(3, 45, 48));
        setLayout(null);

        JLabel title = new JLabel("Food Menu");
        title.setBounds(200, 20, 250, 30);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Tahoma", Font.BOLD, 26));
        add(title);

        // Load balance from file and display it (read-only for customer)
        balanceLabel = new JLabel("Balance: $" + getCustomerBalance());
        balanceLabel.setBounds(50, 60, 200, 30);
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        add(balanceLabel);

        // "Request Top-Up" button next to the balance
        JButton requestTopUp = new JButton("Request Top-UP");
        requestTopUp.setForeground(Color.WHITE);
        requestTopUp.setBackground(new Color(26,104,110));
        requestTopUp.setBounds(350,60,150,30);
        add(requestTopUp);

        foodListModel = new DefaultListModel<>();
        foodList = new JList<>(foodListModel);
        foodList.setBackground(new Color(26, 104, 110));
        foodList.setForeground(Color.WHITE);
        foodList.setFont(new Font("Tahoma", Font.BOLD, 14));

        JButton back_to_home = new JButton("<");
        back_to_home.setBounds(50,30,50,20);
        back_to_home.setBackground(new Color(3,45,48));
        back_to_home.setForeground(Color.WHITE);
//        back_to_home.addActionListener(this);
        add(back_to_home);

        JScrollPane scrollPane = new JScrollPane(foodList);
        scrollPane.setBounds(50, 100, 450, 250);
        scrollPane.getViewport().setBackground(new Color(26, 104, 110));
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        add(scrollPane);

        // Buttons
        add(createStyledButton("Place Order", 50, 380, e -> placeOrder()));
        add(createStyledButton("Cancel Order", 190, 380, e -> cancelOrder()));
        add(createStyledButton("Order History", 330, 380, e -> displayHistory(orderHistoryFile, "Order History")));
        add(createStyledButton("Transaction History", 50, 420, e -> displayHistory(transactionHistoryFile, "Transaction History")));
        add(createStyledButton("Refresh", 190, 420, e -> loadFoodItems()));
        add(createStyledButton("Parcel", 330, 420, e -> parcelFood()));

        // Rating buttons
        add(createStyledButton("Rate Food", 50, 460, e -> rateFood()));
        add(createStyledButton("Rate Delivery", 190, 460, e -> rateDelivery()));

        ensureFileExists(foodFile);
        ensureFileExists(orderHistoryFile);
        ensureFileExists(transactionHistoryFile);
        ensureFileExists(parcelHistoryFile);
        ensureFileExists(deliveryTasksFile);
        ensureFileExists(new File("food_ratings.txt"));
        ensureFileExists(new File("delivery_ratings.txt"));
        ensureFileExists(newOrdersFile);
        ensureFileExists(customerBalanceFile);
        ensureFileExists(topUpRequestsFile);

        loadFoodItems();
        setVisible(true);

        // Request Top-Up button action
        requestTopUp.addActionListener(e -> requestTopUp());
        back_to_home.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new Entry();
//                this.dispose();
            }
        });

    }

    private JButton createStyledButton(String text, int x, int y, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 130, 30);
        button.setBackground(new Color(26, 104, 110));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Tahoma", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.addActionListener(action);
        return button;
    }

    private void ensureFileExists(File file) {
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error creating file: " + file.getName(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void placeOrder() {
        int selectedIndex = foodList.getSelectedIndex();
        if (selectedIndex != -1) {
            String selectedItem = foodListModel.getElementAt(selectedIndex);

            // Ensure the customer has enough balance or provide cash payment option
            double customerBalance = getCustomerBalance();
            double itemPrice = getFoodItemPrice(selectedItem); // Assume you have a method to get item price

            if (customerBalance >= itemPrice) {
                // Place order and update the transaction history
                saveToFile(orderHistoryFile, selectedItem);
                saveToFile(transactionHistoryFile, "Ordered: " + selectedItem);
                appendToOrdersFile("Order ID: " + System.currentTimeMillis() + " | " + selectedItem + " | Pending");
                JOptionPane.showMessageDialog(this, "Order placed: " + selectedItem);
            } else {
                // If balance is insufficient, ask if the customer wants to pay with cash
                int response = JOptionPane.showConfirmDialog(this,
                        "Insufficient balance. Would you like to pay with cash?", "Payment Option",
                        JOptionPane.YES_NO_OPTION);

                if (response == JOptionPane.YES_OPTION) {
                    // Ask for cash payment
                    String cashInput = JOptionPane.showInputDialog(this, "Enter the amount of cash you will pay:");
                    if (cashInput != null && !cashInput.isEmpty()) {
                        try {
                            double cashAmount = Double.parseDouble(cashInput);
                            if (cashAmount >= itemPrice) {
                                // Customer has enough cash to pay
                                saveToFile(orderHistoryFile, selectedItem);
                                saveToFile(transactionHistoryFile, "Ordered: " + selectedItem + " (Paid with cash: $" + cashAmount + ")");
                                appendToOrdersFile("Order ID: " + System.currentTimeMillis() + " | " + selectedItem + " | Paid with cash | Pending");
                                JOptionPane.showMessageDialog(this, "Order placed with cash payment: " + selectedItem);
                            } else {
                                JOptionPane.showMessageDialog(this, "Insufficient cash. Order could not be placed.");
                            }
                        } catch (NumberFormatException e) {
                            JOptionPane.showMessageDialog(this, "Invalid input! Please enter a valid cash amount.");
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, "Payment canceled.");
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Order could not be placed due to insufficient balance or payment.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item to order.");
        }
    }

    private double getFoodItemPrice(String foodItem) {
        // Assuming you have some way of determining the price of the food item
        return 10.0;  // Example static price
    }

    private void appendToOrdersFile(String order) {
        try {
            Files.write(Paths.get("orders.txt"), (order + System.lineSeparator()).getBytes(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error writing to orders file.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelOrder() {
        List<String> orders = readFile(orderHistoryFile);
        int selectedIndex = foodList.getSelectedIndex();

        if (selectedIndex != -1 && !orders.isEmpty()) {
            String selectedItem = foodListModel.getElementAt(selectedIndex);
            orders.remove(selectedItem);
            writeFile(orderHistoryFile, orders);
            saveToFile(transactionHistoryFile, "Canceled: " + selectedItem);
            JOptionPane.showMessageDialog(this, "Order canceled: " + selectedItem);
        } else {
            JOptionPane.showMessageDialog(this, "No order to cancel or invalid selection.");
        }
    }

    private void parcelFood() {
        int selectedIndex = foodList.getSelectedIndex();
        if (selectedIndex != -1) {
            String selectedItem = foodListModel.getElementAt(selectedIndex);
            saveToFile(parcelHistoryFile, selectedItem);
            saveToFile(transactionHistoryFile, "Parceled: " + selectedItem);
            saveToFile(deliveryTasksFile, "Task: " + selectedItem);
            JOptionPane.showMessageDialog(this, "Parcel requested for: " + selectedItem);
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item to parcel.");
        }
    }

    private void loadFoodItems() {
        foodListModel.clear();
        List<String> items = readFile(foodFile);
        for (String item : items) {
            foodListModel.addElement(item);
        }
    }

    private void displayHistory(File file, String title) {
        List<String> history = readFile(file);
        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No " + title.toLowerCase() + " found.");
        } else {
            JOptionPane.showMessageDialog(this, title + ":\n" + String.join("\n", history));
        }
    }

    private List<String> readFile(File file) {
        List<String> lines = new ArrayList<>();
        try {
            lines = Files.readAllLines(file.toPath());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + file.getName(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
        return lines;
    }

    private void saveToFile(File file, String content) {
        try {
            Files.write(file.toPath(), (content + System.lineSeparator()).getBytes(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error writing to file: " + file.getName(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void writeFile(File file, List<String> content) {
        try {
            Files.write(file.toPath(), content);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating file: " + file.getName(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rateFood() {
        String input = JOptionPane.showInputDialog(this, "Rate the food (1 to 10):");
        if (input != null && !input.isEmpty()) {
            try {
                int rating = Integer.parseInt(input);
                if (rating >= 1 && rating <= 10) {
                    saveToFile(new File("food_ratings.txt"), String.valueOf(rating));
                    JOptionPane.showMessageDialog(this, "Food rated: " + rating + "/10");
                } else {
                    JOptionPane.showMessageDialog(this, "Please enter a rating between 1 and 10.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid input! Please enter a number between 1 and 10.");
            }
        }
    }

    private void rateDelivery() {
        String input = JOptionPane.showInputDialog(this, "Rate the delivery (1 to 10):");
        if (input != null && !input.isEmpty()) {
            try {
                int rating = Integer.parseInt(input);
                if (rating >= 1 && rating <= 10) {
                    saveToFile(new File("delivery_ratings.txt"), String.valueOf(rating));
                    JOptionPane.showMessageDialog(this, "Delivery rated: " + rating + "/10");
                } else {
                    JOptionPane.showMessageDialog(this, "Please enter a rating between 1 and 10.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid input! Please enter a number between 1 and 10.");
            }
        }
    }

    private void requestTopUp() {
        String input = JOptionPane.showInputDialog(this, "Enter amount to top-up:");
        if (input != null && !input.isEmpty()) {
            try {
                double amount = Double.parseDouble(input);
                if (amount > 0) {
                    // Save the request to a file for the admin to approve
                    saveTopUpRequest(amount);

                    // Notify the admin about the new top-up request
                    notifyAdmin(amount);

                    JOptionPane.showMessageDialog(this, "Top-up request submitted. Waiting for admin approval.");
                } else {
                    JOptionPane.showMessageDialog(this, "Please enter a valid amount.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid input! Please enter a valid number.");
            }
        }
    }

    private void saveTopUpRequest(double amount) {
        try {
            Files.write(topUpRequestsFile.toPath(), ("Request for $" + amount + System.lineSeparator()).getBytes(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error submitting top-up request.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper function to get the current balance (for display)
    private double getCustomerBalance() {
        double balance = 0;
        try {
            List<String> balanceLines = Files.readAllLines(customerBalanceFile.toPath());
            if (!balanceLines.isEmpty()) {
                balance = Double.parseDouble(balanceLines.get(0)); // Assuming balance is stored in the first line
            }
        } catch (IOException | NumberFormatException e) {
            // If there is an error, return a default balance
            balance = 0;
        }
        return balance;
    }


    // Notify admin about the top-up request
    private void notifyAdmin(double amount) {
        try {
            String notification = "New top-up request for $" + amount + " from a customer.";
            Files.write(newOrdersFile.toPath(), (notification + System.lineSeparator()).getBytes(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error notifying admin.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(CustomerHome::new);
    }
}
