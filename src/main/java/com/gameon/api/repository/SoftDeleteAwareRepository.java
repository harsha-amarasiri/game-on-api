package com.gameon.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.Optional;

@NoRepositoryBean // adding this to prevent Spring from creating a proxy repo for this interface
public interface SoftDeleteAwareRepository<T, ID> extends JpaRepository<T, ID> {

    // implement hard delete methods
    List<T> findAllByIncludingDeleted();

    Optional<T> findByIdIncludingDeleted(ID id);

    void hardDelete(T entity);

    void hardDeleteById(ID id);

}
