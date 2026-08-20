package com.backend.api.wiki.api;

import com.backend.api.wiki.application.SectionApplicationService;
import com.backend.api.security.error.ForbiddenException;
import com.backend.api.wiki.domain.exception.NotAllowedException;
import com.backend.api.wiki.domain.exception.NotFoundException;
import com.backend.api.wiki.api.dto.RevisionCreationDto;
import com.backend.api.wiki.api.dto.SectionDto;
import com.backend.api.wiki.api.dto.SectionPaginationDto;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * Section controller that provides actions on sections and their revisions
 */
@RestController
@RequestMapping(path = "/api/v1/sections")
public class SectionController {
    private final SectionApplicationService sectionApplicationService;

    public SectionController(SectionApplicationService sectionApplicationService) {
        this.sectionApplicationService = sectionApplicationService;
    }


    /**
     * Get endpoint that fetches list of all subsections of given section until desired depth
     *
     * @param limit     depth limit for searching subsections
     * @param page      page number
     * @param pageSize  size of page
     * @param sectionId uid of the top level section
     * @param principal autowired keycloak auth principal with user data
     * @return returns list of sections
     * @throws NotFoundException  thrown if the section is not found
     * @throws ForbiddenException thrown if the user doesn't have sufficient rights
     */
    @GetMapping(path = "/id/{sectionId}")
    public List<SectionDto> getSection(@Valid @RequestParam Integer page, @Valid @RequestParam Integer pageSize,
                                       @Valid @RequestParam Integer limit, @Valid @RequestParam Integer initDepth,
                                       @PathVariable("sectionId") String sectionId,
                                       @AuthenticationPrincipal Jwt principal) {
        SectionPaginationDto pagination = new SectionPaginationDto(page, pageSize, limit, initDepth);
        if (Objects.nonNull(principal)) {
            String userId = principal.getSubject();
            List<SectionDto> section = sectionApplicationService.getSection(sectionId, userId, pagination);
            return section;

        } else {
            return sectionApplicationService.getPublicSection(sectionId, pagination);
        }
    }

    /**
     * Post endpoint that creates subsection under given section
     *
     * @param sectionId supersection id
     * @param request   request body obj that contains initial revision values
     * @param principal autowired keycloak auth principal with user data
     * @return returns newly created subsection
     * @throws NotFoundException   thrown if the article is not found
     * @throws NotAllowedException thrown if the action is not allowed (e.g. too deep)
     * @throws ForbiddenException  thrown if the user doesn't have sufficient rights
     */
    @PostMapping(path = "/id/{sectionId}")
    public SectionDto createSubSection(@Valid @PathVariable("sectionId") String sectionId,
                                       @Valid @RequestBody RevisionCreationDto request,
                                       @AuthenticationPrincipal Jwt principal) {
        if (Objects.nonNull(principal)) {
            String userId = principal.getSubject();

            SectionDto section = sectionApplicationService.createSubSection(sectionId, request, userId);
            return section;
        }
        throw new NotAllowedException("Anonymous user cannot create subsection under " + sectionId);
    }

    /**
     * Put endpoint that edits section by creating new revision
     *
     * @param sectionId selected section id
     * @param request   request body obj that contains initial revision values
     * @param principal autowired keycloak auth principal with user data
     * @return returns edited subsection
     * @throws NotFoundException   thrown if the article is not found
     * @throws NotAllowedException thrown if the action is not allowed (e.g. too deep)
     * @throws ForbiddenException  thrown if the user doesn't have sufficient rights
     */
    @PutMapping(path = "/id/{sectionId}")
    public SectionDto editSection(@PathVariable("sectionId") String sectionId,
                                  @Valid @RequestBody RevisionCreationDto request,
                                  @AuthenticationPrincipal Jwt principal) {
        if (Objects.nonNull(principal)) {
            String userId = principal.getSubject();
            SectionDto section = sectionApplicationService.createRevision(sectionId, request, userId);
            return section;
        }
        throw new NotAllowedException("Anonymous user cannot create revision for section " + sectionId);
    }

    /**
     * Delete endpoint that soft deletes given section
     *
     * @param sectionId selected section id
     * @param principal autowired keycloak auth principal with user data
     * @return returns void
     * @throws NotFoundException   thrown if the article is not found
     * @throws NotAllowedException thrown if the action is not allowed (e.g. too deep)
     * @throws ForbiddenException  thrown if the user doesn't have sufficient rights
     */
    @DeleteMapping(path = "/id/{sectionId}")
    public Void deleteSection(@PathVariable("sectionId") String sectionId, @AuthenticationPrincipal Jwt principal) {
        if (Objects.nonNull(principal)) {
            String userId = principal.getSubject();
            sectionApplicationService.deleteSection(sectionId, userId);
            return null;
        }
        throw new NotAllowedException("Anonymous user cannot delete section " + sectionId);
    }
}
