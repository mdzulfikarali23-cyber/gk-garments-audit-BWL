# BWL-02 Audit Report

Garments Quality & Audit Management progressive web app.

## Features
- Batch Card and Finding photo upload (camera/gallery)
- Audit details: date, shift, line, machine, batch, auditor, finding, responsible person and status
- Local browser storage using IndexedDB
- Audit history and search
- Print / Save as PDF
- Share report text using the device share sheet
- Installable PWA and offline app shell

## Run
Open the repository with GitHub Pages enabled, or serve the files from any static web host. On Android Chrome use **Add to Home screen**.

## Important storage note
This first version stores photos and reports in the browser on the device where they were entered. It does not yet synchronize across users/devices or create public share links. Export the JSON backup regularly. A secure shared online database and user login can be added as the next phase.
