# [Team Name]
PocketGov Dev Team

## Team Meeting 4 - Week 9 - 2025-05-01
**Absent:**
None

**Lead:**
Zerun Li

**Scribe:**
Jinrui Liu

## Agreed Procedure

1. Zerun Li introduces the data storage functionality.
2. Team members report individual development progress.
3. Coordinate interface and API call requirements.


## Agenda Items

1. Report development progress from each member. 
2. Zerun Li reports on the development of the data storage layer and introduces the new interface design. 
3. Zerun Li coordinates with Ying Chang on implementing password encryption. 
4. Junling Yu reports on UI and local storage development progress and presents the interface design. 
5. Zerun Li discusses the Search module interface implementation with Junling Yu and Jinrui Liu. 
6. Zhongwei Zhang reports on the development progress of the P2P message relay feature.
7. Confirm the time for the next team meeting.

## Meeting Minutes

- Zerun Li gave a detailed explanation of the file-based storage method.
- Ying Chang confirmed that the Login module is currently stable and encryption for password storage will be implemented.
- Jinrui Liu completed the development of the parser and abstract syntax tree (AST).
- Junling Yu completed the login and main UI screens and defined the caching and persistence logic for the front end.
- Zhongwei Zhang connected to the relay server and is currently developing the relay and forwarding feature.
- The team addressed key technical issues during the meeting, including password encryption, JSON format alignment, passport expiry validation, and unified storage API design, and agreed on corresponding solutions.
- The team evaluated the current progress and remaining workload for each module and confirmed the project will reach completion by Wednesday, May 7 at 14:00.
- All working branches have been successfully merged into the GitLab repository.



### Report - Summary of progresses

- The file module is mostly completed.
- The login module has largely completed its verification logic and related interfaces.
- The search module has finished the parser and tree generation components.
- The front-end UI has completed the login verification part, and the interfaces have been aligned.
- The message relay module has completed server connection setup.

### Discussions

- See Meeting Minutes above

### Summary of decisions

- All modules must access data exclusively through the unified executeRequest method provided by the storage gateway. 
- Passwords will be stored using encrypted methods to enhance system security.
- JSON will be the standard format for all data requests and responses between the front end and back end.
- The input format for the Search module will follow a unified syntax, supporting logical expressions.
- The necessary data fields required by the Search module have been confirmed.
- The team agreed to complete all core functionality by Wednesday, May 7 at 14:00, after which the Escape Room demo content will be finalized.



### Matters to be confirmed

- Implementation of encrypted password storage.
- Technical logic for validating passport expiry still needs to be clarified and implemented.
- Final integration details for the Search module.
- Front-end implementation of the Search and Message Relay features.
- Completion of the message relay functionality.


## Action Items

| Task                                   |  Assigned To   |  Due Date  |
|:---------------------------------------|:--------------:|:----------:|
| Document & Form Module                               |    Zerun Li    | 2025-05-07 |
| UI Module                               |   Junling Yu   | 2025-05-07 |
| User Identity Module                               |   Ying Chang   | 2025-05-07 |
| Search Module                               |   Jinrui Liu   | 2025-05-07 |
| P2P Messaging Module                               | Zhongwei Zhang | 2025-05-07 |

## Scribe Rotation

The following dictates who will scribe in this and the next meeting.

| Name |
| :---: |
| Zhongwei Zhang |
| Zerun Li |
| Junling Yu |
| Jinrui Liu |