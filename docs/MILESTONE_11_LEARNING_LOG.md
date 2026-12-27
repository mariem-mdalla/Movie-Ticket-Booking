# Milestone 11: Supabase production database

AI wrote the production configuration and documentation. The user reports personally setting database and JWT environment variables, registering the PostgreSQL driver and Supabase datasource in WildFly, deploying the production WAR to WildFly outside the IDE, and signing in with an administrator account the user created by inserting its BCrypt hash in Supabase. The user reports that demo accounts are not created in production.

The user also confirmed that RLS is enabled and the unique constraint on `reservation_seats(showtime_id, seat_id)` exists in Supabase. The user reports checking the deployed session cookie and seeing `HttpOnly`.

The user reports these deployed API outcomes: movies `200`; booking without a token `401`; admin booking `403`; empty seat list `400`; booking `201`; repeat booking for the same seat `409`; owner and admin reservation lookup `200`; another-customer reservation lookup `404`; unknown code `404`; wrong login `401`; logout `204`; and reuse of the same token after logout `401`.

The user explicitly says these items are not verified: Secure cookie behavior because the app is on local HTTP; an executed backup and restore; the browser walkthrough; and a clean-checkout build. The backup and restore section in `docs/SUPABASE_SETUP.md` contains steps only and has not been run.

## What I can explain

