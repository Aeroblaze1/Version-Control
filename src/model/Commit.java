package model;

public class Commit {
	private int id;
	private String message;
	private String timestamp;
	private String[] files;

	public Commit(int id, String message, String timestamp, String[] files) {
		this.id = id;
		this.message = message;
		this.timestamp = timestamp;
		this.files = files;
	}

	public int getId() {
		return id;
	}

	public String getMessage() {
		return message;
	}

	public String getTimestamp() {
		return timestamp;
	}

	public String[] getFiles() {
		return files;
	}
}
