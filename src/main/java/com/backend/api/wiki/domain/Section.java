package com.backend.api.wiki.domain;

import com.backend.api.core.entity.OwnedEntity;
import com.backend.api.core.entity.SoftDeletableEntity;
import com.backend.api.wiki.api.dto.SectionDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.hibernate.annotations.Where;

import java.util.*;

@Entity
@Where(clause = SoftDeletableEntity.SOFT_DELETED_CLAUSE)
@Table(name = "section")
public class Section extends OwnedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JsonIgnore
    private List<Revision> revisions;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "revision_id", referencedColumnName = "id")
    private Revision latestRevision;

    @OneToMany(mappedBy = "superSection", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Set<Section> subsections = new HashSet<>();

    @ManyToOne(cascade = CascadeType.MERGE, fetch = FetchType.LAZY)
    @JoinColumn(name = "super_section_id")
    private Section superSection;

    @Min(0)
    @Column(name = "section_order", nullable = false)
    private Integer sectionOrder = 0;

    @Max(value = 3, message = "Depth too low")
    private Integer depth = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", referencedColumnName = "id")
    @JsonIgnore
    private Article article;

    public Section() {}

    public Section(String id, List<Revision> revisions, Revision latestRevision, Set<Section> subsections,
                   Section superSection, Integer sectionOrder, Integer depth, Article article) {
        this.id = id;
        this.revisions = revisions;
        this.latestRevision = latestRevision;
        this.subsections = subsections;
        this.superSection = superSection;
        this.sectionOrder = sectionOrder;
        this.depth = depth;
        this.article = article;
    }

    public Section(String userId) {
        this.revisions = new ArrayList<>();
        this.sectionOrder = 0;
        this.depth = 0;
        this.create(userId);
    }

    public Section(Revision latestRevision, Section superSection, String userId) {
        this.revisions = List.of(latestRevision);
        this.latestRevision = latestRevision;
        this.superSection = superSection;
        this.article = superSection.getArticle();
        this.sectionOrder = superSection.getSubsections().size();
        this.depth = superSection.getDepth() + 1;
        this.create(userId);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public List<Revision> getRevisions() { return revisions; }
    public void setRevisions(List<Revision> revisions) { this.revisions = revisions; }
    public Revision getLatestRevision() { return latestRevision; }
    public void setLatestRevision(Revision latestRevision) { this.latestRevision = latestRevision; }
    public Set<Section> getSubsections() { return subsections; }
    public void setSubsections(Set<Section> subsections) { this.subsections = subsections; }
    public Section getSuperSection() { return superSection; }
    public void setSuperSection(Section superSection) { this.superSection = superSection; }
    public Integer getSectionOrder() { return sectionOrder; }
    public void setSectionOrder(Integer sectionOrder) { this.sectionOrder = sectionOrder; }
    public Integer getDepth() { return depth; }
    public void setDepth(Integer depth) { this.depth = depth; }
    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }

    public SectionDto getDto() {
        return new SectionDto(this);
    }

    @Override
    public String toString() {
        return String.format("Section %s, depth %d, order %d, revision %s, article %s", this.id, this.depth,
                this.sectionOrder, Objects.isNull(this.latestRevision) ? null : this.latestRevision.toString(),
                Objects.isNull(this.article) ? null : this.article.getId());
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String id;
        private List<Revision> revisions;
        private Revision latestRevision;
        private Set<Section> subsections = new HashSet<>();
        private Section superSection;
        private Integer sectionOrder = 0;
        private Integer depth = 0;
        private Article article;

        public Builder id(String id) { this.id = id; return this; }
        public Builder revisions(List<Revision> revisions) { this.revisions = revisions; return this; }
        public Builder latestRevision(Revision latestRevision) { this.latestRevision = latestRevision; return this; }
        public Builder subsections(Set<Section> subsections) { this.subsections = subsections; return this; }
        public Builder superSection(Section superSection) { this.superSection = superSection; return this; }
        public Builder sectionOrder(Integer sectionOrder) { this.sectionOrder = sectionOrder; return this; }
        public Builder depth(Integer depth) { this.depth = depth; return this; }
        public Builder article(Article article) { this.article = article; return this; }

        public Section build() {
            Section s = new Section();
            s.id = this.id;
            s.revisions = this.revisions;
            s.latestRevision = this.latestRevision;
            s.subsections = this.subsections;
            s.superSection = this.superSection;
            s.sectionOrder = this.sectionOrder;
            s.depth = this.depth;
            s.article = this.article;
            return s;
        }
    }
}
