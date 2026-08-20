package com.backend.api.wiki.domain;

import com.backend.api.core.entity.OwnedEntity;
import com.backend.api.core.entity.SoftDeletableEntity;
import com.backend.api.wiki.api.dto.ArticleCreationDto;
import com.backend.api.wiki.api.dto.ArticleListItemDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.Where;

import java.util.List;

/**
 * Article entity representing a set of sections either private or public
 */
@Entity
@Where(clause = SoftDeletableEntity.SOFT_DELETED_CLAUSE)
@Table(name = "article")
public class Article extends OwnedEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String title;

    @Column(name = "is_private")
    private Boolean isPrivate = Boolean.FALSE;

    @Column(name = "is_public_editable")
    private Boolean isPubliclyEditable = Boolean.FALSE;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "categories", joinColumns = @JoinColumn(name = "article_id"), inverseJoinColumns =
    @JoinColumn(name = "category_id"))
    private List<Category> categories;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id", referencedColumnName = "id")
    @JsonIgnore
    private Section section;

    public Article() {}

    public Article(String id, String title, Boolean isPrivate, Boolean isPubliclyEditable,
                   List<Category> categories, Section section) {
        this.id = id;
        this.title = title;
        this.isPrivate = isPrivate;
        this.isPubliclyEditable = isPubliclyEditable;
        this.categories = categories;
        this.section = section;
    }

    public Article(ArticleCreationDto request, Section section, String userId) {
        this.title = request.getTitle();
        this.section = section;
        this.isPrivate = request.getIsPrivate();
        this.isPubliclyEditable = request.getIsPubliclyEditable();
        this.create(userId);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Boolean getIsPrivate() { return isPrivate; }
    public void setIsPrivate(Boolean isPrivate) { this.isPrivate = isPrivate; }
    public Boolean getIsPubliclyEditable() { return isPubliclyEditable; }
    public void setIsPubliclyEditable(Boolean isPubliclyEditable) { this.isPubliclyEditable = isPubliclyEditable; }
    public List<Category> getCategories() { return categories; }
    public void setCategories(List<Category> categories) { this.categories = categories; }
    public Section getSection() { return section; }
    public void setSection(Section section) { this.section = section; }

    public ArticleListItemDto getListItemDto() {
        return new ArticleListItemDto(this.getId(), this.getTitle(), this.getSection()
                .getId(), this.getCreatedBy(), this.getIsPrivate(), this.isPubliclyEditable, this.getCategories());
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String id;
        private String title;
        private Boolean isPrivate = Boolean.FALSE;
        private Boolean isPubliclyEditable = Boolean.FALSE;
        private List<Category> categories;
        private Section section;

        public Builder id(String id) { this.id = id; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder isPrivate(Boolean isPrivate) { this.isPrivate = isPrivate; return this; }
        public Builder isPubliclyEditable(Boolean isPubliclyEditable) { this.isPubliclyEditable = isPubliclyEditable; return this; }
        public Builder categories(List<Category> categories) { this.categories = categories; return this; }
        public Builder section(Section section) { this.section = section; return this; }

        public Article build() {
            Article a = new Article();
            a.id = this.id;
            a.title = this.title;
            a.isPrivate = this.isPrivate;
            a.isPubliclyEditable = this.isPubliclyEditable;
            a.categories = this.categories;
            a.section = this.section;
            return a;
        }
    }
}
