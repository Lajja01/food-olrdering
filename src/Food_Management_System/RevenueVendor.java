package Food_Management_System;

import javax.swing.*;
import java.awt.*;
import java.io.*;

public class RevenueVendor extends JFrame {
    private JLabel revenueLabel;
    private int totalRevenue;

    RevenueVendor() {
        setTitle("Vendor-Revenue");
        setSize(500, 450);
        setLocationRelativeTo(null); // Center the window
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(3, 45, 48));
        setLayout(null);

        JLabel titleLabel = new JLabel("Vendor Revenue", JLabel.CENTER);
        titleLabel.setBounds(100, 20, 300, 40);
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        add(titleLabel);

        revenueLabel = new JLabel("Total Revenue: $0", JLabel.CENTER);
        revenueLabel.setBounds(100, 100, 300, 40);
        revenueLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
        revenueLabel.setForeground(Color.WHITE);
        add(revenueLabel);

        loadRevenue();
        setVisible(true);
    }

    private void loadRevenue() {
        totalRevenue = 0;
        try (BufferedReader br = new BufferedReader(new FileReader("revenue.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    totalRevenue += Integer.parseInt(line);
                } catch (NumberFormatException ignored) {}
            }
        } catch (IOException e) {
            System.out.println("Error reading revenue file: " + e.getMessage());
        }
        revenueLabel.setText("Total Revenue: $" + totalRevenue);
    }

    public static void main(String[] args) {
        new RevenueVendor();
    }

    public void displayRevenue(String string, int totalRevenue) {
    }
}
