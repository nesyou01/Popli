# Favorites data and domain layers

Approved in chat: implement within data:catalog and domain/favorites; no new Gradle module.

Provide a FavoritesRepository with paginated mixed auction/product favorites, all/auctions/products filtering, aggregate counts, and explicit auction/product save and remove operations. Move favorites out of ProfileRepository. Existing AuctionRepository callers remain compatible. Reuse PublicUser, ProductCondition, ProductVariant, SellingMethod and Page models. Add focused DTOs and mappers, register DI through DataCatalogComponent. UI integration is outside scope.

Approaches: keeping favorites in data:user would retain outdated profile ownership; adding a module is unnecessary. Selected catalog ownership groups product and auction operations.

Contract source: http://localhost/docs/api and local FavoriteResource.php (resolves incomplete generated schemas: attributes are maps, capability flags are booleans, auction is an object). Preserve nullable price, media, auction/offer and dates. Validate pagination at page >= 1 and per_page 1..50. Propagate API failures via the existing HTTP client.
