# Final Handoff

Date: 2026-08-30

## Status
- Core business modules are complete: users/roles/permissions, students, periods, attendance, nowcoder, codeforces, sync, scoring, reports, imports.
- Vue frontend is complete and buildable.
- Deployment files, env example, Dockerfiles, compose file, scripts, and smoke tests are in place.

## Validation
- `.\mvnw.cmd test -q` passed.
- `npm run build` passed.
- `docker compose config` was not run because Docker is not installed in this environment.

## Key Files
- `README.md`
- `.env.example`
- `docker-compose.yml`
- `acm-grade-web/src/main/resources/application.yml`
- `acm-grade-web/src/test/java/com/acmgrade/web/FinalSmokeIntegrationTests.java`

## Default Accounts
- `admin / Admin@12345`
- `coach / Coach@12345`
- `student / Student@12345`

## Permissions
- `SUPER_ADMIN`: full management
- `COACH`: students, attendance, sync, imports, reports, score preview
- `STUDENT`: own scores and reports

## Sync Notes
- Platform sync goes through adapter layer.
- Manual overrides are protected from silent overwrite.
- Current known limitation: third-party field shape changes still require adapter updates.

## Import Notes
- Supported types: students, attendance, nowcoder, codeforces.
- Import flow: preview first, then confirm.
- Templates are downloadable from the API.

## Next Steps
- Keep adapter parsing aligned with upstream platform changes.
- Preserve smoke tests with any future API changes.
