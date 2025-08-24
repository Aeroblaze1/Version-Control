package core;

import model.Commit;

import java.io.*;


public class VersionManager {
	
	class CommitNode {
	    Commit commit;
	    CommitNode left, right;

	    public CommitNode(Commit commit) {
	        this.commit = commit;
	        this.left = this.right = null;
	    }
	}

	class CommitBinaryTree {
	    private CommitNode root;

	    public CommitBinaryTree() {
	        root = null;
	    }

	    // Insert a commit into the tree, maintaining sorted order by commit ID
	    public void insert(Commit commit) {
	        root = insertRec(root, commit);
	    }

	    private CommitNode insertRec(CommitNode root, Commit commit) {
	        if (root == null) {
	            root = new CommitNode(commit);
	            return root;
	        }

	        // Compare commit ID and decide whether to go left or right
	        if (commit.getId() < root.commit.getId()) {
	            root.left = insertRec(root.left, commit);
	        } else if (commit.getId() > root.commit.getId()) {
	            root.right = insertRec(root.right, commit);
	        }

	        return root;
	    }

	    // In-order traversal to print commit log
	    public void printInOrder() {
	        printInOrderRec(root);
	    }

	    private void printInOrderRec(CommitNode root) {
	        if (root != null) {
	            printInOrderRec(root.left);
	            // Print the commit details
	            System.out.println("Commit ID: " + root.commit.getId());
	            System.out.println("Message: " + root.commit.getMessage());
	            System.out.println("Timestamp: " + root.commit.getTimestamp());
	            System.out.println("Files: " + String.join(", ", root.commit.getFiles()));
	            System.out.println("---------------------------");
	            printInOrderRec(root.right);
	        }
	    }
	}	

    private CommitBinaryTree commitTree;
    private static final String COMMIT_LOG_FILE = "commits.log";

    public VersionManager() {
        commitTree = new CommitBinaryTree();
        loadCommitsFromFile();  // Load any existing commit history when the program starts
    }

    // Add a new commit to the in-memory tree and save it to file
    public void saveCommit(Commit commit) {
        commitTree.insert(commit);  // Insert commit into the binary tree
        appendCommitToFile(commit);  // Save commit to the file
    }

    // Print the commit log to the console using in-order traversal
    public void printCommitLog() {
        commitTree.printInOrder();  // In-order traversal to print commit log
    }

    // Append commit details to the log file
    private void appendCommitToFile(Commit commit) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(COMMIT_LOG_FILE, true))) {
            writer.write(commit.getId() + "," + commit.getMessage() + "," + commit.getTimestamp() + "," + String.join(",", commit.getFiles()));
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving commit to file: " + e.getMessage());
        }
    }

    // Load existing commits from the log file into memory and insert into the binary tree
    private void loadCommitsFromFile() {
        File file = new File(COMMIT_LOG_FILE);
        if (!file.exists()) {
            return;  // No commit history file exists
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(COMMIT_LOG_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 4);
                if (parts.length < 4) continue; // Skip malformed lines

                int id = Integer.parseInt(parts[0]);
                String message = parts[1];
                String timestamp = parts[2];
                String[] files = parts[3].split(",");

                Commit commit = new Commit(id, message, timestamp, files);
                commitTree.insert(commit);  // Add commit to the binary tree
            }
        } catch (IOException e) {
            System.out.println("Error reading commit history: " + e.getMessage());
        }
    }
}
