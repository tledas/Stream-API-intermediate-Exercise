package com.epam.rd.autotask.stream.intermediate;

import com.epam.rd.autotask.stream.intermediate.model.Genre;
import com.epam.rd.autotask.stream.intermediate.model.Movie;
import com.epam.rd.autotask.stream.intermediate.model.Person;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Provides Stream API based query operations over a fixed list of movies.
 *
 * <p>The class stores {@link Movie} objects because each query needs access to
 * movie properties such as genre, length, release year, directors, and writers.
 * The exercise expects the query methods to be implemented with Java Stream API
 * operations.</p>
 */
public class MovieQueries {
    private final List<Movie> movies;

    /**
     * Creates a query helper for the given movie list.
     *
     * @param movies source movie list; must not be {@code null}
     * @throws IllegalArgumentException if {@code movies} is {@code null}
     */
    public MovieQueries(List<Movie> movies) {
        if (movies == null) {throw new IllegalArgumentException();}
        this.movies = movies;
    }

    /**
     * Checks whether every movie contains the given genre.
     *
     * <p>Typical Stream API operation: {@code allMatch}. For an empty list,
     * {@code allMatch} returns {@code true}.</p>
     *
     * @param genre genre to search for
     * @return {@code true} if all movies belong to the genre
     */
    public boolean checkGenreOfAllMovies(Genre genre) {
        return movies.stream()
                .allMatch(movie -> movie.getGenres().contains(genre));
    }

    /**
     * Checks whether at least one movie contains the given genre.
     *
     * <p>Typical Stream API operation: {@code anyMatch}. For an empty list,
     * {@code anyMatch} returns {@code false}.</p>
     *
     * @param genre genre to search for
     * @return {@code true} if any movie belongs to the genre
     */
    public boolean checkGenreOfAnyMovies(Genre genre) {
        return movies.stream()
                .anyMatch(movie -> movie.getGenres().contains(genre));
    }

    /**
     * Checks whether at least one movie was directed by the given person.
     *
     * <p>The comparison can rely on {@link Person#equals(Object)} because the
     * {@code Person} model implements value-based equality.</p>
     *
     * @param person director to search for
     * @return {@code true} if any movie contains the person in its directors
     */
    public boolean checkMovieIsDirectedBy(Person person) {
        return movies.stream()
                .anyMatch(movie -> movie.getDirectors().contains(person));
    }

    /**
     * Calculates the sum of all movie lengths in minutes.
     *
     * <p>Typical Stream API operations: {@code mapToInt} and {@code sum}.</p>
     *
     * @return total runtime of all movies
     */
    public int calculateTotalLength() {
        return movies.stream()
                .mapToInt(Movie::getLength)
                .sum();
    }

    /**
     * Counts movies whose length is strictly greater than the given value.
     *
     * <p>Typical Stream API operations: {@code filter} and {@code count}.</p>
     *
     * @param minutes lower exclusive length bound
     * @return number of movies longer than {@code minutes}
     */
    public long moviesLongerThan(int minutes) {
        return movies.stream()
                    .filter(movie -> movie.getLength() > minutes)
                    .count();
    }

    /**
     * Returns all writers from all movies without duplicates.
     *
     * <p>Typical Stream API operations: {@code flatMap}, {@code distinct}, and
     * {@code collect}. {@code flatMap} is useful here because each movie has a
     * collection of writers, but the result should be one flat list.</p>
     *
     * @return distinct writers of all movies
     */
    public List<Person> listOfWriters() {
        return movies.stream()
                .flatMap(movie -> movie.getWriters().stream())
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Returns the titles of movies written by the given person.
     *
     * <p>Typical Stream API operations: {@code filter}, {@code map}, and
     * {@code toArray}.</p>
     *
     * @param person writer to search for
     * @return array of matching movie titles
     */
    public String[] movieTitlesWrittenBy(Person person) {
        return movies.stream()
                .filter(movie -> movie.getWriters().contains(person))
                .map(Movie::getTitle)
                .toArray(String[]::new);
    }

    /**
     * Returns the length of each movie.
     *
     * <p>Typical Stream API operations: {@code map} and {@code collect}.</p>
     *
     * @return list of movie lengths in minutes
     */
    public List<Integer> listOfLength() {
        return movies.stream()
                .map(Movie::getLength)
                .collect(Collectors.toList());
    }

    /**
     * Finds the movie with the greatest length.
     *
     * <p>Typical Stream API operation: {@code max} with a comparator based on
     * {@link Movie#getLength()}.</p>
     *
     * @return longest movie
     * @throws IllegalArgumentException if the movie list is empty
     */
    public Movie longestMovie() {
        return movies.stream()
                .max(Comparator.comparingInt(Movie::getLength))
                .orElseThrow(IllegalArgumentException::new);
    }

    /**
     * Finds the earliest released movie.
     *
     * <p>Typical Stream API operation: {@code min} with a comparator based on
     * {@link Movie#getReleaseYear()}.</p>
     *
     * @return movie with the smallest release year
     * @throws IllegalArgumentException if the movie list is empty
     */
    public Movie oldestMovie() {
        return movies.stream()
                .min(Comparator.comparingInt(Movie::getReleaseYear))
                .orElseThrow(IllegalArgumentException::new);
    }

    /**
     * Returns movies sorted by release year in ascending order.
     *
     * <p>Typical Stream API operation: {@code sorted} with
     * {@link Comparator#comparingInt}.</p>
     *
     * @return sorted movie list
     */
    public List<Movie> sortedListOfMoviesBasedOnReleaseYear() {
        return movies.stream()
                .sorted(Comparator.comparingInt(Movie::getReleaseYear))
                .collect(Collectors.toList());
    }

    /**
     * Returns movies sorted by the date of birth of the oldest director of each
     * movie.
     *
     * <p>For each movie, first find the earliest director date of birth, then
     * use that date as the sorting key.</p>
     *
     * @return movie list sorted by each movie's oldest director
     */
    public List<Movie> sortedListOfMoviesBasedOnTheDateOfBirthOfOldestDirectorsOfMovies() {
        return movies.stream()
                .sorted(Comparator.comparing(movie ->
                                movie.getDirectors().stream()
                                        .map(Person::getDateOfBirth)
                                        .min(Comparator.naturalOrder())
                                        .orElseThrow(IllegalArgumentException::new)
                        ))
                        .collect(Collectors.toList());
    }

    /**
     * Returns movies released no later than the given year.
     *
     * <p>The exercise says "earlier than the given year inclusively", so the
     * comparison should include movies released exactly in {@code releaseYear}.</p>
     *
     * @param releaseYear inclusive upper bound
     * @return movies whose release year is less than or equal to the argument
     */
    public List<Movie> moviesReleasedEarlierThan(int releaseYear) {
        return movies.stream()
                .filter(movie -> movie.getReleaseYear() <= releaseYear)
                .collect(Collectors.toList());
    }
}
