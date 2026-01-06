package my_util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

import model.UserDA;

public class SecurityUtil {

	// Hashes a password using SHA-256
	public static String hashPassword(String password) {
		try {
			// Initializes a MessageDigest instance using SHA-256
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			// Converts the input password strung into sequence of bytes using UTF-8
			byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
			// Used to build the hash as a hexadecimal string as represented by database
			StringBuilder hexString = new StringBuilder();
			// Iterates over each byte
			for (byte b : hash) {
				String hex = Integer.toHexString(0xff & b); // Converts byte to hexadecimal representation
				if (hex.length() == 1) {
					hexString.append('0'); // Ensures string is at least 2 characters long
				}
				hexString.append(hex); // Append to the string builder to continue building hash
			}

			return hexString.toString(); // Converts to single string and returns hashed password
		}
		// Catches any exceptions and tracks the error
		catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	// Method to generate a random password with specified length
	public static String generateRandomPassword(int length) {
		final String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()"; // All possible
																											// characters
		SecureRandom random = new SecureRandom(); // Generates random numbers securely
		StringBuilder stringBuilder = new StringBuilder(); // Constructs the password
		// Loop to generate the number of random chars for password
		for (int i = 0; i < length; i++) {
			int randomIndex = random.nextInt(chars.length()); // Generates random index within range of length
			stringBuilder.append(chars.charAt(randomIndex)); // Appends char to random index to the password
		}

		return stringBuilder.toString(); // Converts stringBuilder to string and returns generated password
	}

	// Method to reset the users password
	public static String resetPassword(int userId) {
		// Generate new random password
		String newPassword = generateRandomPassword(10);

		// Hash the password
		String hashedPassword = hashPassword(newPassword);

		// Update in the database
		UserDA userDA = new UserDA();
		boolean success = userDA.updatePassword(userId, hashedPassword);

		if (success) {
			return newPassword; // Return plain text password to user
		} else {
			return null; // Otherwise, password reset failed
		}
	}

	// Method to change a user's password
	public static boolean changePassword(int userId, String newPassword) {
		// Hash the password
		String hashedPassword = hashPassword(newPassword);

		// Update in the database
		UserDA userDA = new UserDA();
		return userDA.updatePassword(userId, hashedPassword);
	}
}
