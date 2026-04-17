package com.mytree.common.audit;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * Base Auditable Entity
 * 
 * Provides automatic auditing fields for all entities:
 * - createdAt: Timestamp when entity was created
 * - updatedAt: Timestamp when entity was last modified
 * - createdBy: User ID who created the entity
 * - updatedBy: User ID who last modified the entity
 * 
 * Usage:
 * <pre>
 * {@code
 * @Entity
 * @Table(name = "my_table")
 * public class MyEntity extends AuditableEntity {
 *     // ... entity fields
 * }
 * }
 * </pre>
 * 
 * Requires:
 * - @EnableJpaAuditing on configuration class
 * - AuditorAware bean for createdBy/updatedBy
 * 
 * @author MyTree Team
 * @since 1.0.0
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditableEntity {

    /**
     * Timestamp when this entity was created.
     * Automatically set on first persist.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Timestamp when this entity was last updated.
     * Automatically updated on every persist/merge.
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    /**
     * User ID who created this entity.
     * Null for system-created entities.
     */
    @CreatedBy
    @Column(name = "created_by", length = 36, updatable = false)
    private String createdBy;

    /**
     * User ID who last modified this entity.
     * Null for system-modified entities.
     */
    @LastModifiedBy
    @Column(name = "updated_by", length = 36)
    private String updatedBy;
}
