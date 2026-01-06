package view;

import java.awt.*;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import controller.AdminController;
import controller.AuthController;
import model.Course;
import model.TeacherCourse;
import model.User;
import model.UserDA;

public class AdminView extends JFrame {

	// Instance fields
	private AdminController adminController;
	private AuthController authController;

	// User Interface components
	private JPanel mainPanel;
	private JTabbedPane tabbedPane;
	private JTable studentsTable;
	private JTable teachersTable;
	private JTable coursesTable;
	private JTable assignmentsTable;
	private JButton logoutButton;

	// Constructor to initialize window
	public AdminView(AuthController authController) {
		this.authController = authController;
		this.adminController = new AdminController();

		setTitle("Administrator Dashboard - School Management System");
		setSize(900, 700);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		initializeComponents();
		loadAdminData();

		setVisible(true);
	}

	// Method to initialize the main components of window layout
	private void initializeComponents() {
		// Main layout
		mainPanel = new JPanel(new BorderLayout());

		// Create tabbed pane for different sections
		tabbedPane = new JTabbedPane();

		// Students panel
		JPanel studentsPanel = createStudentsPanel();
		tabbedPane.addTab("Student Management", studentsPanel);

		// Teachers panel
		JPanel teachersPanel = createTeachersPanel();
		tabbedPane.addTab("Teacher Management", teachersPanel);

		// Courses panel
		JPanel coursesPanel = createCoursesPanel();
		tabbedPane.addTab("Course Management", coursesPanel);

		// Teacher Course Assignments panel
		JPanel assignmentsPanel = createAssignmentsPanel();
		tabbedPane.addTab("Teacher-Course Assignments", assignmentsPanel);

		// Header with the user's info and logout
		JPanel headerPanel = createHeaderPanel();

		mainPanel.add(headerPanel, BorderLayout.NORTH);
		mainPanel.add(tabbedPane, BorderLayout.CENTER);

		add(mainPanel);
	}

	// Method for headerPanel, which contains the user's info and logout button
	private JPanel createHeaderPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Creates border with padding

		// Admin info on left
		JLabel adminLabel = new JLabel("Logged in as: " + authController.getCurrentUser().getFirstName() + " "
				+ authController.getCurrentUser().getLastName() + " (Administrator)");
		adminLabel.setFont(new Font("Arial", Font.BOLD, 14));

		// Logout button on right
		logoutButton = new JButton("Logout");
		logoutButton.addActionListener(e -> {
			authController.logout();
			dispose();
			new AuthView();
		});

		panel.add(adminLabel, BorderLayout.WEST); // Left
		panel.add(logoutButton, BorderLayout.EAST); // Right

		return panel;
	}

	// Method for creating Student Panel
	private JPanel createStudentsPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Table for students attributes
		String[] columns = { "ID", "First Name", "Last Name", "Email", "Role" };
		DefaultTableModel model = new DefaultTableModel(columns, 0) {
			@Override
			// Ensures all cells in the table are not editable
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		studentsTable = new JTable(model);
		JScrollPane scrollPane = new JScrollPane(studentsTable); // In case table gets large

		// Buttons panel and action listeners
		JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

		JButton addStudentButton = new JButton("Add Student");
		addStudentButton.addActionListener(e -> addStudentInput());

		JButton updateStudentButton = new JButton("Update Student");
		updateStudentButton.addActionListener(e -> updateStudentInput());

		JButton deleteStudentButton = new JButton("Delete Student");
		deleteStudentButton.addActionListener(e -> deleteStudentInput());

		JButton refreshStudentsButton = new JButton("Refresh");
		refreshStudentsButton.addActionListener(e -> loadStudents());
		// Add components
		buttonsPanel.add(addStudentButton);
		buttonsPanel.add(updateStudentButton);
		buttonsPanel.add(deleteStudentButton);
		buttonsPanel.add(refreshStudentsButton);
		// Add the panels
		panel.add(scrollPane, BorderLayout.CENTER);
		panel.add(buttonsPanel, BorderLayout.SOUTH);

		return panel;
	}

	// Method for creating Teachers Panel
	private JPanel createTeachersPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Table for teachers with attributes
		String[] columns = { "ID", "First Name", "Last Name", "Email", "Role" };
		DefaultTableModel model = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) { // Cells in table are not editable
				return false;
			}
		};

		teachersTable = new JTable(model);
		JScrollPane scrollPane = new JScrollPane(teachersTable); // In case table gets large

		// Buttons panel
		JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

		JButton addTeacherButton = new JButton("Add Teacher");
		addTeacherButton.addActionListener(e -> addTeacherInput());

		JButton updateTeacherButton = new JButton("Update Teacher");
		updateTeacherButton.addActionListener(e -> updateTeacherInput());

		JButton deleteTeacherButton = new JButton("Delete Teacher");
		deleteTeacherButton.addActionListener(e -> deleteTeacherInput());

		JButton refreshTeachersButton = new JButton("Refresh");
		refreshTeachersButton.addActionListener(e -> loadTeachers());
		// Add buttons to panel
		buttonsPanel.add(addTeacherButton);
		buttonsPanel.add(updateTeacherButton);
		buttonsPanel.add(deleteTeacherButton);
		buttonsPanel.add(refreshTeachersButton);
		// Add panels to layout
		panel.add(scrollPane, BorderLayout.CENTER);
		panel.add(buttonsPanel, BorderLayout.SOUTH);

		return panel; // Return the panel
	}

	// Panel for creating courses
	private JPanel createCoursesPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Table for courses with attributes
		String[] columns = { "Course Code", "Name", "Description", "Max Capacity", "Status" };
		DefaultTableModel model = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		coursesTable = new JTable(model);
		JScrollPane scrollPane = new JScrollPane(coursesTable); // Again, in case table gets too large

		// Buttons panel
		JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

		JButton addCourseButton = new JButton("Add Course");
		addCourseButton.addActionListener(e -> addCourseInput());

		JButton updateCourseButton = new JButton("Update Course");
		updateCourseButton.addActionListener(e -> updateCourseInput());

		JButton deleteCourseButton = new JButton("Delete Course");
		deleteCourseButton.addActionListener(e -> deleteCourseInput());

		JButton refreshCoursesButton = new JButton("Refresh");
		refreshCoursesButton.addActionListener(e -> loadCourses());
		// Add buttons to panel
		buttonsPanel.add(addCourseButton);
		buttonsPanel.add(updateCourseButton);
		buttonsPanel.add(deleteCourseButton);
		buttonsPanel.add(refreshCoursesButton);
		// Add panels to panel
		panel.add(scrollPane, BorderLayout.CENTER);
		panel.add(buttonsPanel, BorderLayout.SOUTH);

		return panel; // Return the panel
	}

	// Method to create panel for teacher assignments
	private JPanel createAssignmentsPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Table for teacher-course assignments
		String[] columns = { "Teacher ID", "Teacher Name", "Course Code", "Course Name" };
		DefaultTableModel model = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		assignmentsTable = new JTable(model);
		JScrollPane scrollPane = new JScrollPane(assignmentsTable); // To scroll through table

		// Buttons panel
		JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton assignButton = new JButton("Assign Teacher to Course");
		assignButton.addActionListener(e -> assignTeacherInput());
		JButton removeAssignmentButton = new JButton("Remove Assignment");
		removeAssignmentButton.addActionListener(e -> removeSelectedAssignment());
		JButton refreshAssignmentsButton = new JButton("Refresh");
		refreshAssignmentsButton.addActionListener(e -> loadAssignments());
		// Add buttons to buttonPanel
		buttonsPanel.add(assignButton);
		buttonsPanel.add(removeAssignmentButton);
		buttonsPanel.add(refreshAssignmentsButton);
		// Add the panels to the main panel
		panel.add(scrollPane, BorderLayout.CENTER);
		panel.add(buttonsPanel, BorderLayout.SOUTH);

		return panel; // Return the main panel
	}

	// Refactored code for easier maintainability
	private void loadAdminData() {
		loadStudents();
		loadTeachers();
		loadCourses();
		loadAssignments();
	}

	// Method to load all students in system
	private void loadStudents() {
		ArrayList<User> students = adminController.getAllStudents(); // Gets all students from database
		DefaultTableModel model = (DefaultTableModel) studentsTable.getModel(); // Creates new table
		model.setRowCount(0);
		// Iterates through results, populating table
		for (User student : students) {
			Object[] row = { student.getId(), student.getFirstName(), student.getLastName(), student.getEmail(),
					student.getRoleType() };
			model.addRow(row); // Adds row of User objects to table
		}
	}

	// Method to load all teachers in database, same idea as above
	private void loadTeachers() {
		ArrayList<User> teachers = adminController.getAllTeachers();
		DefaultTableModel model = (DefaultTableModel) teachersTable.getModel();
		model.setRowCount(0);
		for (User teacher : teachers) {
			Object[] row = { teacher.getId(), teacher.getFirstName(), teacher.getLastName(), teacher.getEmail(),
					teacher.getRoleType() };
			model.addRow(row);
		}
	}

	// Method to load all courses in the database, similar idea as above
	private void loadCourses() {
		ArrayList<Course> courses = adminController.getAllCourses();
		DefaultTableModel model = (DefaultTableModel) coursesTable.getModel();
		model.setRowCount(0);
		for (Course course : courses) {
			Object[] row = { course.getCode(), course.getName(), course.getDescription(), course.getMax_capacity(),
					course.getStatus() };
			model.addRow(row);
		}
	}

	// Method to load teacher Course Assignments
	private void loadAssignments() {
		// Calls adminController to gather assignments, teachers, and courses
		ArrayList<TeacherCourse> assignments = adminController.getAllTeacherAssignments();
		ArrayList<User> teachers = adminController.getAllTeachers();
		ArrayList<Course> courses = adminController.getAllCourses();
		DefaultTableModel model = (DefaultTableModel) assignmentsTable.getModel();
		model.setRowCount(0);
		// Iterates through results, matching teachers with their name and course names
		for (TeacherCourse assignment : assignments) {
			// Find the teacher's name
			String teacherName = "Unknown";
			for (User teacher : teachers) {
				if (teacher.getId() == assignment.getTeacher_id()) {
					teacherName = teacher.getFirstName() + " " + teacher.getLastName();
					break;
				}
			}
			// Find course name
			String courseName = "Unknown";
			for (Course course : courses) {
				if (course.getCode().equals(assignment.getCourse_code())) {
					courseName = course.getName();
					break;
				}
			}
			// Creates an object of all valid elements (teacher ID, course name, and full
			// name)
			Object[] row = { assignment.getTeacher_id(), teacherName, assignment.getCourse_code(), courseName };
			model.addRow(row); // Adds Object row to table model
		}
	}

	// Method for student management input methods
	private void addStudentInput() {
		// Fields
		JTextField firstNameField = new JTextField();
		JTextField lastNameField = new JTextField();
		JTextField emailField = new JTextField();
		JPasswordField passwordField = new JPasswordField();
		// Object
		Object[] message = { "First Name:", firstNameField, "Last Name:", lastNameField, "Email:", emailField,
				"Password:", passwordField };
		// Confirmation to add student
		int option = JOptionPane.showConfirmDialog(this, message, "Add New Student", JOptionPane.OK_CANCEL_OPTION);
		// Retrieves the input text
		if (option == JOptionPane.OK_OPTION) {
			String firstName = firstNameField.getText().trim();
			String lastName = lastNameField.getText().trim();
			String email = emailField.getText().trim();
			String password = new String(passwordField.getPassword());
			// Ensures all fields are required
			if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.isEmpty()) {
				JOptionPane.showMessageDialog(this, "All fields are required!", "Invalid Input",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			// If success, creates students
			boolean success = adminController.createStudent(firstName, lastName, email, password);
			// Lets user know
			if (success) {
				JOptionPane.showMessageDialog(this, "Student added successfully!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				loadStudents();
			} else {
				JOptionPane.showMessageDialog(this, "Failed to add student. Please check the input data.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Method for updating student management input
	private void updateStudentInput() {
		int selectedRow = studentsTable.getSelectedRow(); // Get the highlighted/selected row
		// Ensure user selects appropriate row
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select a student to update.", "No Selection",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		// Retrieves values from the selected row
		int studentId = (int) studentsTable.getValueAt(selectedRow, 0);
		String currentFirstName = (String) studentsTable.getValueAt(selectedRow, 1);
		String currentLastName = (String) studentsTable.getValueAt(selectedRow, 2);
		String currentEmail = (String) studentsTable.getValueAt(selectedRow, 3);
		// Create input fields that are filled with current data
		JTextField firstNameField = new JTextField(currentFirstName);
		JTextField lastNameField = new JTextField(currentLastName);
		JTextField emailField = new JTextField(currentEmail);
		// To organize the input components
		Object[] message = { "First Name:", firstNameField, "Last Name:", lastNameField, "Email:", emailField };
		// Show confirmation dialog
		int option = JOptionPane.showConfirmDialog(this, message, "Update Student", JOptionPane.OK_CANCEL_OPTION);
		// If ok is selected, retrieve input values and validate them
		if (option == JOptionPane.OK_OPTION) {
			String firstName = firstNameField.getText().trim();
			String lastName = lastNameField.getText().trim();
			String email = emailField.getText().trim();
			// Make sure no fields are empty
			if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
				JOptionPane.showMessageDialog(this, "All fields are required!", "Invalid Input",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			// Attempt to update the student in the database
			boolean success = adminController.updateStudent(studentId, firstName, lastName, email);
			// Show appropriate message based on feedback
			if (success) {
				JOptionPane.showMessageDialog(this, "Student updated successfully!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				loadStudents();
			} else {
				JOptionPane.showMessageDialog(this, "Failed to update student. Please check the input data.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Method to delete a student from selected row
	private void deleteStudentInput() {
		int selectedRow = studentsTable.getSelectedRow(); // Gets selected row
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select a student to delete.", "No Selection",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		int studentId = (int) studentsTable.getValueAt(selectedRow, 0);
		String studentName = studentsTable.getValueAt(selectedRow, 1) + " " + studentsTable.getValueAt(selectedRow, 2);
		// Ensures user wants to delete student
		int confirm = JOptionPane.showConfirmDialog(this,
				"Are you sure you want to delete student " + studentName + "?\nThis action cannot be undone.",
				"Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		// If yes is selected, attempts to delete student
		if (confirm == JOptionPane.YES_OPTION) {
			boolean success = adminController.deleteStudent(studentId);
			// Returns appropriate message
			if (success) {
				JOptionPane.showMessageDialog(this, "Student deleted successfully!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				loadStudents();
			} else {
				JOptionPane.showMessageDialog(this, "Failed to delete student. They may be enrolled in courses.",
						"Error", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Teacher Management Input Methods
	private void addTeacherInput() {
		JTextField firstNameField = new JTextField();
		JTextField lastNameField = new JTextField();
		JTextField emailField = new JTextField();
		JPasswordField passwordField = new JPasswordField();
		Object[] message = { "First Name:", firstNameField, "Last Name:", lastNameField, "Email:", emailField,
				"Password:", passwordField };
		// Confirmation
		int option = JOptionPane.showConfirmDialog(this, message, "Add New Teacher", JOptionPane.OK_CANCEL_OPTION);
		// If user selects "ok", retrieve all fields
		if (option == JOptionPane.OK_OPTION) {
			String firstName = firstNameField.getText().trim();
			String lastName = lastNameField.getText().trim();
			String email = emailField.getText().trim();
			String password = new String(passwordField.getPassword());
			// Ensure all fields are filled
			if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.isEmpty()) {
				JOptionPane.showMessageDialog(this, "All fields are required!", "Invalid Input",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			// Attempt to create teacher
			boolean success = adminController.createTeacher(firstName, lastName, email, password);
			// Inform user on success or failure
			if (success) {
				JOptionPane.showMessageDialog(this, "Teacher added successfully!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				loadTeachers();
			} else {
				JOptionPane.showMessageDialog(this, "Failed to add teacher. Please check the input data.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Method to update teacher input
	private void updateTeacherInput() {
		int selectedRow = teachersTable.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select a teacher to update.", "No Selection",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		// Get the values of selected row
		int teacherId = (int) teachersTable.getValueAt(selectedRow, 0);
		String currentFirstName = (String) teachersTable.getValueAt(selectedRow, 1);
		String currentLastName = (String) teachersTable.getValueAt(selectedRow, 2);
		String currentEmail = (String) teachersTable.getValueAt(selectedRow, 3);
		// Create input fields with current data
		JTextField firstNameField = new JTextField(currentFirstName);
		JTextField lastNameField = new JTextField(currentLastName);
		JTextField emailField = new JTextField(currentEmail);
		// Object to store components
		Object[] message = { "First Name:", firstNameField, "Last Name:", lastNameField, "Email:", emailField };
		// Confirm update
		int option = JOptionPane.showConfirmDialog(this, message, "Update Teacher", JOptionPane.OK_CANCEL_OPTION);
		// If "ok", retrieve input values
		if (option == JOptionPane.OK_OPTION) {
			String firstName = firstNameField.getText().trim();
			String lastName = lastNameField.getText().trim();
			String email = emailField.getText().trim();
			// Ensure all fields are required
			if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
				JOptionPane.showMessageDialog(this, "All fields are required!", "Invalid Input",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			// Attempt to update the teacher to database
			boolean success = adminController.updateTeacher(teacherId, firstName, lastName, email);
			// Return appropriate message
			if (success) {
				JOptionPane.showMessageDialog(this, "Teacher updated successfully!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				loadTeachers();
			} else {
				JOptionPane.showMessageDialog(this, "Failed to update teacher. Please check the input data.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Method to delete teacher, similar to deleting a student
	private void deleteTeacherInput() {
		int selectedRow = teachersTable.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select a teacher to delete.", "No Selection",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		int teacherId = (int) teachersTable.getValueAt(selectedRow, 0);
		String teacherName = teachersTable.getValueAt(selectedRow, 1) + " " + teachersTable.getValueAt(selectedRow, 2);
		int confirm = JOptionPane.showConfirmDialog(this,
				"Are you sure you want to delete teacher " + teacherName + "?\nThis action cannot be undone.",
				"Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (confirm == JOptionPane.YES_OPTION) {
			boolean success = adminController.deleteTeacher(teacherId);
			if (success) {
				JOptionPane.showMessageDialog(this, "Teacher deleted successfully!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				loadTeachers();
			} else {
				JOptionPane.showMessageDialog(this, "Failed to delete teacher. They may be assigned to courses.",
						"Error", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Course Management Dialog Methods
	private void addCourseInput() {
		JTextField codeField = new JTextField();
		JTextField nameField = new JTextField();
		// Create a description area for entering course description
		JTextArea descriptionArea = new JTextArea(5, 20);
		descriptionArea.setLineWrap(true); // Text will wrap to next line
		JScrollPane descScrollPane = new JScrollPane(descriptionArea);
		// For selecting the maximum capacity value-- initial 20, minimum 1, maximum
		// 100, and step size 1
		JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(20, 1, 100, 1));
		Object[] message = { "Course Code:", codeField, "Course Name:", nameField, "Description:", descScrollPane,
				"Maximum Capacity:", capacitySpinner };
		// Confirm user selection
		int option = JOptionPane.showConfirmDialog(this, message, "Add New Course", JOptionPane.OK_CANCEL_OPTION);
		// If user selects "ok", get input from fields
		if (option == JOptionPane.OK_OPTION) {
			String code = codeField.getText().trim().toUpperCase();
			String name = nameField.getText().trim();
			String description = descriptionArea.getText().trim();
			int maxCapacity = (int) capacitySpinner.getValue();
			// Ensure all fields are required
			if (code.isEmpty() || name.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Course Code and Name are required!", "Invalid Input",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			// Attempt to create the course
			boolean success = adminController.createCourse(code, name, description, maxCapacity);
			// Inform user if success or failure
			if (success) {
				JOptionPane.showMessageDialog(this, "Course added successfully!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				loadCourses();
			} else {
				JOptionPane.showMessageDialog(this, "Failed to add course. Course code may already exist.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Method to update a course based on input
	private void updateCourseInput() {
		int selectedRow = coursesTable.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select a course to update.", "No Selection",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		// Gets values from selected row
		String courseCode = (String) coursesTable.getValueAt(selectedRow, 0);
		String currentName = (String) coursesTable.getValueAt(selectedRow, 1);
		String currentDescription = (String) coursesTable.getValueAt(selectedRow, 2);
		int currentCapacity = (int) coursesTable.getValueAt(selectedRow, 3);
		String currentStatus = (String) coursesTable.getValueAt(selectedRow, 4);
		// Fills text fields with the data
		JTextField codeField = new JTextField(courseCode);
		codeField.setEditable(false); // code field is not editable
		JTextField nameField = new JTextField(currentName);
		JTextArea descriptionArea = new JTextArea(currentDescription, 5, 20);
		descriptionArea.setLineWrap(true);
		JScrollPane descScrollPane = new JScrollPane(descriptionArea);
		JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(currentCapacity, 1, 200, 1));
		// Status is either active or inactive
		String[] statusOptions = { "active", "inactive" };
		JComboBox<String> statusComboBox = new JComboBox<>(statusOptions); // Combo Box for courses
		statusComboBox.setSelectedItem(currentStatus);

		Object[] message = { "Course Code:", codeField, "Course Name:", nameField, "Description:", descScrollPane,
				"Maximum Capacity:", capacitySpinner, "Status:", statusComboBox };
		// Confirm course update
		int option = JOptionPane.showConfirmDialog(this, message, "Update Course", JOptionPane.OK_CANCEL_OPTION);
		// If yes, grab values
		if (option == JOptionPane.OK_OPTION) {
			String name = nameField.getText().trim();
			String description = descriptionArea.getText().trim();
			int maxCapacity = (int) capacitySpinner.getValue();
			String status = (String) statusComboBox.getSelectedItem();
			// Ensure all fields are filled
			if (name.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Course Name is required!", "Invalid Input",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			// Attempt to update course
			boolean success = adminController.updateCourse(courseCode, name, description, maxCapacity, status);
			// Inform user of the outcome
			if (success) {
				JOptionPane.showMessageDialog(this, "Course updated successfully!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				loadCourses();
			} else {
				JOptionPane.showMessageDialog(this, "Failed to update course.", "Error", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Method to delete a course
	private void deleteCourseInput() {
		int selectedRow = coursesTable.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select a course to delete.", "No Selection",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		String courseCode = (String) coursesTable.getValueAt(selectedRow, 0);
		String courseName = (String) coursesTable.getValueAt(selectedRow, 1);
		// Confirmation
		int confirm = JOptionPane.showConfirmDialog(this,
				"Are you sure you want to delete course " + courseName + " (" + courseCode
						+ ")?\nThis action cannot be undone.",
				"Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (confirm == JOptionPane.YES_OPTION) {
			boolean success = adminController.deleteCourse(courseCode);
			if (success) {
				JOptionPane.showMessageDialog(this, "Course deleted successfully!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				loadCourses();
			} else {
				JOptionPane.showMessageDialog(this, "Failed to delete course. Students may be enrolled in this course.",
						"Error", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Teacher-Course Assignment Methods
	private void assignTeacherInput() {
		// Get all teachers
		ArrayList<User> teachers = adminController.getAllTeachers();
		ArrayList<Course> courses = adminController.getAllCourses();
		if (teachers.isEmpty() || courses.isEmpty()) {
			JOptionPane.showMessageDialog(this, "You need to have both teachers and courses to make assignments.",
					"No Data", JOptionPane.WARNING_MESSAGE);
			return;
		}
		// Create teacher options
		String[] teacherOptions = new String[teachers.size()];
		int[] teacherIds = new int[teachers.size()];
		for (int i = 0; i < teachers.size(); i++) {
			User teacher = teachers.get(i);
			teacherOptions[i] = teacher.getFirstName() + " " + teacher.getLastName() + " (ID: " + teacher.getId() + ")";
			teacherIds[i] = teacher.getId();
		}
		// Create course options
		String[] courseOptions = new String[courses.size()];
		String[] courseCodes = new String[courses.size()];
		for (int i = 0; i < courses.size(); i++) {
			Course course = courses.get(i);
			courseOptions[i] = course.getName() + " (" + course.getCode() + ")";
			courseCodes[i] = course.getCode();
		}
		// Create dialog components
		JComboBox<String> teacherComboBox = new JComboBox<>(teacherOptions);
		JComboBox<String> courseComboBox = new JComboBox<>(courseOptions);
		Object[] message = { "Select Teacher:", teacherComboBox, "Select Course:", courseComboBox };
		int option = JOptionPane.showConfirmDialog(this, message, "Assign Teacher to Course",
				JOptionPane.OK_CANCEL_OPTION);
		if (option == JOptionPane.OK_OPTION) {
			int selectedTeacherIndex = teacherComboBox.getSelectedIndex();
			int selectedCourseIndex = courseComboBox.getSelectedIndex();
			if (selectedTeacherIndex == -1 || selectedCourseIndex == -1) {
				JOptionPane.showMessageDialog(this, "You must select both a teacher and a course.", "Invalid Selection",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			int teacherId = teacherIds[selectedTeacherIndex];
			String courseCode = courseCodes[selectedCourseIndex];
			Boolean success = adminController.assignTeacherToCourse(teacherId, courseCode);
			if (success) {
				JOptionPane.showMessageDialog(this, "Teacher successfully assigned to course!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				loadAssignments();
			} else {
				JOptionPane.showMessageDialog(this,
						"Failed to assign teacher to course. This assignment may already exist.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Method to remove teacher assignment
	private void removeSelectedAssignment() {
		int selectedRow = assignmentsTable.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select an assignment to remove.", "No Selection",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		int teacherId = (int) assignmentsTable.getValueAt(selectedRow, 0);
		String teacherName = (String) assignmentsTable.getValueAt(selectedRow, 1);
		String courseCode = (String) assignmentsTable.getValueAt(selectedRow, 2);
		String courseName = (String) assignmentsTable.getValueAt(selectedRow, 3);

		int confirm = JOptionPane.showConfirmDialog(this,
				"Are you sure you want to remove " + teacherName + " from course " + courseName + "?",
				"Confirm Removal", JOptionPane.YES_NO_OPTION);
		if (confirm == JOptionPane.YES_OPTION) {
			boolean success = adminController.removeTeacherFromCourse(teacherId, courseCode);

			if (success) {
				JOptionPane.showMessageDialog(this, "Teacher successfully removed from course!", "Success",
						JOptionPane.INFORMATION_MESSAGE);
				loadAssignments();
			} else {
				JOptionPane.showMessageDialog(this, "Failed to remove teacher from course.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Method to display the admin menu
	public void displayAdminMenu() {
		String[] options = { "1. Create Student", "2. View All Students", "3. Update Student", "4. Delete Student",
				"5. Create Teacher", "6. View All Teachers", "7. Update Teacher", "8. Delete Teacher",
				"9. Create Course", "10. View All Courses", "11. Update Course", "12. Delete Course",
				"13. Assign Teacher to Course", "0. Logout" };
		// Continually runs, based on choices
		while (true) {
			String choice = (String) JOptionPane.showInputDialog(null, "Admin Menu: \nChoose an Option: ",
					"Admin Panel", JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
			if (choice == null || choice.startsWith("0")) {
				JOptionPane.showMessageDialog(null, "Logging out...");
				break;
			}
			if (choice.equals("1. Create Student")) {
				addStudentInput();
			} else if (choice.equals("2. View All Students")) {
				loadStudents();
			} else if (choice.equals("3. Update Student")) {
				updateStudentInput();
			} else if (choice.equals("4. Delete Student")) {
				deleteStudentInput();
			} else if (choice.equals("5. Create Teacher")) {
				addTeacherInput();
			} else if (choice.equals("6. View All Teachers")) {
				loadTeachers();
			} else if (choice.equals("7. Update Teacher")) {
				updateTeacherInput();
			} else if (choice.equals("8. Delete Teacher")) {
				deleteTeacherInput();
			} else if (choice.equals("9. Create Course")) {
				addCourseInput();
			} else if (choice.equals("10. View All Courses")) {
				loadCourses();
			} else if (choice.equals("11. Update Course")) {
				updateCourseInput();
			} else if (choice.equals("12. Delete Course")) {
				deleteCourseInput();
			} else if (choice.equals("13. Assign Teacher to Course")) {
				assignTeacherInput();
			} else {
				JOptionPane.showMessageDialog(null, "Invalid choice.");
			}
		}
	}
}
