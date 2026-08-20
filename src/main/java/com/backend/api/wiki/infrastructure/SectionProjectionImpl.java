package com.backend.api.wiki.infrastructure;

public class SectionProjectionImpl implements SectionProjection {
    private String id;
    private String latestRevision;
    private String superSection;
    private Integer sectionOrder;
    private Integer depth;
    private String createdBy;
    private String article;
    private String text;
    private String title;

    public SectionProjectionImpl(String id, String latestRevision, String superSection, Integer sectionOrder,
                                  Integer depth, String createdBy, String article, String text, String title) {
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
}
