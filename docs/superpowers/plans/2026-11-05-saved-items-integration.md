# Saved items integration

Goal: connect the existing SavedItemsScreen to FavoritesPager and FavoritesRepository in catalog without adding modules.

- Replace sample UI items with paged Favorite values, server counts and filters. Add a count callback to FavoritesPager so the screen needs no duplicate count request.
- Keep each filter's paging cache within its composition lifetime. Remove only via successful API operations, then refresh paging/counts; guard duplicate removal and display failures without discarding loaded items.
- Render loading, retry, append and empty states. Preserve auction/product identity even when IDs overlap. Use real item prices, bids, availability, dates and attributes. Auction actions navigate to AuctionDetailsScreen; product actions use the app's purchase-unavailable message because product detail/cart remain demos.
- Add presenter tests for filter/count loading, distinct IDs/removal, duplicate requests, failure and navigation; verify profile tests, catalog tests and shared Android compilation.

Approved scope: user's instruction to connect the data/domain layers with SavedItemsScreen. Existing screen structure and project paging conventions determine implementation.

Completed: presenter exposes paging flow; UI owns LazyPagingItems. Successful removal starts a new generation from page one. Previous filter/generation scopes are cancelled.

Verification: 5 presenter tests and 15 catalog tests passed; shared Android compilation passed; independent review found no actionable issues. Initial missing integration failures and Android Choreographer test failure were resolved by the screen boundary above. Changes remain uncommitted.
