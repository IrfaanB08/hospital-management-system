package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;
import java.awt.BorderLayout;
import model.User;
import service.UserManager;

public class LoginFrame extends JFrame implements ActionListener {
    private JTextField username;
    private JPasswordField password;

    public LoginFrame() {
        Ui.Form form = new Ui.Form();
        username = form.field("Username", "");
        password = form.password("Password");
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(form, BorderLayout.CENTER);
        JPanel buttons = new JPanel();
        buttons.add(Ui.button("Login", "login", this));
        buttons.add(Ui.button("Register as Patient", "registerAsPatient", this));
        panel.add(buttons, BorderLayout.SOUTH);
        Ui.open(this, "APU Medical Centre - Login", panel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        try {
            String command = event.getActionCommand();
            if (command.equals("login")) login();
            else if (command.equals("registerAsPatient")) registerAsPatient();
        } catch (RuntimeException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Please check", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void login() {
        User user = new UserManager().login(Ui.text(username), new String(password.getPassword()));
        Ui.require(user != null, "Incorrect login details or inactive account.");
        new Dashboard(user);
        dispose();
    }

    private void registerAsPatient() {
        AccountWindow.register(this);
    }

}
