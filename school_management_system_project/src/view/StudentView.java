package view;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.awt.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import controller.AuthController;
import controller.StudentController;
import model.Course;
import model.Message;
import model.User;

public class StudentView extends JFrame {

	private AuthController authController;
	private StudentController studentController;
	private int currentStudentId;

	// User Interface Components
	private JPanel mainPanel;
	private JTabbedPane tabbedPane;
	private JTable availableCoursesTable, enrolledCoursesTable, messagesTable;
	private JButton enrollButton, refreshAvailableButton, refreshEnrolledButton, refreshMessagesButton,
			sendMessageButton, logoutButton;

	// Constructor that initializes student window
	public StudentView(AuthController authController) {
		this.authController = authController;
		this.studentController = new StudentController();
		this.currentStudentId = authController.getCurrentUser().getId();

		setTitle("Student Dashboard - School Management System");
		setSize(800, 600);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		initializeComponents();
		loadStudentData();

		setVisible(true);
	}

	private void initializeComponents() {
		// Main layout
		mainPanel = new JPanel(new BorderLayout());
		// Create tabbed pane for different sections
		tabbedPane = new JTabbedPane();
		// Available Courses panel
		JPanel availableCoursesPanel = createAvailableCoursesPanel();
		tabbedPane.addTab("Available Courses", availableCoursesPanel);
		// Enrolled Courses panel
		JPanel enrolledCoursesPanel = createEnrolledCoursesPanel();
		tabbedPane.addTab("My Courses", enrolledCoursesPanel);
		// Messages panel
		JPanel messagesPanel = createMessagesPanel();
		tabbedPane.addTab("Messages", messagesPanel);
		// Header with user info and logout
		JPanel headerPanel = createHeaderPanel();

		mainPanel.add(headerPanel, BorderLayout.NORTH);
		mainPanel.add(tabbedPane, BorderLayout.CENTER);

		add(mainPanel);
	}

	// Create header panel that stores user information and logout
	private JPanel createHeaderPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Student info on left
		JLabel studentLabel = new JLabel("Logged in as: " + authController.getCurrentUser().getFirstName() + " "
				+ authController.getCurrentUser().getLastName() + " (Student)");
		studentLabel.setFont(new Font("Arial", Font.BOLD, 14));

		// Logout button on right
		logoutButton = new JButton("Logout");
		logoutButton.addActionListener(e -> {
			authController.logout();
			dispose();
			new AuthView();
		});

		panel.add(studentLabel, BorderLayout.WEST);
		panel.add(logoutButton, BorderLayout.EAST);

		return panel;
	}

	// Panel for available courses to be displayed to students
	private JPanel createAvailableCoursesPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Table for available courses
		String[] columns = { "Course Code", "Course Name", "Description", "Max Capacity", "Status" };
		DefaultTableModel model = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		availableCoursesTable = new JTable(model);
		JScrollPane scrollPane = new JScrollPane(availableCoursesTable);

		// Buttons panel
		JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		// Buttons for enrollment and refresh
		enrollButton = new JButton("Enroll in Selected Course");
		enrollButton.addActionListener(e -> enrollInCourse());
		refreshAvailableButton = new JButton("Refresh");
		refreshAvailableButton.addActionListener(e -> loadAvailableCourses());

		buttonsPanel.add(enrollButton);
		buttonsPanel.add(refreshAvailableButton);

		panel.add(scrollPane, BorderLayout.CENTER);
		panel.add(buttonsPanel, BorderLayout.SOUTH);

		return panel;
	}

	// Panel for displaying courses students are enrolled in
	private JPanel createEnrolledCoursesPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Table for enrolled courses
		String[] columns = { "Course Code", "Course Name", "Description", "Teacher(s)" };
		DefaultTableModel model = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		enrolledCoursesTable = new JTable(model);
		JScrollPane scrollPane = new JScrollPane(enrolledCoursesTable);

		// Buttons panel
		JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

		sendMessageButton = new JButton("Send Message to Teacher");
		sendMessageButton.addActionListener(e -> sendMessageToTeacher());
		refreshEnrolledButton = new JButton("Refresh");
		refreshEnrolledButton.addActionListener(e -> loadEnrolledCourses());

		buttonsPanel.add(sendMessageButton);
		buttonsPanel.add(refreshEnrolledButton);

		panel.add(scrollPane, BorderLayout.CENTER);
		panel.add(buttonsPanel, BorderLayout.SOUTH);

		return panel;
	}

	// Panels for message inbox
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
		// Action listener for messages table
		messagesTable.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				int selectedRow = messagesTable.getSelectedRow(); // Gets selected row
				if (selectedRow != -1) {
					String fullMessage = (String) messagesTable.getValueAt(selectedRow, 4); // Contains full message
																							// text from 5th column
																							// (index 4)
					// Display the full message in a dialog
					JTextArea textArea = new JTextArea(fullMessage);
					textArea.setLineWrap(true);
					textArea.setWrapStyleWord(true); // Wrap at word boundaries
					textArea.setEditable(false);
					JScrollPane messageScrollPane = new JScrollPane(textArea);
					messageScrollPane.setPreferredSize(new Dimension(400, 200)); // Set size of dialog box
					JOptionPane.showMessageDialog(panel, messageScrollPane, "Message Content",
							JOptionPane.INFORMATION_MESSAGE);
				}
			}
		});

		// Refresh button
		refreshMessagesButton = new JButton("Refresh Messages");
		refreshMessagesButton.addActionListener(e -> loadMessages());
		// Add to panel
		panel.add(scrollPane, BorderLayout.CENTER);
		panel.add(refreshMessagesButton, BorderLayout.SOUTH);

		return panel;
	}

	// Method to load student data
	private void loadStudentData() {
		loadAvailableCourses();
		loadEnrolledCourses();
		loadMessages();
	}

	// Method to load the available course
	private void loadAvailableCourses() {
		// Get available courses from controller
		ArrayList<Course> courses = studentController.getAvailableCourses();
		// Clear existing data
		DefaultTableModel model = (DefaultTableModel) availableCoursesTable.getModel();
		model.setRowCount(0);
		// Populate table
		for (Course course : courses) {
			Object[] row = { course.getCode(), course.getName(), course.getDescription(), course.getMax_capacity(),
					course.getStatus() };
			model.addRow(row);
		}
	}

	// Method to load enrolled student courses
	private void loadEnrolledCourses() {
		// Get enrolled courses from controller
		ArrayList<Course> courses = studentController.getEnrolledCourse(currentStudentId);
		// Clear existing data
		DefaultTableModel model = (DefaultTableModel) enrolledCoursesTable.getModel();
		model.setRowCount(0);
		// Populate table
		for (Course course : courses) {
			// Get teachers for this course
			ArrayList<User> teachers = studentController.getTeacherForCourse(course.getCode());
			StringBuilder teacherNames = new StringBuilder();
			for (int i = 0; i < teachers.size(); i++) {
				User teacher = teachers.get(i);
				teacherNames.append(teacher.getFirstName()).append(" ").append(teacher.getLastName());
				if (i < teachers.size() - 1) {
					teacherNames.append(", ");
				}
			}
			Object[] row = { course.getCode(), course.getName(), course.getDescription(), teacherNames.toString() };
			model.addRow(row);
		}
	}

	// Method to load messaged for students
	private void loadMessages() {
		// Get messages from controller
		ArrayList<Message> messages = studentController.getMessages(currentStudentId);
		// Clear existing data
		DefaultTableModel model = (DefaultTableModel) messagesTable.getModel();
		model.setRowCount(0);
		// Populate the table
		for (Message message : messages) {
			// Get the teacher's name
			String teacherName = "Teacher #" + message.getSender_id();
			Object[] row = { message.getId(), teacherName, message.getCode_code(), message.getSubject(),
					message.getMessage(), message.getStatus() };
			model.addRow(row);
		}
	}

	// Method for a student to enroll in a course
	private void enrollInCourse() {
		int selectedRow = availableCoursesTable.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select a course to enroll in.", "No Course Selected",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		String courseCode = (String) availableCoursesTable.getValueAt(selectedRow, 0);
		String courseName = (String) availableCoursesTable.getValueAt(selectedRow, 1);
		// Confirmation
		int confirm = JOptionPane.showConfirmDialog(this,
				"Are you sure you want to enroll in " + courseName + " (" + courseCode + ")?", "Confirm Enrollment",
				JOptionPane.YES_NO_OPTION);
		// If yes is clicked,
		if (confirm == JOptionPane.YES_OPTION) {
			boolean success = studentController.enrollCourse(currentStudentId, courseCode); // Enroll in course
			// Show feedback of result
			if (success) {
				JOptionPane.showMessageDialog(this, "Successfully enrolled in " + courseName + "!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				loadAvailableCourses();
				loadEnrolledCourses();
			} else {
				JOptionPane.showMessageDialog(this,
						"Failed to enroll in course. You may already be enrolled or the course is full.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Method to send a message to a teacher
	private void sendMessageToTeacher() {
		int selectedRow = enrolledCoursesTable.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select a course to message the teacher.", "No Course Selected",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		String courseCode = (String) enrolledCoursesTable.getValueAt(selectedRow, 0);
		String courseName = (String) enrolledCoursesTable.getValueAt(selectedRow, 1);

		// Get teachers for this course
		ArrayList<User> teachers = studentController.getTeacherForCourse(courseCode);
		if (teachers.isEmpty()) {
			JOptionPane.showMessageDialog(this, "There are no teachers assigned to this course yet.", "No Teachers",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		// Create teacher selection dialog if there are multiple teachers
		User selectedTeacher;
		if (teachers.size() == 1) {
			selectedTeacher = teachers.get(0);
		} else {
			String[] teacherOptions = new String[teachers.size()];
			for (int i = 0; i < teachers.size(); i++) {
				User teacher = teachers.get(i);
				teacherOptions[i] = teacher.getFirstName() + " " + teacher.getLastName();
			}
			String selectedOption = (String) JOptionPane.showInputDialog(this, "Select a teacher to message:",
					"Teacher Selection", JOptionPane.QUESTION_MESSAGE, null, teacherOptions, teacherOptions[0]);
			if (selectedOption == null) {
				return;
			}
			// Find the selected teacher
			selectedTeacher = null;
			for (int i = 0; i < teacherOptions.length; i++) {
				if (teacherOptions[i].equals(selectedOption)) {
					selectedTeacher = teachers.get(i);
					break;
				}
			}
		}

		// Method to show the message form
		JTextField subjectField = new JTextField();
		JTextArea messageArea = new JTextArea(10, 30);
		messageArea.setLineWrap(true);
		JScrollPane scrollPane = new JScrollPane(messageArea);

		Object[] message = { "Send message to " + selectedTeacher.getFirstName() + " " + selectedTeacher.getLastName()
				+ " for " + courseName, "Subject:", subjectField, "Message:", scrollPane };
		int option = JOptionPane.showConfirmDialog(this, message, "Send Message", JOptionPane.OK_CANCEL_OPTION);
		if (option == JOptionPane.OK_OPTION) {
			String subject = subjectField.getText().trim();
			String messageText = messageArea.getText().trim();

			if (subject.isEmpty() || messageText.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Subject and message cannot be empty.", "Invalid Input",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			boolean success = studentController.sendToTeacher(currentStudentId, selectedTeacher.getId(), courseCode,
					subject, messageText);
			if (success) {
				JOptionPane.showMessageDialog(this, "Message sent successfully!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
			} else {
				JOptionPane.showMessageDialog(this, "Failed to send message. Please try again.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}
}
