package moviesapp;

import moviesapp.model.FavoriteManager;
import moviesapp.model.Movie;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class CommandLineApp {

    private static List<Movie> movies = new ArrayList<>();
    private static List<Movie> favorites = new ArrayList<>();
    private static FavoriteManager favoriteManager = new FavoriteManager();
    private static List<Movie> allMovies = new ArrayList<>();

    private static final String filePath = "/Users/babamerveilles/IdeaProjects/tp prog/equipe-l-movies-app/data.json";

    public static void main(String[] args) {
        readMoviesFromJson(filePath);
        Scanner scanner = new Scanner(System.in);

        boolean exit = false;

        while (!exit) {
            displayMenu();
            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume the newline character

                switch (choice) {
                    case 1:
                        addToFavorites(scanner, allMovies);
                        break;
                    case 2:
                        removeFromFavorites(scanner, favorites);
                        break;
                    case 3:
                        showAllMovies(allMovies);
                        break;
                    case 4:
                        showFavorites();
                        break;
                    case 5:
                        exit = true;
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                        break;
                }
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); // Clear the input buffer
            }
        }

        System.out.println("Exiting the application. Goodbye!");
    }

    private static void readMoviesFromJson(String filePath) {
        allMovies = ReadDataJson.readMoviesFromJson(filePath);
    }

    private static void showAllMovies(List<Movie> movies) {
        System.out.println("Movie List:");
        for (Movie movie : movies) {
            System.out.println(movie);
        }
    }

    private static void displayMenu() {
        System.out.println("Movie Organizer - Command Line App");
        System.out.println("1. Add to Favorites");
        System.out.println("2. Remove from Favorites");
        System.out.println("3. Show Movies");
        System.out.println("4. Show Favorites");
        System.out.println("5. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void addToFavorites(Scanner scanner, List<Movie> movies) {
        System.out.print("Enter the movie title: ");
        String title = scanner.nextLine();

        Optional<Movie> selectedMovie = movies.stream()
                .filter(movie -> movie.getTitle().equalsIgnoreCase(title))
                .findFirst();

        if (selectedMovie.isPresent()) {
            favoriteManager.addToFavorites(selectedMovie.get());
            System.out.println("Movie added to favorites!");
        } else {
            System.out.println("Movie not found. Please enter a valid title.");
        }
    }

    private static void removeFromFavorites(Scanner scanner, List<Movie> favorites) {
        System.out.print("Enter the movie title to remove: ");
        String title = scanner.nextLine();

        Optional<Movie> movieToRemove = favorites.stream()
                .filter(movie -> movie.getTitle().equalsIgnoreCase(title))
                .findFirst();
        if (movieToRemove.isPresent()) {
            favoriteManager.removeFromFavorites(movieToRemove.get());
            System.out.println("Movie removed from favorites!");
        } else {
            System.out.println("Movie not found in favorites. Please enter a valid title.");
        }
    }

    private static void showFavorites() {
        System.out.println("Favorites List:");
        for (Movie movie : favorites) {
            System.out.println(movie);
        }
    }
}
