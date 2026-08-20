/**
 * Data Transfer Objects (DTOs) for the Wiki API layer.
 *
 * This package contains all DTOs used for request/response serialization
 * between API endpoints and clients, or between services.
 *
 * DTO Classes:
 * - {@link ArticleCreationDto} - Request DTO for creating/updating articles
 * - {@link ArticleListItemDto} - Response DTO for article list items
 * - {@link RevisionCreationDto} - Request DTO for section revisions
 * - {@link SectionDto} - Response DTO for section data
 * - {@link SectionPaginationDto} - Request DTO for section pagination
 *
 * Responsibilities:
 * - Define API contract for article and section operations
 * - Provide DTOs with validation annotations
 * - Transform domain entities to/from API responses
 * - Support pagination and filtering
 */
package com.backend.api.wiki.api.dto;
