# Week 13 — Cloud Deployment & DevOps (Java track)

Each day folder has: Teaching Notes (.docx, instructor only), Slides, Lab and Homework (PDF), and `demo/` with the demo projects.
Every `ai-task-manager` demo has `starter/` (with `>> TODO` markers and a `STARTER.md` listing what is already there vs what the class types) and `solution/`.
The Task Manager is the finished Spring AI app from Week 12; each day builds on the previous day's solution.

| Day | Topic | Concept demo | Task Manager |
|---|---|---|---|
| Day 1 | Cloud fundamentals review, Docker, Docker Compose | `hello-docker` (+ `STEPS.md`) | 3 containers: nginx + React, Spring Boot (`prod` profile), PostgreSQL |
| Day 2 | CI/CD with GitHub Actions, YAML, branch protection, ghcr.io | `hello-actions` (+ `STEPS.md`) | `pipeline.yml`: API tests + web checks → Docker images tagged with the commit SHA |
| Day 3 | AWS: environments, EC2, RDS, security groups, SSH, S3, HTTPS (Let's Encrypt), continuous deployment | — (`DEPLOY.md`: the guided deployment) | `deploy/` (user data, Caddy, production Compose, `deploy.sh`) + the `deploy` job |

Day 3 also has the weekly project brief (`Week13_Day3_Weekly_Project.pdf`) and the weekly quiz (`Week13_Day3_Quiz.pdf`, 10 questions, pass 7/10).
The quiz answer key is only in the Day 3 Teaching Notes.

Before class
- Docker Desktop on every laptop (large download; Windows may need WSL 2).
- A GitHub account per student; an AWS account per student (or per pair) with a Budget alert; a domain or free subdomain for Day 3.
- `ANTHROPIC_API_KEY` as an environment variable or in a git-ignored `.env`. CI never needs it; production uses a separate key with a spend limit.
- Versions: Java 17, Spring Boot 4.2.0, Spring AI 2.1.0, PostgreSQL 17, Node 24, React 19 + TypeScript + Vite, Amazon Linux 2023.
