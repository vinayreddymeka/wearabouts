# Wearabouts: project log

Why the app is built the way it is, the rules I follow, and the problems I solved.
**Wearabouts** = *whereabouts* + *wear*: where to go, and what to wear there.

**Jump to:** [How to use](#how-to-use-this-file) · [The app](#the-app) · [Coding rules](#coding-rules) · [Design decisions](#design-decisions) · [Database principles](#database-principles) · [Design patterns](#design-patterns) · [Issues](#issues-i-faced) · [Open questions](#open-questions)

## How to use this file

Spend 5 minutes on it at the end of a build day, before the last commit.

| What happened today | Where it goes |
|---|---|
| I chose one option over another | Design decisions |
| I got stuck for 30+ minutes, or fixed a bug that surprised me | Issues |
| I used a pattern or database principle for the first time | Change its status to **Used** and link the code |

- **Only write what really happened.** Numbers must be measured.
- Never delete an old decision. Mark it "Replaced by D…", so the history stays.
- This repo will be public: no passwords, keys or private details.

## The app

A guide to places I've really visited: cafés, restaurants, photo spots, parks and city attractions. I log each visit with ratings, photos and notes, and see the places on a map or a list. An AI assistant suggests what to wear there, for the weather and the vibe.

**The whole product is one loop:** pick a place → get an outfit → go and log the visit with photos → look back at it on a map or list.

| Part | Built with |
|---|---|
| Backend | Java, Spring Boot, Postgres |
| Screens | Angular |
| AI assistant | Python |

**First version:** add a place, log a visit with ratings and photos, see it on a map or list. Anyone can view; only I can add.

**Status:** chosen on 9 Dec 2026. The first code is on Fri 11 Dec.

**Goal:** the whole loop works by Sat 23 Jan, with a live link in week 10. Nothing outside the loop is built or shown until I have an offer.

**Learning comes first:** if time is short, simplify a feature, never skip a topic.

**Later list (after an offer):** open sign-up, comments, group trips, approving other people's posts, AI that plans whole trips, ads, phone app, outfits from clothes I own, shopping links for each item, outfit pictures. Separate app idea: a shopping helper that compares options and prices and tells me what to buy.

## Coding rules

**How I work**
1. Claude writes Java code where I ask it to (changed 11 Dec 2026, D17); I read and run it, then practise it by hand from my notes and rebuild key parts in reviews. Claude builds most of the Angular screens as small pull requests: I read, run and explain each one, and type one key part.
2. Stuck for 30 minutes: read the whole error, print the real values, then ask for a hint, not the code.
3. One feature branch and one pull request per feature, named for what it adds, e.g. `feature/place-status-and-errors`. No days or dates in branch names.
4. Finish one feature, with its tests, before starting the next.
5. Keys live in `.env`, and `.env` is never committed.

**Java** *(suggested; edit to taste)*

6. Each layer has one job: the controller handles HTTP, the service holds the rules, the repository talks to the database.
7. The API sends and receives DTOs (simple records), never database entities.
8. Constructor injection only, so a class can't exist without what it needs.
9. Check input at the edge with `@Valid`. Handle errors in one place, with `ProblemDetail`.
10. Never swallow an exception with an empty `catch`.
11. Names say what things are (`averageRating`, not `avg2`). One method does one thing.
12. Comments explain *why*. The code already shows *what*.

**Angular** *(suggested)*

13. Components show things. Services call the API.
14. No `any` type. Every API response has an interface.
15. Every screen handles loading, empty and error.

## Design decisions

**Status:** *Decided* = agreed. *Proposed* = suggested, not confirmed yet. *Later* = after an offer. *Replaced* = changed later.

| # | Decision | Why | What we didn't pick | Status |
|---|---|---|---|---|
| D1 | Website first, phone app later | One codebase to finish, and it uses the Angular track | Phone app first | Decided |
| D2 | Cover all kinds of places, not only cafés | I visit parks and photo spots too | Food places only | Decided |
| D3 | Start with one user (me), open to others later | Security has to be ready first | Open sign-up from day one | Decided |
| D4 | One `Place` with a category, not a separate type for each kind | A new kind of place needs no new tables or screens | Separate café, park and spot tables | Proposed |
| D5 | Photos go in file storage (AWS S3). The database keeps only the link | Photos would make the database big, slow and costly to back up | Photos inside Postgres | Proposed |
| D6 | Outside data only from OpenStreetMap and the National Park Service | Copying from Instagram or storing Google reviews breaks their rules | Copying Google or Instagram data | Proposed |
| D7 | New places from other users need admin approval | Keeps spam and bad photos off the site | Everything goes live at once | Later |
| D8 | Group trips with limited spots | Useful, but too much to build before February | Building it now | Later |
| D9 | Build this app in place of the order service and support bot, small version first | I care about it and will use it; the skills learned stay the same | OrderHub and ShopAssist | Decided |
| D10 | Claude builds most of the front end | My time goes to Java, AI and interviews | Writing every screen by hand | Decided |
| D11 | The outfit advisor is part of the first version, as text with links | It gives the app its own hook, and uses RAG, live data and an agent together | Plain Q&A over my reviews | Decided |
| D12 | Style ideas come from my own notes on blogs, with links to the originals | Copying blog text or photos breaks copyright and site rules | Copying blogs in bulk | Replaced by D14 |
| D13 | The AI joins the app in week 8, and a small live copy goes online in week 10 | The app should feel whole | Connecting in week 12, video only | Decided |
| D14 | Claude gathers the style guides from the web as short summaries with links; they stay out of the public repo | Saves me time, and I'm the only user for now | Writing them all myself (D12) | Decided |
| D15 | The app is called **Wearabouts** (chosen 11 Dec 2026) | It names both halves, the places and the outfits. Everyone knows "whereabouts", so people get it the first time. No app with this name was found | Wearabouts (too plain), Wanderdrobe ("wardrobe" suggests my own clothes, which the app doesn't use), Flâneur and Paseo (other apps already use them) | Decided |
| D16 | `Place` is a record | It's immutable, so it's safe when many request threads share it; a status change makes a new `Place` | A class with a `setStatus` setter | Decided |
| D17 | Claude writes Java code where I ask; I practise it by hand from my notes | Gets the app working on time while I still learn the code | Writing every Java file myself first | Decided |
| D18 | Package by feature: one package per feature (`place/`, later `visit/`), plus `common/` for shared code like the error handler | Everything about a feature is in one place, and classes can stay package-private. The Spring Boot docs show this layout ([structuring your code](https://docs.spring.io/spring-boot/reference/using/structuring-your-code.html)) | Package by layer (`controller/`, `service/`, `repository/`, `dto/`) | Decided |
| D19 | Code style is set in `.editorconfig` (4 spaces in Java), and every pull request ticks the coding rules in `.github/pull_request_template.md` | The rules get checked on every change, not just written down | No checks; a formatter in the build (Spotless) for now | Decided |
| D20 | `main` is protected: pull request required (0 approvals, since I work alone), no force pushes, no deletion, and admins follow the same rules | Stops accidental pushes and history rewrites; every change goes through a pull request | Pushing straight to `main`. Undo on `main` with `git revert` in a pull request | Decided |
| D21 | Error codes: bad input → 400 (with the wrong fields listed), unknown id → 404, a status move that isn't allowed → 409. All errors are `ProblemDetail` bodies from one `ApiExceptionHandler` | 400 is Spring's default for failed `@Valid`; 409 says "your request is fine, but the place's current state doesn't allow it" | 422 for invalid values | Decided |
| D22 | The allowed status moves live in `PlaceStatus.canMoveTo` (a `switch` with no `default`); `PlaceService` enforces them | Adding a status forces a compile error until its moves are decided; the controller doesn't know rules exist | `if` checks in the controller or service | Decided |

For a bigger decision, add a full entry under the table:

```
### D<next number>: <the decision, in one line> (YYYY-MM-DD)
- Problem:
- Options I looked at:
- What I chose and why:
- The downside I accept:
- How I tested it (numbers before → after):
- Link (pull request):
```

## Database principles

All **Planned** until the code exists.

| Principle | In plain words | Where in this app | Status |
|---|---|---|---|
| Normalization | Store each fact once | A place's address is in `place`, not copied into every visit | Planned, week 3 |
| Primary and foreign keys | Every row has an id, and links must point to a real row | A visit can't exist without its place | Planned, week 3 |
| Constraints | The database also refuses bad data | Rating must be 1 to 5; email must be unique | Planned, week 3 |
| Many-to-many join table | A middle table links two things that each have many of the other | Places and vibe tags ("quiet", "good light") | Planned, week 3 |
| Transaction | All the steps succeed, or none do | Save a visit and its ratings together | Planned, week 3 |
| Avoiding N+1 | Don't run one extra query per row | Load places with their tags in one query | Planned, week 3 |
| Index | Lets the database find rows without reading them all | Places by city and category | Planned, week 3 |
| Paging | Return 20 rows, not 5,000 | The place list | Planned, week 3 |
| Versioned schema changes | Every table change is a Liquibase file; a merged file is never edited | All tables | Planned, week 3 |
| Optimistic locking | If two people change the same row, the second one is told to retry | Two visits saved at the same moment can't lose one rating in the place's average | Planned, week 3 |

## Design patterns

Use a pattern only when it solves a real problem here. All **Planned** until then.

| Pattern | The problem it solves | Where in this app | Status |
|---|---|---|---|
| Layered architecture | Mixed-up code is hard to change and test | `PlaceController` → `PlaceService` → `PlaceRepository` | **Used**, 11 Dec |
| Dependency injection | Classes that build their own helpers can't be tested alone | Constructor injection in `PlaceService` and `PlaceController` | **Used**, 11 Dec |
| Repository | Keeps database code out of the business rules | `PlaceRepository` (a `ConcurrentHashMap` until Postgres in week 3) | **Used**, 11 Dec |
| DTO | Internal fields shouldn't leak through the API | `CreatePlaceRequest` (clients can't send an id or status); `PlaceResponse`, `CreateVisitRequest` later | **Used** for requests, 11 Dec |
| Interceptor | Don't repeat login-token code in every call | Angular HTTP calls | Planned, week 6 |
| Cache-aside | The same slow read happens again and again | Place lookups in Redis | Planned, week 8 |
| Circuit breaker | A broken outside service shouldn't break my app | Calls to the parks API | Planned, week 8 |
| Publish/subscribe | The user shouldn't wait for slow work | "Photo uploaded" event in Kafka | Planned, week 9 |

## Issues I faced

Newest first.

### 2026-12-11: tests passed alone but failed together
- What I saw: `Response header 'Location' expected:</places/1> but was:</places/2>`, and lists with more places than the test added.
- What I tried that didn't work: nothing; the message showed ids were carrying over between tests.
- The real cause: Spring caches the application context and reuses it for every test in the class, so all tests share one `PlaceRepository` and its id counter.
- The fix: `@DirtiesContext(classMode = AFTER_EACH_TEST_METHOD)` on `PlaceControllerTest`, so each test gets a new context and an empty repository.
- What I learned: test context caching makes Spring tests fast, but any state in a bean leaks between tests. When the database arrives (week 3), clean the tables or roll back after each test instead.

```
### YYYY-MM-DD: <what went wrong, in one line>
- What I saw (the real error message):
- What I tried that didn't work:
- The real cause:
- The fix (link):
- What I learned:
```

## Open questions

- [x] What's the app called? **Wearabouts** (D15)
- [ ] Are D4–D6 OK?
- [ ] Rule 7: the API returns `Place` itself today. Add a `PlaceResponse` DTO in week 3, when `Place` becomes a database entity.
- [x] Which city do I start with? **Tampa** (places list in `data/`, kept off GitHub)
