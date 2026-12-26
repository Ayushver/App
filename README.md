# Sales CRM Android App

Native Android app source for the Sales CRM project.

## Build an APK

Every push to `main` that changes `android-app/**` triggers **Android APK build** in GitHub Actions.

1. Open the repository's **Actions** tab.
2. Open the latest **Android APK build** run.
3. Download the `sales-crm-debug-apk` artifact.
4. Extract the ZIP to get `app-debug.apk`.

## Current implementation

- Native Kotlin + Jetpack Compose Android app.
- Admin overview: team activity and sales summary; lead details are not shown in the admin overview.
- Sales workspace: assigned lead list, call/dial action, WhatsApp launch, call-result/category/follow-up selection UI.
- Demo role selection and sample records for UI testing.

## Important

This is the first native UI build. The screens currently use demo/sample data. Real sign-in, database persistence, server-side lead assignment, notifications, and live sync are not connected yet. Do not use the sample data as real customer records.
