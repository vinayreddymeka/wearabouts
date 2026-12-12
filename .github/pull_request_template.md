## What this changes

<!-- One or two lines. Link the plan day, e.g. "Java Day 5: status rules and errors". -->

## How I tested it

- [ ] `./mvnw test` passes
- [ ] Tried it with `curl` (paste the interesting call below)

## Coding rules check ([PROJECT_LOG.md](../PROJECT_LOG.md#coding-rules))

- [ ] 3. One branch and one pull request for this day's work
- [ ] 4. The feature has tests
- [ ] 5. No keys or passwords in the code; `.env` is not committed
- [ ] 6. Controller = HTTP, service = rules, repository = data
- [ ] 7. The API sends and receives DTOs, never database entities
- [ ] 8. Constructor injection only
- [ ] 9. Input checked with `@Valid`; errors handled in one place with `ProblemDetail`
- [ ] 10. No empty `catch`
- [ ] 11. Clear names; one method does one thing
- [ ] 12. Comments explain *why*
- [ ] Formatting follows `.editorconfig` (4 spaces in Java)

Rules that don't apply yet: write "n/a" and why.

## PROJECT_LOG.md

- [ ] New decisions, issues, or patterns marked **Used** are logged
