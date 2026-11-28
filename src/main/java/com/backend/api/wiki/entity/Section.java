package com.backend.api.wiki.entity;

import com.backend.api.core.entity.OwnedEntity;
import com.backend.api.core.entity.SoftDeletableEntity;
import com.backend.api.wiki.model.SectionDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

import java.util.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@SQLRestriction(SoftDeletableEntity.SOFT_DELETED_CLAUSE)
@Table(name = "section")
public class Section extends OwnedEntity {
    /** Deepest allowed subsection level; the article's root section has depth 0. */
    public static final int MAX_DEPTH = 3;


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

    @Max(value = MAX_DEPTH, message = "Depth too high")
    private Integer depth = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", referencedColumnName = "id")
    @JsonIgnore
    private Article article;

    public Section(String userId) {
        this.revisions = new ArrayList<>();
        this.sectionOrder = 0;
        this.depth = 0;
        this.create(userId);
    }

    public Section(Revision latestRevision, Section superSection, String userId) {
        this.revisions = new ArrayList<>(List.of(latestRevision));
        this.latestRevision = latestRevision;
        this.superSection = superSection;
        this.article = superSection.getArticle();
        // max + 1 rather than size(): deleted siblings are filtered out, so size() could reuse an order
        this.sectionOrder = superSection.getSubsections().stream().mapToInt(Section::getSectionOrder).max().orElse(-1) + 1;
        this.depth = superSection.getDepth() + 1;
        this.create(userId);
    }

    public SectionDto getDto() {
        return new SectionDto(this);
    }

    @Override
    public String toString() {
        return String.format("Section %s, depth %d, order %d, revision %s, article %s", this.id, this.depth,
                this.sectionOrder, Objects.isNull(this.latestRevision) ? null : this.latestRevision.toString(),
                Objects.isNull(this.article) ? null : this.article.getId());
    }

}
