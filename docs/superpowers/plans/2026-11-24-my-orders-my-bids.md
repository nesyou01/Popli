# My orders and my bids API migration

Goal: consume only the current /orders/mine and /bids/mine contracts approved in chat.

Architecture: keep existing repositories, filters and pagers. Use dedicated string-ID MyBid and UserSummary models; leave unrelated listing endpoints alone. Decode data and meta at the response root, send perPage (1–100), and derive the final page from total/perPage. Order models retain nullable totals and delivery data, nested product and seller; remove fields absent from the new contract. Order labels derive from status codes and use resources.

- [x] Update repository contract tests and verify the old route fails.
- [x] Migrate response and domain models, repositories, and pagination mapping.
- [x] Adapt order summaries/cards and bid cards/navigation; update presenter fixtures and assertions.
- [x] Run focused host tests and review the final diff.

Review focus: string IDs must reach navigation intact; null amount/currency must not show a fabricated total; counts are aggregate counts independent of the filtered total; empty and partial last pages must stop paging.

Validation record:
- Managed gradle-run workflow f15d291eceb149c630ea729adca4bb5d.
- “Do orders contract tests reject the old route and query names?” Yes: request tests failed with expected /orders/mine versus actual /orders, before repository changes.
- “Do the orders and bids repositories pass the new API contract tests?” Initial run blocked by stale auth-session constructor fixtures and an invalid test return type. Repaired test setup.
- “Do the migrated repositories and profile presenters pass host tests and compile in the shared app?” Broad run failed: unrelated tests below, plus a malformed nullable-order fixture subsequently fixed.
- “Do the orders and bids contract and presenter tests pass, and does the shared Android app compile?” Yes: 22 tests passed (8 order repository, 5 bid repository, 6 order presenter, 3 bid presenter); :shared:compileAndroidMain passed. Final tasks: :data:catalog:testAndroidHostTest --tests com.nesyou.popli.data.catalog.OrdersRepositoryTest :data:user:testAndroidHostTest --tests com.nesyou.popli.data.user.ProfileBidsRepositoryTest :ui:profile:testAndroidHostTest --tests com.nesyou.popli.ui.profile.orders.MyOrdersPresenterTest --tests com.nesyou.popli.ui.profile.bids.MyBidsPresenterTest :shared:compileAndroidMain.
- git diff --check passed.
- Independent read-only review: no Critical or Important findings. Compatibility was excluded by request; unrelated existing test failures remain outside scope. Live authenticated server responses and rendered UI were not exercised. Valid metadata is handled per the documented API contract.
- Broad-suite failures outside this migration: CartRepositoryTest.invalidQuantityChangesAreRejectedWithoutChangingStoredCart; AuthSessionManagerTest.logoutClearsSessionWhileRefreshIsInFlight; ProfileRepositoryTest.fetchesCurrentUserAndStoresTheSameUserReturnedAtLogin; EditProfileRepositoryTest.sendsContactValuesTogetherWithOptionalIdentityFields, doesNotOverwriteSessionAfterLogoutOrAccountReplacement, failedUpdatePreservesCachedProfile, sendsExplicitNullToClearPhoneAndBioWithoutChangingIdentityFields, patchesOnlySuppliedIdentityFieldsAndStoresReturnedProfile.
- Ruling: minimally update existing auth/profile/review test constructors to supply AuthSessionManager so the data:user tests compile. No unrelated production fixes; broader failures remain visible.

Execution: inline in the current Android Studio checkout on feat/my-orders-my-bids-api so IDE buffers remain authoritative. No commits, push, compatibility aliases, or fallback decoding.
