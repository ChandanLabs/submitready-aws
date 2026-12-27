# SubmitReady architecture

## Current demo architecture

```mermaid
flowchart LR
  Visitor[Visitor] --> Landing[Static landing page]
  Landing --> Workspace[Interactive browser workspace]
  Workspace --> Validator[Browser deterministic validator]
  Validator --> Report[Eight-check report]
  Workspace --> IDB[(Browser IndexedDB)]
  Workspace -. no packet or file upload .-> API[Spring Boot API]
  API --> JavaValidator[Java deterministic validator]
  Render[Render] --> API
  Vercel[Vercel static hosting] --> Landing
```

- The public landing page and interactive workspace are static assets in `web/`; deploy that directory as the Vercel project root.
- The no-login demo validates in the browser. It does not call the Spring Boot API.
- IndexedDB stores the demo packet, report, and selected file blobs locally. The demo does not silently fall back to server storage.
- The demo is scoped to one browser profile/device. Reset clears the local workspace.
- Submission is a local simulation and never contacts an institution.
- The Java API remains stateless and is deployed independently on Render. It exposes `/api/validate`, synthetic sample routes, and `/api/health`.

## Validation rules

Both validators implement the same eight deterministic checks:

1. Required application fields.
2. Required supporting documents.
3. Applicant name versus identity evidence.
4. Date of birth versus identity evidence.
5. Annual income versus income-certificate evidence.
6. Domicile certificate expiry.
7. PDF/TXT file type and 5 MB size limit.
8. Synthetic demo domicile policy.

The domicile rule is illustrative only and must not be represented as an official eligibility decision. The browser implementation uses synthetic sample applicants.

## Account mode — future work

Account mode is not enabled. Do not connect a sign-in button to a fake session or store sensitive documents in Render's ephemeral filesystem. Before account mode is released, implement:

- Authentication and secure session/token handling.
- Authorization and ownership checks on every user-specific operation.
- PostgreSQL persistence with per-user isolation.
- Private object storage and short-lived signed download URLs.
- Server-side file type, size, and content validation.
- User-controlled deletion, account deletion, retention policy, and privacy documentation.
- Logging that excludes document contents and sensitive applicant fields.

The current API is not approved for real applicant data.
