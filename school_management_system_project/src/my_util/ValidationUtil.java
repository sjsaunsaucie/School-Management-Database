package my_util;

import java.util.regex.Pattern;

public class ValidationUtil {

	// Regular expression for email validation
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");  // Pattern matching
    
    // Regular expression for course code validation
    private static final Pattern COURSE_CODE_PATTERN = 
        Pattern.compile("^[A-Z]{2,5}[0-9]{2,3}$");
    
    // Method to validate an email address
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    // Method to validate a user's name
    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty() && name.length() <= 50;
    }
    
  // Method to validate a password
    public static boolean isValidPassword(String password) {
        // Password should be at least 8 characters
        return password != null && password.length() >= 8;
    }
   
    // Method to validate a course code
    public static boolean isValidCourseCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        return COURSE_CODE_PATTERN.matcher(code).matches();
    }
    
   // Method to validate course name
    public static boolean isValidCourseName(String name) {
        return name != null && !name.trim().isEmpty() && name.length() <= 100;
    }
   
	// Method to validate course capacity
    public static boolean isValidCapacity(int capacity) {
        return capacity >= 1 && capacity <= 100;
    }
    
    // Method to check if a field is empty or null 
    public static boolean isRequiredFieldValid(String field) {
        return field != null && !field.trim().isEmpty();
    }
}
