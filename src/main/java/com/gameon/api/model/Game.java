package com.gameon.api.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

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

    @Column(name = "title", length = 100, nullable = false)
    String title;

    @Column(name = "description", length = 1000, nullable = false)
    String description;

    @Column(name = "likes", nullable = false)
    Integer likes = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 10, nullable = false)
    Status status;


}
