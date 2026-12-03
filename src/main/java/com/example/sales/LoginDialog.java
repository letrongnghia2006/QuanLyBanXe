package com.example.sales;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginDialog extends JDialog {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private boolean succeeded;

    public LoginDialog(Frame parent) {
        super(parent, "Đăng nhập hệ thống", true);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints cs = new GridBagConstraints();
        cs.fill = GridBagConstraints.HORIZONTAL;
        cs.insets = new Insets(10, 10, 10, 10);

        // Thành phần giao diện
        JLabel lblUsername = new JLabel("Tên đăng nhập: ");
        cs.gridx = 0; cs.gridy = 0; cs.gridwidth = 1;
        panel.add(lblUsername, cs);

        txtUsername = new JTextField(20);
        cs.gridx = 1; cs.gridy = 0; cs.gridwidth = 2;
        panel.add(txtUsername, cs);

        JLabel lblPassword = new JLabel("Mật khẩu: ");
        cs.gridx = 0; cs.gridy = 1; cs.gridwidth = 1;
        panel.add(lblPassword, cs);

        txtPassword = new JPasswordField(20);
        cs.gridx = 1; cs.gridy = 1; cs.gridwidth = 2;
        panel.add(txtPassword, cs);

        JButton btnLogin = new JButton("Đăng nhập");
        btnLogin.setBackground(new Color(41, 168, 224));
        btnLogin.setForeground(Color.BLACK);

        btnLogin.addActionListener((ActionEvent e) -> {
            // Kiểm tra đăng nhập (Bạn có thể thay bằng kiểm tra DB)
            if (getUsername().equals("admin") && getPassword().equals("123")) {
                succeeded = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Sai tên đăng nhập hoặc mật khẩu",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                txtUsername.setText("");
                txtPassword.setText("");
            }
        });

        JButton btnCancel = new JButton("Thoát");
        btnCancel.addActionListener(e -> System.exit(0));

        JPanel bp = new JPanel();
        bp.add(btnLogin);
        bp.add(btnCancel);

        getContentPane().add(panel, BorderLayout.CENTER);
        getContentPane().add(bp, BorderLayout.PAGE_END);

        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    public String getUsername() { return txtUsername.getText().trim(); }
    public String getPassword() { return new String(txtPassword.getPassword()); }
    public boolean isSucceeded() { return succeeded; }
}