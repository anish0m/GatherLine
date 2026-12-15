# Social Networking & Community Platform

Backend REST API application for Coding Challenge 2. The supplied assessment is the authoritative scope.

## Scope

- User registration and retrieval by ID
- Text post creation, owner-only editing and deletion
- Follow and unfollow users, preventing self-follow and duplicate relationships
- Like and unlike posts, preventing duplicate likes and returning accurate totals
- Post comments with owner-only editing and deletion
- Authenticated, newest-first, paginated news feed excluding deleted posts
- User profile summary
- Top five popular non-deleted posts ranked by likes

## Status

Story 1.1 initialization is complete on the current story branch. The backend scaffold, security boundary, file-backed H2 schema, isolated test profile and startup smoke test are present. Assessment operations are intentionally not implemented until their ordered stories.

## Running and testing

The verified initialization commands are:

```text
mvn -Dmaven.repo.local=/tmp/assessment-m2 test
mvn -Dmaven.repo.local=/tmp/assessment-m2 spring-boot:run
```

The test command passed with one context smoke test. The run command started Spring Boot 3.5.15 on `127.0.0.1:8080` and initialized the file-backed H2 schema. Registration and all assessment REST operations remain pending in later stories.
