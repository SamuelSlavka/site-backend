package com.backend.api.wiki.service;

import com.backend.api.wiki.entity.Article;
import com.backend.api.wiki.entity.Revision;
import com.backend.api.wiki.entity.Section;
import com.backend.api.wiki.model.RevisionCreationDto;
import com.backend.api.wiki.repository.ArticleRepository;
import com.backend.api.wiki.repository.SectionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SectionRulesTest {
    private final SectionRepository sectionRepository = mock(SectionRepository.class);
    private final SectionServiceImpl service =
            new SectionServiceImpl(mock(ArticleRepository.class), sectionRepository, new WikiPermissions());

    private static Section section(String id, int depth, int order, Set<Section> subsections) {
        Article article = Article.builder().id("article").isPrivate(false).isPubliclyEditable(false).build();
        article.create("owner");
        Section section = Section.builder().id(id).depth(depth).sectionOrder(order).article(article)
                .subsections(subsections).revisions(new ArrayList<>()).build();
        section.create("owner");
        return section;
    }

    @Test
    void newSubsectionGoesAfterTheHighestExistingOrder() {
        // order 1 was deleted (soft-deleted sections are not loaded), so size() would hand out a duplicate 2
        Set<Section> siblings = new HashSet<>(Set.of(section("a", 1, 0, new HashSet<>()), section("c", 1, 2, new HashSet<>())));
        Section parent = section("parent", 0, 0, siblings);

        Section added = new Section(new Revision(new RevisionCreationDto("t", "x"), "owner"), parent, "owner");

        assertThat(added.getSectionOrder()).isEqualTo(3);
        assertThat(added.getDepth()).isEqualTo(1);
    }

    @Test
    void firstSubsectionGetsOrderZero() {
        Section parent = section("parent", 0, 0, new HashSet<>());
        Section added = new Section(new Revision(new RevisionCreationDto("t", "x"), "owner"), parent, "owner");
        assertThat(added.getSectionOrder()).isZero();
    }

    @Test
    void subsectionBelowMaxDepthIsRejectedWith400() {
        Section deepest = section("deep", Section.MAX_DEPTH, 0, new HashSet<>());
        when(sectionRepository.findByIdAndDeletedFalse("deep")).thenReturn(Optional.of(deepest));

        assertThatThrownBy(() -> service.createSubSection("deep", new RevisionCreationDto("t", "x"), "owner"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void newRevisionRecordsItsAuthor() {
        Section section = section("s", 1, 0, new HashSet<>());
        when(sectionRepository.findByIdAndDeletedFalse("s")).thenReturn(Optional.of(section));

        service.createRevision("s", new RevisionCreationDto("title", "text"), "owner");

        assertThat(section.getLatestRevision().getCreatedBy()).isEqualTo("owner");
        assertThat(section.getLatestRevision().getCreatedAt()).isNotNull();
    }
}
