# Gonsite v2 — Android WebView project

This is the first development build based on the uploaded `Gonsite.xlsx` workbook.

## Included in this first build
- 75 site records imported from `FLM REPORT`.
- Site search and editable site fields.
- Visit records with manually selected dates.
- Tickets shown on Home; tickets can be closed (hidden from active Home list) or deleted.
- Deficiency records per site: battery, AC, rectifier, DC fan, MCU.
- Technology selections per site.
- Two user-named PM groups and filtering.
- JSON backup and restore.
- Multi-sheet XLSX export.
- Android print dialog for PDF output.

## Build
GitHub Actions workflow: `.github/workflows/build-apk.yml`
It builds `app/build/outputs/apk/debug/app-debug.apk`.

## Important
This is an initial implementation and must be tested on the target Android phone before being treated as production-ready. App data is stored in WebView local storage on the device. Clearing app storage or uninstalling may erase it; export backups regularly.

## Source workbook note
The source sheet contains 75 non-empty site-code rows and 16 columns. Two values under the POWER-RECTIFIER request ID column appear numeric (KH2261: 59.41733; KH2426: 58.471668). They were preserved as supplied rather than silently corrected. Please confirm whether these are coordinates or misplaced values before finalizing the master data.
