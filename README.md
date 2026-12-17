<div align="center">
  <img width="120" src="frontend/public/favicon.svg" alt="Folio logo">
  <br><br>
  <h1>Folio</h1>
  <p><strong>A simple file management system for text notes: create, search, edit and delete, from a Vue front end down to PostgreSQL.</strong></p>
  <p>
    <a href="https://13.210.172.82"><strong>Live App</strong></a>
    &nbsp;|&nbsp;
    <a href="#run-it-docker"><strong>Run Locally</strong></a>
    &nbsp;|&nbsp;
    <a href="#how-its-built"><strong>Architecture</strong></a>
    &nbsp;|&nbsp;
    <a href="deploy/README.md"><strong>Deploy Guide</strong></a>
    &nbsp;|&nbsp;
    <a href="#development-process"><strong>Development Process</strong></a>
  </p>
  <p>
    <a href="https://vuejs.org/"><img alt="Vue 3.5" src="https://img.shields.io/badge/Vue_3.5-35495E?style=for-the-badge&logo=vuedotjs&logoColor=4FC08D"></a>
    <a href="https://vite.dev/"><img alt="Vite 8" src="https://img.shields.io/badge/Vite_8-646CFF?style=for-the-badge&logo=vite&logoColor=white"></a>
    <a href="https://tailwindcss.com/"><img alt="Tailwind CSS 4" src="https://img.shields.io/badge/Tailwind_CSS_4-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white"></a>
    <a href="https://spring.io/projects/spring-boot"><img alt="Spring Boot 4.2" src="https://img.shields.io/badge/Spring_Boot_4.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white"></a>
    <a href="https://openjdk.org/"><img alt="Java 25" src="https://img.shields.io/badge/Java_25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white"></a>
    <a href="https://www.postgresql.org/"><img alt="PostgreSQL 18" src="https://img.shields.io/badge/PostgreSQL_18-4169E1?style=for-the-badge&logo=postgresql&logoColor=white"></a>
    <a href="https://docs.docker.com/compose/"><img alt="Docker Compose" src="https://img.shields.io/badge/Docker_Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white"></a>
    <a href="https://caddyserver.com/"><img alt="Caddy HTTPS" src="https://img.shields.io/badge/Caddy_HTTPS-1F88C0?style=for-the-badge&logo=caddy&logoColor=white"></a>
    <a href="https://aws.amazon.com/ec2/"><img alt="AWS EC2" src="https://img.shields.io/badge/AWS_EC2_Sydney-232F3E?style=for-the-badge"></a>
  </p>
</div>

![Folio: the notes grid, with the sidebar on the left](.github/screenshot.png)

## Features

- Create a note with a title and content; edit it; delete it after a confirmation prompt.
- All notes in a card grid, most recently edited first, with "Edited 5 min ago" times.
- Instant search across titles and content (`Ctrl K` / `⌘ K` jumps to it).
- Works on phones (full-screen editor, 44 px touch targets) and PCs (side-sheet editor).
- Clear states for loading, empty, "no matches" and "can't reach the server", with Retry.
- Keyboard and screen-reader friendly: visible focus, skip link, labelled icon buttons, native dialogs.

## Run it (Docker)

Needs Docker Desktop (or Docker Engine with the compose plugin).

```bash
cp .env.example .env        # then choose your own POSTGRES_PASSWORD
docker compose up -d --build
```

Open <http://localhost>. Notes are kept in a Docker volume, so they survive `docker compose down` and `up`.

## Develop

| | Command | Notes |
|---|---|---|
| API | `cd backend && ./mvnw spring-boot:test-run` | Java 25. Starts on :8080 with a throwaway Postgres in Docker (Testcontainers), so no database to install. |
| Web | `cd frontend && npm install && npm run dev` | Node 22.18+ or 24.12+. Opens on :5173 and proxies `/api` to :8080. |
| API tests | `cd backend && ./mvnw test` | 8 tests over HTTP against a real Postgres 18 |
| Web tests | `cd frontend && npm run test:unit -- --run` | 15 tests: search, "time ago", and how the page handles a deleted note or an unreachable server |

## How it's built

```
Browser ──HTTPS :443──▶ caddy ──▶ web (nginx)
                                    ├─ /        → the built Vue app
                                    └─ /api/*   → backend:8080 (Spring Boot) ──JDBC──▶ db:5432 (Postgres, volume)
```

Four containers on one Docker network. Only `caddy` publishes ports (443, and 80 to redirect to HTTPS);
the API and database can't be reached from outside. The page and the API share one origin, so there is
no CORS configuration anywhere.

| Layer | Choice | Why |
|---|---|---|
| Front end | Vue 3.5 (`<script setup>`, plain JavaScript), Vite 8, Tailwind CSS 4 | One page, so no router and no store: one `useNotes()` composable holds the state. Native `fetch`, no HTTP library. |
| Back end | Spring Boot 4.2, Java 25, Spring Data JPA, Bean Validation | Controller → repository. No service layer yet: there are no business rules to put in one. |
| Database | PostgreSQL 18, schema by Flyway | The schema is versioned SQL (`V1__create_notes.sql`); Hibernate only checks the entities match it. |
| Errors | RFC 9457 Problem Details | Spring's built-in handler turns validation failures (400) and unknown ids (404) into `application/problem+json`. |
| HTTPS | Caddy with a Let's Encrypt certificate for the server's IP address | Chrome warns before opening plain-HTTP sites by default since October 2026. Let's Encrypt issues IP certificates (valid ~6 days); Caddy renews them, so no domain is needed. Locally Caddy serves plain HTTP. |
| Hosting | One EC2 `t4g.small` running the same compose file | The exact stack tested locally, ~US$22/month in Sydney. See [deploy/README.md](deploy/README.md). |

### API

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| `GET` | `/api/notes` | | `200` notes, newest edit first | |
| `GET` | `/api/notes/{id}` | | `200` note | `404` |
| `POST` | `/api/notes` | `{ "title", "content" }` | `201` note + `Location` | `400` |
| `PUT` | `/api/notes/{id}` | `{ "title", "content" }` | `200` note | `400`, `404` |
| `DELETE` | `/api/notes/{id}` | | `204` | `404` |

A note is `{ id, title, content, createdAt, updatedAt }`. The title is required, at most 120 characters;
the content may be empty, at most 20,000 characters. The UI enforces the same limits.

### Where things are

```
backend/   Spring Boot API: src/main/java/com/folio/note (5 small files), db/migration, one API test
frontend/  Vue app: App.vue (the page), useNotes.js + api.js (data), components/, nginx.conf
caddy/     Caddyfile: HTTPS in front of nginx
deploy/    EC2 user data and the console checklist
docker-compose.yml, .env.example
```

## Development Process

I built this with an AI pair programmer (Claude Code). The split: **I decide what to build and why,
and I review. The AI researches, proposes options with their trade-offs, writes tests before code, and
checks its own work in a real browser.** Three examples (my prompts lightly edited for typos):

### 1. Researching current practice before writing code

- **My prompt:** "Use Crawl4AI and Exa, and a scan of what developers said in the last 30 days, to find
  the latest best practices for Spring Boot, Vue, Postgres, Docker and AWS before we build."
- **AI output:** a report with a source link for every claim: versions to pin (Spring Boot 4.2, Java 25,
  Vue 3.5, Postgres 18), Boot 4 traps (renamed starters, and Flyway silently not running without its
  new starter), and a cost table for five ways to host a compose app on AWS.
- **How we used and checked it:** we generated the back end at start.spring.io instead of hand-writing
  the `pom.xml`, which avoided the Flyway trap. The report said Postgres 18 images store data in a new
  folder; a `docker compose down` / `up` test proved notes survive with that volume path. It also
  suggested a custom `@RestControllerAdvice` for errors. We **didn't** add it, because the API tests
  showed Spring's built-in handler already returns proper Problem Details for 400 and 404.
- **Why:** library versions move fast and AI models learn from older code. Grounding the build in
  current docs avoided bugs that compile and start cleanly but don't work.

### 2. A second AI reviewing the design, with no context

- **My prompt:** "Reuse our [CRM's] UI and plug it into our file management system." (client name removed)
- **AI output:** it found two candidate projects on my disk and asked which I meant, instead of guessing.
  Both were React, so "reuse" meant porting the design system to Vue. It wrote a one-page design, then
  handed it to a **separate** AI agent, told only "you must build from this; list what you'd have to guess".
- **What changed:** that reviewer read the CRM's design notes and asked whether a public repo could
  carry **the client's logo**. Nobody had flagged that. I chose to give the app its own name (Folio)
  and mark, and keep only the design system (colour tokens, layout, components).
- **Why:** a reviewer with no context reads what's written, not what we meant. That's the point of a
  review.

### 3. Verifying, not trusting: tests and browser checks

- **What I asked for:** "basic readable and explainable code using best practices". The AI's build plan,
  which I approved, made that concrete: write each test first and watch it fail, then check every flow
  in a real browser at phone and desktop sizes.
- **AI output:** the API test was written and run **before** the API existed. One test passed anyway,
  because a missing route is also a 404. The AI flagged that a test which passes before the feature
  exists proves nothing, and tightened it to check our own error message.
- **What the browser checks caught:** a missing focus ring on search; a "Something went wrong (502)"
  message when the API was down (now "Can't reach the server", and the typed text stays); and keyboard
  focus jumping to the top of the page after a delete. It also proved an nginx setting by forcing the
  backend container onto a new IP, after noticing its first test hadn't actually changed the IP.
- **After deploying:** the HTTPS certificate was issued on the first try, but a real request still
  failed. Browsers send no server name (SNI) when the address is an IP, and inside Docker the proxy only
  sees its private IP, so it couldn't tell which certificate to use. A check that forced a server name
  had hidden the problem. We reproduced it locally, fixed it with one Caddy setting (`default_sni`), and
  verified it in a real browser.
- **Why:** "it compiles" and "the test is green" aren't the same as "it works". I reviewed the back end
  and the front end at two checkpoints before deploying.

## Roadmap

- **Note groups:** sort notes into groups you create, rename and delete.
  - *On PC* the sidebar's Library becomes the list of groups, each with its own count, with "All notes"
    kept on top.
  - *On phones*, where there's no sidebar, a drop-down above the list switches groups.
  - *Behind it:* a `note_groups` table and a `group_id` column on `notes` (a new Flyway migration),
    `/api/groups` endpoints, and `GET /api/notes?group=<id>`. Deleting a group keeps its notes; they move
    back to "All notes" (`ON DELETE SET NULL`).
- **Accounts:** sign-in and per-user notes (Spring Security). Every query would filter by the owner.
- **Concurrent edits:** a `@Version` column, so a second save of a stale note fails instead of
  overwriting (today the last save wins).
- **Scale:** pagination and an `updated_at` index past a few thousand notes; Postgres full-text search
  instead of searching in the browser.
- **Production hosting:** a domain name (so the certificate isn't tied to one IP address), the
  database on RDS for managed backups, and GitHub Actions building images into ECR instead of building
  on the server.

## Credits

The design system (colour tokens, layout and component styles) is adapted from a CRM I built for a client.
Icons: [Lucide](https://lucide.dev). Font: [Geist](https://vercel.com/font).
