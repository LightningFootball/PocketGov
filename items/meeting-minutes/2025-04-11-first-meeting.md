# GovEase Dev Team

## Team Meeting #1 – Teaching Break Week – 2025-04-11

**Absent:**  
None

**Meeting Chair:**  
Zerun Li

**Scribe:**  
Zerun Li

## Agreed Procedure

1. Administrative matters
2. Project topic finalisation
3. Development task assignment

## Agenda Items

1. Confirm Escape Room time and Wattle registration details
2. Decide on the team name
3. Discuss and initially confirm the app theme and name
4. Each member introduces their technical skills (frontend/backend/frameworks/tools/courses etc.)
5. Discuss module assignment
6. Discuss project timeline and milestones
7. Git branch and collaboration conventions

## Meeting Minutes

- All members have completed Wattle-related setup
- Team name confirmed as **GovEase Dev Team**
- Project agreed to be a one-stop government service platform
- Each member introduced their skillsets
- A 30-minute break was taken. During this time, Zerun drafted the project direction, feature set, and module breakdown based on the earlier discussion
- Meeting resumed
- Members chose development modules based on their preferences and strengths
- MVP was selected as the project architecture by mutual agreement
- Git usage conventions confirmed
- Next meeting time confirmed

### Report – Summary of Progress

- Initial project planning and discussion completed

### Discussions

- See Meeting Minutes above

### Summary of Decisions

- Team Name: **GovEase Dev Team**

- Project Topic: One-Stop Government Services Platform

- Modules breakdown:
  
  - **User Identity Module**
  - **UI Module**
  - **Document & Form Module**
  - **Search Module**
  - **P2P Messaging Module**

#### Module Responsibilities:

- **Chang Ying – User Identity Module**
  - Login authentication and role identification
  - User data modelling
  - User database design and management
  - User role-based routing  
    **Feature Involved**: `[LogIn]`, `[FB-Auth]`, user model, persistence, routing

---

- **Yu Junling – UI Module**
  - Main interface icons and secondary screen navigation
  - Multi-role routing
  - Responsive layout and unified theme
  - UI feedback mechanisms  
    **Feature Involved**: `[UXUI]`, `[UIFeedback]`, `[UI-Layout]`

---

- **Zerun Li – Document & Form Module**
  - Form input components
  - Attachment upload (images, PDFs)
  - File storage design (local or object storage)
  - Save form data to storage (e.g., JSON)  
    **Feature Involved**: `[DataFiles]`, `[Data-Formats]`, `[Doc-Versioning]`, `[Doc-History-Log]`, `[Doc-Lock]`

---

- **Liu Jinrui – Search Module**
  - Custom tokenizer/parser
  - Fuzzy keyword matching
  - Search targets: services, policies, document titles
  - Role-based search ranking logic  
    **Feature Involved**: `[Search]`, `[Search-Invalid]`, `[Search-Filter]`, `[Search-Designate]`

---

- **Zhang Zhongwei – P2P Messaging Module**
  - Private messaging: send, receive, view conversations
  - User blocking, access filtering
  - Synchronous chat support  
    **Feature Involved**: `[P2P-DM]`, `[P2P-Block]`, `[P2P-Restriction]`

### Matters to be Confirmed

- Interface specifications between modules

## Action Items

| Task                | Owner      | Due Date   |
| ------------------- |:----------:|:----------:|
| UI interface design | Yu Junling | 2024-04-15 |
|                     |            |            |
|                     |            |            |

## Scribe Rotation

List of recorders for this and upcoming meetings:

| Member Name     |
|:---------------:|
| To be confirmed |
|                 |
|                 |
|                 |
