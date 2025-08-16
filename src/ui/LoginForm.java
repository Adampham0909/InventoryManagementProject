package ui;

import dao.UserDAO;

import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnRegister, btnExit;

    public interface OnLoginSuccess {
        void openMainMenu(String username);
    }

    private OnLoginSuccess callback;

    public LoginForm(OnLoginSuccess callback) {
        this.callback = callback;
        setTitle("Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        txtUsername = new JTextField(18);
        txtPassword = new JPasswordField(18);
        btnLogin = new JButton("Login");
        btnRegister = new JButton("Register");
        btnExit = new JButton("Exit");

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,6,6,6);
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx=0; gc.gridy=0; form.add(new JLabel("Username:"), gc);
        gc.gridx=1; form.add(txtUsername, gc);
        gc.gridx=0; gc.gridy=1; form.add(new JLabel("Password:"), gc);
        gc.gridx=1; form.add(txtPassword, gc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnRegister);
        buttons.add(btnLogin);
        buttons.add(btnExit);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);

        // actions
        btnExit.addActionListener(e -> System.exit(0));

        btnRegister.addActionListener(e -> {
            RegisterForm dlg = new RegisterForm(this, username -> txtUsername.setText(username));
            dlg.setVisible(true);
        });

        btnLogin.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(btnLogin);
    }

    private void doLogin() {
        String u = txtUsername.getText().trim();
        String p = new String(txtPassword.getPassword());

        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Username and Password.");
            return;
        }
        try {
            UserDAO dao = new UserDAO();
            if (dao.checkLogin(u, p)) {
                JOptionPane.showMessageDialog(this, "Login successful!");
                if (callback != null) {
                    dispose();
                    callback.openMainMenu(u);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Wrong username or password.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new LoginForm(username -> new MainMenuForm(/* Can pass username if needed */).setVisible(true))
                .setVisible(true)
        );
    }
}
