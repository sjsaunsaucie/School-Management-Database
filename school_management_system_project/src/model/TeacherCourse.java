package model;

public class TeacherCourse {

	private int id, teacher_id;
	private String course_code;

	public TeacherCourse(int id, int teacher_id, String course_code) {
		this.id = id;
		this.teacher_id = teacher_id;
		this.course_code = course_code;
	}

	public TeacherCourse() {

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
	 * @return the teacher_id
	 */
	public int getTeacher_id() {
		return teacher_id;
	}

	/**
	 * @param teacher_id the teacher_id to set
	 */
	public void setTeacher_id(int teacher_id) {
		this.teacher_id = teacher_id;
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

	// custom methods
	@Override
	public String toString() {
		return "TeacherCourse [id=" + id + ", teacher_id=" + teacher_id + ", course_code=" + course_code + "]";
	}

}
