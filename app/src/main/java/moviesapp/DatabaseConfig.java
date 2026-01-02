package moviesapp;

import moviesapp.model.Movie;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DatabaseConfig {

    private static final String URL = "jdbc:sqlite:/Users/babamerveilles/IdeaProjects/tp prog/equipe-l-movies-app/merveillesdata/mynewdatabase";

    public static Connection getSQLiteConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
    private static void handleSQLException(SQLException e) {
        e.printStackTrace();
    }
    public static void addUser(String username, String password) {
        try (Connection connection = getSQLiteConnection()) {

            String query = "INSERT INTO USERS (username, password) VALUES (?, ?)";
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, username);
                preparedStatement.setString(2, password);
                preparedStatement.executeUpdate();
            }
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    public static boolean isValidUser(String username, String password) {
        try (Connection connection = getSQLiteConnection()) {
            String query = "SELECT * FROM USERS WHERE username = ? AND password = ?";
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, username);
                preparedStatement.setString(2, password);
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    return resultSet.next();
                }
            }
        } catch (SQLException e) {
            handleSQLException(e);
            return false;
        }
    }

    public static void addMovieToFavorites(String username, String movieTitle) {
        try (Connection connection = getSQLiteConnection()) {
            int movieId = getMovieId(movieTitle);
            if (isMovieInFavorites(connection, username, movieId)) {
                System.out.println("Le film '" + movieTitle + "' est déjà dans les favoris de l'utilisateur '" + username + "'.");
            } else {
                connection.setAutoCommit(false);
                try {
                    insertMovieToFavorites(connection, username, movieId);
                    connection.commit();
                    System.out.println("Le film '" + movieTitle + "' a été ajouté aux favoris de l'utilisateur '" + username + "'.");
                } catch (SQLException e) {
                    connection.rollback();
                    handleSQLException(e);
                } finally {
                    connection.setAutoCommit(true);
                }
            }
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    public static int getMovieId(String movieTitle) {
        try (Connection connection = getSQLiteConnection()) {
            String query = "SELECT id FROM MOVIES WHERE title = ?";
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, movieTitle);
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if (resultSet.next()) {
                        return resultSet.getInt("id");
                    } else {
                        return addMovieAndGetId(movieTitle, connection);
                    }
                }
            }
        } catch (SQLException e) {
            handleSQLException(e);
        }
        return -1;
    }


    private static int addMovieAndGetId(String movieTitle, Connection connection) throws SQLException {
        String insertQuery = "INSERT INTO MOVIES (title) VALUES (?)";

        try (PreparedStatement insertStatement = connection.prepareStatement(insertQuery, new String[]{"ID"})) {
            insertStatement.setString(1, movieTitle);

            int rowsAffected = insertStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Film ajouté avec succès à la table MOVIES.");

                try (ResultSet generatedKeys = insertStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int movieId = generatedKeys.getInt(1);
                        System.out.println("ID du film ajouté (généré automatiquement) : " + movieId);
                    } else {
                        throw new SQLException("Échec de la récupération de l'ID du film.");
                    }
                }

                // Maintenant, récupérez l'ID réel du film à partir de la base de données
                int realMovieId;
                String selectRealIdQuery = "SELECT ID FROM MOVIES WHERE title = ?";
                try (PreparedStatement selectRealIdStatement = connection.prepareStatement(selectRealIdQuery)) {
                    selectRealIdStatement.setString(1, movieTitle);
                    try (ResultSet resultSet = selectRealIdStatement.executeQuery()) {
                        if (resultSet.next()) {
                            realMovieId = resultSet.getInt("ID");
                            System.out.println("ID réel du film ajouté : " + realMovieId);
                            return realMovieId;
                        } else {
                            throw new SQLException("Échec de la récupération de l'ID réel du film.");
                        }
                    }
                }
            } else {
                System.out.println("Échec de l'ajout du film à la table MOVIES.");
                return -1;
            }
        }
    }


    private static void insertMovieToFavorites(Connection connection, String username, int movieId) throws SQLException {
        String query = "INSERT INTO USER_FAVORITES (username, movie_id) VALUES (?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, username);
            preparedStatement.setInt(2, movieId);
            preparedStatement.executeUpdate();
        }
    }

    private static boolean isMovieInFavorites(Connection connection, String username, int movieId) throws SQLException {
        String query = "SELECT * FROM USER_FAVORITES WHERE username = ? AND movie_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, username);
            preparedStatement.setInt(2, movieId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public static boolean doesUserExist(String username) {
        try (Connection connection = getSQLiteConnection()) {
            String query = "SELECT * FROM USERS WHERE username = ?";
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, username);
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    return resultSet.next();
                }
            }
        } catch (SQLException e) {
            handleSQLException(e);
            return false;
        }
    }





    public static List<Movie> removeMovieFromFavorites(String username, int movieId) {
        List<Movie> remainingFavoriteMovies = new ArrayList<>();

        try (Connection connection = getSQLiteConnection()) {
            String query = "DELETE FROM USER_FAVORITES WHERE username = ? AND movie_id = ?";

            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, username);
                preparedStatement.setInt(2, movieId);
                int rowsAffected = preparedStatement.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("Film supprimé des favoris avec succès.");
                } else {
                    System.out.println("Le film n'était pas dans les favoris de l'utilisateur de : " + username);
                }
            }
            remainingFavoriteMovies = getFavoriteMovies(username);
        } catch (SQLException e) {
            handleSQLException(e);
        }

        return remainingFavoriteMovies;
    }

    public static List<Movie> getFavoriteMovies(String username) {
        List<Movie> favoriteMovies = new ArrayList<>();
        try (Connection connection = getSQLiteConnection()) {
            int userId = getUserId(username, connection);
            if (userId != -1) {
                String query = "SELECT * FROM MOVIES WHERE id IN (SELECT movie_id FROM USER_FAVORITES WHERE username = ?)";
                try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                    preparedStatement.setString(1, username);
                    try (ResultSet resultSet = preparedStatement.executeQuery()) {
                        while (resultSet.next()) {
                            Movie movie = new Movie(
                                    false,
                                    resultSet.getString("backdrop_path"),
                                    Arrays.stream(resultSet.getString("genre_ids").split(","))
                                            .mapToInt(Integer::parseInt)
                                            .toArray(),
                                    resultSet.getInt("id"),
                                    resultSet.getString("original_language"),
                                    resultSet.getString("original_title"),
                                    resultSet.getString("overview"),
                                    resultSet.getDouble("popularity"),
                                    resultSet.getString("poster_path"),
                                    resultSet.getString("release_date"),
                                    resultSet.getString("title"),
                                    false,
                                    resultSet.getDouble("vote_average"),
                                    resultSet.getInt("vote_count"));
                            favoriteMovies.add(movie);
                        }
                    }
                }
            } else {
                System.out.println("Utilisateur non trouvé : " + username);
            }
        } catch (SQLException e) {
            handleSQLException(e);
        }
        return favoriteMovies;
    }


    private static int getUserId(String username, Connection connection) throws SQLException {
        String query = "SELECT user_id FROM Users WHERE username = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, username);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("user_id");
                } else {
                    return -1;
                }
            }
        }
    }


    public static void main(String[] args) {
        DatabaseConfig.addUser("utilisateur_test", "mot_de_passe");
        if (DatabaseConfig.doesUserExist("utilisateur_test")) {
            System.out.println("L'utilisateur existe.");
        } else {
            System.out.println("L'utilisateur n'existe pas.");
            return;
        }
        addMovieToFavorites("The Beekeeper", "utilisateur_test");
        addMovieToFavorites("Titre_de", "utilisateur_test");
        boolean isValid = isValidUser("utilisateur_test", "mot_de_passe");
        System.out.println("Les identifiants sont valides : " + isValid);
        int movieid = getMovieId("The Beekeeper");
        System.out.println(" movieID : " + movieid);
        int movieid1 = getMovieId("Titre_de");
        System.out.println(" movieID : " + movieid1);
        List<Movie> favoriteMovies = getFavoriteMovies("utilisateur_test");
        System.out.println("Films favoris de l'utilisateur : " + favoriteMovies);


    }
}
