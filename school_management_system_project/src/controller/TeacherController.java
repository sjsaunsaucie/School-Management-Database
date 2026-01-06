package controller;

import java.util.ArrayList;

import model.Course;
import model.CourseDA;
import model.Enrollment;
import model.EnrollmentDA;
import model.Message;
import model.MessageDA;
import model.TeacherCourse;
import model.TeacherCourseDA;
import model.User;
import model.UserDA;

public class TeacherController {

	private CourseDA courseDA;
	private TeacherCourseDA teacherCourseDA;
	private EnrollmentDA enrollmentDA;
	private MessageDA messageDA;
	private UserDA userDA;

	// Initializes DAO's
	public TeacherController() {
		courseDA = new CourseDA();
		teacherCourseDA = new TeacherCourseDA();
		enrollmentDA = new EnrollmentDA();
		messageDA = new MessageDA();
		userDA = new UserDA();
	}

	// Method to get all courses assigned to a teacher
	public ArrayList<Course> getAssignedCourses(int teacherId) {
		ArrayList<Course> assignedCourses = new ArrayList<>();
		// Gets all the teacher course assignments for this teacher
		ArrayList<TeacherCourse> teacherCourses = teacherCourseDA.getTeacherCoursesByTeacherId(teacherId);
		// Gets all the courses
		ArrayList<Course> allCourses = courseDA.getCourseList();
		// Filters the courses assigned to this teacher
		for (TeacherCourse tc : teacherCourses) {
			for (Course course : allCourses) {
				if (course.getCode().equals(tc.getCourse_code())) {
					assignedCourses.add(course);
					break;
				}
			}
		}
		return assignedCourses;
	}

	// Method that gets all students enrolled in a course
	public ArrayList<User> getEnrolledStudents(String courseCode) {
		ArrayList<User> enrolledStudents = new ArrayList<>();
		// Get the enrollments for the course
		ArrayList<Enrollment> enrollments = enrollmentDA.getEnrollmentsByCourseCode(courseCode);
		// Get all the students
		ArrayList<User> students = userDA.getUserByRoleType("student");
		// Filter the students enrolled in the course
		for (Enrollment enrollment : enrollments) {
			for (User student : students) {
				if (student.getId() == enrollment.getStudent_id()) {
					enrolledStudents.add(student);
					break;
				}
			}
		}
		return enrolledStudents;
	}

	// Method gets all the messages for a teacher in a specific course
	public ArrayList<Message> getMessage(int teacherID, String courseCode) {
		return messageDA.getMessagesByCourse(teacherID, courseCode);
	}

	// Method to send a response to a student message
	public boolean respondToStudent(int teacherID, int studentID, String courseCode, String subject,
			String messageInfo) {
		try {
			// Verify that the student exists
			User student = userDA.getUserById(studentID);
			if (student == null) {
				return false;
			}
			// Create a new message object for the response
			Message response = new Message();
			// Set all required fields for the message
			response.setSender_id(teacherID);
			response.setRecipient_id(studentID);
			response.setCode_code(courseCode);
			response.setSubject(subject);
			response.setMessage(messageInfo);
			response.setStatus("unread");

			return messageDA.addMessage(response);
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	// Method to update a messages status to read
	public boolean updateMessageStatus(int messageId, String status) {
		return messageDA.updateMessageStatus(messageId, status);
	}
}
