package controller;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;

import model.Message;

import model.Course;
import model.CourseDA;
import model.Enrollment;
import model.EnrollmentDA;
import model.MessageDA;
import model.TeacherCourse;
import model.TeacherCourseDA;
import model.User;
import model.UserDA;
import my_util.EmailUtil;

public class StudentController {

	private CourseDA courseDA;
	private EnrollmentDA enrollmentDA;
	private MessageDA messageDA;
	private UserDA userDA;
	private TeacherCourseDA teacherCourseDA;
	private EmailUtil emailUtil;

	// Initializes DAO's and utility class
	public StudentController() {
		courseDA = new CourseDA();
		enrollmentDA = new EnrollmentDA();
		messageDA = new MessageDA();
		userDA = new UserDA();
		teacherCourseDA = new TeacherCourseDA();
		emailUtil = new EmailUtil();
	}

	// Gets all available courses that are not full
	public ArrayList<Course> getAvailableCourses() {
		ArrayList<Course> availableCourses = new ArrayList<>();
		// Get all courses from database
		ArrayList<Course> getAllCourses = courseDA.getCourseList();
		// Filter courses that are active and not full
		for (Course course : getAllCourses) {
			if (course.getStatus().equals("active") && !isCourseFull(course)) {
				availableCourses.add(course);
			}
		}
		return availableCourses; // Return the available course that are not full
	}

	// Checks is a course is full, false otherwise
	private boolean isCourseFull(Course course) {
		ArrayList<Enrollment> enrollments = enrollmentDA.getEnrollmentsByCourseCode(course.getCode());
		// Check if the number of enrollments is equal to or greater than the max
		// capacity
		return enrollments.size() >= course.getMax_capacity();
	}

	// Method that gets all courses enrolled by a student
	public ArrayList<Course> getEnrolledCourse(int studentId) {
		ArrayList<Course> enrolledCourses = new ArrayList<>();
		// Get all enrollments for student
		ArrayList<Enrollment> enrollments = enrollmentDA.getEnrollmentsByStudentId(studentId);
		// Get all courses
		ArrayList<Course> getAllCourses = courseDA.getCourseList();
		// Filter these courses by those enrolled by the student
		for (Enrollment enrollment : enrollments) {
			for (Course course : getAllCourses) {
				if (course.getCode().equals(enrollment.getCourse_code())) {
					enrolledCourses.add(course);
					break;
				}
			}
		}
		return enrolledCourses; // Return the enrolled courses
	}

	// Method that enrolls a student in a course
	public boolean enrollCourse(int studentId, String courseCode) {
		// Gets the courses
		Course course = null;
		ArrayList<Course> allCourses = courseDA.getCourseList();
		// Iterates through all courses and ensures the course equals the code the
		// student wants to enroll in
		for (Course c : allCourses) {
			if (c.getCode().equals(courseCode)) {
				course = c;
				break;
			}
		}
		// Check if course exists and is available
		if (course == null || !course.getStatus().equals("active") || isCourseFull(course)) {
			return false;
		}
		// Check if student is already enrolled in wanted course
		ArrayList<Enrollment> studentEnrollment = enrollmentDA.getEnrollmentsByStudentId(studentId);
		for (Enrollment enrollment : studentEnrollment) {
			if (enrollment.getCourse_code().equals(courseCode)) {
				return false; // Student is already enrolled in the course
			}
		}
		// Create the enrollment for student, its valid
		Enrollment enrollment = new Enrollment();
		enrollment.setStudent_id(studentId);
		enrollment.setCourse_code(courseCode);
		Date today = Date.valueOf(LocalDate.now());
		enrollment.setEnrollment_date(today);

		return enrollmentDA.addEnrollment(enrollment); // Add the enrollment to the database
	}

	// Method to get all teachers for a course
	public ArrayList<User> getTeacherForCourse(String courseCode) {
		ArrayList<User> teachers = new ArrayList<>();
		// Gets all teachers associations for course
		ArrayList<TeacherCourse> teacherCourse = teacherCourseDA.getTeacherCoursesByCourseCode(courseCode);
		// Gets all teachers
		ArrayList<User> getAllTeachers = userDA.getUserByRoleType("teacher");
		// Filter teachers by those assigned to the course
		for(TeacherCourse tc : teacherCourse) {
			for(User teacher : getAllTeachers) {
				if(teacher.getId() == tc.getTeacher_id()) {
					teachers.add(teacher);
					break;
				}
			}
		}
		return teachers;
	}

	// Method that sends a message to a teacher
	public boolean sendToTeacher(int studentId, int teacherId, String courseCode, String subject, String messageInfo) {
		return emailUtil.sendMessage(studentId, teacherId, courseCode, subject, messageInfo);
	}

	// Method that gets all messages for a student
	public ArrayList<Message> getMessages(int studentId) {
		return messageDA.getMessagesByRecipient(studentId);
	}
}
