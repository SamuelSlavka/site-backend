/**
 * Smart module - Clean architecture implementation.
 *
 * <h2>Layers</h2>
 * <ul>
 *   <li><strong>api:</strong> REST controllers, HTTP DTOs, module configuration</li>
 *   <li><strong>application:</strong> Application services, use cases, orchestration</li>
 *   <li><strong>domain:</strong> Business entities, domain logic, domain services, policies</li>
 *   <li><strong>infrastructure:</strong> Repository implementations, external clients, data access</li>
 * </ul>
 *
 * <h2>Dependencies</h2>
 * api → application → domain → infrastructure
 * Infrastructure should not depend on higher layers.
 *
 * @author Copilot
 */
package com.backend.api.smart;
