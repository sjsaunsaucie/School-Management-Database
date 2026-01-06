package controller;

import java.util.ArrayList;

import model.Course;
import model.CourseDA;
import model.TeacherCourse;
import model.TeacherCourseDA;
import model.User;
import model.UserDA;
import my_util.SecurityUtil;
import my_util.ValidationUtil;

public class AdminController {

	private UserDA userDA;
	private CourseDA courseDA;
	private TeacherCourseDA teacherCourseDA;

	public AdminController() {
		userDA = new UserDA();
		courseDA = new CourseDA();
		teacherCourseDA = new TeacherCourseDA();
	}

	// Method to create a student
	public boolean createStudent(String firstName, String lastName, String email, String password) {
		// Validate inputs
		if (!ValidationUtil.isValidName(firstName) || !ValidationUtil.isValidName(lastName)
				|| !ValidationUtil.isValidEmail(email) || !ValidationUtil.isValidPassword(password)) {
			return false; // Not valid, return false
		}

		// Check if email already exists
		if (userDA.checkEmailExists(email)) {
			return false;
		}
		// Create new student object, hashing password, roleTpe is student
		User student = new User(0, firstName, lastName, email, SecurityUtil.hashPassword(password), "student");

		return userDA.addUser(student); // add student to database
	}

	// Method to get all students
	public ArrayList<User> getAllStudents() {
		return userDA.getUserByRoleType("student");
	}

	// Method to update an existing student
	public boolean updateStudent(int id, String firstName, String lastName, String email) {
		// Validate inputs
		if (!ValidationUtil.isValidName(firstName) || !ValidationUtil.isValidName(lastName)
				|| !ValidationUtil.isValidEmail(email)) {
			return false;
		}
		// Check if email already exists (for other users)
		User existingUser = userDA.getUserById(id);
		if (existingUser == null) {
			return false;
		}
		if (!email.equals(existingUser.getEmail()) && userDA.checkEmailExists(email)) {
			return false;
		}
		User student = new User(id, firstName, lastName, email, existingUser.getPassword(), "student");
		return userDA.updateUser(student);
	}

	// Method to delete an existing student
	public boolean deleteStudent(int id) {
		return userDA.deleteUser(id);
	}

	// Method to create a teacher
	public boolean createTeacher(String firstName, String lastName, String email, String password) {
		// Validate inputs
		if (!ValidationUtil.isValidName(firstName) || !ValidationUtil.isValidName(lastName)
				|| !ValidationUtil.isValidEmail(email) || !ValidationUtil.isValidPassword(password)) {
			return false;
		}
		if (userDA.checkEmailExists(email)) {
			return false;
		}
		User teacher = new User(0, firstName, lastName, email, SecurityUtil.hashPassword(password), "teacher");
		return userDA.addUser(teacher);
	}

	// Method that gets all teachers
	public ArrayList<User> getAllTeachers() {
		return userDA.getUserByRoleType("teacher");
	}

	// Method to update an existing teacher
	public boolean updateTeacher(int id, String firstName, String lastName, String email) {
		if (!ValidationUtil.isValidName(firstName) || !ValidationUtil.isValidName(lastName)
				|| !ValidationUtil.isValidEmail(email)) {
			return false;
		}
		User existingUser = userDA.getUserById(id);
		if (existingUser == null) {
			return false;
		}
		if (!email.equals(existingUser.getEmail()) && userDA.checkEmailExists(email)) {
			return false;
		}
		User teacher = new User(id, firstName, lastName, email, existingUser.getPassword(), "teacher");
		return userDA.updateUser(teacher);
	}

	// Method to delete an existing teacher
	public boolean deleteTeacher(int id) {
		return userDA.deleteUser(id);
	}

	// Method to create a new course
	public boolean createCourse(String code, String name, String description, int maxCapacity) {
		if (!ValidationUtil.isValidCourseCode(code) || !ValidationUtil.isValidCourseName(name)
				|| !ValidationUtil.isValidCapacity(maxCapacity)) {
			return false;
		}
		Course course = new Course();
		course.setCode(code);
		course.setName(name);
		course.setDescription(description);
		course.setMax_capacity(maxCapacity);
		course.setStatus("active");

		return courseDA.addCourse(course);
	}

	// Method to update a course
	public boolean updateCourse(String code, String name, String description, int maxCapacity, String status) {
		if (!ValidationUtil.isValidCourseName(name) || !ValidationUtil.isValidCapacity(maxCapacity)) {
			return false;
		}
		// Verify course exists first
		Course existingCourse = courseDA.getCourseByCode(code);
		if (existingCourse == null) {
			return false;
		}
		Course course = new Course();
		course.setCode(code);
		course.setName(name);
		course.setDescription(description);
		course.setMax_capacity(maxCapacity);
		course.setStatus(status);

		return courseDA.updateCourse(course);
	}

	// Method to delete a course
	public boolean deleteCourse(String code) {
		return courseDA.deleteCourse(code);
	}

	// Method to get all courses
	public ArrayList<Course> getAllCourses() {
		return courseDA.getCourseList();
	}

	// Method to assign a teacher to a course
	public boolean assignTeacherToCourse(int teacherId, String courseCode) {
		// Validate the teacher and course exists
		User teacher = userDA.getUserById(teacherId);
		Course course = courseDA.getCourseByCode(courseCode);
		if (teacher == null || course == null || !teacher.getRoleType().equals("teacher")) {
			return false;
		}
		TeacherCourse teacherCourse = new TeacherCourse();
		teacherCourse.setTeacher_id(teacherId);
		teacherCourse.setCourse_code(courseCode);

		return teacherCourseDA.addTeacherCourse(teacherCourse);
	}

	// Method to remove a teacher from a course
	public boolean removeTeacherFromCourse(int teacherId, String courseCode) {
		return teacherCourseDA.removeTeacherFromCourse(teacherId, courseCode);
	}

	// Method to get all teacher course assignments
	public ArrayList<TeacherCourse> getAllTeacherAssignments() {
		return teacherCourseDA.getAllTeacherCourses();
	}
}
