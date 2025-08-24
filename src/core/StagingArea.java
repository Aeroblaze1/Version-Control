package core;

import java.io.File;

class Node {
	String fileName;
	Node next;

	Node(String fileName) {
		this.fileName = fileName;
		this.next = null;
	}
}

public class StagingArea {
	private Node head;

	public StagingArea() {
		this.head = null;
	}

	// CREATE - Add file to staging area
	public boolean addFile(String filename) {
		if (contains(filename))
			return false;

		Node newNode = new Node(filename);
		if (head == null) {
			head = newNode;
		} else {
			Node temp = head;
			while (temp.next != null)
				temp = temp.next;
			temp.next = newNode;
		}
		return true;
	}

	// UPDATE - RENAMING THE FILE
	public boolean renameFile(String oldName, String newName) {
		Node current = head;
		while (current != null) {
			if (current.fileName.equals(oldName)) {
				File oldFile = new File(oldName);
				File newFile = new File(newName);

				if (!oldFile.exists()) {
					System.out.println("Error: File does not exist on disk.");
					return false;
				}

				if (newFile.exists()) {
					System.out.println("Error: A file with the new name already exists.");
					return false;
				}

				boolean renamed = oldFile.renameTo(newFile);
				if (!renamed) {
					System.out.println("Error: Failed to rename the file on disk.");
					return false;
				}

				// Update in linked list
				current.fileName = newName;
				return true;
			}
			current = current.next;
		}
		return false; // Old filename not found in staging
	}

	// DELETE - Remove file from staging area
	public boolean removeFile(String filename) {
		if (head == null)
			return false;

		if (head.fileName.equals(filename)) {
			head = head.next;
			return true;
		}

		Node prev = null;
		Node curr = head;

		while (curr != null && !curr.fileName.equals(filename)) {
			prev = curr;
			curr = curr.next;
		}

		if (curr == null)
			return false;

		prev.next = curr.next;
		return true;
	}

	// READ - Check if file exists
	public boolean contains(String filename) {
		Node temp = head;
		while (temp != null) {
			if (temp.fileName.equals(filename))
				return true;
			temp = temp.next;
		}
		return false;
	}

	// READ - Return all files
	public String[] getFilesCopy() {
		int count = 0;
		Node temp = head;
		while (temp != null) {
			count++;
			temp = temp.next;
		}

		String[] files = new String[count];
		temp = head;
		int index = 0;
		while (temp != null) {
			files[index++] = temp.fileName;
			temp = temp.next;
		}
		return files;
	}

	// Check if staging area is empty
	public boolean isEmpty() {
		return head == null;
	}

	// READ - Show current status of staging area
	public void status() {
		if (head == null) {
			System.out.println("Staging area is empty.");
			return;
		}

		System.out.println("Staged files:");
		Node temp = head;
		while (temp != null) {
			System.out.println(" - " + temp.fileName);
			temp = temp.next;
		}
	}

	// Clear the staging area
	public void clear() {
		head = null;
	}
}
