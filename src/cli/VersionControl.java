package cli;

import java.util.Scanner;

import core.Repository;

public class VersionControl {

	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);
		Repository repo = new Repository();

		printMenu(); // initial help interface print

		while (true) {// runs infinitely unless the user gives external command to exit
			System.out.print("\n> ");
			String input = scanner.nextLine().trim();

			if (input.isEmpty())
				continue;

			String[] tokens = input.split(" ", 2);
			String command = tokens[0];

			switch (command) {// the command handler which calls upon the respective methods in the Repository
								// class
			case "init":
				repo.init();
				break;

			case "add":
				if (tokens.length < 2) {
					System.out.println("Usage: add <filename>");
				} else {
					repo.addFile(tokens[1]);
				}
				break;

			case "remove":
				if (tokens.length < 2) {
					System.out.println("Usage: remove <filename>");
				} else {
					repo.removeFile(tokens[1]);
				}
				break;

			case "rename":
				if (tokens.length < 2 || tokens[1].split(" ").length != 2) {
					System.out.println("Usage: rename <oldFilename> <newFilename>");
				} else {
					String[] names = tokens[1].split(" ");
					repo.renameFile(names[0], names[1]);
				}
				break;

			case "status":
				if (tokens.length != 1) {
					System.out.println("Usage: status");
				} else {
					repo.showStatus();
				}
				break;

			case "commit":
				if (tokens.length < 2) {
					System.out.println("Usage: commit <message>");
				} else {
					repo.commit(tokens[1]);
				}
				break;

			case "log":
				repo.showLog();
				break;

			case "helpc":
				printMenu();
				break;

			case "exit":
				System.out.println("Exiting Mini VCS.");
				scanner.close();
				return;

			default:
				System.out.println(
						"Unknown command. Please refer to helpc command for the general list of options and commands");
			}
		}
	}

	private static void printMenu() {
		System.out.println("\n=== Welcome to our Version Control System ===");
		System.out.println("\nThe List of Commands:");
		System.out.println("1. init                                 - Initialize repository");
		System.out.println("2. add <filename>                       - Add file to staging area");
		System.out.println("3. remove <filename>                    - Remove file from staging area");
		System.out.println("4. rename <oldFilename> <newFilename>   - Rename a file before committing");
		System.out.println("5. status                               - Check the State of the staging area");
		System.out.println("6. commit <message>                     - Commit staged files");
		System.out.println("7. log                                  - Show commit history");
		System.out.println("8. helpc                                - Show this command menu again");
		System.out.println("9. exit                                 - Exit program");
		System.out.println("=======================================");
	}
}
