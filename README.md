# 5758 Football Academy

Android offline starter app for 5758 Football Academy.

## Modules
- Player records (name, age group, position, jersey number, date of birth)
- Attendance (present, permission, sick, absent)
- Scouting scores (technical, tactical, physical, mental) and coach notes
- Local SQLite database; no internet required for daily app use

## Build
The GitHub Actions workflow at `.github/workflows/android.yml` builds a debug APK on pushes to `main` or by manual dispatch.

After a successful run, download the `5758-Football-Academy-APK` artifact from the workflow run page and extract `app-debug.apk`.

Package: `id.academy5758`
