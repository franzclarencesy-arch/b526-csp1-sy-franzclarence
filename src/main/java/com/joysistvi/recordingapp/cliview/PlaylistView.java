package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.service.PlaylistService;
import java.util.List;
import java.util.Scanner;

public class PlaylistView {
    private final PlaylistService playlistService;
    private final Scanner scanner;

    public PlaylistView(PlaylistService playlistService, Scanner scanner) {
        this.playlistService = playlistService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            System.out.println("\n=== PLAYLIST MANAGEMENT ===");
            System.out.println("1. View active playlists");
            System.out.println("2. Create a playlist");
            System.out.println("3. Update a playlist");
            System.out.println("4. Search playlists");
            System.out.println("5. Archive a playlist");
            System.out.println("6. Restore a playlist");
            System.out.println("7. Permanently delete a playlist");
            System.out.println("0. Go back to the dashboard");
            switch (promptForInt("Choice: ")) {
                case 1 -> {
                    display("Active Playlists", playlistService.getAllActivePlaylists(), "No active playlists found.");
                    pause();
                }
                case 2 -> {
                    create();
                    pause();
                }
                case 3 -> {
                    update();
                    pause();
                }
                case 4 -> {
                    search();
                    pause();
                }
                case 5 -> {
                    archive();
                    pause();
                }
                case 6 -> {
                    restore();
                    pause();
                }
                case 7 -> {
                    delete();
                    pause();
                }
                case 0 -> { return; }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void create() {
        System.out.print("Playlist name: ");
        String name = scanner.nextLine();
        int userId = promptForInt("Owner user ID: ");
        System.out.println(playlistService.createPlaylist(name, userId) ? "Playlist created." : "Could not create playlist.");
    }

    private void update() {
        display("Active Playlists", playlistService.getAllActivePlaylists(), "No active playlists found.");
        int id = promptForInt("Playlist ID to update: ");
        System.out.print("New playlist name: ");
        String name = scanner.nextLine();
        int userId = promptForInt("New owner user ID: ");
        System.out.println(playlistService.updatePlaylist(id, name, userId) ? "Playlist updated." : "Could not update playlist.");
    }

    private void search() {
        System.out.print("Search term: ");
        String keyword = scanner.nextLine();
        display("Search Results", playlistService.searchPlaylists(keyword), "No matching active playlists found.");
    }

    private void archive() {
        display("Active Playlists", playlistService.getAllActivePlaylists(), "No active playlists found.");
        int id = promptForInt("Playlist ID to archive: ");
        System.out.println(playlistService.archivePlaylist(id) ? "Playlist archived." : "Could not archive playlist.");
    }

    private void restore() {
        List<Playlist> archived = playlistService.getAllArchivedPlaylists();
        display("Archived Playlists", archived, "No archived playlists found.");
        if (archived == null || archived.isEmpty()) return;
        int id = promptForInt("Playlist ID to restore: ");
        System.out.println(playlistService.restorePlaylist(id) ? "Playlist restored." : "Could not restore playlist.");
    }

    private void delete() {
        display("Active Playlists", playlistService.getAllActivePlaylists(), "No active playlists found.");
        int id = promptForInt("Playlist ID to permanently delete: ");
        System.out.println(playlistService.deletePlaylist(id) ? "Playlist permanently deleted." : "Could not delete playlist.");
    }

    private void display(String title, List<Playlist> playlists, String emptyMessage) {
        System.out.println("\n--- " + title + " ---");
        System.out.printf("%-6s %-30s %-10s%n", "ID", "Name", "User ID");
        if (playlists == null || playlists.isEmpty()) { System.out.println(emptyMessage); return; }
        for (Playlist playlist : playlists) {
            System.out.printf("%-6d %-30s %-10d%n", playlist.getId(), playlist.getName(), playlist.getUserId());
        }
    }

    private int promptForInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    private void pause() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
