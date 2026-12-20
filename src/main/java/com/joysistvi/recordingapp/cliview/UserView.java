package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.service.UserService;
import java.util.List;
import java.util.Scanner;

public class UserView {
    private final UserService userService;
    private final Scanner scanner;

    public UserView(UserService userService, Scanner scanner) {
        this.userService = userService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            System.out.println("\n=== USERS MANAGEMENT ===");
            System.out.println("1. View All Active Users");
            System.out.println("2. Create User");
            System.out.println("3. Update User");
            System.out.println("4. Search Users");
            System.out.println("5. Archive User");
            System.out.println("6. Restore User");
            System.out.println("7. Delete User");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1:
                    displayAllUsers();
                    pressEnterToContinue();
                    break;
                case 2:
                    promptCreateUser();
                    pressEnterToContinue();
                    break;
                case 3:
                    promptUpdateUser();
                    pressEnterToContinue();
                    break;
                case 4:
                    promptSearchUsers();
                    pressEnterToContinue();
                    break;
                case 5:
                    promptArchiveUser();
                    pressEnterToContinue();
                    break;
                case 6:
                    promptRestoreUser();
                    pressEnterToContinue();
                    break;
                case 7:
                    promptDeleteUser();
                    pressEnterToContinue();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                    break;
            }
        }
    }

    public User promptLogin() {
        System.out.println("\n=== LOGIN ===");
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User loggedIn = userService.loginUser(username, password);
        if (loggedIn != null) {
            System.out.println("Login successful! Welcome, " + loggedIn.getUsername() + " (" + loggedIn.getRole() + ").");
            return loggedIn;
        }

        System.out.println("Login failed: Invalid username or password.");
        return null;
    }

    public void promptCreateUser() {
        System.out.println("\n=== CREATE / REGISTER User ===");
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password (min 6 chars): ");
        String password = scanner.nextLine();

        boolean created = userService.createUser(username, password, email);
        if (created) {
            System.out.println("User '" + username.trim() + "' registered successfully!");
        } else {
            System.out.println("Failed to create/register user.");
        }
    }

    public void displayAllUsers() {
        printUserTable("\n----- Active Users -----", userService.getAllActiveUsers(), "No active users found.");
    }

    public void promptSearchUsers() {
        System.out.println("\n=== SEARCH Users ===");
        System.out.print("Enter username keyword: ");
        String keyword = scanner.nextLine();

        List<User> matches = userService.searchUsers(keyword);
        printUserTable("\n----- Search Users (Keyword: '" + keyword.trim() + "') -----",
                matches, "No matching active users found.");
    }

    public void promptArchiveUser() {
        System.out.println("\n=== ARCHIVE User ===");
        displayAllUsers();
        int id = promptForInt("Enter user ID to archive: ");

        boolean archived = userService.archiveUser(id);
        if (archived) {
            System.out.println("User ID " + id + " archived successfully!");
        } else {
            System.out.println("No user archived (check ID or input).");
        }
    }

    public void promptRestoreUser() {
        System.out.println("\n=== RESTORE User ===");
        List<User> archivedUsers = userService.getAllArchivedUsers();
        printUserTable("\n----- Archived Users -----", archivedUsers, "No archived users found.");

        if (archivedUsers == null || archivedUsers.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter user ID to restore: ");
        boolean restored = userService.restoreUser(id);
        if (restored) {
            System.out.println("User ID " + id + " restored successfully!");
        } else {
            System.out.println("No archived user restored (check ID or input).");
        }
    }

    public void promptDeleteUser() {
        System.out.println("\n=== DELETE User ===");
        displayAllUsers();
        int id = promptForInt("Enter user ID to permanently delete: ");

        boolean deleted = userService.deleteUser(id);
        if (deleted) {
            System.out.println("User ID " + id + " deleted successfully!");
        } else {
            System.out.println("No user deleted (check ID or input).");
        }
    }

    private void printUserTable(String header, List<User> users, String emptyMessage) {
        String border = "+------+--------------------+----------------------------+------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-18s | %-26s | %-10s |%n", "ID", "Username", "Email", "Role");
        System.out.println(border);

        if (users == null || users.isEmpty()) {
            String message = (emptyMessage != null && !emptyMessage.isEmpty())
                    ? emptyMessage
                    : "No users found.";
            System.out.printf("| %-67s |%n", truncate(message, 67));
            System.out.println(border);
            return;
        }

        for (User user : users) {
            String username = user.getUsername() != null ? user.getUsername() : "";
            String email = user.getEmail() != null ? user.getEmail() : "";
            String role = user.getRole() != null ? user.getRole() : "";

            System.out.printf("| %-4d | %-18s | %-26s | %-10s |%n",
                    user.getId(),
                    truncate(username, 18),
                    truncate(email, 26),
                    truncate(role, 10));
        }

        System.out.println(border);
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        if (maxLength <= 3) {
            return text.substring(0, maxLength);
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private int promptForInt(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    public void promptUpdateUser() {
        System.out.println("\n=== UPDATE USER ===");
        displayAllUsers();
        int id = promptForInt("Enter User ID to update: ");
        User existingUser = userService.findById(id);

        if (existingUser == null) {
            System.out.println("User with ID " + id + " not found.");
            return;
        }

        String username = promptOptionalString("Username", existingUser.getUsername());
        String role = promptOptionalString("Role (ADMIN/USER)", existingUser.getRole());

        // Hindi ipapakita ang actual password sa prompt para clean at safe:
        System.out.print("Password (Enter to keep current): ");
        String rawPassword = scanner.nextLine().trim();
        String password = rawPassword.isEmpty() ? existingUser.getPassword() : rawPassword;

        // Kung individual parameters ang tinatanggap ng userService.updateUser mo:
        userService.updateUser(id, username, password);

        // O kung User object ang tinatanggap ng userService.updateUser mo:
        // existingUser.setUsername(username);
        // existingUser.setPassword(password);
        // existingUser.setRole(role);
        // userService.updateUser(existingUser);

        System.out.println("User updated successfully.");
    }

    // Para sa String fields: blank / Enter = retain current value
    private String promptOptionalString(String label, String currentValue) {
        System.out.print(label + " [" + currentValue + "] (Enter to keep): ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? currentValue : input;
    }

    // Para sa int fields (hal. length, releaseYear, ID): blank / Enter = retain current value
    private int promptOptionalInt(String label, int currentValue) {
        while (true) {
            System.out.print(label + " [" + currentValue + "] (Enter to keep): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a valid number or press Enter to keep [" + currentValue + "].");
            }
        }
    }
}