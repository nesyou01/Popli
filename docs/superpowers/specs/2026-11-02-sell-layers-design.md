# Sell domain and data layers

Approved scope: domain models and repository contract, Ktor implementation in data:catalog, and DI binding. SellPresenter stays unchanged. Reuse HomeRepository.getCategories for existing category loading.

Use a CreateListing command with ProductCondition, sealed auction/fixed-price pricing, sealed shipping/pickup delivery, platform-independent binary media, optional video and category attributes. Monetary amounts use Long minor units; auction timestamps use kotlin.time.Instant. Currency is MAD and shipping region MA. POST listings as multipart with images[], video, and attributes[key]. Return CreatedListing with listing ID, product ID, selling method, and status. HTTP errors and cancellation propagate through the existing client.

Approaches: a separate data:sell module would add build and DI wiring for one endpoint; extending data:catalog matches existing listing operations and is selected. Full presenter integration is outside the approved scope.

The local OpenAPI schema omits auction response fields and conditional validation. Local backend StoreListingRequest, ListingDetailResource and ListingDeliveryService confirm auction and fixed-price response fields and mutually prohibited fields. Validate media count, size, MIME type and filename safety before upload; leave listing field, category-specific and server-time validation to the backend.
