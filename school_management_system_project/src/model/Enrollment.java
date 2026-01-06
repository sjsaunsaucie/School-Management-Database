package model;

import java.sql.Date;

public class Enrollment {

	private int id, student_id;
	private String course_code;
	private Date enrollment_date;

	public Enrollment(int id, int student_id, String course_code, Date enrollment_date) {
		this.id = id;
		this.student_id = student_id;
		this.course_code = course_code;
		this.enrollment_date = enrollment_date;
	}

	public Enrollment() {

	}

	// Getters and setters
	/**
	 * @return the id
	 */
	public int getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(int id) {
		this.id = id;
	}

	/**
	 * @return the student_id
	 */
	public int getStudent_id() {
		return student_id;
	}

	/**
	 * @param student_id the student_id to set
	 */
	public void setStudent_id(int student_id) {
		this.student_id = student_id;
	}

	/**
	 * @return the course_code
	 */
	public String getCourse_code() {
		return course_code;
	}

	/**
	 * @param course_code the course_code to set
	 */
	public void setCourse_code(String course_code) {
		this.course_code = course_code;
	}

	/**
	 * @return the enrollment_date
	 */
	public Date getEnrollment_date() {
		return enrollment_date;
	}

	/**
	 * @param enrollment_date the enrollment_date to set
	 */
	public void setEnrollment_date(Date enrollment_date) {
		this.enrollment_date = enrollment_date;
	}

	// custom methods
	@Override
	public String toString() {
		return "Enrollment [id=" + id + ", student_id=" + student_id + ", course_code=" + course_code
				+ ", enrollment_date=" + enrollment_date + "]";
	}
}
