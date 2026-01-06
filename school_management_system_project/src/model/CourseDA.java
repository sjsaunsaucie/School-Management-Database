package model;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import my_util.*;

public class CourseDA {

	// View a specific course by course code
	public Course getCourseByCode(String courseCode) {
		String query = "SELECT code, name, description, max_capacity, status FROM tb_course WHERE code = ?";
		// Execute the query above
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, courseCode); // Parameter for query placeholder
		}, results -> {
			if (results.next()) {
				String code = results.getString("code");
				String name = results.getString("name");
				String description = results.getString("description");
				int max_capacity = results.getInt("max_capacity");
				String status = results.getString("status");
				return new Course(code, name, description, max_capacity, status); // Returns a new Course object using
																					// retrieved values
			}
			return null; // Otherwise, cannot find course
		});
	}

	// View all courses
	public ArrayList<Course> getCourseList() {
		String query = "SELECT code, name, description, max_capacity, status FROM tb_course";
		// Execute query
		return new DatabaseUtil().executeQuery(query, null, results -> {
			ArrayList<Course> courseList = new ArrayList<>(); // Store Course objects in courseList ArrayList
			// Iterate through query results and create Course object using retrieved values
			while (results.next()) {
				String code = results.getString("code");
				String name = results.getString("name");
				String description = results.getString("description");
				int max_capacity = results.getInt("max_capacity");
				String status = results.getString("status");
				Course course = new Course(code, name, description, max_capacity, status);
				courseList.add(course);
			}
			return courseList; // Return the list of Course objects
		});
	}

	// Create/Add a new course to the database
	public boolean addCourse(Course course) {
		String query = "INSERT INTO tb_course (code, name, description, max_capacity, status) VALUES (?, ?, ?, ?, 'active')";
		// Execute query
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, course.getCode());
			stm.setString(2, course.getName());
			stm.setString(3, course.getDescription());
			stm.setInt(4, course.getMax_capacity());
		}, null // No resulted processing needed for INSERT query
		);
	}

	// Update an existing course
	public boolean updateCourse(Course course) {
		String query = "UPDATE tb_course SET name = ?, description = ?, max_capacity = ?, status = ? WHERE code = ?";
		// Execute query
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, course.getName());
			stm.setString(2, course.getDescription());
			stm.setInt(3, course.getMax_capacity());
			stm.setString(4, course.getStatus());
			stm.setString(5, course.getCode());
		}, null // No result processing needed for updating course
		);
	}

	// Delete a course
	public boolean deleteCourse(String courseCode) {
		String query = "DELETE FROM tb_course WHERE code = ?";
		// Execute query
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, courseCode); // Parameter for deleting method based on courseCode
		}, null // Just deleting a course
		);
	}
}
