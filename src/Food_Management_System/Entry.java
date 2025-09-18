package Food_Management_System;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
public class Entry extends JFrame implements ActionListener{
    JTextField Text1;
    JButton button1,button2, button3;
    JPasswordField Text2;


    Entry(){
        setLayout(null);
        JLabel label = new JLabel("User Name:");
        label.setBounds(40,40,101,30);
        label.setFont(new Font("Tahomas",Font.BOLD,16));
        label.setForeground(Color.white);
        add(label);


         Text1 = new JTextField();
        Text1.setBounds(150,40,250,30);
        Text1.setFont(new Font("Tahomas",Font.PLAIN,16));
        Text1.setForeground(Color.WHITE);
        Text1.setBackground(new Color(26,104,110));
        add(Text1);

        JLabel label2 = new JLabel("Password:");
        label2.setBounds(40,100,100,30);
        label2.setFont(new Font("Tahomas",Font.BOLD,16));
        label2.setForeground(Color.WHITE);
        label2.setBackground(new Color(26,104,110));
        add(label2);

         Text2= new JPasswordField();
        Text2.setBounds(150,100,250,30);
        Text2.setFont(new Font("Tahomas",Font.PLAIN,16));
        Text2.setForeground(Color.WHITE);
        Text2.setBackground(new Color(26,104,110));
        add(Text2);

         button1 = new JButton("Login");
        button1.setBounds(150,151,100,30);
        button1.setForeground(Color.white);
        button1.setBackground(Color.black);
        button1.addActionListener(this);
        add(button1);

         button2 = new JButton("Clear");
        button2.setBounds(270,151,100,30);
        button2.setForeground(Color.white);
        button2.setBackground(Color.black);
        button2.addActionListener(this);
        add(button2);

         button3 = new JButton("Exit");
        button3.setBounds(213,191,100,30);
        button3.setForeground(Color.white);
        button3.setBackground(Color.black);
         button3.addActionListener(this);
        add(button3);

    setSize(500,300);
    setLocation(400,270);
    setVisible(true);
    getContentPane().setBackground(new Color(3,45,48));

    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == button1) {
            String username = Text1.getText();
            String password = new String(Text2.getPassword());

            // Hardcoded username & password for login
            if (username.equals("admin") && password.equals("12345")) {
                JOptionPane.showMessageDialog(this, "Login Successful as Admin!", "Success", JOptionPane.INFORMATION_MESSAGE);
                // Here, you can open a new window or proceed to the next part of your system
                new AdminHome();

                // Close the login window
                this.dispose();
            }
            else if (username.equals("vendor") && password.equals("12345")){
                JOptionPane.showMessageDialog(this,"Login Successful as Vendor!", "Success",JOptionPane.INFORMATION_MESSAGE);
                new VendorHome();

                this.dispose();
            }
            else if (username.equals("customer")&& password.equals("12345")){
                JOptionPane.showMessageDialog(this,"Login Successful as Customer!", "Success",JOptionPane.INFORMATION_MESSAGE);
                new CustomerHome();

                this.dispose();
            }
            else if (username.equals("delivery")&& password.equals("12345")){
                JOptionPane.showMessageDialog(this,"Login Successful as Delivery!","Sucess",JOptionPane.INFORMATION_MESSAGE);
                new DeliveryHome();

                this.dispose();
            }
            else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password!", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == button2) {
            Text1.setText("");
            Text2.setText("");
        } else {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new Entry();
    }
}
