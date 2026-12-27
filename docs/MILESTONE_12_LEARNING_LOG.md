# API JWT authentication

AI wrote the JWT implementation and this summary. Use it to prepare an explanation, then write your own explanation at the end after you have reviewed the code.

## What changed

- `JwtIdentity` is the small identity value extracted from a valid token.
- `JwtService` creates and checks signed tokens. It uses a random HMAC secret supplied through `CINEMA_JWT_SECRET`, and sets a 15-minute expiry.
- `AuthResource` keeps the existing session login behavior for browser compatibility and returns the API token in its JSON response.
- `SecurityFilter` accepts Bearer tokens on API calls. The browser routes continue to use session identity. Session-authenticated state-changing API requests still need the CSRF header.
- Logout invalidates a session and records a supplied JWT as revoked for this application process.
- `JwtServiceTest` checks identity claims, expiry, and revocation.

## Boundaries and limitations

JWT payloads are signed, not encrypted. Do not put passwords or secrets in claims. The token's role and user ID are trusted only after signature and expiry verification. `CINEMA_JWT_SECRET` must be protected and stay stable across server restarts if currently issued tokens should remain valid. Revocation is in memory, so it is lost on restart and is not shared by multiple server instances. Use persistent shared revocation storage before scaling out.

The user reports that admin seat booking works. A walk-in reservation is owned by the admin account, and staff gives the confirmation code shown on the confirmation page to the walk-in customer. Confirm the registered-customer and walk-in paths separately during the remaining manual walkthrough.

## What I can explain

## What I did and can explain

- I verified that admin booking works. I still need to check the registered-customer and walk-in choices separately.
- I understand public registration creates CUSTOMER accounts only. I add another admin by registering an account and promoting its role in Supabase SQL Editor.
- I understand the API JWT is for REST calls, while browser pages keep using the session cookie.
