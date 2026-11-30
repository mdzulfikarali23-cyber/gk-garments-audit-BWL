# BWL-02 Audit Report

Garments Quality & Audit Management app for BWL-02.

## Current app features
- Bilingual audit form (Bangla/English labels)
- Line 1: Machines 01–18; Line 2: 19–36; Line 3: 37–54
- Machine brand mapping, including Machine 53 = Yilmak
- Batch Card and Finding photo capture/upload
- Colourful summary dashboard, history, search, PDF/Print and share
- Supabase login, shared cloud reports, private photo storage and realtime report updates (requires project setup)

## Online setup required
Read [ONLINE-SETUP.md](ONLINE-SETUP.md), run [supabase-setup.sql](supabase-setup.sql) in the Supabase SQL Editor, then add your Supabase Project URL and anon/public key to [supabase-config.js](supabase-config.js).

**Do not use the Supabase service_role key in the app.** Row-level security is enabled by the setup SQL.

## Roles
- New accounts are Auditor by default.
- Promote the first administrator using the SQL statement at the end of supabase-setup.sql.
- Signed-in users can view all reports; auditors can create/update their own; admins can update/delete all reports.

## Build
GitHub Actions builds the Android debug APK. The app requires an internet connection for cloud login and shared data.
