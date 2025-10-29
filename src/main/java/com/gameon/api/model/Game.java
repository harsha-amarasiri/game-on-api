package com.gameon.api.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "go_games")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@SQLRestriction("deleted = false")
public class Game extends SoftDeletableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    Long id;

    @Column(name = "title", length = 100, unique = true, nullable = false)
    String title;

    @Column(name = "description", length = 1000, nullable = false)
    String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "go_game_genres", joinColumns = @JoinColumn(name = "game_id"))
    @Column(name = "genre", nullable = false)
    List<Genre> genres;

    @Column(name = "likes", nullable = false)
    Integer likes = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 10, nullable = false)
    Status status;


}
