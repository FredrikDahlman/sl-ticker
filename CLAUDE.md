# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is an OpenSpec-managed project using the **spec-driven** workflow schema. OpenSpec provides structured artifact-driven development for planning, designing, and implementing changes.

## OpenSpec Workflow Commands

All workflow commands are accessed via `/opsx:*` skills:

| Command | Purpose |
|---------|---------|
| `/opsx:explore` | Think through ideas, investigate problems, clarify requirements (no code writing) |
| `/opsx:new <name>` | Start a new change step-by-step, creating artifacts one at a time |
| `/opsx:ff <name>` | Fast-forward: create all artifacts needed for implementation in one go |
| `/opsx:continue <name>` | Continue an existing change, create the next artifact |
| `/opsx:apply <name>` | Implement tasks from a change |
| `/opsx:verify <name>` | Verify implementation matches change artifacts |
| `/opsx:archive <name>` | Archive a completed change |
| `/opsx:sync <name>` | Sync delta specs from a change to main specs |

## Spec-Driven Schema Artifact Sequence

Changes follow this artifact creation order:

1. **proposal.md** - WHY: Problem statement, scope, impact, non-goals
2. **specs/** - WHAT: Detailed requirements using WHEN/THEN/AND scenarios
3. **design.md** - HOW: Technical decisions, approach, tradeoffs
4. **tasks.md** - Implementation checklist with `- [ ]` checkboxes

## Key CLI Commands

```bash
# List active changes
openspec list --json

# Check change status and artifact graph
openspec status --change "<name>" --json

# Get instructions for creating an artifact
openspec instructions <artifact-id> --change "<name>" --json

# Get apply instructions (context files, task progress)
openspec instructions apply --change "<name>" --json

# Archive a completed change
openspec archive "<name>"
```

## Directory Structure

```
openspec/
├── config.yaml           # Project config (schema, context, rules)
├── changes/              # Active changes being worked on
│   ├── <change-name>/    # Each change has its own directory
│   │   ├── .openspec.yaml
│   │   ├── proposal.md
│   │   ├── specs/
│   │   ├── design.md
│   │   └── tasks.md
│   └── archive/          # Completed changes (YYYY-MM-DD-<name>)
└── specs/                # Main specs (synced from change delta specs)
```

## Workflow Principles

- **Explore before implementing**: Use `/opsx:explore` to think through problems without writing code
- **Artifacts capture decisions**: Proposals, specs, and designs preserve the reasoning behind changes
- **Tasks drive implementation**: During `/opsx:apply`, mark tasks complete as you implement them
- **Delta specs sync to main**: Changes can introduce new capability specs that get synced to `openspec/specs/`
