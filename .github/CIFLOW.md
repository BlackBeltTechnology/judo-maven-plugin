# Development Version and Branch Handling

This document describes the branching strategy, version numbering policy, and CI/CD pipeline for JUDO NG modules.

## Branches

The versioning policy follows [GitFlow](https://www.atlassian.com/git/tutorials/comparing-workflows/gitflow-workflow). All development flows through these branch types:

| Branch Pattern | Base | Purpose |
|---------------|------|---------|
| `develop` | — | Main development branch with latest sources of the active version |
| `feature/JNG-NUMBER_short_summary` | `develop` | New features for the active version |
| `(release/)X.Y-qualifier` | `develop` | Release candidates (`release/` prefix reserved for CI) |
| `bugfix/JNG-NUMBER_short_summary` | release branch | Fixes during release testing; must also be applied to newer release and develop branches |
| `support/JNG-NUMBER_short_summary` | release branch | Minor changes for a previous release; merged back to release branch on update |
| `master` | — | Latest released sources of the active version |
| `hotfix/JNG-NUMBER_short_summary` | `master` | Critical fixes applied to both release and master branches |

### Branch Flow

```mermaid
gitGraph
    commit id: "init"
    branch develop
    checkout develop
    commit id: "dev-1"

    branch feature/JNG-1
    commit id: "feat-1"
    commit id: "feat-2"
    checkout develop
    merge feature/JNG-1 id: "merge-feat-1"

    branch feature/JNG-3
    commit id: "feat-3"
    checkout develop
    merge feature/JNG-3 id: "merge-feat-3"

    branch release/1.0-beta1
    commit id: "rc-1"

    branch bugfix/JNG-4
    commit id: "fix-1"
    checkout release/1.0-beta1
    merge bugfix/JNG-4 id: "merge-fix"

    checkout develop
    merge release/1.0-beta1 id: "merge-release"

    checkout master
    merge release/1.0-beta1 id: "release-1.0"
```

## Version Numbers

Versions follow semantic versioning with these rules:

| Event | Version Change | Example |
|-------|---------------|---------|
| Start a `feature/` branch | No change | — |
| Start a release branch from `develop` | Increment 2nd number on `develop` | `1.0` → `1.1` |
| Start a `bugfix/` branch | No change (applied during release testing) | — |
| Start a `support/` branch | Increment 3rd number | `1.0.0` → `1.0.1` |
| Start a `hotfix/` branch | Increment 4th number | `1.0.0.0` → `1.0.0.1` |

> **Note:** The project uses CI-friendly versioning via the `${revision}` Maven property (currently `1.0.1-SNAPSHOT`). The actual version is calculated dynamically during CI builds based on the branch type.

## GitHub Actions Workflows

The CI/CD pipeline consists of several interconnected workflows that trigger each other.

### `build.yml` — Main Build Pipeline

Triggered on pushes to `develop` and pull requests targeting `develop`, `master`, `increment/*`, or `release/*` branches.

```mermaid
flowchart TD
    trigger["Push on develop<br/>or PR on develop / master /<br/>increment/* / release/*"]
    trigger --> check{Branch type?}

    check -->|"master, release/*"| ver_release["Set version from pom.xml<br/>(without -SNAPSHOT)"]
    check -->|"develop, increment/*"| ver_dev["Set version as<br/>major.minor.qualifier.date_commitId_branch"]

    ver_release --> build[Build and deploy to Nexus]
    ver_dev --> build

    build --> tag["Create git tag v&lt;version&gt;"]

    tag --> check2{Branch type?}
    check2 -->|"increment/*, release/*"| merge_tag["Create tag merge-pr/&lt;version&gt;"]
    merge_tag --> trigger_merge["Triggers merge-pr-tagged.yml"]

    check2 -->|develop| changelog[Build changelog]
    changelog --> gh_release["Create GitHub prerelease"]
```

### `merge-pr-tagged.yml` — Pull Request Merge Handler

Triggered when a `merge-pr/*` tag is pushed. Routes the merge based on version format:

```mermaid
flowchart TD
    trigger["Push on merge-pr/* tag"]
    trigger --> extract["Extract version from tag"]
    extract --> check{Version format?}

    check -->|"major.minor.qualifier<br/>(release version)"| merge_master["Merge PR to master"]
    merge_master --> trigger_master["Triggers create-release-on-master.yml"]

    check -->|"Other format<br/>(development version)"| squash_develop["Squash PR to develop"]
    squash_develop --> trigger_build["Triggers build.yml"]

    merge_master --> cleanup["Delete merge-pr tag"]
    squash_develop --> cleanup
```

### `create-release-on-master.yml` — Release Finalization

Triggered on pushes to `master`. Creates the final GitHub release with a generated changelog.

```mermaid
flowchart TD
    trigger["Push on master"]
    trigger --> version["Get version from tag"]
    version --> changelog["Build changelog"]
    changelog --> release["Create GitHub release (latest)"]
```

### `release.yml` — Release Orchestration

Manually triggered with a version parameter (`auto` or a specific `major.minor.qualifier`):

```mermaid
flowchart TD
    trigger["Manual trigger with version"]
    trigger --> check{Version?}

    check -->|"'auto'"| auto["Use version from pom.xml<br/>(without -SNAPSHOT)"]
    check -->|"Specific version"| specific["Use given version"]

    auto --> next["Calculate next version<br/>(qualifier + 1)"]
    specific --> next

    next --> pr_master["Create PR on master<br/>with release version"]
    next --> pr_develop["Create PR on develop<br/>with next version"]

    pr_master --> build1["Triggers build.yml"]
    pr_develop --> build2["Triggers build.yml"]
```

### Workflow Interaction Overview

```mermaid
graph LR
    build["build.yml"] -->|"creates merge-pr/* tag"| merge["merge-pr-tagged.yml"]
    merge -->|"merges to master"| master["create-release-on-master.yml"]
    merge -->|"squashes to develop"| build
    release["release.yml<br/>(manual)"] -->|"creates PRs"| build
```

## Development Rules

> **Important:** There is no commit without a ticket number. Every pull request and commit must include a `JNG-xxx` JIRA reference.

Issue tracking is managed in [JIRA](https://blackbelt.atlassian.net/jira/dashboards).
