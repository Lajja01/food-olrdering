package Food_Management_System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class AddUser extends JFrame {
    private JTextField nameField, ageField, emailField, positionField;
    private JRadioButton maleRadio, femaleRadio, otherRadio;
    private JButton addButton, removeButton, backButton;
    private static final String FILE_PATH = "users.txt"; // File to store user data

    AddUser() {
        setTitle("Admin - Add User");
        setSize(500, 450);
        setLocationRelativeTo(null); // Center the window
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(3, 45, 48));
        setLayout(null);

        JLabel titleLabel = new JLabel("Add User", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setBounds(100, 10, 300, 30);
        add(titleLabel);

        nameField = createTextField("Name:", 60);
        ageField = createTextField("Age:", 100);
        emailField = createTextField("Email:", 140);
        positionField = createTextField("Position:", 220);
        addGenderOptions();

        addButton = createButton("Add User", 50, 270);
        removeButton = createButton("Remove User", 180, 270);
        backButton = createButton("Back", 330, 270);


        addButton.addActionListener(e -> addUser());
        removeButton.addActionListener(e -> removeUser());
        backButton.addActionListener(e -> {
            dispose(); // Close current frame
            new AdminHome(); // Open AdminHome frame
        });

        setVisible(true);
    }

    private JTextField createTextField(String label, int y) {
        JLabel jLabel = new JLabel(label);
        jLabel.setForeground(Color.WHITE);
        jLabel.setBounds(50, y, 100, 25);
        jLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        add(jLabel);

        JTextField textField = new JTextField();
        textField.setBounds(150, y, 250, 25);
        textField.setBackground(new Color(26, 104, 110));
        textField.setForeground(Color.WHITE);
        textField.setFont(new Font("Tahoma", Font.BOLD, 14));
        add(textField);

        return textField;
    }

    private void addGenderOptions() {
        JLabel genderLabel = new JLabel("Gender:");
        genderLabel.setForeground(Color.WHITE);
        genderLabel.setBounds(50, 180, 100, 25);
        genderLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        add(genderLabel);

        maleRadio = new JRadioButton("Male");
        femaleRadio = new JRadioButton("Female");
        otherRadio = new JRadioButton("Other");

        maleRadio.setBounds(150, 180, 70, 25);
        femaleRadio.setBounds(230, 180, 80, 25);
        otherRadio.setBounds(320, 180, 80, 25);

        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(maleRadio);
        genderGroup.add(femaleRadio);
        genderGroup.add(otherRadio);

        add(maleRadio);
        add(femaleRadio);
        add(otherRadio);
    }

    private JButton createButton(String text, int x, int y) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 120, 30);
        button.setBackground(Color.BLACK);
        button.setForeground(Color.WHITE);
        add(button);
        return button;
    }

    private void addUser() {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String email = emailField.getText().trim();
        String position = positionField.getText().trim();
        String gender = getSelectedGender();

        if (name.isEmpty() || ageText.isEmpty() || email.isEmpty() || gender.isEmpty() || position.isEmpty()) {
            JOptionPane.showMessageDialog(null, "All fields must be filled!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int age = Integer.parseInt(ageText);
            if (age <= 0) {
                JOptionPane.showMessageDialog(null, "Age must be a positive number!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Please enter a valid number for age!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
            writer.write(name + "," + ageText + "," + email + "," + gender + "," + position);
            writer.newLine();
            JOptionPane.showMessageDialog(null, "User added successfully!");
            clearFields();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving user data!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeUser() {
        String nameToRemove = JOptionPane.showInputDialog("Enter the name of the user to remove:");
        if (nameToRemove == null || nameToRemove.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter a valid name!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<String> users = new ArrayList<>();
        boolean found = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith(nameToRemove + ",")) {
                    users.add(line);
                } else {
                    found = true;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error reading user data!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!found) {
            JOptionPane.showMessageDialog(null, "User not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (String user : users) {
                writer.write(user);
                writer.newLine();
            }
            JOptionPane.showMessageDialog(null, "User removed successfully!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error updating user data!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getSelectedGender() {
        if (maleRadio.isSelected()) return "Male";
        if (femaleRadio.isSelected()) return "Female";
        if (otherRadio.isSelected()) return "Other";
        return "";
    }

    private void clearFields() {
        nameField.setText("");
        ageField.setText("");
        emailField.setText("");
        positionField.setText("");
        maleRadio.setSelected(false);
        femaleRadio.setSelected(false);
        otherRadio.setSelected(false);
    }

    public static void main(String[] args) {
        new AddUser();
    }
}
