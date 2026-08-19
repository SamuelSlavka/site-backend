package com.backend.api.core.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDateTime;
import java.util.Objects;

@MappedSuperclass
public class OwnedEntity extends SoftDeletableEntity {
    @Column(name = "created_by")
    private String createdBy;

    @PastOrPresent
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public void create(String createdBy) {
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
        this.setDeleted(false);
    }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OwnedEntity)) return false;
        OwnedEntity that = (OwnedEntity) o;
        return Objects.equals(createdBy, that.createdBy) && Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(createdBy, createdAt);
    }
}
