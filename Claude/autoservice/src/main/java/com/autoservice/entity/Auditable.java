package com.autoservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.PrePersist;
import java.time.LocalDateTime;

/**
 * Bendra bazė laukams, kuriuos DB pusėje taip pat atnaujina set_updated_at() trigeris.
 * Java pusėje nustatome tą pačią reikšmę, kad objektas iškart po save() būtų teisingas.
 */
@MappedSuperclass
public abstract class Auditable {

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PrePersist
    @PreUpdate
    protected void touch() {
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
