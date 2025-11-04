package com.gameon.api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;


@Getter
@Setter
@Slf4j
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "go_players")
public class Player extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "username", length = 255, nullable = false, unique = true)
    String username;

    @Column(name = "email", length = 255, nullable = false, unique = true)
    String email;

    @Column(name = "password", length = 255, nullable = false)
    String password;

    @Column(name = "first_name", length = 255, nullable = false)
    String firstName;

    @Column(name = "last_name", length = 255, nullable = false)
    String lastName;

    @Column(name = "avatar_url", length = 255)
    String avatarUrl;

    @Column(name = "enabled", nullable = false)
    Boolean enabled = true;


}

