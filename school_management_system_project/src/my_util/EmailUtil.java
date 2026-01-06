package my_util;

import java.util.ArrayList;

import model.Message;
import model.MessageDA;
import model.User;
import model.UserDA;

public class EmailUtil {

	private MessageDA messageDA;
	private UserDA userDA;

	public EmailUtil() {
		messageDA = new MessageDA();
		userDA = new UserDA();
	}

	// Sends a message from one user to another and stores it in the database
	public boolean sendMessage(int senderId, int recipientId, String courseCode, String subject,
			String messageContent) {
		// Create the message object
		Message message = new Message();
		message.setSender_id(senderId);
		message.setRecipient_id(recipientId);
		message.setCode_code(courseCode);
		message.setSubject(subject);
		message.setMessage(messageContent);
		message.setStatus("unread");

		// Add message to the database
		return messageDA.addMessage(message);
	}

	// Method that gets all unread messages for a user
	public ArrayList<Message> getUnreadMessages(int userId) {
		// Fetches all messages for specific user
		ArrayList<Message> allMessages = messageDA.getMessagesByRecipient(userId);
		// Initializes empty list to store unread messages
		ArrayList<Message> unreadMessages = new ArrayList<>();

		// Filter only unread messages
		for (Message message : allMessages) {
			// Checks for status "unread"
			if (message.getStatus().equals("unread")) {
				unreadMessages.add(message); // Adds unread messages to ArrayList
			}
		}

		return unreadMessages; // Returns unread messages
	}

	// Method to get all messages for a specific user
	public ArrayList<Message> getAllMessages(int userId) {
		return messageDA.getMessagesByRecipient(userId);
	}

	// Method to mark a message as "read"
	public boolean markAsRead(int messageId) {
		return messageDA.updateMessageStatus(messageId, "read");
	}

	// Method to get the sender's ID
	public User getSender(int senderId) {
		return userDA.getUserById(senderId);
	}

	// Method to get the recipient'S ID
	public User getRecipient(int recipientId) {
		return userDA.getUserById(recipientId);
	}

	// Method to get the first name and last of the sender
	public String getSenderName(int senderId) {
		User sender = userDA.getUserById(senderId); // Gets the sender's ID
		if (sender != null) {
			return sender.getFirstName() + " " + sender.getLastName(); // Returns sender's full name
		}
		return "Unknown User"; // Otherwise, unknown user
	}

	// Gets the full name of the recipient, similar to method above
	public String getRecipientName(int recipientId) {
		User recipient = userDA.getUserById(recipientId);
		if (recipient != null) {
			return recipient.getFirstName() + " " + recipient.getLastName();
		}
		return "Unknown User";
	}

	// Notifies a user that they have unread messages
	public int checkForUnreadMessages(int userId) {
		ArrayList<Message> unreadMessages = getUnreadMessages(userId);
		return unreadMessages.size(); // Returns the number of unread messages
	}
}
