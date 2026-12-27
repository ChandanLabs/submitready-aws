# SubmitReady

SubmitReady is a demo-first application packet readiness workspace. Visitors can try the interactive product without creating an account. The browser demo lets them edit a packet, attach sample PDF/TXT files, run eight deterministic checks, review a report, and simulate a submission.

## Product modes

### Interactive demo (available)

- The primary landing-page action opens the workspace without registration.
- Your edited packet is validated in the browser and stays in IndexedDB. The frontend separately checks backend health and can validate the built-in synthetic sample through the Spring Boot API.
- Packet details, reports, and selected file blobs are stored in browser IndexedDB. The backend integration sends only the built-in synthetic sample when you explicitly select **Verify backend with synthetic sample**; it never sends your edited packet or uploaded files.
- Demo data is scoped to the current browser profile and device. It does not sync across devices.
- **Reset demo data** clears the local workspace.
- Submission is a local simulation. It does not contact a scholarship provider or submit an application.

The demo uses synthetic sample applicants and a synthetic Andhra Pradesh domicile rule. These are not official scholarship requirements. Do not use real identity, financial, or other sensitive documents in this prototype.

### Account workspace (not enabled yet)

Sign-in is intentionally presented as unavailable until authentication, server-side ownership checks, durable database persistence, and private object storage are implemented. The current Spring Boot API is stateless and is not an account or document-storage service. Do not treat it as ready for real applicant data.

## Technology

- Java 21 and Spring Boot 3.5
- Maven
- Browser-native HTML, CSS, and JavaScript for the no-login demo
- IndexedDB for local packet and document storage
- Render Blueprint and Dockerfile for the existing Spring Boot API

## Run locally

Requirements: JDK 21 or newer and Maven 3.9 or newer.

```bash
mvn test
mvn spring-boot:run
```

Open http://localhost:8080. Set `PORT` to override the local port.

## API

- `POST /api/validate` accepts a JSON packet and returns the eight-check report.
- `GET /api/demo/broken` and `GET /api/demo/fixed` return synthetic sample packets.
- `GET /api/health` is the deployment health check.

These API routes remain for backend validation and integration testing. The public browser demo does not call them.

## Deployment

- **Frontend URL:** https://chandanlabs.github.io/submitready-aws/ (GitHub Pages target; becomes publicly available after Pages is enabled in repository settings and the Actions workflow succeeds).
- **Backend:** https://submitready-8i34.onrender.com (Render Spring Boot API).
- **Health endpoint:** https://submitready-8i34.onrender.com/api/health.
- GitHub Actions deploys `web/` on pushes to `main` that change frontend files. Enable GitHub Pages once in repository Settings → Pages → Build and deployment → Source → **GitHub Actions**, then run the workflow.
- The Render API allows browser requests from the GitHub Pages origin. The free instance may spin down while idle.

The frontend and backend are connected for backend health checks and explicit validation of the synthetic fixed sample. User-entered packet data remains local. The account-backed product is not complete. Before enabling accounts, implement authentication, authorization and per-user data isolation, PostgreSQL persistence, private object storage with signed access, file validation, deletion/retention controls, and a privacy review.
