# Backend setup (Supabase)

1. Create a free project at supabase.com (PostgreSQL, no card required on the free tier).
2. Open the SQL editor and run `schema.sql` once. It creates the tables, row level security
   policies, the profile trigger and the achievement seed.
3. Enable Email auth in Authentication → Providers.
4. Create your own user account from the app or the dashboard, then promote it to admin:

```sql
insert into public.admin_users (user_id)
select id from auth.users where email = 'your@email.com';
```

5. Copy the project URL and the `anon` public key into `local.properties`:

```
SUPABASE_URL=https://xxxxxxxx.supabase.co
SUPABASE_ANON_KEY=eyJhbGciOi...
```

Rebuild the app. The admin dashboard in `/admin` asks for the same two values once and stores
them in the browser.

## Security notes

- The `anon` key is public by design. It is only usable through row level security.
- Never ship the `service_role` key inside the app or the admin page.
- Admin rights come from a row in `admin_users`, checked by `is_admin()` inside the policies,
  so hiding a button in the UI is not what protects the data.
- Quranic verse text is never stored in the database. Content rows keep only surah/ayah
  coordinates, and the app resolves them from the verified text bundled in the APK.
