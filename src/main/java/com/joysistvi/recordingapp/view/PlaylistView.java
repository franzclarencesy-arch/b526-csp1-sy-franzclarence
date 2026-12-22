package com.joysistvi.recordingapp.view;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.service.SongService;

import java.util.List;
import java.util.Scanner;

public class PlaylistView {
    private final SongService songService;
    private final PlaylistService playlistService;
    private final Scanner scanner;

    public PlaylistView(PlaylistService playlistService, SongService songService, Scanner scanner) {
        this.playlistService = playlistService;
        this.songService = songService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            clearScreen();
            System.out.println("\n=== PLAYLIST MANAGEMENT ===");
            System.out.println("1. View active playlists");
            System.out.println("2. Create a playlist");
            System.out.println("3. Update a playlist");
            System.out.println("4. Search playlists");
            System.out.println("5. Archive a playlist");
            System.out.println("6. Restore a playlist");
            System.out.println("7. Permanently delete a playlist");
            System.out.println("0. Go back to the dashboard");
            int choice = promptForInt("Choice: ");
            clearScreen();
            switch (choice) {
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
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    pause();
                }
            }
        }
    }

    public void handleUserMenu(int userId) {
        int currentUserId = userId;

        while (true) {
            clearScreen();
            System.out.println("\n=== MANAGE PLAYLIST ===");
            System.out.println("1. View Playlist");
            System.out.println("2. Create Playlist");
            System.out.println("3. Delete Playlist");
            System.out.println("0. Back");

            int choice = promptForInt("Choice: ");
            clearScreen();

            switch (choice) {
                case 1 -> {
                    handleViewUserPlaylists(currentUserId);
                    pause();
                }
                case 2 -> {
                    promptCreatePlaylist(currentUserId);
                    pause();
                }
                case 3 -> {
                    promptDeleteUserPlaylist(currentUserId);
                    pause();
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid Option. Please try again.");
                    pause();
                }
            }
        }
    }

    public void handleManageSongsInPlaylist(int userId) {
        clearScreen();
        List<Playlist> userPlaylist = playlistService.getPlaylistsByUser(userId);

        if (userPlaylist.isEmpty()) {
            System.out.println("\nNo playlist found for this user. Please create a playlists first.");
            pause();
            return;
        }

        Playlist playlist = userPlaylist.get(0);

        while (true) {
            clearScreen();
            System.out.println("\n=== MANAGE SONGS(" + playlist.getName() + ") ===");
            System.out.println("1. Add Song to Playlist");
            System.out.println("2. Remove Song to Playlist");
            System.out.println("0. Back");

            int choice = promptForInt("Choice: ");
            clearScreen();

            switch (choice) {
                case 1 -> {

                    printSongListTable("------ Available Songs ------", songService.getAllActiveSongs());

                    int songId = promptForInt("Enter song ID to add: ");
                    if (playlistService.addSongToPlaylist(playlist.getId(), songId)) {
                        System.out.println("Song added to playlist.");
                    } else {
                        System.out.println("Failed to add song to playlist.");
                    }
                    pause();
                }

                case 2 -> {

                    printSongListTable("------ Current Songs in Playlist ------",
                            playlistService.getSongsInPlaylist(playlist.getId()));

                    int songId = promptForInt("Enter song ID to remove: ");
                    if (playlistService.removeSongFromPlaylist(playlist.getId(), songId)) {
                        System.out.println("Song removed from playlist.");
                    } else {
                        System.out.println("Failed to remove song from playlist.");
                    }
                    pause();
                }

                case 0 -> {
                    return;
                }

                default -> {
                    System.out.println("Invalid Option. Please try again.");
                    pause();
                }
            }


        }
    }



    private void create() {
        System.out.print("Playlist name: ");
        String name = scanner.nextLine();
        int userId = promptForInt("Owner user ID: ");
        if (playlistService.createPlaylist(name, userId)) {
            System.out.println("Playlist created.");
            display("Active Playlists", playlistService.getAllActivePlaylists(), "No active playlists found.");
        } else {
            System.out.println("Could not create playlist.");
        }
    }

    private void update() {
        List<Playlist> activePlaylists = playlistService.getAllActivePlaylists();
        display("Active Playlists", activePlaylists, "No active playlists found.");
        int id = promptForInt("Playlist ID to update: ");
        Playlist existing = activePlaylists.stream()
                .filter(playlist -> playlist.getId() == id)
                .findFirst()
                .orElse(null);
        if (existing == null) {
            System.out.println("Active playlist with ID " + id + " not found.");
            return;
        }
        String name = promptOptionalString("Playlist name", existing.getName());
        int userId = promptOptionalInt("Owner user ID", existing.getUserId());
        if (playlistService.updatePlaylist(id, name, userId)) {
            System.out.println("Playlist updated.");
            display("Active Playlists", playlistService.getAllActivePlaylists(), "No active playlists found.");
        } else {
            System.out.println("Could not update playlist.");
        }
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
        if (!confirm("Permanently delete this playlist? (Y/N): ")) {
            System.out.println("Playlist deletion cancelled.");
            return;
        }
        if (playlistService.deletePlaylist(id)) {
            System.out.println("Playlist permanently deleted.");
            display("Active Playlists", playlistService.getAllActivePlaylists(), "No active playlists found.");
        } else {
            System.out.println("Could not delete playlist.");
        }
    }

    private void display(String title, List<Playlist> playlists, String emptyMessage) {
        String border = "+--------+--------------------------------+------------+";
        System.out.println("\n--- " + title + " ---");
        System.out.println(border);
        System.out.printf("| %-6s | %-30s | %-10s |%n", "ID", "Name", "User ID");
        System.out.println(border);
        if (playlists == null || playlists.isEmpty()) {
            System.out.printf("| %-54s |%n", truncate(emptyMessage, 54));
            System.out.println(border);
            return;
        }
        for (Playlist playlist : playlists) {
            System.out.printf("| %-6d | %-30s | %-10d |%n",
                    playlist.getId(), truncate(playlist.getName(), 30), playlist.getUserId());
        }
        System.out.println(border);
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

    private String promptOptionalString(String label, String currentValue) {
        System.out.print(label + " [" + currentValue + "] (Enter to keep): ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? currentValue : input;
    }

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

    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private void printSongListTable(String header, List<Song> songs) {
        String border = "+-------+------------------------+-----------------+----------+----------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-5s | %-22s | %-15s | %-8s | %-20s |%n",
                "ID", "Title", "Genre", "Length", "Album");
        System.out.println(border);

        if (songs == null || songs.isEmpty()) {
            System.out.printf("| %-84s |%n", truncate("No songs found.", 84));
            System.out.println(border);
            return;
        }

        for (Song s : songs) {
            String title = s.getTitle() != null ? s.getTitle() : "";
            String genre = s.getGenre() != null ? s.getGenre() : "";
            String album = s.getAlbumName() != null ? s.getAlbumName() : "";

            System.out.printf("| %-5d | %-22s | %-15s | %-8s | %-20s |%n",
                    s.getId(),
                    truncate(title, 22),
                    truncate(genre, 15),
                    s.getLength(),
                    truncate(album, 20));
        }

        System.out.println(border);
    }

    public void promptCreatePlaylist(int userId) {
        System.out.println("\n--- Create Playlist ---");
        System.out.print("Enter playlist name: ");
        String name = scanner.nextLine();

        if (playlistService.createPlaylist(name, userId)) {
            System.out.println("Playlist created successfully.");
            handleViewUserPlaylists(userId);
        } else {
            System.out.println("Failed to create playlist.");
        }
    }

    public void handleViewUserPlaylists(int userId) {
        List<Playlist> userPlaylists = playlistService.getPlaylistsByUser(userId);
        if (userPlaylists.isEmpty()) {
            System.out.println("\nNo playlist found.");
            return;
        }

        for (Playlist playlist : userPlaylists) {
            System.out.println("\nPlaylist: " + playlist.getName());
            List<Song> songs = playlistService.getSongsInPlaylist(playlist.getId());
            printSongListTable("----- Current Songs in Playlist -----", songs);
        }
    }

    public void promptDeleteUserPlaylist(int userId) {
        System.out.println("\n--- Delete Playlist ---");
        List<Playlist> userPlaylists = playlistService.getPlaylistsByUser(userId);
        if (userPlaylists.isEmpty()) {
            System.out.println("No playlist found to delete.");
            return;
        }

        Playlist playlist = userPlaylists.get(0);
        if (!confirm("Permanently delete your playlist? (Y/N): ")) {
            System.out.println("Playlist deletion cancelled.");
            return;
        }

        if (playlistService.deletePlaylist(playlist.getId())) {
            System.out.println("Playlist \"" + playlist.getName() + "\" deleted successfully.");
            handleViewUserPlaylists(userId);
        } else {
            System.out.println("Failed to delete playlist.");
        }
    }

    private boolean confirm(String prompt) {
        while (true) {
            System.out.print(prompt);
            String answer = scanner.nextLine().trim();
            if (answer.equalsIgnoreCase("y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Please enter Y or N.");
        }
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
}
