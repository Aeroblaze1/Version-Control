package core;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import model.Commit;

public class Repository {

	private final StagingArea stagingArea;
	private final VersionManager versionManager;
	private int commitCounter = 0;
	private final String VCS_DIR = "vcs";
	private final ArrayList<String> committedFiles = new ArrayList<>(); // Track committed files

	public Repository() {
		stagingArea = new StagingArea();
		versionManager = new VersionManager();
		loadCommittedFiles(); // Load previously committed files from the file
	}

	// CREATE / INIT
	public void init() {
		File vcsFolder = new File(VCS_DIR);
		if (!vcsFolder.exists()) {
			if (vcsFolder.mkdir()) {
				System.out.println("Repository initialized. 'vcs/' folder created.");
			} else {
				System.out.println("Failed to create 'vcs/' folder.");
			}
		} else {
			System.out.println("Repository already initialized.");
		}
	}

	// CREATE
	public void addFile(String filename) {

		// Check if the file exists in the working directory
		File file = new File(filename);
		if (!file.exists()) {
			System.out.println("Error: File " + filename + " does not exist in the directory.");
			return;
		}

		if (committedFiles.contains(filename)) {
			System.out.println("Error: File " + filename + " has already been committed and cannot be added again.");
			return;
		}

		boolean added = stagingArea.addFile(filename);
		if (added) {
			System.out.println("File added to staging area: " + filename);
		} else {
			System.out.println("File already in staging area: " + filename);
		}
	}

	// DELETE
	public void removeFile(String filename) {
		boolean removed = stagingArea.removeFile(filename);
		if (removed) {
			System.out.println("File removed from staging area: " + filename);
		} else {
			System.out.println("File not found in staging area.");
		}
	}

	// UPDATE
	public void commit(String message) {
		if (stagingArea.isEmpty()) {
			System.out.println("Nothing to commit. Staging area is empty.");
			return;
		}

		// Format LocalDateTime to String
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		String timestamp = LocalDateTime.now().format(formatter);

		// Commit files and save them in version manager
		Commit newCommit = new Commit(++commitCounter, message, timestamp, stagingArea.getFilesCopy());
		versionManager.saveCommit(newCommit);

		// Add committed files to the list to prevent future commits or adds
		for (String file : stagingArea.getFilesCopy()) {
			committedFiles.add(file);
		}

		// Save committed files to the file
		saveCommittedFiles();

		// Clear the staging area after commit
		stagingArea.clear();

		// Output commit info
		System.out.println("Commit successful: ID " + newCommit.getId());
	}

	// ALSO UPDATE - in the form of renaming the file
	public void renameFile(String oldName, String newName) {
		boolean result = stagingArea.renameFile(oldName, newName);
		if (result) {
			System.out.println("File renamed in staging area: " + oldName + " -> " + newName);
		} else {
			System.out.println("Error: File not found in staging area.");
		}
	}

	// READ

	public void showStatus() {
		stagingArea.status();
	}

	public void showLog() {
		versionManager.printCommitLog();
	}

	// Load committed files from the file
	private void loadCommittedFiles() {
		try (BufferedReader br = new BufferedReader(new FileReader("committedFiles.txt"))) {
			String line;
			while ((line = br.readLine()) != null) {
				committedFiles.add(line.trim());
			}
		} catch (IOException e) {
			System.out.println("Error loading committed files: " + e.getMessage());
		}
	}

	// Save committed files to the file
	private void saveCommittedFiles() {
		try (BufferedWriter bw = new BufferedWriter(new FileWriter("committedFiles.txt"))) {
			for (String file : committedFiles) {
				bw.write(file);
				bw.newLine();
			}
		} catch (IOException e) {
			System.out.println("Error saving committed files: " + e.getMessage());
		}
	}

}
