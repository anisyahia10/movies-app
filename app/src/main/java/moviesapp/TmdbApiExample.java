package moviesapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import moviesapp.model.Movie;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static moviesapp.ReadDataJson.convertJsonToMovie;

public class TmdbApiExample {
    private static final String API_KEY = "6fec80464088ead18af6ad74dc69dbd8";


    private final ObjectMapper objectMapper;

    public TmdbApiExample() {
        this.objectMapper = new ObjectMapper();
    }
    public SearchResult searchMovies(String endpoint, int page, int itemsPerPage, Map<String, String> filters) {
        SearchResult searchResult = new SearchResult();

        try {
            OkHttpClient client = new OkHttpClient();

            // Construction de l'URL de manière générique
            HttpUrl.Builder urlBuilder = HttpUrl.parse("https://api.themoviedb.org/3/" + endpoint).newBuilder();
            urlBuilder.addQueryParameter("api_key", API_KEY);
            urlBuilder.addQueryParameter("page", String.valueOf(page));
            urlBuilder.addQueryParameter("include_adult", "false");

            // Ajout des filtres supplémentaires si disponibles
            if (filters != null) {
                for (Map.Entry<String, String> entry : filters.entrySet()) {
                    urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
                }
            }
            // Construire la requête
            String apiUrl = urlBuilder.build().toString();
            System.out.println("URL de la requête : " + apiUrl);

            Request request = new Request.Builder()
                    .url(apiUrl)
                    .get()
                    .addHeader("accept", "application/json")
                    .build();


            // Envoyer la requête et traiter la réponse
            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    List<Movie> searchResults = parseJsonResponse(responseData);

                    // Récupérer le nombre total de résultats à partir des données JSON
                    JsonNode jsonData = objectMapper.readTree(responseData);
                    int totalResults = jsonData.has("total_results") ? jsonData.get("total_results").asInt() : 0;

                    // Vérifier si l'en-tête Link est présent
                    String linkHeader = response.header("Link");
                    if (linkHeader != null) {
                        // Extraire le nombre total de pages de l'en-tête Link
                        String[] links = linkHeader.split(",");
                        for (String link : links) {
                            if (link.contains("rel=\"last\"")) {
                                String[] segments = link.split(";");
                                String lastPageLink = segments[0].trim();
                                int lastPage = Integer.parseInt(lastPageLink.substring(lastPageLink.lastIndexOf('=') + 1));
                                searchResult.setTotalPages(lastPage);
                                break;
                            }
                        }
                    } else {
                        // Si l'en-tête Link est absent, utilisez le nombre total de pages du JSON
                        int totalPages = jsonData.has("total_pages") ? jsonData.get("total_pages").asInt() : 0;
                        searchResult.setTotalPages(totalPages);
                    }

                    searchResult.setSearchResults(searchResults);
                    searchResult.setTotalResults(totalResults);
                } else {
                    System.err.println("La requête a échoué avec le code : " + response.code());
                    System.err.println("Réponse du serveur : " + response.body().string());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Une erreur s'est produite lors de la requête : " + e.getMessage());
        }

        return searchResult;
    }

    private List<Movie> parseJsonResponse(String jsonResponse) {
        List<Movie> searchResults = new ArrayList<>();

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonData = objectMapper.readTree(jsonResponse);

            for (JsonNode movieNode : jsonData.get("results")) {
                Movie movie = convertJsonToMovie(movieNode);
                searchResults.add(movie);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return searchResults;
    }

}











