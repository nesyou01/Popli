# My reviews data and domain

Approved in chat: generate the data and domain layers in the existing user modules; UI wiring is excluded.

Extend ProfileRepository with getMyReviews(page, perPage, filter), getMyReviewsSummary(), updateMyReview(reviewId, rating, comment), and deleteMyReview(reviewId). Reuse Page and PublicUser. Add MyReview, MyReviewProduct, MyReviewsFilter, MyReviewsSummary and MyReviewCounts. Keep received reviews unchanged.

Use the localhost OpenAPI contract and backend MyReviewResource/ListMyReviewsController to resolve its missing list schema. Lists contain nested data and pagination metadata. Summary average rating is nullable; percentage is Double. Comments, timestamps, and product images are nullable. Update accepts rating 1..5 and nullable comment up to 2000 characters; pagination allows 1..50. Preserve server errors.

Approaches: extend the existing profile repository (selected to match project ownership), or create a separate repository (unneeded DI and ownership split). No new dependencies or UI behavior.
