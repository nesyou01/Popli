# Edit profile repository wiring

Approved in chat: load the authenticated profile, save each edited field immediately, upload the avatar through the existing rememberImagePicker, and show loading/error states. Keep the current layout and validation rules. Password verification belongs to the server; never load or return a password in navigation results.

Use the existing EditProfileRepository and session persistence. Immediate field saves match the existing field editor Save button; a whole-profile draft would require a second Save action and delayed password handling. Refresh edit-profile data after successful changes and refresh the profile overview after returning from edits. Preserve the other optional field when clearing phone or biography. Guard duplicate submissions and preserve drafts on failure.

Latest approved behavior: edit profile reads only the stored authenticated user through rememberScreenData. Reload storage after successful field or avatar updates, which already persist their returned user. Opening the screen, recomposition and reading the companion optional field must not fetch profile information from the backend. Missing or unreadable stored users show a retryable error.

Avatar update clarification: after successful upload, fetch the backend profile to update the stored user, then reload storage for the screen. Keep the upload and backend refresh inside currentLoadingManager.withLoading. If the backend refresh fails, reload the already-persisted upload response and report the refresh error. Opening the screen continues to read storage only.

Stored-user Flow follow-up: observeStoredUser(): Flow<User?> is declared in the domain repository and implemented by mapping DataStore session emissions. Edit profile collects the Flow with collectAsState, with loading/error handling and retry. Successful writes update the UI through storage emissions; manual storage refresh calls are removed. The backend profile fetch after avatar upload remains, and its saved result is observed automatically.
