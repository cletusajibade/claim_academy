# Live coding: GitHub Actions, step by step

Finished files: `.github/workflows/hello.yml` and `.github/workflows/ci.yml`.
Start from Day 1's `hello-docker` code WITHOUT the `.github` folder.

---

## Step 1 — Push the project to a new repository (5 min)

Create an empty repository on GitHub (no README), then:

```bash
git init -b main
git add . && git commit -m "hello-actions: start"
git remote add origin https://github.com/<you>/hello-actions.git
git push -u origin main
```

Open the **Actions** tab: nothing yet. "GitHub only runs what is in `.github/workflows/`."

---

## Step 2 — The first workflow (10 min)

Create `.github/workflows/hello.yml` (type it, top to bottom). Push. Open the Actions tab, click the run,
click the job, open each step.

> Walk through the words, pointing at the YAML:
> **workflow** = the file · **trigger** (`on`) = when · **job** = a group of steps on ONE fresh VM (the **runner**) ·
> **step** = a command (`run`) or an action (`uses`) · **action** = reusable steps, here `actions/checkout`.
>
> Ask before showing "Where am I?": "Is our code on the runner?" No: the VM starts EMPTY.
> That is why almost every workflow starts with `actions/checkout`.

Then click **Run workflow** (the `workflow_dispatch` trigger).

---

## Step 3 — Break the YAML on purpose (5 min)

Indent `runs-on:` with 3 spaces instead of 4, push, and show the red "Invalid workflow file" message.
Then indent a `run:` line one level too far.

> Say: "YAML has no braces: INDENTATION is the structure. Spaces only, never tabs, and the same
> number of spaces for things at the same level. A `-` starts a list item (each step is one).
> Install the GitHub Actions extension in IntelliJ/VS Code: it underlines these mistakes before you push."

---

## Step 4 — CI: run the tests on every push (8 min)

Create `.github/workflows/ci.yml` with only the `test` job (stop before `image:`). Push.

> Say: "`setup-java` installs Java 17 and caches Maven's downloads, so the second run is much faster.
> `mvn -B test`: `-B` = batch mode, no colors and progress bars in the log.
> **CI** = continuous integration: every change is built and tested automatically, by a machine, the same way every time."

---

## Step 5 — Red build, green build (7 min)

In `HelloControllerTest`, change the expected greeting to `"Hello from Mars"`. Push.

1. The run turns **red**; open the log and find the failing assertion.
2. The commit on GitHub gets a red ❌.
3. Fix it, push: **green** ✅.

> Say: "A red build is the pipeline doing its job: it caught the bug before a user did.
> On Day 3 the deploy job will only run after this one is green."

---

## Step 6 — Pull requests and branch protection (7 min)

```bash
git switch -c change-greeting
# edit the greeting in application.properties AND the test
git commit -am "New greeting" && git push -u origin change-greeting
```

Open a pull request: the CI checks run ON the pull request. Then in **Settings → Branches → Add branch
ruleset** (or classic protection rule) for `main`: require a pull request and require the `test` status check.

> Say: "Now nobody, not even you, can merge code into `main` that breaks the tests."

---

## Step 7 — Build and push the image (10 min)

Add the `image` job. Push to `main`. Then open your GitHub profile → **Packages**: the `hello-actions` image
with two tags, the commit SHA and `latest`.

> Point at:
> - `needs: test` → jobs run in order only when you say so; otherwise in parallel.
> - `if: github.event_name == 'push'` → pull requests test, but don't publish images.
> - `permissions: packages: write` → only THIS job may push images (least privilege).
> - `secrets.GITHUB_TOKEN` → created by GitHub for each run, expires when the run ends. No password in the repo.
> - Two tags: `latest` is convenient; the **SHA** says exactly which commit is inside. We deploy the SHA.

Anyone (or any server) can now run the image:

```bash
docker run --rm -p 8080:8080 ghcr.io/<you>/hello-actions:latest   # if the package is public
```

---

## Wrap-up (2 min)

```
push / pull request
   └─► test (mvn test) ──green──► image (docker build + push ghcr.io) ──► Day 3: deploy to AWS
            └─red──► stop, nothing is published
```

Next: the same pipeline for the Task Manager (API tests + React lint/build + 2 images).
