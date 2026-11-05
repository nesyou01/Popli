# Cart screen

Approved in chat: implement the provided cart reference in Compose, opened from the home cart button. Show Nike Dunk Low (780 MAD), AirPods Max (5,490 MAD), and Apple Watch Series 9 (4,490 MAD) with network images. Include shipping notice, back navigation, favorites, removal, quantity controls, live total, and a fixed checkout footer. Checkout displays a demo message. Use existing theme and resource conventions. Keep dummy state local to the screen; no backend integration.

Approach: add a Circuit screen to ui:home, using existing DI and image loading. A separate feature module adds unnecessary setup; embedding in Home would retain the tab bars unlike the reference.
