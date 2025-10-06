package com.example.moviesapi.repository;

import com.example.moviesapi.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    
    // Find movies by title (case-insensitive)
    List<Movie> findByTitleContainingIgnoreCase(String title);
    
    // Find movies by genre
    List<Movie> findByGenreIgnoreCase(String genre);
    
    // Find movies by director
    List<Movie> findByDirectorContainingIgnoreCase(String director);
    
    // Find movies by release year
    List<Movie> findByReleaseYear(Integer releaseYear);
    
    // Find movies within a price range
    List<Movie> findByPriceBetween(Double minPrice, Double maxPrice);
    
    // Custom query to find movies by multiple criteria
    @Query("SELECT m FROM Movie m WHERE " +
           "(:title IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:genre IS NULL OR LOWER(m.genre) = LOWER(:genre)) AND " +
           "(:releaseYear IS NULL OR m.releaseYear = :releaseYear)")
    List<Movie> findMoviesByCriteria(@Param("title") String title, 
                                   @Param("genre") String genre, 
                                   @Param("releaseYear") Integer releaseYear);
    
    // Check if a movie with the same title and release year exists
    Optional<Movie> findByTitleIgnoreCaseAndReleaseYear(String title, Integer releaseYear);
}

