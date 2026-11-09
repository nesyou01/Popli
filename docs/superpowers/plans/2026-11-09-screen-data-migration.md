# ScreenData presenter migration

Goal: Use rememberScreenData for single-result repository reads, retaining successful data on pop back and preserving existing retry/refresh/error behavior.

- [x] Restore the retry generation; expose the original error and add refresh() that preserves current data. Verify cached/null results, cancellation, retry and refresh failure recovery in ScreenDataTest.
- [x] Migrate Home categories/home, Explore, Profile, reviews summary, HelpSupport, SupportTopic/topic article, Policy, and AuctionDetails reads. Key category/detail/article requests by their IDs. Retain selected Home category and auction favorite overrides. Preserve pagers, mutations, view recording, and localized errors.
- [x] Run common/profile/home tests and shared Android/iOS compilation. Review lifecycle, stale keys, article cancellation, and mutation preservation.

Paged notification/reel feeds, paging flows, forms and write operations keep their existing owners.

Verified: 15 common, 36 profile and 46 home tests pass; shared Android and iOS simulator compilation pass. Independent review found no actionable issues.
