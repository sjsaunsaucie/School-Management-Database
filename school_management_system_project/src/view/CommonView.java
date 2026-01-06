package view;

import java.awt.BorderLayout;
import java.awt.*;
import java.awt.event.ActionListener;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CommonView {

	// Creates a header panel with user info and logout button
	public static JPanel createHeaderPanel(String userFullName, String userRole, ActionListener logoutAction) {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// User info on left
		JLabel userLabel = new JLabel("Logged in as: " + userFullName + " (" + userRole + ")");
		userLabel.setFont(new Font("Arial", Font.BOLD, 14));

		// Logout button on right
		JButton logoutButton = new JButton("Logout");
		logoutButton.addActionListener(logoutAction);

		panel.add(userLabel, BorderLayout.WEST);
		panel.add(logoutButton, BorderLayout.EAST);

		return panel;
	}

	// Creates a JTable with sorting and filtering abilities
	public static JTable createSortableTable(String[] columns, Object[][] data) {
		// Creates a table model with specified data and columns
		DefaultTableModel model = new DefaultTableModel(data, columns) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		JTable table = new JTable(model); // Create table with model
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Allow only one row to be selected
		table.setAutoCreateRowSorter(true); // enable automatic sorting when column headers are clicked
		table.getTableHeader().setReorderingAllowed(false); // Users cannot modify columns

		return table;
	}

	// Creates standard button panel with consistent styling
	public static JPanel createButtonPanel() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // FlowLayout for buttons
		panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5)); // Padding on all sides
		return panel;
	}

	// Creates confirmation dialog with custom message
	public static boolean confirmationInput(Component parent, String message, String title) {
		// Shows a yes or no dialog
		int result = JOptionPane.showConfirmDialog(parent, message, title, JOptionPane.YES_NO_OPTION,
				JOptionPane.QUESTION_MESSAGE);
		return result == JOptionPane.YES_OPTION; // Only returns true for yes
	}

	// Shows an error message
	public static void errorMessage(Component parent, String message, String title) {
		JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
	}

	// Shows a success message
	public static void successMessage(Component parent, String message, String title) {
		JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
	}
}
