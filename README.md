# SubmitReady

SubmitReady is a demo-first application packet readiness workspace. Visitors can try the interactive product without creating an account. The browser demo lets them edit a packet, attach sample PDF/TXT files, run eight deterministic checks, review a report, and simulate a submission.

## Product modes

### Interactive demo (available)

- The primary landing-page action opens the workspace without registration.
- Validation runs in the browser. The demo does not call the Spring Boot API.
- Packet details, reports, and selected file blobs are stored in browser IndexedDB. No packet or document is uploaded by the demo UI.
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

### Frontend on Vercel

Import this repository into Vercel and set the project Root Directory to `web`. Use the Other framework preset; the site is static HTML/CSS/JavaScript and requires no build command. The demo does not need an API URL.

### Backend on Render

The repository includes a Dockerfile and `render.yaml` for the stateless Spring Boot API. Create a Blueprint instance in Render and connect this repository. The free instance may spin down while idle.

The frontend and backend are deployable separately, but the account-backed product is not complete. Before enabling accounts, implement authentication, authorization and per-user data isolation, PostgreSQL persistence, private object storage with signed access, file validation, deletion/retention controls, and a privacy review.
