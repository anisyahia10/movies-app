
package moviesapp;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import moviesapp.model.Movie;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class ReadDataJson {
    public static void main(String[] args) {
        String filePath = "/Users/babamerveilles/IdeaProjects/tp prog/equipe-l-movies-app/data1.json";

        List<Movie> allMovies = readMoviesFromJson(filePath);
        for (Movie movie : allMovies) {
            System.out.println(movie);
        }
    }

    public static List<Movie> readMoviesFromJson(String filePath) {
        List<Movie> movies = new ArrayList<>();

        try {
            JsonNode jsonData = readJsonFromFile(filePath);
            for (JsonNode movieNode : jsonData.get("results")) {
                Movie movie = convertJsonToMovie(movieNode);
                movies.add(movie);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return movies;
    }


    private static JsonNode readJsonFromFile(String filePath) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readTree(new File(filePath));
    }

    static Movie convertJsonToMovie(JsonNode movieNode) {
        boolean adult = movieNode.get("adult").asBoolean();
        String backdrop_path = movieNode.get("backdrop_path").asText();
        int[] genre_ids = convertJsonArrayToIntArray(movieNode.get("genre_ids"));
        int id = movieNode.get("id").asInt();
        String original_language = movieNode.get("original_language").asText();
        String original_title = movieNode.get("original_title").asText();
        String overview = movieNode.get("overview").asText();
        double popularity = movieNode.get("popularity").asDouble();
        String poster_path = movieNode.get("poster_path").asText();
        String release_date = movieNode.get("release_date").asText();
        String title = movieNode.get("title").asText();
        boolean video = movieNode.get("video").asBoolean();
        double vote_average = movieNode.get("vote_average").asDouble();
        int vote_count = movieNode.get("vote_count").asInt();

        // Créer et retourner un objet Movie
        return new Movie(adult, backdrop_path, genre_ids, id, original_language,
                original_title, overview, popularity, poster_path, release_date,
                title, video, vote_average, vote_count);
    }


    private static int[] convertJsonArrayToIntArray(JsonNode jsonArrayNode) {
        int[] result = new int[jsonArrayNode.size()];
        for (int i = 0; i < jsonArrayNode.size(); i++) {
            result[i] = jsonArrayNode.get(i).asInt();
        }
        return result;
    }
}



