package com.example.moviesapi.service;

import com.example.moviesapi.model.Movie;
import com.example.moviesapi.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MovieService {
    
    private final MovieRepository movieRepository;
    
    @Autowired
    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }
    
    /**
     * Get all movies
     */
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }
    
    /**
     * Get a movie by ID
     */
    public Optional<Movie> getMovieById(Long id) {
        return movieRepository.findById(id);
    }
    
    /**
     * Add a new movie
     */
    public Movie addMovie(Movie movie) {
        // Check if a movie with the same title and release year already exists
        Optional<Movie> existingMovie = movieRepository.findByTitleIgnoreCaseAndReleaseYear(
            movie.getTitle(), movie.getReleaseYear());
        
        if (existingMovie.isPresent()) {
            throw new IllegalArgumentException(
                "A movie with the title '" + movie.getTitle() + 
                "' and release year " + movie.getReleaseYear() + " already exists");
        }
        
        return movieRepository.save(movie);
    }
    
    /**
     * Update an existing movie
     */
    public Movie updateMovie(Long id, Movie movieDetails) {
        Optional<Movie> optionalMovie = movieRepository.findById(id);
        
        if (optionalMovie.isPresent()) {
            Movie movie = optionalMovie.get();
            movie.setTitle(movieDetails.getTitle());
            movie.setDescription(movieDetails.getDescription());
            movie.setGenre(movieDetails.getGenre());
            movie.setReleaseYear(movieDetails.getReleaseYear());
            movie.setDirector(movieDetails.getDirector());
            movie.setDurationMinutes(movieDetails.getDurationMinutes());
            movie.setPrice(movieDetails.getPrice());
            
            return movieRepository.save(movie);
        } else {
            throw new RuntimeException("Movie not found with id: " + id);
        }
    }
    
    /**
     * Delete a movie by ID
     */
    public void deleteMovie(Long id) {
        if (movieRepository.existsById(id)) {
            movieRepository.deleteById(id);
        } else {
            throw new RuntimeException("Movie not found with id: " + id);
        }
    }
    
    /**
     * Search movies by title
     */
    public List<Movie> searchMoviesByTitle(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title);
    }
    
    /**
     * Find movies by genre
     */
    public List<Movie> getMoviesByGenre(String genre) {
        return movieRepository.findByGenreIgnoreCase(genre);
    }
    
    /**
     * Find movies by director
     */
    public List<Movie> getMoviesByDirector(String director) {
        return movieRepository.findByDirectorContainingIgnoreCase(director);
    }
    
    /**
     * Find movies by release year
     */
    public List<Movie> getMoviesByReleaseYear(Integer releaseYear) {
        return movieRepository.findByReleaseYear(releaseYear);
    }
    
    /**
     * Find movies within a price range
     */
    public List<Movie> getMoviesByPriceRange(Double minPrice, Double maxPrice) {
        return movieRepository.findByPriceBetween(minPrice, maxPrice);
    }
    
    /**
     * Search movies by multiple criteria
     */
    public List<Movie> searchMovies(String title, String genre, Integer releaseYear) {
        return movieRepository.findMoviesByCriteria(title, genre, releaseYear);
    }
}
