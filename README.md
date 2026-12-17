<div align="center">

# Kata 7 · DevOps with GitHub Actions

**Push code, let the pipeline do the rest.**<br>
Three GitHub Actions workflows that build, deliver, and keep alive a Java application: continuous integration, continuous delivery, and scheduled maintenance.

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.x-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-CI%2FCD-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)

[![CI](https://github.com/Reivajh06/kata7/actions/workflows/automation_ci.yml/badge.svg)](https://github.com/Reivajh06/kata7/actions/workflows/automation_ci.yml)
[![Delivery](https://github.com/Reivajh06/kata7/actions/workflows/automation_delivery.yml/badge.svg)](https://github.com/Reivajh06/kata7/actions/workflows/automation_delivery.yml)
[![Maintenance](https://github.com/Reivajh06/kata7/actions/workflows/automation_maintenance.yml/badge.svg)](https://github.com/Reivajh06/kata7/actions/workflows/automation_maintenance.yml)
[![Repetition](https://img.shields.io/badge/repetition-3_of_3-brightgreen?style=flat-square)](#repetition-history)

[Workflows](#the-three-workflows) · [Pipeline](#how-the-workflows-fit-together) · [History](#repetition-history) · [Limitations](#current-scope-and-limitations)

</div>

---

## Table of contents

| | Section | | Section |
| :-: | --- | :-: | --- |
| 1 | [Objective](#objective) | 6 | [Project structure](#project-structure) |
| 2 | [The application under automation](#the-application-under-automation) | 7 | [Repetition history](#repetition-history) |
| 3 | [The three workflows](#the-three-workflows) | 8 | [Current scope and limitations](#current-scope-and-limitations) |
| 4 | [How the workflows fit together](#how-the-workflows-fit-together) | 9 | [Explanatory video](#explanatory-video) |
| 5 | [Build and run locally](#build-and-run-locally) | | |

---

## Objective

This kata is about **automation, not implementation**. Its objective is to put a working Java application behind a GitHub Actions pipeline and practise the three stages of the software lifecycle covered in the course:

- 🔁 **Continuous integration:** every push and pull request is built and tested automatically.
- 📦 **Continuous delivery:** every version tag produces a GitHub Release with the packaged jar.
- 🛠️ **Maintenance:** a scheduled health check detects breakage that comes from outside the code.

Each repetition adds one workflow, and each repetition is marked with a tag.

<p align="right"><a href="#kata-7--devops-with-github-actions">↑ Back to top</a></p>

## The application under automation

The source code is reused from **[Kata 3 · USGS seism catcher](https://github.com/Reivajh06/kata3)**, with its package renamed to `reivajh06.kata7`. It was imported in a single commit on purpose: the application already existed and was tested, and this kata evaluates the pipeline around it, not the code itself.

The application queries the **USGS Earthquake API** for moderate seisms (magnitude 4.5 to 6.0) of the last seven days, converts the GeoJSON response into domain objects, and writes them to `temp/query-results.json`. It is a good automation target because it has:

- a **unit test suite** that runs offline against fixtures, which CI can verify on every change, and
- a **live external dependency** (the USGS API) that can break without any commit, which is what the maintenance workflow watches.

<p align="right"><a href="#kata-7--devops-with-github-actions">↑ Back to top</a></p>

## The three workflows

All workflows live in [`.github/workflows/`](.github/workflows) and run on `ubuntu-latest` with Temurin JDK 21.

| Workflow | File | Trigger | Lifecycle stage |
| --- | --- | --- | --- |
| **CI** | [`automation_ci.yml`](.github/workflows/automation_ci.yml) | Push to `master` or `develop`, any pull request | Integration |
| **Delivery** | [`automation_delivery.yml`](.github/workflows/automation_delivery.yml) | Push of a tag matching `v*` | Delivery |
| **Maintenance** | [`automation_maintenance.yml`](.github/workflows/automation_maintenance.yml) | Every Monday at 06:00 UTC, or manually | Maintenance |

### 1 · Continuous integration

```text
checkout → setup Java 21 → mvn package
```

`mvn package` compiles the code and runs the full test suite before packaging, so a failing test turns the run red. It answers one question: **did this change break the project?** Because it runs on pull requests too, a broken change is visible before it is merged.

### 2 · Continuous delivery

```text
tag v* pushed → checkout → setup Java 21 → mvn package → publish GitHub Release with target/*.jar
```

Pushing a version tag builds and tests the code again, then publishes a **GitHub Release** named after the tag with the jar attached, using [`softprops/action-gh-release`](https://github.com/softprops/action-gh-release). The workflow declares `permissions: contents: write`, the minimum it needs to create releases.

Delivery is triggered by tags instead of by every push on purpose: a tag is an explicit decision that a commit is a version worth releasing.

> [!NOTE]
> This workflow covers **delivery** (producing a versioned artifact), not **deployment**. The application is a command-line tool, not a service, so there is no server to deploy to. If it were a service, a deployment job would take the released artifact and roll it out to an environment.

### 3 · Maintenance

```text
schedule / manual → checkout → setup Java 21 (Maven cache) → mvn -B verify
                  → run Main against the live USGS API → upload query-results.json
```

CI asks whether **a change** broke the project. Maintenance asks whether **the world** did while nobody was looking. It runs weekly without any commit and:

1. **Builds and tests** the code, catching problems caused by the build environment (a new runner image, a JDK update).
2. **Runs `Main` against the live USGS API** (a smoke test). The unit tests use fixtures, so they would never notice if USGS changed its response format or went down. An exception in `Main` fails the step.
3. **Uploads `temp/query-results.json`** as a run artifact, so every run keeps evidence of what the API returned.

`workflow_dispatch` adds a **Run workflow** button in the Actions tab, so the check can be run on demand.

<p align="right"><a href="#kata-7--devops-with-github-actions">↑ Back to top</a></p>

## How the workflows fit together

```mermaid
flowchart LR
    Dev([Developer]) -->|push / PR| CI[CI<br/>build + test]
    Dev -->|push tag v*| Delivery[Delivery<br/>build + test + release]
    Delivery --> Release[(GitHub Release<br/>kata7 jar)]
    Cron([Weekly schedule]) --> Maint[Maintenance<br/>build + test + live smoke test]
    Maint --> Artifact[(query-results.json)]
    Maint -.->|calls| USGS[(USGS API)]
```

<p align="right"><a href="#kata-7--devops-with-github-actions">↑ Back to top</a></p>

## Build and run locally

> [!TIP]
> Run every command from the repository root, where `pom.xml` is located.

| Goal | Command |
| --- | --- |
| Build and run the tests (same as CI) | `mvn package` |
| Run the application (same as the smoke test) | `mvn compile exec:java "-Dexec.mainClass=reivajh06.kata7.Main"` |

The application needs internet access to reach the USGS API. The tests do not.

<p align="right"><a href="#kata-7--devops-with-github-actions">↑ Back to top</a></p>

## Project structure

```text
.github/
└── workflows/
    ├── automation_ci.yml             # Repetition 1: continuous integration
    ├── automation_delivery.yml       # Repetition 2: continuous delivery
    └── automation_maintenance.yml    # Repetition 3: scheduled maintenance
src/
├── main/java/reivajh06/kata7/        # Application reused from Kata 3
└── test/                             # Unit tests and USGS fixtures
pom.xml
```

<p align="right"><a href="#kata-7--devops-with-github-actions">↑ Back to top</a></p>

## Repetition history

Each repetition adds one workflow on top of the previous ones. Open a tag to browse the repository exactly as it was at the end of that repetition.

### Repetition 3 · Maintenance

Repetition 3 is tagged as [`v3.0.0`](https://github.com/Reivajh06/kata7/tree/v3.0.0). It adds the scheduled maintenance workflow with a live smoke test against the USGS API.

| Commit | Third-repetition milestone |
| --- | --- |
| [`e613d51`](https://github.com/Reivajh06/kata7/commit/e613d51) | Added the maintenance workflow |

### Repetition 2 · Delivery

Repetition 2 is tagged as [`v2.0.0`](https://github.com/Reivajh06/kata7/tree/v2.0.0). It adds the delivery workflow, which publishes a GitHub Release when a version tag is pushed.

| Commit | Second-repetition milestone |
| --- | --- |
| [`d128dbd`](https://github.com/Reivajh06/kata7/commit/d128dbd) | Added the delivery workflow and renamed the CI workflow to `automation_ci.yml` |

### Repetition 1 · Continuous integration

Repetition 1 is tagged as [`v1.0.0`](https://github.com/Reivajh06/kata7/tree/v1.0.0). It imports the application and adds the CI workflow.

| Commit | First-repetition milestone |
| --- | --- |
| [`7af41a3`](https://github.com/Reivajh06/kata7/commit/7af41a3) | Imported the Kata 3 source code as the application under automation |
| [`8f8b95c`](https://github.com/Reivajh06/kata7/commit/8f8b95c) | Added the first version of the CI workflow |
| [`a5def68`](https://github.com/Reivajh06/kata7/commit/a5def68) | Fixed the workflow syntax (`uses:` for actions, `run:` for commands) |
| [`be35a4f`](https://github.com/Reivajh06/kata7/commit/be35a4f) | Fixed the workflow triggers and Java version |

| Repetition | Tag | Workflow | Status |
| :-: | :-: | --- | --- |
| 1 | [`v1.0.0`](https://github.com/Reivajh06/kata7/tree/v1.0.0) | CI | ✅ Running |
| 2 | [`v2.0.0`](https://github.com/Reivajh06/kata7/tree/v2.0.0) | Delivery | ✅ Release published with the jar |
| 3 | [`v3.0.0`](https://github.com/Reivajh06/kata7/tree/v3.0.0) | Maintenance | ✅ Scheduled and runnable on demand |

<p align="right"><a href="#kata-7--devops-with-github-actions">↑ Back to top</a></p>

## Current scope and limitations

| Area | Status |
| --- | --- |
| Continuous integration on push and pull request | ✅ Implemented |
| Continuous delivery of the jar on version tags | ✅ Implemented |
| Scheduled maintenance with a live smoke test | ✅ Implemented |
| Deployment to an environment | 💡 Not applicable to a command-line tool |

- **Non-runnable jar:** the released jar contains only the project classes. It has no `Main-Class` entry and does not bundle Gson, so `java -jar` does not run it. Making it runnable would require a fat jar (for example with `maven-shade-plugin`).
- **Version mismatch:** the jar is named after the `pom.xml` version (`1.0-SNAPSHOT`), not after the tag that released it.
- **Weak smoke test:** the smoke test only fails if `Main` throws. If the API answered with zero seisms, the run would still pass.
- **Scheduled runs can pause:** GitHub disables scheduled workflows in repositories with no activity for 60 days, and scheduled runs only use the workflow file on the default branch.
- **Repeated build in delivery:** the delivery workflow builds and tests the code again instead of reusing the CI build of the same commit.

<p align="right"><a href="#kata-7--devops-with-github-actions">↑ Back to top</a></p>

## Explanatory video

> [!WARNING]
> **Video link: pending publication.** The video link must be added here before final submission.

The video should cover:

- [ ] Why the Kata 3 application was reused
- [ ] The structure of a workflow: triggers, jobs, and steps
- [ ] A CI run on push, and a failing run
- [ ] Pushing a tag and the resulting GitHub Release with the jar
- [ ] Running the maintenance workflow manually and its uploaded artifact
- [ ] The repetition process and the tags

<p align="right"><a href="#kata-7--devops-with-github-actions">↑ Back to top</a></p>
