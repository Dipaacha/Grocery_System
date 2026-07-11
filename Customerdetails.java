package Assignment.customer;

import javax.swing.*;
import java.awt.*;


public class Customerdetails extends JDialog {

    private JTextField nameField;
    private JTextField phoneField;
    private JTextArea addressArea;

    private boolean confirmed = false;

    public Customerdetails(Frame owner) {
        super(owner, "Delivery Details", true);

        setSize(420, 380);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("Enter Delivery Details", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 1, 5, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JPanel namePanel = new JPanel(new BorderLayout());
        namePanel.add(new JLabel("Full Name:"), BorderLayout.NORTH);
        nameField = new JTextField();
        namePanel.add(nameField, BorderLayout.CENTER);
        form.add(namePanel);

        JPanel phonePanel = new JPanel(new BorderLayout());
        phonePanel.add(new JLabel("Phone Number:"), BorderLayout.NORTH);
        phoneField = new JTextField();
        phonePanel.add(phoneField, BorderLayout.CENTER);
        form.add(phonePanel);

        JPanel addressPanel = new JPanel(new BorderLayout());
        addressPanel.add(new JLabel("Delivery Address:"), BorderLayout.NORTH);
        addressArea = new JTextArea(3, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressPanel.add(new JScrollPane(addressArea), BorderLayout.CENTER);
        form.add(addressPanel);

        add(form, BorderLayout.CENTER);

        JButton continueBtn = new JButton("Continue to Payment");
        continueBtn.addActionListener(e -> {

            if (nameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your name.");
                return;
            }
            if (phoneField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your phone number.");
                return;
            }
            if (addressArea.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your delivery address.");
                return;
            }

            confirmed = true;
            dispose();
        });

        JPanel bottom = new JPanel();
        bottom.add(continueBtn);
        add(bottom, BorderLayout.SOUTH);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getCustomerName() {
        return nameField.getText().trim();
    }

    public String getPhone() {
        return phoneField.getText().trim();
    }

    public String getAddress() {
        return addressArea.getText().trim();
    }
}