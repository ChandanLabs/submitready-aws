# SubmitReady — PM-USP CSSS pilot

## Scope
The first pilot targets PM-USP Central Sector Scheme of Scholarship for College and University Students (CSSS), academic year 2026–27, on the National Scholarship Portal (NSP).

## Implemented backend slice
- GET /api/schemes/csss/rules returns a versioned rule-pack summary and official source links.
- POST /api/schemes/csss/assess evaluates fresh or renewal declarations and returns PASS/FAIL checks.
- POST /api/documents/extract accepts one PDF/TXT up to 5 MB, extracts text in memory, and returns it for user review. It does not store uploads.
- Scanned/image-only PDFs are flagged as requiring OCR. OCR is not implemented yet.

## Eligibility
Fresh checks: Class XII in the immediately preceding academic year; above 80th percentile in the relevant board/stream; first-year regular undergraduate course; family income up to INR 4.5 lakh; no other scholarship/fee reimbursement; not diploma; no drop year after Class XII.

Renewal checks: existing CSSS award; at least 50% previous-year marks; at least 75% attendance; no other scholarship.

Top-20-percentile status must be checked against the official board list. Marks alone are not enough. Institution recognition, course mapping, board allocation and final verification remain with the relevant authority.

## Official references
- Ministry of Education PM-USP CSSS FAQ (2025–26): https://www.education.gov.in/sites/upload_files/mhrd/files/upload_document/FAQs_PM_USP2526.pdf
- National Scholarship Portal: https://scholarships.gov.in/
- NSP announcements: https://scholarships.gov.in/ViewMoreAnnouncement

## Limitations and safeguards
- This is a pre-screen, not an official eligibility decision or guarantee of award.
- Do not upload real identity or financial documents until production security review, retention policy, access controls and consent flow are complete.
- Extraction currently supports text-based PDFs and TXT only. Scanned PDFs need OCR.
- There is no direct NSP API integration or automated submission. Portal completion remains user-controlled.
- OTP, CAPTCHA, identity checks and official portal controls must not be bypassed.
