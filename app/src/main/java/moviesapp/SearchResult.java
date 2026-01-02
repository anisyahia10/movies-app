package moviesapp;

import moviesapp.model.Movie;

import java.util.List;

public class SearchResult {
    private List<Movie> searchResults;
    private int totalPages;
    private int totalResults;

    // Ajoutez les getters et les setters pour totalPages et totalResults
    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public int getTotalResults() {
        return totalResults;
    }

    public void setTotalResults(int totalResults) {
        this.totalResults = totalResults;
    }

    // Ajoutez les getters et les setters pour searchResults
    public List<Movie> getSearchResults() {
        return searchResults;
    }

    public void setSearchResults(List<Movie> searchResults) {
        this.searchResults = searchResults;
    }
}
