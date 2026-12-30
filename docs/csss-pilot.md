# SubmitReady — PM-USP CSSS pilot

## Scope
The first pilot targets PM-USP Central Sector Scheme of Scholarship for College and University Students (CSSS), academic year 2026–27, on the National Scholarship Portal (NSP).

## Implemented backend slice
- `GET /api/schemes/csss/rules` returns a versioned rule-pack summary and official source links.
- `POST /api/schemes/csss/assess` evaluates fresh or renewal declarations and returns per-rule statuses.
- `POST /api/documents/extract` accepts one PDF/TXT up to 5 MB, extracts text in memory, and returns it for user review. It does not store uploads.
- Scanned/image-only PDFs are flagged as requiring OCR. OCR is not implemented yet.

## Assessment result semantics
Each rule returns one of three statuses:
- `PASS`: the supplied declaration satisfies the deterministic rule.
- `FAIL`: the supplied declaration contradicts a deterministic rule.
- `REVIEW`: a required declaration is missing, has the wrong JSON type, or is outside the accepted numeric range.

The overall status is:
- `NOT_ELIGIBLE_ON_DECLARED_FACTS` when at least one rule fails.
- `NEEDS_MORE_INFORMATION` when no rule fails but at least one requires review.
- `PRELIMINARILY_READY_FOR_OFFICIAL_VERIFICATION` only when every deterministic check passes.

The response includes `passedCount`, `failedCount`, `reviewCount`, and `totalChecks`. A REVIEW is not a rejection. A preliminary-ready result is not an official eligibility decision.

## Eligibility
Fresh checks: Class XII in the immediately preceding academic year; above the 80th percentile in the relevant board/stream; first-year regular undergraduate course; family income up to INR 4.5 lakh; no other scholarship/fee reimbursement; not diploma; no drop year after Class XII.

Renewal checks: existing CSSS award; at least 50% previous-year marks; at least 75% attendance; no other scholarship.

Top-20-percentile status must be checked against the official board list. Marks alone are not enough. Institution recognition, course mapping, board allocation and final verification remain with the relevant authority.

## Verification
Run the backend test suite and package build with:

```bash
mvn --batch-mode verify
```

GitHub Actions runs the same Maven verification on pushes to `main` and `feature/**`, and on pull requests targeting `main`, using Java 21.

## Official references
- Ministry of Education PM-USP CSSS FAQ (2025–26): https://www.education.gov.in/sites/upload_files/mhrd/files/upload_document/FAQs_PM_USP2526.pdf
- National Scholarship Portal: https://scholarships.gov.in/
- NSP announcements: https://scholarships.gov.in/ViewMoreAnnouncement

## Limitations and safeguards
- This is a pre-screen, not an official eligibility decision or guarantee of award.
- Rules must be reconfirmed against the live scheme notice before being used for an actual application.
- Do not upload real identity or financial documents until production security review, retention policy, access controls and consent flow are complete.
- Extraction currently supports text-based PDFs and TXT only. Scanned PDFs need OCR.
- There is no direct NSP API integration or automated submission. Portal completion remains user-controlled.
- OTP, CAPTCHA, identity checks and official portal controls must not be bypassed.
