package Food_Management_System;

import javax.swing.*;
import java.awt.*;

public class CustomerReview extends JFrame {
    CustomerReview(){
        setTitle("Vendor-customer Review");
        setSize(500, 450);
        setLocationRelativeTo(null); // Center the window
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(3, 45, 48));
        setLayout(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        new CustomerReview();
    }
}
