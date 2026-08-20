package com.backend.api.wiki.domain;

import com.backend.api.core.entity.OwnedEntity;
import com.backend.api.core.entity.SoftDeletableEntity;
import com.backend.api.wiki.api.dto.RevisionCreationDto;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.Where;

@Entity
@Where(clause = SoftDeletableEntity.SOFT_DELETED_CLAUSE)
@Table(name = "revision")
public class Revision extends OwnedEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(columnDefinition = "TEXT")
    @NotBlank(message = "Missing revision text")
    private String text;

    @NotBlank(message = "Missing revision Title")
    private String title;

    public Revision() {}

    public Revision(String id, String text, String title) {
        this.id = id;
        this.text = text;
        this.title = title;
    }

    public Revision(RevisionCreationDto revisionContent) {
        this.text = revisionContent.getText();
        this.title = revisionContent.getTitle();
    }

    public Revision(RevisionCreationDto revisionContent, String user) {
        this.text = revisionContent.getText();
        this.title = revisionContent.getTitle();
        this.create(user);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    @Override
    public String toString() {
        return String.format("Revision %s, title %s, text %s", this.id, this.text, this.title);
    }
}
