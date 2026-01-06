package view;

import controller.AuthController;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AuthView extends JFrame {
	// Instance fields
	private AuthController authController;
	private JPanel mainPanel, topPanel, middlePanel, bottomPanel;
	private JTextField emailField;
	private JPasswordField passwordField;
	private JLabel titleLabel, passwordLabel, emailLabel;
	private JButton loginButton, resetButton;

	// Constructor to initialize window
	public AuthView() {
		authController = new AuthController();

		setTitle("School Management System Login");
		setSize(400, 200);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null); // Center on screen

		setLayout(new BorderLayout());

		createTopPanel();
		createMiddlePanel();
		createBottomPanel();

		// Add panels to the main frame
		add(topPanel, BorderLayout.NORTH);
		add(middlePanel, BorderLayout.CENTER);
		add(bottomPanel, BorderLayout.SOUTH);

		setVisible(true);
		pack();
	}

	// Creates the top panel of window and stores components to display
	private void createTopPanel() {
		topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
		topPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

		titleLabel = new JLabel("School Management System");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

		topPanel.add(titleLabel);
	}

	// Method for middle panel, containing the login form fields
	private void createMiddlePanel() {
		middlePanel = new JPanel(new GridLayout(2, 2, 5, 5));

		// Initialize the text fields
		emailField = new JTextField();
		passwordField = new JPasswordField();
		
		JLabel emailLabel = new JLabel("Email: ");
		JLabel passwordLabel = new JLabel("Password: ");
		// For larger font
		emailLabel.setFont(new Font("Arial", Font.PLAIN, 15));
		passwordLabel.setFont(new Font("Arial", Font.PLAIN, 15));
		
		// Add to middle panel
		middlePanel.add(emailLabel);
		middlePanel.add(emailField);
		middlePanel.add(passwordLabel);
		middlePanel.add(passwordField);
	}

	// Bottom panel with login and reset buttons
	private void createBottomPanel() {
		bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
		bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
		// Login button and action listener for button
		loginButton = new JButton("Login");
		loginButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				handleLogin();
			}
		});
		// Reset button and action listener
		resetButton = new JButton("Reset");
		resetButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				emailField.setText("");
				passwordField.setText("");
				emailField.requestFocus();
			}
		});
		// Add buttons to panel
		bottomPanel.add(loginButton);
		bottomPanel.add(resetButton);
	}

	// Method to handle user login
	private void handleLogin() {
		String email = emailField.getText().trim();
		String password = new String(passwordField.getPassword());

		// Input validation
		if (email.isEmpty() || password.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Email and password cannot be empty.", "Login Error",
					JOptionPane.ERROR_MESSAGE);
			return;
		}
		// Authenticate user
		boolean success = authController.authenticate(email, password);
		if (success) {
			User user = authController.getCurrentUser();
			dispose(); // Close the login window

			// Open appropriate view based on user role
			switch (user.getRoleType()) {
			case "admin":
				new AdminView(authController);
				break;
			case "teacher":
				new TeacherView(authController);
				break;
			case "student":
				new StudentView(authController);
				break;
			default:
				JOptionPane.showMessageDialog(null, "Unknown user role: " + user.getRoleType(), "Role Error",
						JOptionPane.ERROR_MESSAGE);
				// Reopen login window if there's a role issue
				new AuthView();
			}
		}
		// Catch errors of invalid email or password when logging in
		else {
			JOptionPane.showMessageDialog(this, "Invalid email or password. Please try again.", "Authentication Failed",
					JOptionPane.ERROR_MESSAGE);
			passwordField.setText(""); // reset the fields
			passwordField.requestFocus();
		}
	}
}
