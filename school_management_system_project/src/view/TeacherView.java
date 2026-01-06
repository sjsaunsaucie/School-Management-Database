package view;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.awt.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import controller.AuthController;
import controller.TeacherController;
import model.Course;
import model.Message;
import model.User;

public class TeacherView extends JFrame {

	private AuthController authController;
	private TeacherController teacherController;
	private int currentTeacherId;

	// User interface components
	private JPanel mainPanel;
	private JTabbedPane tabbedPane;
	private JTable coursesTable, studentsTable, messagesTable;
	private JComboBox<String> courseDropdown;
	private JTextArea messageResponseArea;
	private JButton respondButton, refreshButton, logoutButton;

	// Method to setup window
	public TeacherView(AuthController authController) {
		this.authController = authController;
		this.teacherController = new TeacherController();
		this.currentTeacherId = authController.getCurrentUser().getId();

		setTitle("Teacher Dashboard - School Management System");
		setSize(800, 600);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		initializeComponents();
		loadTeacherData();

		setVisible(true);
	}

	// Method to initialize components of window for layout
	private void initializeComponents() {
		// Main layout
		mainPanel = new JPanel(new BorderLayout());
		// Create tabbed pane for the different sections/functionality
		tabbedPane = new JTabbedPane();
		// Courses panel
		JPanel coursesPanel = createCoursesPanel();
		tabbedPane.addTab("My Courses", coursesPanel);
		// Students panel
		JPanel studentsPanel = createStudentsPanel();
		tabbedPane.addTab("Enrolled Students", studentsPanel);
		// Messages panel
		JPanel messagesPanel = createMessagesPanel();
		tabbedPane.addTab("Messages", messagesPanel);
		// Header with user info and logout
		JPanel headerPanel = createHeaderPanel();

		mainPanel.add(headerPanel, BorderLayout.NORTH);
		mainPanel.add(tabbedPane, BorderLayout.CENTER);

		add(mainPanel);
	}

	// Method for the headerPanel to maintain user info and logout button
	private JPanel createHeaderPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		// Teacher info on the left
		JLabel teacherLabel = new JLabel("Logged in as: " + authController.getCurrentUser().getFirstName() + " "
				+ authController.getCurrentUser().getLastName() + " (Teacher)");
		teacherLabel.setFont(new Font("Arial", Font.BOLD, 14));

		// Logout button on the right
		logoutButton = new JButton("Logout");
		logoutButton.addActionListener(e -> {
			authController.logout();
			dispose();
			new AuthView();
		});

		panel.add(teacherLabel, BorderLayout.WEST);
		panel.add(logoutButton, BorderLayout.EAST);

		return panel;
	}

	// Method to create the courses panel
	private JPanel createCoursesPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Table for courses
		String[] columns = { "Course Code", "Course Name", "Description", "Max Capacity", "Status" };
		DefaultTableModel model = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		coursesTable = new JTable(model);
		JScrollPane scrollPane = new JScrollPane(coursesTable); // For tables with large amount of data

		// Refresh button
		refreshButton = new JButton("Refresh Courses");
		refreshButton.addActionListener(e -> loadCourses());

		panel.add(scrollPane, BorderLayout.CENTER);
		panel.add(refreshButton, BorderLayout.SOUTH);

		return panel;
	}

	// Method for creating the student panel
	private JPanel createStudentsPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Course selection
		JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		selectionPanel.add(new JLabel("Select Course:"));
		courseDropdown = new JComboBox<>(); // Combo box for course selections
		// Action listener for selected course items
		courseDropdown.addActionListener(e -> {
			if (courseDropdown.getSelectedItem() != null) {
				String courseCode = courseDropdown.getSelectedItem().toString().split(" - ")[0];
				loadStudentsForCourse(courseCode);
			}
		});
		selectionPanel.add(courseDropdown);

		// Table for students
		String[] columns = { "Student ID", "First Name", "Last Name", "Email" };
		DefaultTableModel model = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		studentsTable = new JTable(model);
		JScrollPane scrollPane = new JScrollPane(studentsTable);

		panel.add(selectionPanel, BorderLayout.NORTH);
		panel.add(scrollPane, BorderLayout.CENTER);

		return panel;
	}

	// Method for creating the messages Panel
	private JPanel createMessagesPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Table for messages
		String[] columns = { "ID", "From", "Course", "Subject", "Message", "Status" };
		DefaultTableModel model = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		messagesTable = new JTable(model);
		JScrollPane scrollPane = new JScrollPane(messagesTable);
		// Shows full message when clicked upon
		messagesTable.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				int selectedRow = messagesTable.getSelectedRow();
				if (selectedRow != -1) {
					String fullMessage = (String) messagesTable.getValueAt(selectedRow, 4);
					messageResponseArea.setText(""); // Clear response area
					// Display the full message in a dialog
					JTextArea textArea = new JTextArea(fullMessage);
					textArea.setLineWrap(true);
					textArea.setWrapStyleWord(true);
					textArea.setEditable(false);
					JScrollPane messageScrollPane = new JScrollPane(textArea);
					messageScrollPane.setPreferredSize(new Dimension(400, 200));
					JOptionPane.showMessageDialog(panel, messageScrollPane, "Message Content",
							JOptionPane.INFORMATION_MESSAGE);
				}
			}
		});

		// Response panel
		JPanel responsePanel = new JPanel(new BorderLayout());
		responsePanel.setBorder(BorderFactory.createTitledBorder("Respond to Selected Message"));

		messageResponseArea = new JTextArea(5, 20);
		messageResponseArea.setLineWrap(true);
		JScrollPane responseScrollPane = new JScrollPane(messageResponseArea);

		respondButton = new JButton("Send Response");
		respondButton.addActionListener(e -> respondToMessage());

		responsePanel.add(responseScrollPane, BorderLayout.CENTER);
		responsePanel.add(respondButton, BorderLayout.SOUTH);

		// Refresh button
		JButton refreshMessagesButton = new JButton("Refresh Messages");
		refreshMessagesButton.addActionListener(e -> loadMessages());

		JPanel southPanel = new JPanel(new BorderLayout());
		southPanel.add(responsePanel, BorderLayout.CENTER);
		southPanel.add(refreshMessagesButton, BorderLayout.SOUTH);

		panel.add(scrollPane, BorderLayout.CENTER);
		panel.add(southPanel, BorderLayout.SOUTH);

		return panel;
	}

	// Method to load teacher data
	private void loadTeacherData() {
		loadCourses();
		fillCourseDropdown();
		loadMessages();
	}

	// Method to load courses
	private void loadCourses() {
		// Get assigned courses from controller
		ArrayList<Course> courses = teacherController.getAssignedCourses(currentTeacherId);
		// Clear existing data
		DefaultTableModel model = (DefaultTableModel) coursesTable.getModel();
		model.setRowCount(0);
		// Populate the table
		for (Course course : courses) {
			Object[] row = { course.getCode(), course.getName(), course.getDescription(), course.getMax_capacity(),
					course.getStatus() };
			model.addRow(row);
		}
	}

	// Method to populate the course dropdown menu
	private void fillCourseDropdown() {
		// Get assigned courses from controller
		ArrayList<Course> courses = teacherController.getAssignedCourses(currentTeacherId);
		// Clear existing items
		courseDropdown.removeAllItems();
		// Add courses to dropdown
		for (Course course : courses) {
			courseDropdown.addItem(course.getCode() + " - " + course.getName());
		}
		// Load students for first course if available
		if (courseDropdown.getItemCount() > 0) {
			String courseCode = courseDropdown.getItemAt(0).toString().split(" - ")[0];
			loadStudentsForCourse(courseCode);
		}
	}

	// Method to load all students enrolled in a course
	private void loadStudentsForCourse(String courseCode) {
		// Get enrolled students from controller
		ArrayList<User> students = teacherController.getEnrolledStudents(courseCode);
		// Clear existing data
		DefaultTableModel model = (DefaultTableModel) studentsTable.getModel();
		model.setRowCount(0);// Populate the table
		for (User student : students) {
			Object[] row = { student.getId(), student.getFirstName(), student.getLastName(), student.getEmail() };
			model.addRow(row);
		}
	}

	// Method to load messages for teacher
	private void loadMessages() {
		// Get all courses to check messages for each
		ArrayList<Course> courses = teacherController.getAssignedCourses(currentTeacherId);
		ArrayList<Message> allMessages = new ArrayList<>();
		// Get messages for each course
		for (Course course : courses) {
			ArrayList<Message> courseMessages = teacherController.getMessage(currentTeacherId, course.getCode());
			allMessages.addAll(courseMessages);
			// Mark unread messages as read
			for (Message message : courseMessages) {
				if (message.getStatus().equals("unread")) {
					teacherController.updateMessageStatus(message.getId(), "read");
				}
			}
		}
		// Clear existing data
		DefaultTableModel model = (DefaultTableModel) messagesTable.getModel();
		model.setRowCount(0);
		// Populate the table
		for (Message message : allMessages) {
			// Get the student's name
			String studentName = "Student #" + message.getSender_id();
			User sender = getUserById(message.getSender_id());
			if (sender != null) {
				studentName = sender.getFirstName() + " " + sender.getLastName();
			}
			Object[] row = { message.getId(), studentName, message.getCode_code(), message.getSubject(),
					message.getMessage(), message.getStatus() };
			model.addRow(row);
		}
	}

	// Method to get a user by their id
	private User getUserById(int userId) {
		return null;
	}

	// Method to respond to a message
	private void respondToMessage() {
		int selectedRow = messagesTable.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select a message to respond to.", "No Message Selected",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			// Get the message details
			int messageId = (int) messagesTable.getValueAt(selectedRow, 0);
			Message originalMessage = null;
			ArrayList<Course> courses = teacherController.getAssignedCourses(currentTeacherId); // Gets assigned courses
																								// based on teacher ID
			// Iterates through courses and gets messages for teacher and course
			for (Course course : courses) {
				ArrayList<Message> messages = teacherController.getMessage(currentTeacherId, course.getCode());
				// Check each message to find target ID
				for (Message msg : messages) {
					if (msg.getId() == messageId) {
						originalMessage = msg;
						break; // Exit once found
					}
				}
				if (originalMessage != null)
					break; // Exit outer loop if message was found in course
			}
			// If no message was found, show error
			if (originalMessage == null) {
				JOptionPane.showMessageDialog(this, "Could not find the message.", "Error", JOptionPane.ERROR_MESSAGE);
				return;
			}
			// Get the recipient ID from the original message's sender_id
			int studentId = originalMessage.getSender_id();
			String courseCode = originalMessage.getCode_code();
			String subject = "RE: " + originalMessage.getSubject();
			String responseText = messageResponseArea.getText().trim();
			if (responseText.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Please enter a response message.", "Empty Message",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			// Send response
			boolean success = teacherController.respondToStudent(currentTeacherId, studentId, courseCode, subject,
					responseText);
			if (success) {
				JOptionPane.showMessageDialog(this, "Response sent successfully!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				messageResponseArea.setText("");
				loadMessages();
			} else {
				JOptionPane.showMessageDialog(this, "Failed to send response. Please try again.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		} catch (Exception e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "An error occurred: " + e.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}
}
