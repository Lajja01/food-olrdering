package Food_Management_System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.util.ArrayList;

public class DeliveryHome extends JFrame {
    private DefaultListModel<String> taskListModel;
    private JList<String> taskList;
    private final File taskFile = new File("task_list.txt");
    private final File taskHistoryFile = new File("task_history.txt");
    private final File reviewFile = new File("customer_reviews.txt");
    private final File revenueFile = new File("revenue.txt");
    private final File foodRatingsFile = new File("food_ratings.txt");  // New file for food ratings
    private final File deliveryRatingsFile = new File("delivery_ratings.txt");  // New file for delivery ratings

    DeliveryHome() {
        setTitle("Delivery Home");
        setSize(700, 500);
        setLocation(400, 270);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(3, 45, 48));
        setLayout(null);

        JLabel title = new JLabel("Delivery Tasks");
        title.setBounds(250, 20, 250, 30);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Tahoma", Font.BOLD, 26));
        add(title);

        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        taskList.setBackground(new Color(26, 104, 110));
        taskList.setForeground(Color.WHITE);
        taskList.setFont(new Font("Tahoma", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBounds(50, 80, 600, 250);
        scrollPane.getViewport().setBackground(new Color(26, 104, 110));
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        add(scrollPane);

        JButton back_to_home = new JButton("Back");
        back_to_home.setBounds(50,50,100,25);
        back_to_home.setBackground(Color.black);
        back_to_home.setForeground(Color.WHITE);
//        back_to_home.addActionListener(this);
        add(back_to_home);

        // Buttons for actions
        add(createStyledButton("Accept Task", 50, 350, e -> updateTaskStatus("Accepted")));
        add(createStyledButton("Decline Task", 200, 350, e -> updateTaskStatus("Declined")));
        add(createStyledButton("Mark Completed", 350, 350, e -> updateTaskStatus("Completed")));
        add(createStyledButton("Refresh", 500, 350, e -> loadTasks()));

        add(createStyledButton("Task History", 50, 400, e -> displayHistory(taskHistoryFile, "Task History")));
        add(createStyledButton("Customer Reviews", 250, 400, e -> displayCustomerReviews())); // Updated to display reviews
        add(createStyledButton("Revenue Dashboard", 450, 400, e -> displayRevenue()));
        back_to_home.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new Entry();
            }
        });

        ensureFileExists(taskFile);
        ensureFileExists(taskHistoryFile);
        ensureFileExists(reviewFile);
        ensureFileExists(revenueFile);
        ensureFileExists(foodRatingsFile);  // Ensure file for food ratings exists
        ensureFileExists(deliveryRatingsFile);  // Ensure file for delivery ratings exists
        loadTasks();
        setVisible(true);
    }

    private JButton createStyledButton(String text, int x, int y, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 150, 30);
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

    private void loadTasks() {
        taskListModel.clear();
        List<String> tasks = readFile(taskFile);
        for (String task : tasks) {
            taskListModel.addElement(task);
        }
    }

    private void updateTaskStatus(String status) {
        int selectedIndex = taskList.getSelectedIndex();
        if (selectedIndex != -1) {
            String selectedTask = taskListModel.getElementAt(selectedIndex);
            saveToFile(taskHistoryFile, status + ": " + selectedTask);
            removeTask(selectedTask);
            if (status.equals("Completed")) {
                updateRevenue(5.00); // Example revenue per delivery
            }
            JOptionPane.showMessageDialog(this, "Task " + status + ": " + selectedTask);
        } else {
            JOptionPane.showMessageDialog(this, "Please select a task.");
        }
    }

    private void removeTask(String task) {
        List<String> tasks = readFile(taskFile);
        tasks.remove(task);
        writeFile(taskFile, tasks);
        loadTasks();
    }

    private void displayHistory(File file, String title) {
        List<String> history = readFile(file);
        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No " + title.toLowerCase() + " found.");
        } else {
            JOptionPane.showMessageDialog(this, title + ":\n" + String.join("\n", history));
        }
    }

    private void displayRevenue() {
        List<String> revenueData = readFile(revenueFile);
        double totalRevenue = revenueData.stream().mapToDouble(Double::parseDouble).sum();
        JOptionPane.showMessageDialog(this, "Total Revenue: $" + totalRevenue);
    }

    private void updateRevenue(double amount) {
        saveToFile(revenueFile, String.valueOf(amount));
    }

    // New method to display customer reviews
    private void displayCustomerReviews() {
        List<String> foodRatings = readFile(foodRatingsFile);
        List<String> deliveryRatings = readFile(deliveryRatingsFile);

        double avgFoodRating = calculateAverageRating(foodRatings);
        double avgDeliveryRating = calculateAverageRating(deliveryRatings);

        String message = "Food Rating: " + (avgFoodRating == 0 ? "No ratings yet" : String.format("%.2f", avgFoodRating) + "/10") +
                "\nDelivery Rating: " + (avgDeliveryRating == 0 ? "No ratings yet" : String.format("%.2f", avgDeliveryRating) + "/10");

        JOptionPane.showMessageDialog(this, message, "Customer Reviews", JOptionPane.INFORMATION_MESSAGE);
    }

    // Helper method to calculate the average rating
    private double calculateAverageRating(List<String> ratings) {
        if (ratings.isEmpty()) return 0;
        double total = 0;
        for (String rating : ratings) {
            try {
                total += Integer.parseInt(rating);
            } catch (NumberFormatException e) {
                // Skip invalid ratings
            }
        }
        return total / ratings.size();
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DeliveryHome::new);
    }
}
