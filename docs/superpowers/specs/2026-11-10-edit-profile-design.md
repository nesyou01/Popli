# Edit profile repository wiring

Approved in chat: load the authenticated profile, save each edited field immediately, upload the avatar through the existing rememberImagePicker, and show loading/error states. Keep the current layout and validation rules. Password verification belongs to the server; never load or return a password in navigation results.

Use the existing EditProfileRepository and session persistence. Immediate field saves match the existing field editor Save button; a whole-profile draft would require a second Save action and delayed password handling. Refresh edit-profile data after successful changes and refresh the profile overview after returning from edits. Preserve the other optional field when clearing phone or biography. Guard duplicate submissions and preserve drafts on failure.
