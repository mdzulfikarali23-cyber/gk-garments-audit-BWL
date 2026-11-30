# BWL-02 Online Database Setup

This repository is prepared for Supabase authentication, PostgreSQL and private image storage.

## 1. Create a Supabase project
1. Open https://supabase.com and sign in.
2. Create a project named `bwl-02-audit-report`.
3. Choose a strong database password and save it safely.
4. Wait until the project is ready.

## 2. Create the database
1. In Supabase, open **SQL Editor**.
2. Choose **New query**.
3. Copy all content from `supabase-setup.sql` into the editor.
4. Click **Run** and confirm it completes successfully.

## 3. Configure the app
1. Open **Project Settings → API**.
2. Copy the **Project URL** and the **anon/public key**.
3. Put those values into `supabase-config.js`.
4. Never use or share the `service_role` key.

## 4. Create the first Admin
1. In Supabase, open **Authentication → Users** and add the Admin email/password (or sign up through the app once the login screen is deployed).
2. In SQL Editor, run the final UPDATE statement at the bottom of `supabase-setup.sql`, replacing `YOUR_ADMIN_EMAIL` with the Admin email.
3. Add other users in Authentication → Users. New users receive the Auditor role automatically.

## Access rules
- Signed-in users can see all BWL-02 reports and their photos.
- Auditors can create reports and update their own reports.
- Admins can update and delete any report.
- Photos are stored in a private bucket and accessed only by signed-in users.

The app still needs its Supabase client integration and credentials before online login/sync can work. Do not publish the anon key with permissive database policies; the SQL above enables row-level security.
