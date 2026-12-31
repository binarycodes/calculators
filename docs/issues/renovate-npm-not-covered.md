# Renovate does not cover npm

## Summary

Renovate (`renovate.json`, run by `.github/workflows/renovate.yml`) updates the
GitHub Actions, the Maven dependencies and the Docker base images. It leaves the
`package.json` tree (React, lit, ol/proj4, the Vaadin web components) alone, so a
published CVE there would sit unnoticed until the next Vaadin upgrade.

## Where

- `renovate.json` — `enabledManagers` has no `npm`.
- `package.json` — the frontend tree pulled in by the Vaadin build.

## Why postponed

The Vaadin build writes `package.json` itself and keeps it in step with the
Vaadin version, so every entry already moves with the grouped Vaadin
Maven bump. An npm bump of a single `@vaadin/*` package would desynchronise the
frontend from the server and break the build.

The app's runtime attack surface is also unusually small — no authentication, no
database, no server-side user data, no REST endpoints, and the only untrusted
input is the `?s=` share token, which `ScenarioCodec` bounds and validates.

## When to revisit

Whenever either of these becomes true:

- The project adds npm packages of its own, outside what Vaadin generates.
- A CVE lands in the npm tree that a Vaadin upgrade doesn't resolve.
