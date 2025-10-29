package com.gameon.api.specification;

import com.gameon.api.model.Game;
import com.gameon.api.model.Genre;
import com.gameon.api.model.Status;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class GameSpecification {

    // prevent instantiation
    private GameSpecification() {

    }

    private static final String EXPLETIVE_SEARCH_FILTER_EXPRESSION = "(?i).*(damn|hell|crap|darn|bloody|bugger|bollocks|arse|bastard).*";


    public static Specification<Game> withFilters(String title, String description, Status status, List<Genre> genres, Integer minLikes, Integer maxLikes) {

        if (!isValidSearchCriteria(title, description, status, genres, minLikes, maxLikes)) {
            throw new IllegalArgumentException("Invalid search criteria");
        }

        return (root, query, cb) -> {

            List<Predicate> predicates = new java.util.ArrayList<>();

            predicates.add(cb.equal(root.get("deleted"), false));

            // add title predicate with ignore case
            if (title != null && !title.isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%"));
            }

            // add description predicate
            if (description != null && !description.isEmpty()) {
                predicates.add(cb.like(root.get("description"), "%" + description.toLowerCase() + "%"));
            }

            // add status predicate
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            // add genres predicate
            if (genres != null && !genres.isEmpty()) {

                List<Genre> validGenres = genres.stream()
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();

                if (!validGenres.isEmpty()) {
                    predicates.add(root.join("genres").in(validGenres));

                    query.distinct(true);
                }
            }

            // add minLikes predicate
            if (minLikes != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("likes"), minLikes));
            }

            // add maxLikes predicate
            if (maxLikes != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("likes"), maxLikes));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };


    }


    private static boolean isValidSearchCriteria(
            String title,
            String description,
            Status status,
            List<Genre> genres,
            Integer minLikes,
            Integer maxLikes
    ) {
        Map<String, String> errors = new HashMap<>();

        errors = checkForExpletiveSearch(title, description, errors);

        // check whether any errors were found
        return errors.isEmpty();
    }

    // this is for demo purposes only. In a real application we can simply reject the request and flag the user.
    private static Map<String, String> checkForExpletiveSearch(String title, String description, Map<String, String> errors) {

        if (title != null && title.matches(EXPLETIVE_SEARCH_FILTER_EXPRESSION)) {
            errors.put("title", "Title contains expletive words");
        }

        if (description != null && description.matches(EXPLETIVE_SEARCH_FILTER_EXPRESSION)) {
            errors.put("description", "Description contains expletive words");
        }

        return errors;

    }
}
