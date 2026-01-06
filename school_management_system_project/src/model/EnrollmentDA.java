package model;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.sql.ResultSet;

import my_util.DatabaseUtil;

public class EnrollmentDA {

	// Get all enrollments for a specific course
	public ArrayList<Enrollment> getEnrollmentsByCourseCode(String courseCode) {
		String query = "SELECT id, student_id, course_code, enrollment_date FROM tb_enrollment WHERE course_code = ?";
		// Executes query, processes appropriate parameters, and returns results from
		// query
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, courseCode);
		}, (ResultSet results) -> {
			ArrayList<Enrollment> enrollments = new ArrayList<>(); // ArrayList to store Enrollment objects
			// While there are still results to process, grab the corresponding values
			while (results.next()) {
				int id = results.getInt("id");
				int studentId = results.getInt("student_id");
				String code = results.getString("course_code");
				Date enrollmentDate = results.getDate("enrollment_date");
				// Create enrollment object based on retrieved values
				Enrollment enrollment = new Enrollment(id, studentId, code, enrollmentDate);
				enrollments.add(enrollment); // Add enrollment object to ArrayList
			}

			return enrollments; // Return the list of Enrollment objects
		});
	}

	// Get all enrollments for a specific student by their ID
	public ArrayList<Enrollment> getEnrollmentsByStudentId(int studentId) {
		String query = "SELECT id, student_id, course_code, enrollment_date FROM tb_enrollment WHERE student_id = ?";
		// Execute query
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, studentId); // Parameter for query placeholder
		}, (ResultSet results) -> {
			ArrayList<Enrollment> enrollments = new ArrayList<>(); // Enrollment ArrayList to store Enrollment objects
			// Iterate through query results, retrieving specific values
			while (results.next()) {
				int id = results.getInt("id");
				int getStudentId = results.getInt("student_id");
				String courseCode = results.getString("course_code");
				Date enrollmentDate = results.getDate("enrollment_date");
				// Create an Enrollment object using retrieved values
				Enrollment enrollment = new Enrollment(id, getStudentId, courseCode, enrollmentDate);
				enrollments.add(enrollment); // Add object to ArrayList
			}

			return enrollments; // Return list of Enrollment objects
		});
	}

	// Add a new enrollment
	public boolean addEnrollment(Enrollment enrollment) {
		String query = "INSERT INTO tb_enrollment (student_id, course_code, enrollment_date) VALUES (?, ?, ?)";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, enrollment.getStudent_id());
			stm.setString(2, enrollment.getCourse_code());
			stm.setDate(3, enrollment.getEnrollment_date());
		}, null // No need to process for adding an enrollment
		);
	}

	// Delete an enrollment
	public boolean deleteEnrollment(int enrollmentId) {
		String query = "DELETE FROM tb_enrollment WHERE id = ?";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, enrollmentId);
		}, null // No need for delete
		);
	}

	// Check if a student is enrolled in a specific course
	public boolean isStudentEnrolledInCourse(int studentId, String courseCode) {
		String query = "SELECT COUNT(*) as count FROM tb_enrollment WHERE student_id = ? AND course_code = ?";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, studentId); // Using student ID for first parameter
			stm.setString(2, courseCode); // Using course code for second parameters
		}, (ResultSet results) -> {
			if (results.next()) {
				return results.getInt("count") > 0; // Check if results for enrollment in specific course for a student
													// is greater than 0
			}
			return false; // Otherwise, student is not enrolled in course
		});
	}

}
