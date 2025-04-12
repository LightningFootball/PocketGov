# GovEase Dev Team Git Guidelines

This guideline applies to all members of the GovEase project and aims to maintain clear collaboration, commit conventions, branch structure, and merge policies.

---

## Branch Strategy

We adopt a lightweight feature branch development workflow, including the following main branches:

- `main`: The main branch, used only for release and final presentation.  
  **Direct development or commits are strictly prohibited.**

- `dev`: The main development branch. All feature branches should be merged here.

---

## Feature Branch Naming Convention

- All feature development must be based on branches created from `dev`.
- Use the following naming pattern for feature branches:

```
feature/<feature-module-name>
```

### Examples:

- `feature/login`
- `feature/ui-main`
- `feature/document-upload`
- `feature/search`
- `feature/message`

---

## Commit Message Convention

All commit messages must follow this format:

```
<type>: <short description>
```

### Commit Types:

| Type     | Description                 |
|----------|-----------------------------|
| feat     | Feature implementation      |
| fix      | Bug fixes                   |
| refactor | Code refactoring            |
| style    | UI style/layout changes     |
| docs     | Documentation updates       |
| test     | Adding or updating tests    |
| chore    | Build tools, config, etc.   |

### Examples:

- `feat: implement user login logic`
- `fix: fix form submission error`
- `style: update main UI icon style`
- `docs: update module assignment doc`

---

## Merge Rules

- All completed feature branches should be merged into the `dev` branch.
- **Merge Requests (MR) are not mandatory** – developers may merge after local testing and self-review.
- **Direct commits or development in the `main` branch are forbidden**.  
  All final release versions should be merged from `dev` and tagged.
