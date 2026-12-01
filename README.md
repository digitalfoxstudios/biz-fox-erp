# Biz FOX ERP

Biz FOX ERP is a **single-company business and office management system** with a native Android application and a responsive web portal. Administrators, staff and customers use one sign-in entry point and receive role-specific workspaces.

## Product

- **Admin / Manager:** customer and employee directory, task assignment, complaints, attendance, quotations, invoices, payment recording, reports, documents and company chat.
- **Staff:** assigned work, complaint assignments, attendance, work reports, evidence attachments, manager feedback and authorized documents/chat.
- **Customer:** own complaints, quotations, invoices, payment status, profile information and company communication.

## Android

- Native Kotlin and Jetpack Compose application (not a WebView/PWA wrapper).
- One unified Android app with role-based navigation.
- Release APKs are signed using the preserved private release keystore.
- Current source release target: **v2.0.3** (versionCode 27). The build must pass before this version is considered published.
- Approved launcher artwork is maintained at `assets/biz-fox-erp-logo.png`.

## Core workflows

- Staff accounts are created and managed by authorized company administrators.
- Tasks and complaints are assigned to active staff accounts.
- Staff submit work reports; managers review, approve or request revisions.
- Invoice payments are recorded against outstanding balances.
- Office documents and chat attachments use private Supabase Storage buckets and signed download URLs.
- Customer and staff access is constrained by role and database Row Level Security policies.

## Architecture

- Android: Kotlin, Jetpack Compose, Material 3.
- Backend: Supabase PostgreSQL, Auth, Storage and Realtime.
- Source control and release automation: GitHub Actions.
- Supabase project: Mumbai region; the organization/workspace identifier is retained as an internal security boundary. The product is configured for one company, not customer-facing multi-tenancy.

## Design and record management

The Android interface uses a branded navy, orange, teal and blue palette with warm neutral surfaces, colored module accents, clear status treatments and role-aware record actions. Records expose details and only the controls permitted to the signed-in role. Customer profile editing is available to administrators; other modules retain their dedicated workflow actions while their edit permissions and forms are expanded.

## Security and data safeguards

- Never place Supabase service-role or secret keys in Android or browser clients.
- Keep Row Level Security enabled on exposed tables and private storage buckets.
- Staff can access only assigned work and their own reports, subject to database policies.
- Customers can access only their own portal records.
- Preserve existing user accounts, business records, storage objects and audit history during upgrades.
- Database changes must be additive and reviewed against the live schema.

## Build and release

The Android release workflow verifies signing configuration, builds the release APK, verifies its signature and publishes the artifact. A successful GitHub Actions build is not a substitute for installation, upgrade and role-based device testing.

Repository: https://github.com/digitalfoxstudios/biz-fox-erp

Web portal: https://digitalfoxstudios.github.io/biz-fox-erp/
