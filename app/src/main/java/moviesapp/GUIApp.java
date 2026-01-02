package moviesapp;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import moviesapp.model.Credits;
import moviesapp.model.Movie;
import moviesapp.model.user;

import java.util.*;


public class GUIApp extends Application {
    private user currentUser;

    private List<Movie> favorites;
    private ObservableList<Movie> displayedMovies;
    private Stage primaryStage;
    private final Stack<ObservableList<Movie>> history = new Stack<>();
    private int currentPage = 1;
    private final int itemsPerPage = 20;
    private String currentSearchKeyword;
    private final Label titleLabel = new Label();
    private String currentSearchMode;





    public static void main(String[] args) {
        launch(args);
    }


    @Override
    public void start(Stage primaryStage) {

        this.primaryStage = primaryStage;

        primaryStage.setTitle("Movie Organizer");
        favorites = ReadDataJson.readMoviesFromJson("/Users/babamerveilles/IdeaProjects/tp prog/equipe-l-movies-app/data1.json");
        displayedMovies = FXCollections.observableArrayList(favorites);

        MenuBar menuBar = createMenuBar();
        //VBox filtersPane = createFiltersPane();
        SplitPane splitPane = createSplitPane();
        VBox root = new VBox(menuBar,splitPane);
        Scene scene = new Scene(root, 800, 600);

        primaryStage.setScene(scene);
        showLoginOrSignUpDialog();
        primaryStage.show();
    }
    public void restart() {
        primaryStage.close();
        GUIApp newAppInstance = new GUIApp();
        newAppInstance.start(new Stage());
    }



    private void showLoginOrSignUpDialog() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>("login", "login", "signup");
        dialog.setTitle("Welcome");
        dialog.setHeaderText("Login or Sign Up");
        dialog.setContentText("Choose an action:");

        dialog.showAndWait().ifPresent(action -> {
            if ("login".equalsIgnoreCase(action)) {
                showLoginDialog();

            } else if ("signup".equalsIgnoreCase(action)) {
                showSignUpDialog();
            } else {
                showAlert("Invalid Action", "Please choose 'login' or 'signup'.");
                showLoginOrSignUpDialog();

            }
        });
    }


    private void showLoginDialog() {
        Dialog<Boolean> loginDialog = new Dialog<>();
        loginDialog.setTitle("Login");
        VBox loginPane = createLoginPane();
        loginDialog.getDialogPane().setContent(loginPane);
        ButtonType loginButtonType = new ButtonType("Login", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = ButtonType.CANCEL;
        loginDialog.getDialogPane().getButtonTypes().addAll(loginButtonType, cancelButtonType);

        loginDialog.setResultConverter(dialogButton -> {
            if (dialogButton == loginButtonType) {
                TextField usernameField = (TextField) loginPane.lookup("#usernameField");
                PasswordField passwordField = (PasswordField) loginPane.lookup("#passwordField");
                String username = usernameField.getText();
                String password = passwordField.getText();

                if (username.isEmpty() || password.isEmpty()) {
                    showAlert("Missing information", "Please enter both username and password.");
                    showLoginDialog();
                    return false;
                }

                if (DatabaseConfig.isValidUser(username, password)) {
                    currentUser = new user(username, password);
                    return false;
                } else {
                    showAlert("Invalid credentials", "Please enter valid username and password.");
                    showLoginDialog();
                    return false;
                }
            } else {
                Platform.exit();
                System.exit(0);
                return false;
            }
        });

        Optional<Boolean> result = loginDialog.showAndWait();
        if (result.isPresent() && result.get()) {
            updateUI();
        }
    }

    private VBox createLoginPane() {
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();
        Label usernameLabel = new Label("Username:");
        Label passwordLabel = new Label("Password:");
        Hyperlink forgotUsernameLink = new Hyperlink("Forgot username?");
        Hyperlink forgotPasswordLink = new Hyperlink("Forgot password?");
        ImageView placeholderImageView = createCircularImageView(); // Assurez-vous d'implémenter cette fonction

        GridPane grid = new GridPane();
        grid.add(placeholderImageView, 1, 1, 1, 4); // Ajoutez l'image au grid (ajustez les indices et la couche selon votre mise en page)
        grid.add(usernameLabel, 2, 1);
        grid.add(usernameField, 3, 1);
        grid.add(passwordLabel, 2, 2);
        grid.add(passwordField, 3, 2);
        grid.add(forgotUsernameLink, 3, 3);
        grid.add(forgotPasswordLink, 3, 4);

        usernameField.setId("usernameField");
        passwordField.setId("passwordField");

        VBox loginPane = new VBox(grid);
        loginPane.setAlignment(Pos.TOP_CENTER);
        loginPane.setSpacing(10);

        forgotUsernameLink.setOnAction(event -> handleForgotUsername());
        forgotPasswordLink.setOnAction(event -> handleForgotPassword());

        return loginPane;
    }

    // Cette fonction crée un ImageView circulaire de démonstration, vous devez l'adapter à vos besoins
    private ImageView createCircularImageView() {
        ImageView imageView = new ImageView(new Image("https://pixy.org/src/477/4774988.jpg"));
        imageView.setFitWidth(100);
        imageView.setFitHeight(100);
        imageView.setClip(new Circle(50, 50, 50)); // Crée un masque circulaire
        return imageView;
    }
    private void handleForgotUsername() {
        showAlert("Forgot Username", "Please contact support for username recovery.");
    }

    private void handleForgotPassword() {

        showAlert("Forgot Password", "Please follow the instructions sent to your registered email.");
    }



    private VBox createSignUpPane() {
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();
        Label usernameLabel = new Label("Username:");
        Label passwordLabel = new Label("Password:");

        GridPane grid = new GridPane();
        grid.add(usernameLabel, 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(passwordLabel, 0, 1);
        grid.add(passwordField, 1, 1);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        usernameField.setId("usernameField");
        passwordField.setId("passwordField");

        VBox signUpPane = new VBox(grid);
        signUpPane.setSpacing(20);
        signUpPane.setPadding(new Insets(20));

        return signUpPane;
    }
    private void showSignUpDialog() {
        Dialog<Boolean> signUpDialog = new Dialog<>();
        signUpDialog.setTitle("Sign Up");
        VBox signUpPane = createSignUpPane();
        signUpDialog.getDialogPane().setContent(signUpPane);
        ButtonType signUpButtonType = new ButtonType("Sign Up", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = ButtonType.CANCEL;
        signUpDialog.getDialogPane().getButtonTypes().addAll(signUpButtonType, cancelButtonType);
        signUpDialog.setResultConverter(dialogButton -> {
            if (dialogButton == signUpButtonType) {
                TextField usernameField = (TextField) signUpPane.lookup("#usernameField");
                PasswordField passwordField = (PasswordField) signUpPane.lookup("#passwordField");
                String username = usernameField.getText();
                String password = passwordField.getText();
                if (DatabaseConfig.doesUserExist(username)) {
                    showAlert("Username taken", "Please choose a different username.");
                    showSignUpDialog();
                    return false;
                }
                DatabaseConfig.addUser(username, password);
                showLoginDialog();
                return false;
            } else {
                Platform.exit();
                System.exit(0);
                return false;
            }
        });
        Optional<Boolean> result = signUpDialog.showAndWait();
        if (result.isPresent() && result.get()) {
            updateUI();
        }
    }




    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    private Menu createLogoutMenu() {
        Button logoutButton = new Button("\u23FB");
        logoutButton.setOnAction(event -> restart());

        Menu logoutMenu = new Menu("");
        logoutMenu.setGraphic(logoutButton);

        return logoutMenu;
    }



    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("File");
        Menu genreMenu = new Menu("Genres");
        Menu logoutMenu = createLogoutMenu();



        MenuItem openMenuItem = new MenuItem("Open");
        openMenuItem.setOnAction(event -> handleOpenMenu());

        MenuItem exitMenuItem = new MenuItem("Exit");
        exitMenuItem.setOnAction(event -> handleExitMenu());

        MenuItem showFavoritesMenuItem = new MenuItem("Show Favorites");
        showFavoritesMenuItem.setOnAction(event -> showFavorites());


        fileMenu.getItems().addAll(openMenuItem, showFavoritesMenuItem, new SeparatorMenuItem(), exitMenuItem);
        Menu filmMenu = new Menu("Film");

        MenuItem populairesMenuItem = new MenuItem("Populaires");
        populairesMenuItem.setOnAction(event -> handlePopulairesMenu());
        filmMenu.getItems().add(populairesMenuItem);

        MenuItem duMomentMenuItem = new MenuItem("Du moment");
        duMomentMenuItem.setOnAction(event -> handleDuMomentMenu());
        filmMenu.getItems().add(duMomentMenuItem);

        MenuItem aVenirMenuItem = new MenuItem("À venir");
        aVenirMenuItem.setOnAction(event -> handleAVenirMenu());
        filmMenu.getItems().add(aVenirMenuItem);

        MenuItem mieuxNotesMenuItem = new MenuItem("Les mieux notés");
        mieuxNotesMenuItem.setOnAction(event -> handleMieuxNotesMenu());
        filmMenu.getItems().add(mieuxNotesMenuItem);

        List<String> genreNames = Arrays.asList("Action", "Comedy", "Drama", "Science Fiction", "Horror");
        for (String genre : genreNames) {
            MenuItem genreMenuItem = new MenuItem(genre);
            genreMenuItem.setOnAction(event -> handleGenreMenu(genre));
            genreMenu.getItems().add(genreMenuItem);
        }

        menuBar.getMenus().addAll(fileMenu, filmMenu, genreMenu,logoutMenu);

        return menuBar;
    }

    private void handleGenreMenu(String selectedGenre) {
        TmdbApiExample tmdbApiExample = new TmdbApiExample();
        Map<String, String> filters = new HashMap<>();
        filters.put("with_genres", getGenreIdByName(selectedGenre));
        SearchResult searchResult = tmdbApiExample.searchMovies("discover/movie", currentPage, itemsPerPage, filters);

        if (searchResult != null && searchResult.getSearchResults() != null) {
            displayedMovies.setAll(searchResult.getSearchResults());
            updateUI();
            updateTitleLabel("nombres de films: " + searchResult.getTotalResults()+ " film ");

        } else {
            System.err.println("La recherche par genre n'a retourné aucun résultat.");
        }
    }

    private String getGenreIdByName(String genreName) {
        if ("Action".equalsIgnoreCase(genreName)) {
            return "28";

        } else if ("Comedy".equalsIgnoreCase(genreName)) {
            return "35";
        }
        if ("Drama".equalsIgnoreCase(genreName)) {
            return "18";
        }
        if ("Science Fiction".equalsIgnoreCase(genreName)) {
          return "878";
         }
        if ("Horror".equalsIgnoreCase(genreName)) {
           return "27";
         }
        else {
            return "";
        }
    }
    /*
    private String getGenreIdByName(String genreName) {

        if ("action".equalsIgnoreCase(genreName)) {
            return "28"; // ID fictif pour le genre Action
        } else if ("animation".equalsIgnoreCase(genreName)) {
            return "16"; // ID fictif pour le genre Animation
        } else if ("aventure".equalsIgnoreCase(genreName)) {
            return "12"; // ID fictif pour le genre Aventure
        } else if ("comédie".equalsIgnoreCase(genreName)) {
            return "35"; // ID fictif pour le genre Comédie
        } else if ("crime".equalsIgnoreCase(genreName)) {
            return "80"; // ID fictif pour le genre Crime
        } else if ("documentaire".equalsIgnoreCase(genreName)) {
            return "99"; // ID fictif pour le genre Documentaire
        } else if ("drame".equalsIgnoreCase(genreName)) {
            return "18"; // ID fictif pour le genre Drame
        } else if ("familial".equalsIgnoreCase(genreName)) {
            return "10751"; // ID fictif pour le genre Familial
        } else if ("fantastique".equalsIgnoreCase(genreName)) {
            return "14"; // ID fictif pour le genre Fantastique
        } else if ("guerre".equalsIgnoreCase(genreName)) {
            return "10752"; // ID fictif pour le genre Guerre
        } else if ("histoire".equalsIgnoreCase(genreName)) {
            return "36"; // ID fictif pour le genre Histoire
        } else if ("horreur".equalsIgnoreCase(genreName)) {
            return "27"; // ID fictif pour le genre Horreur
        } else if ("musique".equalsIgnoreCase(genreName)) {
            return "10402"; // ID fictif pour le genre Musique
        } else if ("mystère".equalsIgnoreCase(genreName)) {
            return "9648"; // ID fictif pour le genre Mystère
        } else if ("romance".equalsIgnoreCase(genreName)) {
            return "10749"; // ID fictif pour le genre Romance
        } else if ("science-fiction".equalsIgnoreCase(genreName)) {
            return "878"; // ID fictif pour le genre Science-Fiction
        } else if ("thriller".equalsIgnoreCase(genreName)) {
            return "53"; // ID fictif pour le genre Thriller
        } else if ("téléfilm".equalsIgnoreCase(genreName)) {
            return "10770"; // ID fictif pour le genre Téléfilm
        } else if ("western".equalsIgnoreCase(genreName)) {
            return "37"; // ID fictif pour le genre Western
        } else {
            // Si le genre spécifié n'est pas dans la liste, retourner une chaîne vide
            return "";
        }
    }
*/

    private void updateTitleLabel(String title) {
        titleLabel.setText(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
    }

    private void handlePopulairesMenu() {
        TmdbApiExample tmdbApiExample = new TmdbApiExample();
        Map<String, String> filters = new HashMap<>();
        filters.put("page", "1");
        SearchResult searchResult = tmdbApiExample.searchMovies("movie/popular", currentPage, itemsPerPage, filters);


        if (searchResult != null && searchResult.getSearchResults() != null) {
            List<Movie> populairesMovies = searchResult.getSearchResults();
            displayedMovies.setAll(populairesMovies);
            updateUI();
            updateTitleLabel("Films populaires : " + searchResult.getTotalResults()+ " film ");
        } else {
            System.err.println("La recherche de films populaires a échoué.");
        }
    }


    private void handleDuMomentMenu() {
        TmdbApiExample tmdbApiExample = new TmdbApiExample();
        Map<String, String> filters = new HashMap<>();
        filters.put("page", "1");
        SearchResult searchResult = tmdbApiExample.searchMovies("movie/now_playing", currentPage, itemsPerPage, filters);


        if (searchResult != null && searchResult.getSearchResults() != null) {
            List<Movie> duMomentMovies = searchResult.getSearchResults();
            displayedMovies.setAll(duMomentMovies);
            updateUI();
            updateTitleLabel("Films du moment : " + searchResult.getTotalResults()+ " film ");
        } else {
            System.err.println("La recherche de films du moment a échoué.");
        }
    }


    private void handleAVenirMenu() {
        TmdbApiExample tmdbApiExample = new TmdbApiExample();
        Map<String, String> filters = new HashMap<>();
        filters.put("page", "1");

        SearchResult searchResult = tmdbApiExample.searchMovies("movie/upcoming", currentPage, itemsPerPage, filters);



        if (searchResult != null && searchResult.getSearchResults() != null) {
            List<Movie> aVenirMovies = searchResult.getSearchResults();
            displayedMovies.setAll(aVenirMovies);
            updateUI();
            updateTitleLabel("Films à venir : " + searchResult.getTotalResults()+ " film ");
        } else {
            System.err.println("La recherche de films à venir a échoué.");
        }
    }



    private void handleMieuxNotesMenu() {
        TmdbApiExample tmdbApiExample = new TmdbApiExample();
        Map<String, String> filters = new HashMap<>();
        filters.put("page", "1");
        SearchResult searchResult = tmdbApiExample.searchMovies("movie/top_rated", currentPage, itemsPerPage, filters);


        if (searchResult != null && searchResult.getSearchResults() != null) {
            List<Movie> mieuxNotesMovies = searchResult.getSearchResults();
            displayedMovies.setAll(mieuxNotesMovies);
            updateUI();
            updateTitleLabel("Films mieux notés : " + searchResult.getTotalResults()+ " film ");
        } else {
            System.err.println("La recherche de films mieux notés a échoué.");
        }
    }


    private SplitPane createSplitPane() {
        SplitPane splitPane = new SplitPane();
        splitPane.setOrientation(Orientation.VERTICAL);

        VBox searchBar = createSearchBar();
        splitPane.getItems().add(searchBar);

        VBox moviesDetailPane = createMoviesDetailPane();
        splitPane.getItems().add(moviesDetailPane);
        splitPane.setDividerPosition(0, 0);

        return splitPane;
    }
    private VBox createSearchBar() {
        TextField searchField = new TextField();
        searchField.setPromptText("Search for a movie");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> searchMovie(newValue));
        searchField.setPrefColumnCount(50);
        searchField.setPrefColumnCount(20);

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(event -> cleanSearchField(searchField));
        Button backButton = new Button("Back");
        backButton.setOnAction(event -> handleBackButton(searchField));
        List<String> searchModes = Arrays.asList("upcoming", "search", "popular", "top_rated", "now_playing","genre");
        ComboBox<String> searchModeComboBox = new ComboBox<>(FXCollections.observableList(searchModes));
        searchModeComboBox.setValue(searchModes.get(0));
        searchModeComboBox.setOnAction(event -> handleSearchModeChange(searchModeComboBox.getValue()));

        HBox searchBox = new HBox(searchField, clearButton, backButton, searchModeComboBox);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setSpacing(10);




        VBox searchBar = new VBox(searchBox);
        searchBar.setSpacing(10);

        return searchBar;
    }

    private void handleSearchModeChange(String newSearchMode) {
        currentSearchMode = newSearchMode;
    }

    private void handlePrevButton() {
        Map<String, String> filters = new HashMap<>();
        filters.put("query", currentSearchKeyword);

        TmdbApiExample tmdbApiExample = new TmdbApiExample();
        SearchResult searchResult = null;

        switch (currentSearchMode) {
            case "upcoming":
                searchResult = tmdbApiExample.searchMovies("movie/upcoming", currentPage - 1, itemsPerPage, filters);
                break;
            case "search":
                searchResult = tmdbApiExample.searchMovies("search/movie", currentPage - 1, itemsPerPage, filters);
                break;
            case "popular":
                searchResult = tmdbApiExample.searchMovies("movie/popular", currentPage - 1, itemsPerPage, filters);
                break;
            case "top_rated":
                searchResult = tmdbApiExample.searchMovies("movie/top_rated", currentPage - 1, itemsPerPage, filters);
                break;
            case "now_playing":
                searchResult = tmdbApiExample.searchMovies("movie/now_playing", currentPage - 1, itemsPerPage, filters);
                break;
            case "genre" :
                searchResult = tmdbApiExample.searchMovies("movie/top_rated", currentPage, itemsPerPage, filters);
                break;
            default:
                System.err.println("Mode de recherche non pris en charge : " + currentSearchMode);
                break;
        }

        if (searchResult != null && searchResult.getSearchResults() != null) {
            currentPage--;
            List<Movie> searchResults = searchResult.getSearchResults();
            displayedMovies.setAll(searchResults);
            updateUI();
        } else {
            System.err.println("La recherche n'a retourné aucun résultat.");
        }
    }

    private void handleNextButton() {
        // Vérifiez si currentSearchMode est null
        if (currentSearchMode == null) {
            System.err.println("currentSearchMode est null. Assurez-vous qu'il est correctement initialisé.");
            return;
        }

        Map<String, String> filters = new HashMap<>();
        filters.put("query", currentSearchKeyword);

        TmdbApiExample tmdbApiExample = new TmdbApiExample();
        SearchResult searchResult = null;

        switch (currentSearchMode) {
            case "upcoming":
                searchResult = tmdbApiExample.searchMovies("movie/upcoming", currentPage + 1, itemsPerPage, filters);
                break;
            case "search":
                searchResult = tmdbApiExample.searchMovies("search/movie", currentPage + 1, itemsPerPage, filters);
                break;
            case "popular":
                searchResult = tmdbApiExample.searchMovies("movie/popular", currentPage + 1, itemsPerPage, filters);
                break;
            case "top_rated":
                searchResult = tmdbApiExample.searchMovies("movie/top_rated", currentPage + 1, itemsPerPage, filters);
                break;
            case "now_playing":
                searchResult = tmdbApiExample.searchMovies("movie/now_playing", currentPage + 1, itemsPerPage, filters);
                break;
            case "genre" :
                searchResult = tmdbApiExample.searchMovies("movie/top_rated", currentPage, itemsPerPage, filters);
                break;
            default:
                System.err.println("Mode de recherche non pris en charge : " + currentSearchMode);
                break;
        }

        if (searchResult != null && searchResult.getSearchResults() != null) {
            currentPage++;
            List<Movie> searchResults = searchResult.getSearchResults();
            displayedMovies.setAll(searchResults);
            updateUI();
        } else {
            System.err.println("La recherche n'a retourné aucun résultat.");
        }
    }


    private void handleBackButton(TextField searchField) {
        if (!history.isEmpty()) {
            ObservableList<Movie> previousState = history.pop();
            displayedMovies.setAll(previousState);
            searchField.clear();
            updateUI();
        }
    }

    private void cleanSearchField(TextField searchField) {
        String currentText = searchField.getText();
        if (!currentText.isEmpty()) {
            int length = currentText.length();
            String newText = currentText.substring(0, length - 1);
            searchField.setText(newText);
        }
    }

    private VBox createMoviesDetailPane() {
        HBox movieDetailsBox = new HBox();
        movieDetailsBox.setAlignment(Pos.TOP_RIGHT);

        if (!displayedMovies.isEmpty()) {
            Movie firstMovie = displayedMovies.get(0);
            movieDetailsBox.getChildren().add(createFirstMovieDetails(firstMovie));
        }

        ScrollPane scrollPane = new ScrollPane(movieDetailsBox);
        scrollPane.setFitToHeight(false);
        scrollPane.setFitToWidth(false);

        return new VBox(scrollPane);
    }


    private VBox createFirstMovieDetails(Movie movie) {
        VBox movieDetails = new VBox();
        ImageView posterImageView = new ImageView();
        posterImageView.setFitWidth(0);
        posterImageView.setPreserveRatio(true);
        loadPosterImageAsync(movie.getPoster_path(), posterImageView);


        Label titleLabel = new Label("Title: " + movie.getTitle());
        titleLabel.getStyleClass().add("movie-detail-label");
        titleLabel.setStyle("-fx-font-size: 33px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        titleLabel.setWrapText(true);

        Label genreLabel = new Label("Genre: " + movie.getOriginal_language());
        genreLabel.setStyle("-fx-font-size: 33px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        genreLabel.getStyleClass().add("movie-detail-label");

        Label releaseDateLabel = new Label("Release Date: " + movie.getRelease_date());
        releaseDateLabel.setStyle("-fx-font-size: 33px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        releaseDateLabel.getStyleClass().add("movie-detail-label");

        Label descriptionLabel = new Label("Description: " + movie.getOverview());
        descriptionLabel.setStyle("-fx-font-size: 33px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        descriptionLabel.getStyleClass().add("movie-detail-label");
        descriptionLabel.setWrapText(true);

        movieDetails.getChildren().addAll(titleLabel, posterImageView, genreLabel, releaseDateLabel, descriptionLabel);
        BackgroundImage backgroundImage = new BackgroundImage(

                new Image("https://image.tmdb.org/t/p/w500" + movie.getPoster_path(), 3000, 1000, false, true),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT, BackgroundSize.DEFAULT);

        movieDetails.setBackground(new Background(backgroundImage));

        loadPosterImageAsync(movie.getPoster_path(), posterImageView);

        return movieDetails;
    }

    private void loadPosterImageAsync(String imagePath, ImageView imageView) {
        Task<Void> loadImageTask = new Task<>() {
            @Override
            protected Void call() {
                Image posterImage = new Image("https://image.tmdb.org/t/p/w500" + imagePath);
                Platform.runLater(() -> imageView.setImage(posterImage));
                return null;
            }
        };

        new Thread(loadImageTask).start();
    }

    private void handleOpenMenu() {
        System.out.println("Open menu clicked");
    }

    private void handleExitMenu() {
        primaryStage.close();
    }




    private void searchMovie(String keyword) {
       currentPage= 1;
        currentSearchKeyword = keyword;
        TmdbApiExample tmdbApiExample = new TmdbApiExample();

        SearchResult searchResult = tmdbApiExample.searchMovies("search/movie", currentPage, itemsPerPage, Map.of("query", keyword));


        if (searchResult != null && searchResult.getSearchResults() != null) {
            displayedMovies.setAll(searchResult.getSearchResults());
            updateUI();
            updateTitleLabel("Nombre total de pages : " + searchResult.getTotalPages() + " et " +
                    "Nombre total de résultats : " + searchResult.getTotalResults());

        } else {

            System.err.println("La recherche n'a retourné aucun résultat.");
        }
    }


    private void updateUI() {
        history.push(FXCollections.observableArrayList(displayedMovies));
        System.out.println("Mise à jour de l'UI avec " + displayedMovies.size() + " films.");

        Scene scene = primaryStage.getScene();

        if (scene == null || rootIsNotVBoxWithSplitPane(scene.getRoot())) {
            return;
        }


        VBox root = (VBox) scene.getRoot();
        SplitPane splitPane = (SplitPane) root.getChildren().get(1);

        if (splitPane.getItems().size() < 2 || !(splitPane.getItems().get(1) instanceof VBox moviesDetailPane)) {
            return;
        }

        moviesDetailPane.getChildren().clear();

        if (displayedMovies.isEmpty()) {
            Label noMoviesLabel = new Label("Aucun film trouvé.");
            noMoviesLabel.getStyleClass().add("no-movies-label");
            moviesDetailPane.getChildren().add(noMoviesLabel);
            displayedMovies.setAll(favorites);

        } else {
            ScrollPane scrollPane = createMoviesGridScrollPane();
            moviesDetailPane.getChildren().add(scrollPane);
            HBox paginationBox = createPaginationBox();
            moviesDetailPane.getChildren().add(paginationBox);
            VBox titleBox = new VBox(titleLabel);
            moviesDetailPane.getChildren().add(titleBox);

            updateTitleLabel("Résultats de la recherche");

        }
    }




    private boolean rootIsNotVBoxWithSplitPane(Node rootNode) {
        return !(rootNode instanceof VBox) || ((VBox) rootNode).getChildren().size() < 2
                || !(((VBox) rootNode).getChildren().get(1) instanceof SplitPane);
    }

    private ScrollPane createMoviesGridScrollPane() {
        System.out.println("Création de la ScrollPane avec " + displayedMovies.size() + " films.");

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);

        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        int column = 0;
        int row = 0;

        for (Movie movie : displayedMovies) {
            HBox movieBox = createMovieBox(movie);
            movieBox.setPrefSize(150, 200);
            movieBox.setStyle("-fx-padding: 10px; -fx-border-color: #ddd; -fx-border-width: 1px; -fx-border-radius: 5;");
            gridPane.add(movieBox, column, row);

            column++;
            if (column == 10) {
                column = 0;
                row++;
            }
        }

        scrollPane.setContent(gridPane);
        return scrollPane;
    }
    private HBox createPaginationBox() {
        Button prevButton = new Button("⬅ Précédent");
        Button nextButton = new Button("Suivant ➡");

        prevButton.setOnAction(e -> handlePrevButton());
        nextButton.setOnAction(e -> handleNextButton());

        HBox paginationBox = new HBox(prevButton, nextButton);
        paginationBox.setAlignment(Pos.CENTER);
        paginationBox.setSpacing(10);

        return paginationBox;
    }



    private HBox createMovieBox(Movie movie) {
        ImageView posterImageView = new ImageView();
        posterImageView.setFitWidth(100);
        posterImageView.setPreserveRatio(true);
        posterImageView.getStyleClass().add("poster-image");
        loadPosterImageAsync(movie.getPoster_path(), posterImageView);
        Label titleLabel = new Label(movie.getTitle());
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        titleLabel.setTextOverrun(OverrunStyle.ELLIPSIS);
        titleLabel.setWrapText(true);
        Label releaseDateLabel = new Label( movie.getRelease_date());
        releaseDateLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #666666;");
        VBox movieInfoBox = new VBox(posterImageView, titleLabel, releaseDateLabel);
        movieInfoBox.setAlignment(Pos.CENTER);
        HBox movieBox = new HBox(movieInfoBox);
        movieBox.setAlignment(Pos.CENTER);
        loadPosterImageAsync(movie.getPoster_path(), posterImageView);

        posterImageView.setOnMouseClicked(event -> showMovieDetails(movie));

        Button goButton = createGoButton(movie);
        goButton.getStyleClass().add("action-button");
        movieBox.getChildren().addAll(goButton);

        movieBox.getStyleClass().add("movie-box");
        return movieBox;
    }





    private Button createGoButton(Movie movie) {
        Button goButton = new Button("Go");
        goButton.setOnAction(event -> showDetailsAndFavorites(movie));
        goButton.getStyleClass().add("go-button");
        return goButton;
    }

    private void showDetailsAndFavorites(Movie movie) {
        VBox moviesDetailPane = getMoviesDetailPane();
        moviesDetailPane.getChildren().clear();

        Label titleLabel = new Label("Title: " + movie.getTitle());
        titleLabel.getStyleClass().add("movie-detail-label");

        HBox actionButtons = createActionButtonBox(movie);
        moviesDetailPane.getChildren().addAll(titleLabel, actionButtons);
    }


    private VBox getMoviesDetailPane() {
        Scene scene = primaryStage.getScene();
        if (scene != null && scene.getRoot() instanceof VBox root) {
            if (root.getChildren().size() >= 2 && root.getChildren().get(1) instanceof SplitPane splitPane) {
                if (splitPane.getItems().size() >= 2 && splitPane.getItems().get(1) instanceof VBox) {
                    return (VBox) splitPane.getItems().get(1);
                }
            }
        }
        return new VBox();
    }



    private void showMovieDetails(Movie movie) {
        VBox moviesDetailPane = getMoviesDetailPane();
        VBox detailsBox = new VBox();
        detailsBox.setPrefHeight(1000);

        ImageView posterImageView = new ImageView();
        posterImageView.setFitWidth(200);
        posterImageView.setPreserveRatio(true);

        detailsBox.getChildren().add(posterImageView);
        BackgroundImage backgroundImage = new BackgroundImage(
                new Image("https://tse3.mm.bing.net/th?id=OIP.Xq5m44vjUNsS7lbdByapGQHaEK&pid=Api&P=0&h=180" + movie.getPoster_path(), 1500, 5000, false, true),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT, BackgroundSize.DEFAULT);
        detailsBox.setBackground(new Background(backgroundImage));
        BoxBlur blur = new BoxBlur(0, 0, 1);
        posterImageView.setEffect(blur);
        Label titleLabel = new Label("Title: " + movie.getTitle());
        titleLabel.setStyle("-fx-font-size: 33px; -fx-font-weight: bold; -fx-text-fill: #000000; -fx-underline: true;");
        titleLabel.getStyleClass().add("movie-detail-label");
        Label genreLabel = new Label("Genre: " + movie.getOriginal_language());
        genreLabel.setStyle("-fx-font-size: 33px; -fx-font-weight: bold; -fx-text-fill: #000000;");
        genreLabel.getStyleClass().add("movie-detail-label");
        Label releaseDateLabel = new Label("Release Date: " + movie.getRelease_date());
        releaseDateLabel.setStyle("-fx-font-size: 33px; -fx-font-weight: bold; -fx-text-fill: #000000;");
        releaseDateLabel.getStyleClass().add("movie-detail-label");
        Label descriptionLabel = new Label("Description: " + movie.getOverview());
        descriptionLabel.setStyle("-fx-font-size: 33px; -fx-font-weight: bold; -fx-text-fill: #000000;");
        descriptionLabel.getStyleClass().add("movie-detail-label");
        descriptionLabel.setWrapText(true);

        // Afficher les crédits
        Label creditsLabel = new Label("Crédits:");
        creditsLabel.setStyle("-fx-font-size: 33px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        creditsLabel.getStyleClass().add("movie-detail-label");

        GridPane creditsGridPane = new GridPane();
        creditsGridPane.setHgap(10);
        creditsGridPane.setVgap(10);
        creditsGridPane.add(titleLabel, 0, 0, 2, 1);
        creditsGridPane.add(genreLabel, 0, 1, 2, 1);
        creditsGridPane.add(releaseDateLabel, 0, 2, 2, 1);
        creditsGridPane.add(descriptionLabel, 0, 3, 2, 1);
        creditsGridPane.setPrefSize(150, 200);
        creditsGridPane.setStyle("-fx-padding: 10px; -fx-border-color: #ddd; -fx-border-width: 1px; -fx-border-radius: 5;");




        loadPosterImageAsync(movie.getPoster_path(), posterImageView);

        detailsBox.getChildren().addAll(titleLabel, genreLabel, releaseDateLabel, descriptionLabel, creditsLabel);
        showMovieCredits(movie, creditsGridPane);
        detailsBox.getChildren().add(creditsGridPane);

        loadPosterImageAsync(movie.getPoster_path(), posterImageView);
        ScrollPane scrollPane = new ScrollPane(detailsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToWidth(true);
        moviesDetailPane.getChildren().clear();
        moviesDetailPane.getChildren().add(scrollPane);
    }

    private void showMovieCredits(Movie movie, GridPane gridPane) {
        TmdbApi tmdbApi = new TmdbApi();


            // Obtenir les crédits pour le film spécifique (utilisation de movieId)
            List<Credits> credits = tmdbApi.getCredits(movie.getId());

            if (credits != null && !credits.isEmpty()) {
                int row = 0;
                int column = 0;

                for (Credits credit : credits) {
                    // Créer une ImageView pour chaque personnage
                    ImageView characterImageView = new ImageView();
                    characterImageView.setFitWidth(100);
                    characterImageView.setPreserveRatio(true);

                    // Charger l'image du personnage de l'URL (à remplacer par l'URL réelle)
                    String profile_Path = credit.getProfile_Path();
                    String imageUrl = "https://image.tmdb.org/t/p/w200" + profile_Path;
                    loadCharacterImageAsync(imageUrl, characterImageView);

                    // Créer une étiquette pour le nom du personnage
                    Label characterLabel = new Label("Nom: " + credit.getName() + "\nPersonnage: " + credit.getCharacter());
                    characterLabel.setStyle("-fx-font-size: 12px; -fx-text-fill:#000000;");
                    characterLabel.getStyleClass().add("movie-detail-label");

                    // Créer un conteneur VBox pour l'image et l'étiquette, avec le texte en bas
                    VBox characterBox = new VBox(characterImageView, characterLabel);
                    characterBox.setAlignment(Pos.BOTTOM_CENTER); // Aligner le texte en bas

                    // Ajouter le conteneur à gridPane
                    gridPane.add(characterBox, column, row);

                    // Incrémenter la colonne
                    column++;

                    // Passer à la prochaine ligne si nécessaire
                    if (column == 10) {
                        column = 0;
                        row++;
                    }
                }
            } else {
                System.err.println("Aucun crédit n'a été trouvé pour le film '" + movie.getTitle() + "'.");
            }

    }


    // Méthode pour charger l'image du personnage de manière asynchrone
    private void loadCharacterImageAsync(String imageUrl, ImageView imageView) {
        Image image = new Image(imageUrl, true);
        image.progressProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.doubleValue() == 1.0) {
                imageView.setImage(image);
            }
        });
    }

    private HBox createActionButtonBox(Movie movie) {

        Button addToFavoritesButton = createIconButton("Ajouter aux favoris", "STAR", () -> addToFavorites(movie));
        Button removeFromFavoritesButton = createIconButton("Retirer des favoris", "TIMES", () -> removeFromFavorites(movie));
        Button showFavoritesButton = createActionButton("Show Favorites", this::showFavorites);
        Button showDetailsButton = createActionButton("Show Details", () -> showMovieDetails(movie));

        HBox actionButtons = new HBox(addToFavoritesButton, removeFromFavoritesButton, showFavoritesButton, showDetailsButton);
        actionButtons.setSpacing(10);
        actionButtons.setAlignment(Pos.CENTER);

        return actionButtons;
    }
    private Button createIconButton(String text, String iconName, Runnable action) {
        Button button = createActionButton(text, action);
        FontAwesomeIconView icon = new FontAwesomeIconView(FontAwesomeIcon.valueOf(iconName));
        icon.setStyle("-fx-font-size: 20px;");
        button.setGraphic(icon);
        return button;
    }

    private Button createActionButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setOnAction(event -> action.run());
        button.getStyleClass().add("action-button");
        return button;
    }

    private String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : null;
    }


    private void addToFavorites(Movie movie) {
        String username = getCurrentUsername();
        if (username != null) {
            String movieTitle = movie.getTitle();
            DatabaseConfig.addMovieToFavorites(username, movieTitle);
            updateUI();
        }
        else {
            showAlert("User not logged in", "Please log in to view favorites.");
        }
    }

    private void removeFromFavorites(Movie movie) {
        String username = getCurrentUsername();
        if (username != null) {
            int movieIdToRemove = movie.getId();
            List<Movie> remainingFavoriteMovies = DatabaseConfig.removeMovieFromFavorites(username, movieIdToRemove);
            displayedMovies.setAll(remainingFavoriteMovies);
            updateUI();
        } else {
            showAlert("User not logged in", "Please log in to view favorites.");
        }
    }




    private void showFavorites() {
        String username = getCurrentUsername();
        if (username != null) {
            displayedMovies.setAll(DatabaseConfig.getFavoriteMovies(username));
            updateUI();
        } else {
            showAlert("User not logged in", "Please log in to view favorites.");
        }
    }


}






