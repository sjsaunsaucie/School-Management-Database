package model;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.sql.ResultSet;

import my_util.DatabaseUtil;

public class MessageDA {
	// Retrieves all messages for a specific recipient from the database
	public ArrayList<Message> getMessagesByRecipient(int recipientId) {
		String query = "SELECT * FROM tb_message WHERE recipient_id = ? ORDER BY timestamp DESC";
		// Executes the query and processes the parameters and results
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, recipientId); // parameter for query placeholder
		}, (ResultSet results) -> {
			ArrayList<Message> messageList = new ArrayList<>(); // Creates new ArrayList to store Message objects
			// Iterates through query results and extracts the values of each column from
			// current row
			while (results.next()) {
				int id = results.getInt("id");
				int senderId = results.getInt("sender_id");
				int getRecipientId = results.getInt("recipient_id");
				String courseCode = results.getString("code_code");
				String subject = results.getString("subject");
				String messageText = results.getString("message");
				String timestamp = results.getString("timestamp");
				String status = results.getString("status");
				// Creates new Message object using the retrieved values
				Message message = new Message(id, senderId, getRecipientId, courseCode, subject, messageText, timestamp,
						status);
				messageList.add(message); // Adds Message object to messageList
			}

			return messageList; // Returns the list of Message objects from database
		});
	}

	// Method to get messages based on their course code ex (BIO101)
	public ArrayList<Message> getMessagesByCourse(int recipientId, String courseCode) {
		// Query to be executed and was retrieved from SQL queries implementation
		String query = "SELECT m.id, m.sender_id, m.recipient_id, m.code_code, m.subject, m.message, m.timestamp, m.status, "
				+ "s.first_name AS sender_first_name, s.last_name AS sender_last_name " + "FROM tb_message m "
				+ "JOIN tb_user s ON m.sender_id = s.id " + "WHERE m.recipient_id = ? AND m.code_code = ? "
				+ "ORDER BY m.timestamp DESC";
		// Executes query, processes parameters, and returns results from query
		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setInt(1, recipientId);
			stm.setString(2, courseCode);
		}, (ResultSet results) -> {
			ArrayList<Message> messageList = new ArrayList<>();
			while (results.next()) {
				int id = results.getInt("id");
				int senderId = results.getInt("sender_id");
				int getRecipientId = results.getInt("recipient_id");
				String getCourseCode = results.getString("code_code");
				String subject = results.getString("subject");
				String messageText = results.getString("message");
				String timestamp = results.getString("timestamp");
				String status = results.getString("status");
				String senderFirstName = results.getString("sender_first_name");
				String senderLastName = results.getString("sender_last_name");

				Message message = new Message(id, senderId, getRecipientId, getCourseCode, subject, messageText,
						timestamp, status);
				// Sets the sender's first and last name in message object for clarity
				message.setSenderFName(senderFirstName);
				message.setSenderLName(senderLastName);

				messageList.add(message);
			}
			return messageList; // Returns list of Message Objects
		});
	}

	// Method to add a message to the database
	public boolean addMessage(Message message) {
		String query = "INSERT INTO tb_message (sender_id, recipient_id, code_code, subject, message, status) VALUES (?, ?, ?, ?, ?, ?)";
		// Try executing query and setting values for placeholders
		try {
			return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
				stm.setInt(1, message.getSender_id());
				stm.setInt(2, message.getRecipient_id());
				stm.setString(3, message.getCode_code());
				stm.setString(4, message.getSubject());
				stm.setString(5, message.getMessage());
				stm.setString(6, message.getStatus() != null ? message.getStatus() : "unread");
			}, null); // No need to process, this is an INSERT operation
		}
		// Catch the error if something fails during execution
		catch (Exception e) {
			System.out.println("Error adding message: " + e.getMessage());
			e.printStackTrace();
			return false;
		}
	}

	// Method to update the status of a message
	public boolean updateMessageStatus(int messageId, String status) {
		String query = "UPDATE tb_message SET status = ? WHERE id = ?";

		return new DatabaseUtil().executeQuery(query, (PreparedStatement stm) -> {
			stm.setString(1, status); // Sets the status to new status value (read or unread)
			stm.setInt(2, messageId); // ID of the message that needs updating
		}, null // No result processing needed for update
		);
	}
}
