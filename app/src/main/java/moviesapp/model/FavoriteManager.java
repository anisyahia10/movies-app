package moviesapp.model;

import java.util.ArrayList;
import java.util.List;

public class FavoriteManager {
    private List<Movie> favorites;

    public FavoriteManager() {
        favorites = new ArrayList<>();
    }

    public void addToFavorites(Movie movie) {
        favorites.add(movie);
        System.out.println("Added to favorites: " + movie.getTitle());
    }

    public void removeFromFavorites(Movie movie) {
        favorites.remove(movie);
        System.out.println("Removed from favorites: " + movie.getTitle());
    }
    public List<Movie> getFavorites() {
        System.out.println("film bien ajouter aux favories");
        return favorites;

    }

    public void showFavorites() {
        if (favorites.isEmpty()) {
            System.out.println("Favorites list is empty.");
        } else {
            System.out.println("Favorites list:");
            for (Movie movie : favorites) {
                System.out.println("- " + movie.getTitle());
            }
        }
    }

    }

