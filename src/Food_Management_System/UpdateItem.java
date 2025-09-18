package Food_Management_System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class UpdateItem extends JFrame {
    private JTextField foodNameField, priceField;
    private JButton addButton, deleteButton,back_to_home;
    private DefaultListModel<String> foodListModel;
    private JList<String> foodList;
    private File foodFile = new File("food_menu.txt");

    UpdateItem() {
        setTitle("Vendor Panel - Manage Food Menu");
        setSize(450, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(3,45,48));
        setLayout(null);

        JLabel title = new JLabel("Manage Food Menu");
        title.setBounds(140, 10, 200, 30);
        title.setFont(new Font("Tahoma", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        add(title);

        JLabel nameLabel = new JLabel("Food Name:");
        nameLabel.setBounds(30, 50, 100, 30);
        nameLabel.setForeground(Color.WHITE);
        add(nameLabel);

        foodNameField = new JTextField();
        foodNameField.setBounds(120, 50, 150, 30);
        foodNameField.setBackground(new Color (26,104,110));
        foodNameField.setForeground(Color.WHITE);
        add(foodNameField);

        JLabel priceLabel = new JLabel("Price:");
        priceLabel.setBounds(30, 90, 100, 30);
        priceLabel.setForeground(Color.WHITE);
        add(priceLabel);

        priceField = new JTextField();
        priceField.setBounds(120, 90, 150, 30);
        priceField.setBackground(new Color(26,104,110));
        priceField.setForeground(Color.WHITE);
        add(priceField);

        addButton = new JButton("Add Item");
        addButton.setBounds(280, 50, 120, 30);
        addButton.setForeground(Color.WHITE);
        addButton.setBackground(new Color(26,104,110));
        add(addButton);

        deleteButton = new JButton("Delete Item");
        deleteButton.setBounds(280, 90, 120, 30);
        deleteButton.setBackground(new Color(26,104,110));
        deleteButton.setForeground(Color.WHITE);
        add(deleteButton);

         back_to_home = new JButton("Back");
        back_to_home.setBounds(30,370,100,30);
        back_to_home.setBackground(Color.black);
        back_to_home.setForeground(Color.WHITE);
//        back_to_home.addActionListener(this);
        add(back_to_home);

        back_to_home.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new VendorHome();
            }
        });

        foodListModel = new DefaultListModel<>();
        foodList = new JList<>(foodListModel);
        loadFoodItems();

        JScrollPane scrollPane = new JScrollPane(foodList);
        scrollPane.setBounds(30, 140, 370, 220);
        add(scrollPane);

        addButton.addActionListener(e -> addFoodItem());
        deleteButton.addActionListener(e -> deleteFoodItem());

        setVisible(true);
    }

    private void addFoodItem() {
        String foodItem = foodNameField.getText().trim();
        String priceText = priceField.getText().trim();

        // Validate input
        if (foodItem.isEmpty() || priceText.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Food name and price cannot be empty.");
            return;
        }

        // Ensure price is a valid number
        if (!priceText.matches("\\d+(\\.\\d{1,2})?")) {
            JOptionPane.showMessageDialog(null, "Please enter a valid price (e.g., 5 or 5.99)");
            return;
        }

        String menuItem = foodItem + " - $" + priceText;

        // Prevent duplicate entries
        if (foodListModel.contains(menuItem)) {
            JOptionPane.showMessageDialog(null, "This food item already exists in the menu.");
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(foodFile, true))) {
            bw.write(menuItem);
            bw.newLine();
            foodListModel.addElement(menuItem);  // Update UI List
            foodNameField.setText("");
            priceField.setText("");
            JOptionPane.showMessageDialog(null, "Food item added: " + menuItem);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error adding food item.");
        }
    }

    private void deleteFoodItem() {
        int selectedIndex = foodList.getSelectedIndex();
        if (selectedIndex != -1) {
            String selectedItem = foodListModel.getElementAt(selectedIndex);
            foodListModel.remove(selectedIndex); // Remove from UI
            removeItemFromFile(selectedItem);
            JOptionPane.showMessageDialog(null, "Deleted: " + selectedItem);
        } else {
            JOptionPane.showMessageDialog(null, "Please select an item to delete.");
        }
    }

    private void removeItemFromFile(String itemToRemove) {
        List<String> updatedMenu = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(foodFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.equals(itemToRemove)) {
                    updatedMenu.add(line);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error reading food menu.");
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(foodFile))) {
            for (String menuItem : updatedMenu) {
                bw.write(menuItem);
                bw.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error updating food menu.");
        }
    }

    private void loadFoodItems() {
        foodListModel.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(foodFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                foodListModel.addElement(line);
            }
        } catch (IOException e) {
            System.out.println("No menu found.");
        }
    }

    public static void main(String[] args) {
        new UpdateItem();
    }
}
