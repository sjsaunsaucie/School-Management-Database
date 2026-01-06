package model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import my_util.DatabaseUtil;

public class UserDA {

	// Authenticates a user with email and password
	public User getUserByEmailAndPassword(String email, String hashedPassword) {
		// Specified query (retrieved from SQL queries implementation)
		String query = "SELECT id, first_name, last_name, email, role_type FROM tb_user WHERE email = ? AND password = ?";
		// Executes query using email and hashedPassword as parameters
		return new DatabaseUtil().executeQuery(query, stm -> {
			stm.setString(1, email); // first parameter to assess
			stm.setString(2, hashedPassword); // second parameter to assess
		}, results -> {
			// Checks if query returned any results and retrieves the data
			if (results.next()) {
				int id = results.getInt("id");
				String firstName = results.getString("first_name");
				String lastName = results.getString("last_name");
				String roleType = results.getString("role_type");
				return new User(id, firstName, lastName, email, roleType); // Creates user object using the above values
			}
			return null;
		});
	}

	// Gets a user by only their email
	public User getUserByEmail(String email) {
		String query = "SELECT id, first_name, last_name, email, role_type, password FROM tb_user WHERE email = ?";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, email);
		}, (ResultSet results) -> {
			if (results.next()) {
				int id = results.getInt("id");
				String firstName = results.getString("first_name");
				String lastName = results.getString("last_name");
				String roleType = results.getString("role_type");
				String password = results.getString("password");
				User user = new User(id, firstName, lastName, email, password, roleType);
				return user;
			}
			return null;
		});
	}

	// Adds a new user to the database
	public boolean addUser(User user) {
		String query = "INSERT INTO tb_user (first_name, last_name, email, password, role_type) VALUES (?, ?, ?, ?, ?)";
		// Executes query and maps parameters to query placeholders
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, user.getFirstName());
			stm.setString(2, user.getLastName());
			stm.setString(3, user.getEmail());
			stm.setString(4, user.getPassword());
			stm.setString(5, user.getRoleType());
		}, null // No result processing needed for insert
		);
	}

	// Gets all users from the database
	public ArrayList<User> getAllUsers() {
		String query = "SELECT id, first_name, last_name, email, role_type FROM tb_user";

		return new DatabaseUtil().executeQuery(query, null, // No parameters needed, pulling from same table
				(ResultSet results) -> {
					ArrayList<User> users = new ArrayList<>(); // Used to store users
					// Iterates through all query results and extracts appropriate values
					while (results.next()) {
						int id = results.getInt("id");
						String firstName = results.getString("first_name");
						String lastName = results.getString("last_name");
						String email = results.getString("email");
						String roleType = results.getString("role_type");
						User user = new User(id, firstName, lastName, email, roleType); // Creates User object using
																						// retrieved data
						users.add(user); // Adds User object to ArrayList
					}
					return users; // Returns ArrayList of all users records from database
				});
	}

	// Updates an existing user in the database
	public boolean updateUser(User user) {
		String query = "UPDATE tb_user SET first_name = ?, last_name = ?, email = ? WHERE id = ? AND role_type = ?";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, user.getFirstName());
			stm.setString(2, user.getLastName());
			stm.setString(3, user.getEmail());
			stm.setInt(4, user.getId());
			stm.setString(5, user.getRoleType());
		}, null // No result processing needed for update
		);
	}

	// Deletes a user from the database
	public boolean deleteUser(int userId) {
		String query = "DELETE FROM tb_user WHERE id = ?";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, userId);
		}, null // No result processing needed for delete method
		);
	}

	// Gets all users with a specific role
	public ArrayList<User> getUserByRoleType(String role) {
		String query = "SELECT id, first_name, last_name, email FROM tb_user WHERE role_type = ?";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, role);
		}, (ResultSet results) -> {
			ArrayList<User> users = new ArrayList<>();
			while (results.next()) {
				int id = results.getInt("id");
				String firstName = results.getString("first_name");
				String lastName = results.getString("last_name");
				String email = results.getString("email");
				User user = new User(id, firstName, lastName, email, role);
				users.add(user);
			}
			return users;
		});
	}

	// Gets a user by their specific ID
	public User getUserById(int userId) {
		String query = "SELECT id, first_name, last_name, email, role_type FROM tb_user WHERE id = ?";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, userId);
		}, (ResultSet results) -> {
			if (results.next()) {
				int id = results.getInt("id");
				String firstName = results.getString("first_name");
				String lastName = results.getString("last_name");
				String email = results.getString("email");
				String roleType = results.getString("role_type");
				return new User(id, firstName, lastName, email, roleType);
			}
			return null;
		});
	}

	// updates a users password
	public boolean updatePassword(int userId, String hashedPassword) {
		String query = "UPDATE tb_user SET password = ? WHERE id = ?";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, hashedPassword);
			stm.setInt(2, userId);
		}, null // No result processing needed for update
		);
	}

	// Checks if user exists with the given email
	public boolean checkEmailExists(String email) {
		String query = "SELECT COUNT(*) as count FROM tb_user WHERE email = ?";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, email);
		}, (ResultSet results) -> {
			if (results.next()) {
				return results.getInt("count") > 0;
			}
			return false;
		});
	}
}
