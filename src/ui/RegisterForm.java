package ui;

import dao.UserDAO;

import javax.swing.*;
import java.awt.*;

public class RegisterForm extends JDialog {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTextField txtUsername;
    private JPasswordField txtPassword, txtConfirm;
    private JButton btnRegister, btnCancel;

    public interface OnRegistered {
        void onSuccess(String username);
    }
    private OnRegistered callback;

    public RegisterForm(Frame owner, OnRegistered callback) {
        super(owner, "Register", true);
        this.callback = callback;
        initUI();
    }

    private void initUI() {
        txtUsername = new JTextField(18);
        txtPassword = new JPasswordField(18);
        txtConfirm  = new JPasswordField(18);
        btnRegister = new JButton("Register");
        btnCancel   = new JButton("Cancel");

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,6,6,6);
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx=0; gc.gridy=0; form.add(new JLabel("Username:"), gc);
        gc.gridx=1; form.add(txtUsername, gc);
        gc.gridx=0; gc.gridy=1; form.add(new JLabel("Password:"), gc);
        gc.gridx=1; form.add(txtPassword, gc);
        gc.gridx=0; gc.gridy=2; form.add(new JLabel("Confirm Password:"), gc);
        gc.gridx=1; form.add(txtConfirm, gc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnCancel);
        buttons.add(btnRegister);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(getOwner());

        btnCancel.addActionListener(e -> dispose());
        btnRegister.addActionListener(e -> doRegister());
        getRootPane().setDefaultButton(btnRegister);
    }

    private void doRegister() {
        String u = txtUsername.getText().trim();
        String p1 = new String(txtPassword.getPassword());
        String p2 = new String(txtConfirm.getPassword());

        if (u.isEmpty() || p1.isEmpty() || p2.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter complete information.");
            return;
        }
        if (!p1.equals(p2)) {
            JOptionPane.showMessageDialog(this, "Confirmation password does not match.");
            return;
        }
        if (p1.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters.");
            return;
        }

        try {
            UserDAO dao = new UserDAO();
            if (dao.usernameExists(u)) {
                JOptionPane.showMessageDialog(this, "Username already exists.");
                return;
            }
            if (dao.createUser(u, p1)) {
                JOptionPane.showMessageDialog(this, "Registration successful!");
                if (callback != null) callback.onSuccess(u);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
