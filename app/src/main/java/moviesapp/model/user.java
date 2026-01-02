package moviesapp.model;


import java.util.Objects;
import java.util.List;

public class user {

    private String username;
    private String email;
    private String password;
    private List<Movie> favoriteMovies;


    // Constructeur
    public user(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getters et setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    public List<Movie> getFavoriteMovies() {
        return favoriteMovies;
    }

    // Méthode pour ajouter un film aux favoris
    public void addFavoriteMovie(Movie movie) {
        favoriteMovies.add(movie);
    }

    // Méthode pour supprimer un film des favoris
    public void removeFavoriteMovie(Movie movie) {
        favoriteMovies.remove(movie);
    }
    // Méthode equals pour comparer deux objets User
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        user user = (user) o;
        return Objects.equals(username, user.username) &&
                Objects.equals(email, user.email) &&
                Objects.equals(password, user.password);
    }

    // Méthode hashCode pour générer un code de hachage
    @Override
    public int hashCode() {
        return Objects.hash(username, email, password);
    }
}