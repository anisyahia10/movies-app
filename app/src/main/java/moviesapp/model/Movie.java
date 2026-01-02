package moviesapp.model;

import java.util.Arrays;
import java.util.Objects;

public class Movie {

    boolean adult;
    String backdrop_path;
    int[] genre_ids;
    int id;
    String original_language;
    String original_title;
    String overview;
    double popularity;
    String poster_path;
    String release_date;
    String title;
    boolean video;
    double vote_average;
    int vote_count;
    private String director;


    public Movie(boolean adult, String backdrop_path, int[] genre_ids,
                 int id, String original_language, String original_title,
                 String overview, double popularity, String poster_path,
                 String release_date, String title, boolean video,
                 double vote_average, int vote_count) {
        this.adult = adult;
        this.backdrop_path = backdrop_path;
        this.genre_ids = genre_ids;
        this.id = id;
        this.original_language = original_language;
        this.original_title = original_title;
        this.overview = overview;
        this.popularity = popularity;
        this.poster_path = poster_path;
        this.release_date = release_date;
        this.title = title;
        this.video = video;
        this.vote_average = vote_average;
        this.vote_count = vote_count;
    }

    public boolean isAdult() {
        return adult;
    }

    public String getBackdrop_path() {
        return backdrop_path;
    }

    public int[] getGenre_ids() {
        return genre_ids;
    }

    public int getId() {
        return id;
    }

    public String getOriginal_language() {
        return original_language;
    }

    public String getOriginal_title() {
        return original_title;
    }

    public String getOverview() {
        return overview;
    }

    public double getPopularity() {
        return popularity;
    }

    public String getPoster_path() {
        return poster_path;
    }

    public String getRelease_date() {
        return release_date;
    }

    public String getTitle() {
        return title;
    }

    public boolean isVideo() {
        return video;
    }

    public double getVote_average() {
        return vote_average;
    }

    public int getVote_count() {
        return vote_count;
    }


    // Setters
    public void setAdult(boolean adult) {
        this.adult = adult;
    }

    public void setBackdrop_path(String backdrop_path) {
        this.backdrop_path = backdrop_path;
    }

    public void setGenre_ids(int[] genre_ids) {
        this.genre_ids = genre_ids;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setOriginal_language(String original_language) {
        this.original_language = original_language;
    }

    public void setOriginal_title(String original_title) {
        this.original_title = original_title;
    }

    public void setOverview(String overview) {
        this.overview = overview;
    }

    public void setPopularity(double popularity) {
        this.popularity = popularity;
    }

    public void setPoster_path(String poster_path) {
        this.poster_path = poster_path;
    }

    public void setRelease_date(String release_date) {
        this.release_date = release_date;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setVideo(boolean video) {
        this.video = video;
    }

    public void setVote_average(double vote_average) {
        this.vote_average = vote_average;
    }

    public void setVote_count(int vote_count) {
        this.vote_count = vote_count;
    }

    // Méthode equals
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Movie movie = (Movie) o;
        return adult == movie.adult && id == movie.id && Double.compare(movie.popularity, popularity) == 0 && video == movie.video && Double.compare(movie.vote_average, vote_average) == 0 && vote_count == movie.vote_count && Objects.equals(backdrop_path, movie.backdrop_path) && Arrays.equals(genre_ids, movie.genre_ids) && Objects.equals(original_language, movie.original_language) && Objects.equals(original_title, movie.original_title) && Objects.equals(overview, movie.overview) && Objects.equals(poster_path, movie.poster_path) && Objects.equals(release_date, movie.release_date) && Objects.equals(title, movie.title);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(adult, backdrop_path, id, original_language, original_title, overview, popularity, poster_path, release_date, title, video, vote_average, vote_count);
        result = 31 * result + Arrays.hashCode(genre_ids);
        return result;
    }

    @Override
    public String toString() {
        System.out.println("Calling toString()");
        return "Movie{" +
                "adult=" + adult +
                ", backdropPath='" + backdrop_path + '\'' +
                ", genreIds=" + Arrays.toString(genre_ids) +
                ", id=" + id +
                ", originalLanguage='" + original_language + '\'' +
                ", originalTitle='" + original_title + '\'' +
                ", overview='" + overview + '\'' +
                ", popularity=" + popularity +
                ", posterPath='" + poster_path + '\'' +
                ", releaseDate='" + release_date + '\'' +
                ", title='" + title + '\'' +
                ", video=" + video +
                ", voteAverage=" + vote_average +
                ", voteCount=" + vote_count +
                '}';
    }


}




