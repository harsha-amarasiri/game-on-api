package com.gameon.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import org.hibernate.annotations.SQLRestriction;

@MappedSuperclass
@SQLRestriction("deleted = false")
public abstract class SoftDeletableEntity extends BaseEntity {
    private Boolean deleted = false;

    @Column(name = "deleted", nullable = false)

    public Boolean isDeleted() {
        return deleted;
    }

    public void softDelete() {
        this.deleted = true;
    }
}
