package model;

public class Message {

	private int id, sender_id, recipient_id;
	private String code_code, subject, message, timestamp, status;
	private String senderFName, senderLName;

	public Message(int id, int sender_id, int recipient_id, String code_code, String subject, String message,
			String timestamp, String status) {
		this.id = id;
		this.sender_id = sender_id;
		this.recipient_id = recipient_id;
		this.code_code = code_code;
		this.subject = subject;
		this.message = message;
		this.timestamp = timestamp;
		this.status = status;
	}

	public Message() {

	}

	// Getters and setters

	/**
	 * @return the id
	 */
	public int getId() {
		return id;
	}

	/**
	 * @return the senderFN
	 */
	public String getSenderFName() {
		return senderFName;
	}

	/**
	 * @param senderFN the senderFN to set
	 */
	public void setSenderFName(String senderFN) {
		this.senderFName = senderFN;
	}

	/**
	 * @return the senderLN
	 */
	public String getSenderLName() {
		return senderLName;
	}

	/**
	 * @param senderLN the senderLN to set
	 */
	public void setSenderLName(String senderLN) {
		this.senderLName = senderLN;
	}

	/**
	 * @return the timestamp
	 */
	public String getTimestamp() {
		return timestamp;
	}

	/**
	 * @param timestamp the timestamp to set
	 */
	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	/**
	 * @return the status
	 */
	public String getStatus() {
		return status;
	}

	/**
	 * @param status the status to set
	 */
	public void setStatus(String status) {
		this.status = status;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(int id) {
		this.id = id;
	}

	/**
	 * @return the sender_id
	 */
	public int getSender_id() {
		return sender_id;
	}

	/**
	 * @param sender_id the sender_id to set
	 */
	public void setSender_id(int sender_id) {
		this.sender_id = sender_id;
	}

	/**
	 * @return the recipient_id
	 */
	public int getRecipient_id() {
		return recipient_id;
	}

	/**
	 * @param recipient_id the recipient_id to set
	 */
	public void setRecipient_id(int recipient_id) {
		this.recipient_id = recipient_id;
	}

	/**
	 * @return the code_code
	 */
	public String getCode_code() {
		return code_code;
	}

	/**
	 * @param code_code the code_code to set
	 */
	public void setCode_code(String code_code) {
		this.code_code = code_code;
	}

	/**
	 * @return the subject
	 */
	public String getSubject() {
		return subject;
	}

	/**
	 * @param subject the subject to set
	 */
	public void setSubject(String subject) {
		this.subject = subject;
	}

	/**
	 * @return the message
	 */
	public String getMessage() {
		return message;
	}

	/**
	 * @param message the message to set
	 */
	public void setMessage(String message) {
		this.message = message;
	}

	// custom methods
	@Override
	public String toString() {
		return "Message [id=" + id + ", sender_id=" + sender_id + ", recipient_id=" + recipient_id + ", code_code="
				+ code_code + ", subject=" + subject + ", message=" + message + ", timestamp=" + timestamp + ", status="
				+ status + ", senderName=" + (senderFName != null ? senderFName + " " + senderLName : "") + "]";
	}
}
