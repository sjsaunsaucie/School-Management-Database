package model;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.sql.ResultSet;

import my_util.DatabaseUtil;

public class TeacherCourseDA {

	// Gets all Teacher Course Assignments
	public ArrayList<TeacherCourse> getAllTeacherCourses() {
		// Query to be executed
		String query = "SELECT id, teacher_id, course_code FROM tb_teacher_courses";
		// Executes query and processes , and returns results
		return new DatabaseUtil().executeQuery(query, null, // No parameters needed
				(ResultSet results) -> {
					ArrayList<TeacherCourse> teacherCourses = new ArrayList<>();
					// Iterate through query results, and store TeacherCourse object in ArrayList
					while (results.next()) {
						int id = results.getInt("id"); // gets ID value
						int teacherId = results.getInt("teacher_id");
						String courseCode = results.getString("course_code");
						// Create TeacherCourse object using retrieved values
						TeacherCourse teacherCourse = new TeacherCourse(id, teacherId, courseCode);
						teacherCourses.add(teacherCourse); // Adds to ArrayList
					}

					return teacherCourses; // Returns list of TeacherCourse objects
				});
	}

	// Method to get the teacher course assignments by the teachers ID
	public ArrayList<TeacherCourse> getTeacherCoursesByTeacherId(int teacherId) {
		String query = "SELECT id, teacher_id, course_code FROM tb_teacher_courses WHERE teacher_id = ?";
		// Executes query, processes paramaters, and returns results
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, teacherId); // Placeholder for teacher_id
		}, (ResultSet results) -> {
			ArrayList<TeacherCourse> teacherCourses = new ArrayList<>(); // ArrayList to store TeacherCourse objects
			// Iterates through query results and stores values
			while (results.next()) {
				int id = results.getInt("id");
				int getTeacherId = results.getInt("teacher_id");
				String courseCode = results.getString("course_code");
				// Creates TeacherCourse object using retrieved values
				TeacherCourse teacherCourse = new TeacherCourse(id, getTeacherId, courseCode);
				teacherCourses.add(teacherCourse); // Stores in ArrayList
			}

			return teacherCourses; // Returns ArrayList objects
		});
	}

	// Method to get teacher course assignments based on course code
	public ArrayList<TeacherCourse> getTeacherCoursesByCourseCode(String courseCode) {
		String query = "SELECT id, teacher_id, course_code FROM tb_teacher_courses WHERE course_code = ?";
		// Again, executes query, processes parameters, and returns results
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, courseCode); // Placeholder for query, also how we are identifying teacher course
											// assignments
		},
				// Processes results, as they will be stored as teacher course objects in an
				// ArrayList
				(ResultSet results) -> {
					ArrayList<TeacherCourse> teacherCourses = new ArrayList<>();
					// Iterate through query results and retrieve all appropriate values
					while (results.next()) {
						int id = results.getInt("id");
						int teacherId = results.getInt("teacher_id");
						String getCourseCode = results.getString("course_code");
						// Store all retrieved values in TeacherCourse object
						TeacherCourse teacherCourse = new TeacherCourse(id, teacherId, getCourseCode);
						teacherCourses.add(teacherCourse); // Add object to teacherCourse
					}

					return teacherCourses; // Return TeacherCourse objects in teacherCourses
				});
	}

	// Method to add a new teacher course assignment
	public boolean addTeacherCourse(TeacherCourse teacherCourse) {
		String query = "INSERT INTO tb_teacher_courses (teacher_id, course_code) VALUES (?, ?)";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, teacherCourse.getTeacher_id()); // Parameter for placeholder 1, the teacher_id
			stm.setString(2, teacherCourse.getCourse_code()); // Parameter for placeholder 2, the course code
		}, null // No result processing needed for insert
		);
	}

	// Method to delete a teacher course assignment by the teachers id
	public boolean deleteTeacherCourse(int teacherCourseId) {
		String query = "DELETE FROM tb_teacher_courses WHERE id = ?";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, teacherCourseId); // Parameter for WHERE id = ?
		}, null // No result processing needed for delete
		);
	}

	// Method to remove a teacher from a course
	public boolean removeTeacherFromCourse(int teacherId, String courseCode) {
		// Query to be executed
		String query = "DELETE FROM tb_teacher_courses WHERE teacher_id = ? AND course_code = ?";
		// Executes query with appropriate parameter bindings
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, teacherId);
			stm.setString(2, courseCode);
		}, null // No result processing needed for delete
		);
	}

	// Method to check if a teacher is assigned to a course or not
	public boolean isTeacherAssignedToCourse(int teacherId, String courseCode) {
		// Query to be executed, retrieved from SQL implementation queries
		String query = "SELECT COUNT(*) as count FROM tb_teacher_courses WHERE teacher_id = ? AND course_code = ?";
		// Execute query with appropriate parameters
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, teacherId);
			stm.setString(2, courseCode);
		},
				// Iterate through query results and confirm that every teacher is assigned to
				// at least one course
				(ResultSet results) -> {
					if (results.next()) {
						return results.getInt("count") > 0;
					}
					return false; // Otherwise, there are teachers not assigned to courses
				});
	}
}
