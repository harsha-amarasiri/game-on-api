package com.gameon.api.repository;

import com.gameon.api.model.BaseEntity;
import com.gameon.api.model.SoftDeletableEntity;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;

import java.util.List;
import java.util.Optional;

@Transactional
public class SoftDeleteAwareRepositoryImpl<T extends SoftDeletableEntity, ID>
        extends SimpleJpaRepository<T, ID>
        implements SoftDeleteAwareRepository<T, ID> {

    private final EntityManager entityManager;
    private final JpaEntityInformation<T, ?> entityInformation;

    @Autowired
    public SoftDeleteAwareRepositoryImpl(JpaEntityInformation<T, ?> entityInformation,
                                         EntityManager entityManager) {
        super(entityInformation, entityManager);
        this.entityManager = entityManager;
        this.entityInformation = entityInformation;
    }


    // override default methods with soft delete implementation
    @Override
    public void delete(T entity) {

        if (entity instanceof SoftDeletableEntity) {
            entity.softDelete();
            save(entity);
        } else {
            super.delete(entity);
        }
    }

    @Override
    public void deleteById(ID id) {
        findById(id).ifPresent(this::delete);
    }

    @Override
    public void deleteAll(Iterable<? extends T> entities) {
        entities.forEach(this::delete);
    }

    @Override
    public void deleteAll() {
        findAll().forEach(this::delete);
    }

    // implemnt hard delete methods
    @Override
    public List<T> findAllByIncludingDeleted() {
        return entityManager.createQuery(
                "SELECT e FROM " + getDomainClass().getName() + " e",
                getDomainClass()
        ).getResultList();
    }

    @Override
    public Optional<T> findByIdIncludingDeleted(ID id) {
        return Optional.ofNullable(
                entityManager.find(getDomainClass(), id)
        );
    }

    @Override
    public void hardDelete(T entity) {
        // use the delete method from superclass to soft delete the entity
        super.delete(entity);
    }

    @Override
    public void hardDeleteById(ID id) {
        // use the deleteById method from superclass to soft delete the entity
        super.deleteById(id);
    }

}

