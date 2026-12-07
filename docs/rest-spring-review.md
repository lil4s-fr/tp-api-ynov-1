# REST and Spring standards review

**Scope:** Static review of the catalogue API source and configuration, against common REST and Spring Boot practices. Findings are ordered by action priority; this is a code review, not a runtime or penetration test.

**Implementation follow-up:** The findings below describe the original code. All listed actions have since been applied; the replacement API contract is covered by `ProduitControllerTest`.

## Priority 1 — Address before exposing the API

### 1. Do not expose runtime configuration or verbose error details

**Resolution:** Removed configuration data from API responses and disabled error message, stack trace, and exception details in default responses.

**Evidence:** `ProduitController.java:28-32,83-101`; `application.properties:10-12`

`GET /api/tout` returns the database URL, technical database username, and Java version. The global error settings also include exception messages, stack traces, and exception class names in error responses. These details disclose deployment internals and may expose sensitive information embedded in exception messages.

**Action:** Remove configuration data from API responses and remove the configuration injection from the controller. Use safe production error defaults (`never` for stack traces and exception details; avoid exposing messages unless they are deliberately sanitized). If useful for local development, isolate verbose errors in a development profile.

### 2. Replace state-changing GET endpoints with appropriate methods

**Resolution:** Deletion is now `DELETE /api/produits/{id}`; stock decrement is a validated `POST` action with stock checks and optimistic locking.

**Evidence:** `ProduitController.java:61-65,72-80`

`GET /api/deleteProduit` deletes a record, and `GET /api/Produit/decrementerStock` changes stock. GET is defined as a safe retrieval method; clients, caches, crawlers, or prefetchers may issue it without intending to change state. Stock decrement also needs checks for positive quantity and sufficient stock.

**Action:** Expose deletion as `DELETE /api/produits/{id}` and stock changes as an explicit `POST` action or a carefully defined `PATCH`. Validate quantity and stock invariants, and make the update atomic to avoid concurrent requests overselling stock.

### 3. Return correct HTTP statuses for missing resources and failures

**Resolution:** Missing products return 404, invalid requests return 400, and stock or concurrent-update conflicts return 409 through a `@RestControllerAdvice`.

**Evidence:** `ProduitController.java:39-49`; `ProduitService.java:26-28`

`findById(id).get()` throws when no product exists. The controller catches every exception and returns an error-shaped map without setting an HTTP status, so the client receives a success status (normally 200) for a failed lookup. Other failures, including malformed input, also lack a consistent API error contract.

**Action:** Handle absence explicitly and return 404 for an unknown product; use 400 for invalid input and appropriate status codes for other failures. Add a focused `@RestControllerAdvice` with structured error responses rather than catching `Exception` in an endpoint.

## Priority 2 — Correct API contract and Spring layering

### 4. Use resource-oriented routes and HTTP semantics

**Resolution:** Replaced action-style routes with collection/item routes, including 201 plus `Location` for creation and 204 for deletion. Statistics have a separate endpoint.

**Evidence:** `ProduitController.java:34-70`

Routes encode actions and inconsistent casing (`/api/getAllProduits`, `/api/createProduit`, `/api/searchProduits`), and updates use POST. Creation returns a custom map with the default success status rather than a resource-oriented response.

**Action:** Consolidate around `/api/produits`: GET the collection and `/{id}`, POST to the collection, PUT/PATCH `/{id}`, and DELETE `/{id}`. Return 201 Created (ideally with a `Location` header) for creation and the documented representation/status for each operation. Model search as query parameters on a GET collection endpoint when practical.

### 5. Validate request data and avoid binding API input directly to JPA entities

**Resolution:** Added validated request DTOs, response DTOs, and server-managed IDs and creation timestamps. Updates first require an existing product.

**Evidence:** `ProduitController.java:51-59,67-70`; `Produit.java:8-22,39-45`

Request bodies bind directly to the persistence entity, there is no `@Valid` or field constraints, and clients can supply the entity ID. This makes the external contract depend on the database model and allows invalid values; in particular, `save` can treat a supplied ID as an update or insert rather than enforcing update-only behavior.

**Action:** Introduce request/response DTOs, add Bean Validation constraints (and the validation starter if needed), annotate request parameters with `@Valid`, and keep generated or server-managed fields such as ID and creation time out of create requests. For updates, check existence and return 404 rather than silently creating a missing record.

### 6. Keep persistence access and business logic behind the service

**Resolution:** Repository access is confined to the service; controller and service dependencies use constructor injection, with transactions on service operations.

**Evidence:** `ProduitController.java:25-26,61-63,74-76,85-89`; `ProduitService.java:19-20`

The controller injects both the service and repository, then directly performs deletes, stock updates, and statistics queries. This bypasses the service boundary and makes transaction handling and unit testing harder. Dependencies are field-injected and package-visible.

**Action:** Move these operations into service methods, inject collaborators through a constructor (preferably as `final` fields), and define transaction boundaries on service operations that modify state.

## Priority 3 — Improve scalability and domain correctness

### 7. Avoid loading the entire table for collection and search operations

**Resolution:** Search now runs in the repository with paging and sorting; the paged response has a stable DTO representation and a maximum page size.

**Evidence:** `ProduitService.java:22-24,45-59`; `ProduitController.java:34-37`

Both listing and search use `findAll`; search then filters every product in application memory. The API has no pagination, so response size and memory/latency grow with the catalogue.

**Action:** Add Spring Data repository queries for the supported filters, and expose pagination and sorting (for example, `Pageable`) on collection/search endpoints. Return a documented paged response.

### 8. Use domain-appropriate types and consistent Java naming

**Resolution:** Prices use `BigDecimal`, creation time uses `Instant`, properties use camelCase, and product status is an enum.

**Evidence:** `Produit.java:15-22,27-36,63-69,95-100`

Prices use binary floating-point `double`, which can introduce rounding errors in monetary calculations. `dateCreation` is a formatted `String`, and `prix_unitaire` violates Java camelCase naming and produces an inconsistent JSON property.

**Action:** Use `BigDecimal` with suitable precision for prices, a temporal type such as `Instant` or `LocalDateTime` for creation time (serialized in a standard ISO format), and consistent camelCase Java property names. Consider representing `statutCode` with an enum rather than undocumented integer codes.

### 9. Add automated tests for the HTTP contract and service rules

**Resolution:** Added MockMvc integration tests for creation, validation, missing resources, paged search, GET safety, and stock quantity rules.

**Evidence:** The repository contains no test source files; `pom.xml` includes `spring-boot-starter-test`.

There are no tests to protect endpoint methods/statuses, missing-resource handling, input validation, or stock invariants.

**Action:** Add controller tests for the REST contract and service/repository tests for business rules, including unknown IDs, invalid quantities, insufficient stock, and concurrent-safe stock updates.
