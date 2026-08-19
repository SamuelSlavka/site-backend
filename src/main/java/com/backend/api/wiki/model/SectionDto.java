package com.backend.api.wiki.model;

import com.backend.api.wiki.entity.Section;

import java.util.Objects;

public class SectionDto {
    private String id;
    private String latestRevision;
    private String superSection;
    private Integer sectionOrder;
    private Integer depth;
    private String createdBy;
    private String article;
    private String text;
    private String title;

    public SectionDto() {}

    public SectionDto(String id, String latestRevision, String superSection, Integer sectionOrder, Integer depth,
                      String createdBy, String article, String text, String title) {
        this.id = id;
        this.latestRevision = latestRevision;
        this.superSection = superSection;
        this.sectionOrder = sectionOrder;
        this.depth = depth;
        this.createdBy = createdBy;
        this.article = article;
        this.text = text;
        this.title = title;
    }

    public SectionDto(Section section) {
        this.id = section.getId();
        this.latestRevision = section.getLatestRevision().getId();
        this.superSection = Objects.isNull(section.getSuperSection()) ? null : section.getSuperSection().getId();
        this.sectionOrder = section.getSectionOrder();
        this.depth = section.getDepth();
        this.createdBy = section.getCreatedBy();
        this.article = Objects.isNull(section.getArticle()) ? null : section.getArticle().getId();
        this.text = section.getLatestRevision().getText();
        this.title = section.getLatestRevision().getTitle();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLatestRevision() { return latestRevision; }
    public void setLatestRevision(String latestRevision) { this.latestRevision = latestRevision; }
    public String getSuperSection() { return superSection; }
    public void setSuperSection(String superSection) { this.superSection = superSection; }
    public Integer getSectionOrder() { return sectionOrder; }
    public void setSectionOrder(Integer sectionOrder) { this.sectionOrder = sectionOrder; }
    public Integer getDepth() { return depth; }
    public void setDepth(Integer depth) { this.depth = depth; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public String getArticle() { return article; }
    public void setArticle(String article) { this.article = article; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        SectionDto that = (SectionDto) o;
        return Objects.equals(id, that.id)
                && Objects.equals(latestRevision, that.latestRevision)
                && Objects.equals(superSection, that.superSection)
                && Objects.equals(sectionOrder, that.sectionOrder)
                && Objects.equals(depth, that.depth)
                && Objects.equals(createdBy, that.createdBy)
                && Objects.equals(article, that.article)
                && Objects.equals(text, that.text)
                && Objects.equals(title, that.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, latestRevision, superSection, sectionOrder, depth, createdBy, article, text, title);
    }
}
