package com.example.moviesapi.controller;

import com.example.moviesapi.model.Movie;
import com.example.moviesapi.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/movies")
@CrossOrigin(origins = "*") // Allow CORS for all origins (adjust as needed for production)
public class MovieController {
    
    private final MovieService movieService;
    
    @Autowired
    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }
    
    /**
     * Get all movies
     * GET /api/movies
     */
    @GetMapping
    public ResponseEntity<List<Movie>> getAllMovies() {
        List<Movie> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }
    
    /**
     * Get a movie by ID
     * GET /api/movies/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id) {
        Optional<Movie> movie = movieService.getMovieById(id);
        return movie.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Add a new movie
     * POST /api/movies
     */
    @PostMapping
    public ResponseEntity<?> addMovie(@Valid @RequestBody Movie movie) {
        try {
            Movie savedMovie = movieService.addMovie(movie);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMovie);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                               .body(new ErrorResponse("An error occurred while adding the movie"));
        }
    }
    
    /**
     * Update an existing movie
     * PUT /api/movies/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateMovie(@PathVariable Long id, @Valid @RequestBody Movie movieDetails) {
        try {
            Movie updatedMovie = movieService.updateMovie(id, movieDetails);
            return ResponseEntity.ok(updatedMovie);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                               .body(new ErrorResponse("An error occurred while updating the movie"));
        }
    }
    
    /**
     * Delete a movie by ID
     * DELETE /api/movies/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMovie(@PathVariable Long id) {
        try {
            movieService.deleteMovie(id);
            return ResponseEntity.ok(new SuccessResponse("Movie deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                               .body(new ErrorResponse("An error occurred while deleting the movie"));
        }
    }
    
    /**
     * Search movies by title
     * GET /api/movies/search?title={title}
     */
    @GetMapping("/search")
    public ResponseEntity<List<Movie>> searchMoviesByTitle(@RequestParam String title) {
        List<Movie> movies = movieService.searchMoviesByTitle(title);
        return ResponseEntity.ok(movies);
    }
    
    /**
     * Get movies by genre
     * GET /api/movies/genre/{genre}
     */
    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<Movie>> getMoviesByGenre(@PathVariable String genre) {
        List<Movie> movies = movieService.getMoviesByGenre(genre);
        return ResponseEntity.ok(movies);
    }
    
    /**
     * Get movies by director
     * GET /api/movies/director/{director}
     */
    @GetMapping("/director/{director}")
    public ResponseEntity<List<Movie>> getMoviesByDirector(@PathVariable String director) {
        List<Movie> movies = movieService.getMoviesByDirector(director);
        return ResponseEntity.ok(movies);
    }
    
    /**
     * Get movies by release year
     * GET /api/movies/year/{year}
     */
    @GetMapping("/year/{year}")
    public ResponseEntity<List<Movie>> getMoviesByReleaseYear(@PathVariable Integer year) {
        List<Movie> movies = movieService.getMoviesByReleaseYear(year);
        return ResponseEntity.ok(movies);
    }
    
    /**
     * Get movies within a price range
     * GET /api/movies/price?min={minPrice}&max={maxPrice}
     */
    @GetMapping("/price")
    public ResponseEntity<List<Movie>> getMoviesByPriceRange(
            @RequestParam Double min, 
            @RequestParam Double max) {
        List<Movie> movies = movieService.getMoviesByPriceRange(min, max);
        return ResponseEntity.ok(movies);
    }
    
    /**
     * Advanced search with multiple criteria
     * GET /api/movies/advanced-search?title={title}&genre={genre}&year={year}
     */
    @GetMapping("/advanced-search")
    public ResponseEntity<List<Movie>> advancedSearch(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer year) {
        List<Movie> movies = movieService.searchMovies(title, genre, year);
        return ResponseEntity.ok(movies);
    }
    
    // Response classes for better API responses
    public static class ErrorResponse {
        private String message;
        
        public ErrorResponse(String message) {
            this.message = message;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
    
    public static class SuccessResponse {
        private String message;
        
        public SuccessResponse(String message) {
            this.message = message;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}
