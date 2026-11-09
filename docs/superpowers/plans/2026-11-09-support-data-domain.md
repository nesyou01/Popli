# Support data and domain layers

**Goal:** Implement GET support, support/topics/{slug}, and support/articles/{slug}, matching localhost API docs and verified public responses. No UI wiring in this task.

**Architecture:** Dedicated data:support module with domain/support models and SupportRepository. Register DataSupportComponent in SharedAppComponent. Reuse shared HttpClient/AppDispatchers and Api envelope. No new library dependencies.

**Contract:** IDs are Long (live API/backend resource, despite inferred string IDs in OpenAPI). Email is nullable. Home topics omit articles. Topic details contain article summaries without bodies. Article details require body, body_format and parent topic. Preserve icon keys and body_format as strings; domain collections use ImmutableList. Encode slugs as one URL path segment, reject blanks, propagate errors/cancellation, and reject missing required data.

- [x] Write MockEngine repository tests for home/null email/empty lists, topic summaries/order, complete article/body format, slugs, error responses, missing data and cancellation. Run tests before implementation.
- [x] Add domain models/interfaces, typed DTOs, mappers and repository implementation; register module/DI aggregation.
- [x] Run :data:support:testAndroidHostTest :shared:compileAndroidMain; review diff and leave uncommitted.

Verification: 10 support repository tests pass; :shared:compileAndroidMain succeeds; git diff --check passes. Independent review found no actionable issues. Initial tests failed before implementation. Malformed DTOs are surfaced as Ktor JsonConvertException; missing envelope data and missing topic articles are rejected. UI remains on its existing dummy content. Changes left uncommitted.
