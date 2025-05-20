# [G51 - PocketGov Dev Team] Report

## Table of Contents

- [\[G51 - PocketGov Dev Team\] Report](#g51---pocketgov-dev-team-report)
  - [Table of Contents](#table-of-contents)
  - [Administrative](#administrative)
  - [Team Members and Roles](#team-members-and-roles)
  - [Summary of Individual Contributions](#summary-of-individual-contributions)
    - [Initial and Adjusted Contribution Percentages](#initial-and-adjusted-contribution-percentages)
    - [Code Contribution Metrics (for reference only)](#code-contribution-metrics-for-reference-only)
  - [Individual contribution self-evaluation](#individual-contribution-self-evaluation)
  - [Application Description](#application-description)
    - [Problem Statement](#problem-statement)
    - [Application Use Cases and/or Examples](#application-use-cases-andor-examples)
    - [Application UML](#application-uml)
  - [Code Design and Decisions](#code-design-and-decisions)
    - [Search](#search)
      - [Grammar](#grammar)
      - [Tokenizers and Parsers](#tokenizers-and-parsers)
      - [FieldAccessor](#fieldaccessor)
    - [Data Structures](#data-structures)
    - [Design Patterns](#design-patterns)
    - [Others](#others)
  - [Implemented Features](#implemented-features)
    - [Basic Features](#basic-features)
    - [Custom Features](#custom-features)
    - [Surprise Feature](#surprise-feature)
  - [Testing Summary](#testing-summary)
  - [Summary of Known Errors and Bugs](#summary-of-known-errors-and-bugs)
  - [Team Management](#team-management)
    - [Meeting\_Minutes](#meeting_minutes)
    - [Conflict Resolution Protocol](#conflict-resolution-protocol)

## Administrative

- Firebase Repository Link: [https://fir-rtc-f9eab-default-rtdb.firebaseio.com](https://fir-rtc-f9eab-default-rtdb.firebaseio.com)

  - Confirm: [x] I have already added comp21006442@gmail.com as a Editor to the Firebase project prior to due date.
- Two user accounts for markers' access are usable on the app's APK :

  - Username: comp2100@anu.edu.au	Password: comp2100 [x]
  - Username: comp6442@anu.edu.au	Password: comp6442 [x]
  - Username: gov                 Password: gov (this is a far more easy account for input, so if you want, you can use this account to test the app)
- Minio Backend Management Console Link: [https://minio.govease.zelanhome.com/](https://minio.govease.zelanhome.com/)

  - Account: govease
  - Password: goveaseAdmin
  - bucket: pocketgov-production-bucket

  (The server that hosts the MinIO backend is in LA, so if you encounter any issues, please switch your network or use the free Warp VPN, or just contact Zerun Li by email)

## Team Members and Roles


| UID      |      Name      |                                                                                                                        Role |
| :------- | :------------: | --------------------------------------------------------------------------------------------------------------------------: |
| u8014096 |    Zerun Li    | [Storage middleware,Repository, Passport, Authentication, Special feature Module Developing. Overall project optimization.] |
| u7832189 |   Jinrui Liu   |                                                                                                  [Search Module Developing] |
| u7905019 |   Ying Chang   |                                                                     [User Identity Module Developing,Tax Module Developing] |
| u8013765 |   Junling Yu   |                                                                                                      [UI Module Developing] |
| u7873779 | Zhongwei Zhang |                                                                                           [P2P Messaging Module Developing] |

## Summary of Individual Contributions

The contribution percentages for all team members were determined by **Zerun Li**, communicated to the group, and accepted by everyone.

At the outset of the project, on Zerun Li's initiative and with unanimous consent, the work was roughly divided into the following modules, which each member could claim freely:


| Module               | Responsible Member |
| -------------------- | ------------------ |
| 1. Storage           | Zerun Li           |
| 2. Authentication    | Ying Chang         |
| 3. Search            | Jinrui Liu         |
| 4. P2P Communication | Zhongwei Zhang     |
| 5. UI                | Junling Yu         |

---

### Initial and Adjusted Contribution Percentages

The five-person team initially split 100 percent evenly (20 % each). Adjustments were then made to reflect actual performance:

1. **Zhongwei Zhang – 19 %**

   * Implemented only part of the communication module. The module was downgraded to use Firebase as a relay server—acceptable, in my view, because this was not a core project focus.
   * Development pace was extremely slow; despite repeated reminders and extensions, several agreed internal milestones were missed.
   * The module was finished only a few days before the final deadline, so a nominal 1 % deduction was applied.
2. **Junling Yu – 19 %**

   * Delivered a basic UI implementation, but progress lagged behind schedule and some goals were not achieved. Although UI work involves less coding, we admit it demands design effort.
   * Several pages were delivered late and required further polishing; some promised front-end pages were unfinished, leaving certain features incomplete.
   * Consequently, 1 % was deducted.
3. **Jinrui Liu – 20 %**

   * Fully implemented the search module backend.
   * All deliverables were submitted on time, covering the two agreed features.
4. **Ying Chang – 20 %**

   * Produced a basic login/authentication module, but after my review it failed to meet the delivery standard, so I took it over for a second round of development.
   * Because of the limited workload, Ying Chang proactively sought additional tasks and was assigned the Tax module, which she completed; due to schedule issues the module was not delivered, but her effort is acknowledged.
   * She then asked for more work and successfully carried out UI aesthetic optimizations.
5. **Zerun Li – 22 %**

   * Fully implemented the storage module, covering two agreed features.
   * After completing my own module, I handled the remaining project work, including but not limited to:
     - Rewriting the login/authentication module
     - Refactoring UI invocation logic
     - Aesthetic optimizations for all UI pages
     - UI optimizations for the communication/P2P module
     - Implementing the passport module, and role based page view for citizen or gov employee
     - Adding functions and page optimizations to the profile module
     - Independently delivering a complete Surprise feature
     - Writing tests for multiple classes

---

### Code Contribution Metrics (for reference only)

The table below shows each member's code additions and deletions. **Lines of code (LOC) are not a direct measure of contribution**—they do not account for code quality, efficiency, engagement, teamwork, delivery speed, punctuality, etc. For a full picture of participation, please refer to the Git history ([Repository](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1)).

_Command used:_

```bash
git log --format='%aN' | sort -u | while read name; do
  echo -en "$name\t"
  git log --author="$name" --pretty=tformat: --numstat | \
  awk '{ add += $1; subs += $2; loc += $1 - $2 } \
       END { printf "added lines: %s, removed lines: %s, total lines: %s\n", add, subs, loc }'
done
```

_Output (up to 19 May 2025, before the submission deadline):_

```
Bernardo Pereira Nunes  added lines: 1, removed lines: 5, total lines: -4
Cathy Cheung    added lines: 1262, removed lines: 0, total lines: 1262
Jinrui Liu      added lines: 4800, removed lines: 1630, total lines: 3170
Julie Yu        added lines: 54, removed lines: 22, total lines: 32
Junling Yu      added lines: 5503, removed lines: 1692, total lines: 3811
Ying Chang      added lines: 6990, removed lines: 1639, total lines: 5351
Zerun Li        added lines: 33056, removed lines: 13925, total lines: 19131
Zhongwei Zhang  added lines: 5128, removed lines: 2679, total lines: 2449
```

_After excluding the instructor and TA, combining Julie Yu and Junling Yu cuz she changed her name, the final list is:_

```
Jinrui Liu      added lines: 4800, removed lines: 1630, total lines: 3170
Junling Yu      added lines: 5557, removed lines: 1712, total lines: 3843
Ying Chang      added lines: 6990, removed lines: 1639, total lines: 5351
Zerun Li        added lines: 33056, removed lines: 13925, total lines: 19131
Zhongwei Zhang  added lines: 5128, removed lines: 2679, total lines: 2449
```

---

## Individual contribution self-evaluation

Following are individual contribution written by everyone.

1. **u7873779, Zhongwei Zhang**  I have 19% contribution, as follows: <br>

   - **Code Contribution in the final App**
     - Feature Message Backend - Package message: (https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/message?ref_type=heads)
     - Feature Message Firebase Repository Link: [https://fir-rtc-f9eab-default-rtdb.firebaseio.com](https://fir-rtc-f9eab-default-rtdb.firebaseio.com)
     - MVP Design Pattern -  class ChatContract: [Class ChatContract](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/message/turn/ChatContract.java)
     - Part Of Feature Message Frontend - [Class ChatActivity](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/message/view/activity/ChatActivity.java), [MessageActivity class](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/message/view/activity/MessageActivity.java?ref_type=heads) <br><br>
   - **Others**:
     - Report Writing.
      - Minute Madness presentation.
2. **u7832189, Jinrui Liu**  I have 20% contribution, as follows: <br>

- **Code Contribution in the final App**
  - Feature Search Backend - Package [search](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/search)
  - Factory Design Pattern - class [SearchEngineFactory](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/engine/SearchEngineFactory.java)
  - MVP Design Pattern -  class [SearchContract](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/SearchContract.java)
- **Others**:
  - Report Writing.

3. **u7905019, Ying Chang**  I have 20% contribution, as follows: <br>

- **Code Contribution in the final App**
  - Feature Login Backend - Package [authentication](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/authentication)
    For this part, I'm responsible the initial design, and this part was later refactored by Zerun Li.
  - MVP Design Pattern - class [AuthContract](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/tax/TaxContract.java)
  - Part of Feature UXUI - xml [activity_home](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/res/layout/activity_home.xml)
    - xml [activity_passport](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/res/layout/activity_passport.xml)
    - xml [activity_login](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/res/layout/activity_login.xml)
      Responsible for layout refactoring and standardization across the login page and the home page. I also made some minor adjustments to the layout of tax page.
  - Tax Backend and Frontend - Package [tax](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/tax)
    - xml [activity_tax](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/res/layout/activity_tax.xml)
      This module is responsible for showing and searching tax information, including filtering by buttons and querying. The backend logic is implemented in the `tax` package, while the frontend is designed in the `activity_tax.xml` layout file.
- **Others**:
  - Report Writing.
  - Minute Madness presentation.

4. **u80137365, Junling Yu**  I have 19% contribution, as follows: <br>

- **Code Contribution in the final App**
- Following Percentage of class and layout files are approximately calculated by the percentage of code lines in the java class from git history. For refactored packages, code lines in files before refactor(move between folders, rename) are taken into count.
  - UXUI rotate - xml layout [activity_passport](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout-land/activity_passport.xml)(100%), [fragment_home](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout-land/fragment_home.xml)(100%), class [ChatFragment](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/message/view/fragment/ChatFragment.java)(50%), [HomeActivity](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/main/view/activity/HomeActivity.java)(25%)
  - Login Frontend - class [AuthActivity](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/authentication/view/activity/AuthActivity.java)(95%), xml layout [activity_login](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/activity_login.xml)(30%)
  - Part of LoadShowData Frontend (in Passport Module) - class [PassportActivity](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/passport/view/activity/PassportActivity.java)(40%), [IDListViewAdapter](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/passport/view/adapter/IDListViewAdapter.java)(60%), xml layout [activity_passport](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/activity_passport.xml)(20%), [item_grid_id](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/item_grid_id.xml)(60%)
  - Part of P2P-DM Frontend - class [ChatAdapter](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/message/view/adapter/ChatAdapter.java)(50%), [MessageAdapter](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/message/view/adapter/MessageAdapter.java)(90%), [ChatFragment](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/message/view/fragment/ChatFragment.java)(50%), [ChatListFragment](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/message/view/fragment/ChatListFragment.java)(50%), xml layout [activity_chat](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/activity_chat.xml)(40%), [activity_message](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/activity_message.xml)(100%), [fragment_chat](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/fragment_chat.xml)(30%), [fragment_chat_list](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/fragment_chat_list.xml)(10%), [item_chat](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/item_chat.xml)(45%), [item_message](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/item_message.xml)(100%)
  - Part of DataProfile Frontend (deliver the initial version) - class [FullscreenImageActivity](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/profile/view/activity/FullscreenImageActivity.java)(50%), [ProfileFragment](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/profile/view/fragment/ProfileFragment.java)(30%), xml layout [activity_profile](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/activity_profile.xml)(25%), [activity_fullscreen_image](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/activity_fullscreen_image.xml)(60%), [fragment_profile](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/fragment_profile.xml)(25%)
  - Part of UI Feedback in Main Module - class [HomeActivity](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/main/view/activity/HomeActivity.java)(25%), [HomeFragment](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/java/com/pocketgov/main/view/fragment/HomeFragment.java)(5%), xml layout [activity_home](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/activity_home.xml)(30%), [fragment_home](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/main/app/src/main/res/layout/fragment_home.xml)(10%)
- **Code and App Design**
  - UI Design: At the early stage of the project, based on our project purpose, I design the functional modules required for the application and drafted the overall UI layout. I documented the functionality of each screen using Microsoft Word and utilized AI tools to generate part of the UI mockups (although the proposed color scheme was later revised and not adopted). For the remaining interfaces, I created hand-drawn sketches to visualize the application's layout and user flow.
- **Others**:
  - Report Writing.
  - Video features.mp4 Recording, editing, voice and subtitle.
  - Final check and refinement of project documents.

5.**u8014096, Zerun Li**  I have 22% contribution, as follows:

- **Code Contribution in the final App**
  - **Storage Middleware Module**: Handles requests for both structured and unstructured data, supporting operations such as create, read, update, and delete (CRUD).
  - **Storage Repository Module**: Structured data can be stored in structured file formats, supporting JSON and XML. Unstructured data storage is supported through local storage and object storage. For object storage, MinIO with the S3 protocol is used.
  - **Authentication Module**: Redesigned and redeveloped based on Ying Chang's modular approach to implement user uniqueness, user authentication, and user-associated data management.
  - **Main Module**: Follows interface design principles from mature apps like WeChat, implementing navigation logic based on a bottom navigation bar.
  - **Passport Module**: Supports UI-based search operations, AI-based consultations using passport data, role based page view for citizen or gov employee, and real-time data updates under simulated data streams.
  - **AIAssistant Module**: A surprise feature developed independently, supporting backends such as Huggingface and OpenAI-like protocols. Enables AI-based consultations based on passport content, with restrictions on unauthorized or inappropriate queries beyond the scope of passport data.
  - **Message Module**: Enhances UI design with a bubble-style chat interface and a conversation list featuring user avatars.
  - **Profile Module**: Improves UI design and allows users to customize their profile avatars.
  - **Util Module**: Provides the development of fundamental utility classes.
    Due to the extensive number of contributions, individual links are not listed here. Please refer directly to the project link for details. [Git Repo](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1)
- **Others**:
  - Team Management.
  - Development Planning.
  - Code Review.
  - Git Branch Management.
  - Development Assistant.
  - Report Writing.
  - Minute Madness presentation.

## Application Description

* PocketGov is a government service application targeting public service for individual person, it provides passport (and tax) related function, DM for Users.

### Problem Statement

The purpose of PocketGov is to provide a efficient access to government services for individuals, and managment abilities for government employee, and the bridge of communication between them, addressing issues such as inefficiency and poor communication in traditional service delivery. The app aims to enhance user experience and service efficiency through features like passport applications, tax services, and real-time messaging.

### Application Use Cases and/or Examples

Target user: Citizens

* A local resident, Ms. Li, has an urgent question about passport renewal requirements. She opens the PocketGov app and uses the DM feature to directly message the relevant government department. After getting the necessary information from the government's account, Ms. Li marks the conversation as resolved and gives positive feedback.
* Jessica checks the PocketGov app and sees that her passport has expired. She immediately submits a renewal application through the app. The process is efficient and convenient, with no need to visit a physical service center.
* Andy needs to file and pay her annual taxes. She checks her tax summary in PocketGov and quickly finds out how much she has already filed and how much is left to pay.

Target user: Government employees

* Lina is an officer at the Australian Passport Office. She opens PocketGov to quickly view expired passports and sends a message via the in-app chat to inform the citizen that they need to update their passport if they plan to travel abroad.
* Liu, a tax officer, receives a question from a citizen about deductible items. He checks the user's profile and replies directly through the PocketGov messaging system. The issue is resolved, and the conversation is logged for record-keeping.
* Arsit is a service representative. With PocketGov, she can now quickly respond to citizens' questions and guide them to the appropriate department if the issue falls outside her scope.

<hr>

### Application UML

pLease find the UML diagrams in the `uml` folder of the project repository.

> items/uml

[](https://)

<hr>

## Code Design and Decisions

This section elaborates on the project's architectural design at the code level, the implementation strategies for key modules and components, core technology selections, team collaboration conventions, and testing and debugging approaches.

**I. Overall Architectural Design**

This project adopted the Model-View-Presenter (MVP) design pattern for its overall architecture. After team discussion, we concluded that the MVP architecture, compared to the traditional Model-View-Controller (MVC) architecture, is better suited for the scale of our five-person graduate student group project, as well as the specific characteristics of Android platform and Java language development.

In Android development, the preference for the MVP pattern is primarily based on the following considerations:

1. **Clearer Separation of Responsibilities**:
   In MVC, direct dependencies might exist between the View and the Model (e.g., the View listening for changes in the Model), which can lead to the View containing some logic, thereby blurring its responsibilities. In MVP, the View is a passive entity that does not interact directly with the Model at all; all logic is concentrated in the Presenter, resulting in a more thorough separation of responsibilities. This design better adheres to the "Single Responsibility Principle."
2. **Better Suited for Android's Activity/Fragment Characteristics**:
   Android's Activities and Fragments, while serving as the View layer (responsible for UI presentation), are often misused by developers as Controllers (handling logic), leading to bloated and hard-to-maintain code. MVP, by introducing the Presenter, decouples logic from Activities/Fragments. Consequently, Activities/Fragments are solely responsible for UI display and forwarding user input, while the Presenter handles logic and data updates. This approach is more conducive to managing the lifecycle of Android components.
3. **Facilitates Unit Testing**:
   The Presenter in MVP is a plain Java/Kotlin class, independent of the Android framework (unlike Activities/Fragments), allowing it to be unit-tested женщине. In MVC, the Controller might be tightly coupled with the View (Activity/Fragment), making testing more difficult as it often requires an emulated Android environment.
4. **Decoupling and Maintainability**:
   MVP enforces decoupling between the View and the Model. The View only needs to implement an interface (e.g., a View interface), and the Presenter communicates with the View through this interface. This design allows for flexible replacement of View implementations (e.g., substituting with a Mock View for testing). MVC, due to potential direct interaction between View and Model, tends to have higher coupling, leading to poorer maintainability and extensibility.

Therefore, based on the aforementioned advantages, team member Zerun Li proposed adopting this design pattern at the project's outset, and it received unanimous agreement from the group members.

**II. Key Class and Component Design**

The project was modularized at the code level to achieve high cohesion and low coupling. The main modules and their design considerations are as follows:

1. **Storage Middleware (`storage`) and Storage Implementation (`repository`)**:
   The `storage` module acts as middleware, utilizing the Singleton pattern for shared use within the application. It encapsulates storage requests and serves as a data router, providing an in-application persistent data solution. It works in conjunction with the `repository` module, which implements the actual storage. The `repository` module applies the Factory design pattern to offer different storage solutions based on varying data types and conditions.
2. **Authentication (`authentication`)**:
   This module serves as the unified identity management core within the application. All in-app functionalities depend on the `authentication` module's authorization interfaces and identity-related information interfaces. It holds the user's unique identity information and, based on this, grants different capabilities to other classes for different identities.
3. **Profile (`profile`)**:
   Manages user profile information.
4. **Message (`message`)**:
   Responsible for in-app message passing and data exchange functionalities.
5. **Search (`search`)**:
   Provides in-app content search and retrieval capabilities.
6. **AI Assistant (`aiassitant`)**:
   As a special feature of this project, the `aiassitant` module also employs the Factory pattern, allowing flexible switching of AI service providers under different conditions to offer intelligent assistance.
7. **Passport (`passport`)**:
   This module is the primary business logic class within the application, used for managing user passport information. It not only depends on the `authentication` module for identity verification but also utilizes the `search` module for in-app information retrieval and integrates the `aiassitant` module to provide AI-powered auxiliary inquiry services. And it's shows different UI for different user roles, citizen or government employee. Citizens can only view their own passport information, while government employees can view all citizens' passport information.
8. **Main (`main`)**:
   As the main UI logic management module, the `main` module uses a bottom navigation bar to switch between different Fragments, facilitating efficient navigation for users across multiple functional areas.
9. **Utility (`util`)**:
   This module provides application-level utility classes, such as a text-based UUID (Universally Unique Identifier) generator.

**III. Key Technology Decisions**

1. **Development Language**:
   This project strictly adhered to requirements by using Java as the primary development language.
2. **User Interface (UI) Implementation**:
   In the main interface design, we employed a single Activity as the base container. This Activity solely comprises a bottom navigation bar and a top blank content area. Buttons on the navigation bar are used to switch between different Fragments, which are displayed in the top blank area. The base Activity manages the lifecycle of these Fragments and optimizes UI responsiveness through strategies like lazy loading and memory residency to enhance user experience.
3. **Core Libraries and Tools Selection**:
   To facilitate efficient project implementation, we selected a range of mature libraries and tools, including:

   * **MinIO**: An object storage system supporting HTTP/S3 protocol access, licensed under the GNU Affero General Public License v3.0 (AGPLv3) (details regarding the license will be elaborated in a subsequent section on licenses). MinIO is used in the project for implementing remote persistent data storage.
   * **Gson**: An open-source Java library developed by Google, used for efficient serialization and deserialization between Java objects and JSON data.
   * **Simple XML Framework**: A high-performance XML serialization and configuration framework for Java. Gson and Simple XML Framework are primarily used for converting between structured data and file content.
   * **Spring Security Crypto**: A cryptography library implementation provided by the Spring Framework, based on the bcrypt algorithm, used to enhance data security.
   * **Firebase**: A mobile and web application development platform provided by Google. The `message` module in this project utilizes Firebase for data exchange and persistence.

**IV. Code Style and Team Collaboration Conventions**

1. **Code Conventions**:
   To ensure code quality and team collaboration efficiency, we adhered to unified and standardized Java development conventions. We primarily referenced the *Alibaba Java Coding Guidelines* and combined them with standard Java development rules. During the project's finalization phase, we utilized the built-in code formalization tools in JetBrains IDEs to perform code cleaning and formatting.
2. **Git Version Control**:
   The project had clear module planning from its inception, based on which a standardized Git management strategy was implemented. We branched off a `dev` (development) branch from the `main` branch for daily development. Subsequently, multiple feature branches were created from the `dev` branch, including `feature/storage`, `feature/login`, `feature/search`, `feature/ui`, and `feature/message`, with a `feature/tax` branch added later in the project according to requirements. Each team member conducted individual development on their respective feature branches. After making significant changes or achieving milestones, their work was merged into the `dev` branch. During the project delivery phase, the stable code from the `dev` branch was then merged into the `main` branch. Furthermore, we established detailed specifications for Git commit messages and provided a guiding document for Git usage, details of which can be found in the `git_guidelines.md` file in the project repository.

**V. Testing and Debugging**

1. **Unit Testing**:
   We conducted unit tests for the main modules of the project, covering core modules such as `aiassitant`, `authentication`, `message`, `repository`, and `search`. The testing process utilized the JUnit testing framework, MinIO (for simulating storage environment interactions), and Android testing-related tools.
2. **Debugging Strategy**:
   During the programming phase, we incorporated detailed logging (Log) at critical steps in the code. Real-time debugging and status output can be performed using Android's Logcat tool. When you run the application, you can observe the project's operational status via Logcat, including but not limited to: the initialization status of the program, modules, and configuration files; results of data interactions and potential error messages from the storage module; monitoring of output content from the AI module; and information related to the search functionality. All major modules are covered by corresponding log messages, allowing you to observe the real-time running status of the program during testing.
   The specific testing content, such as for the `search` section, will be detailed according to the specific descriptions provided below.

---

### Search

#### Grammar

```
    <final>    ::= <sort> <exp> | <exp> <sort> | <exp>
    <exp>      ::= <term> | <term> AND <term> | <term> OR <term>
    <term>     ::= <keyword> | <tag> | <time> | (<exp>)
    <sort>     ::= #asc+<field> | #desc+<field>
    <keyword>  ::= <string>
    <tag>      ::= #<string>
    <time>     ::= @<date> | @<date>+<field>
    <field>    ::= <string>
    <date>     ::= <year> | <year>-<month> | <year>-<month>-<day>
    <year>     ::= <digit><digit><digit><digit>
    <month>    ::= 0<nonzero> | <nonzero> | 10 | 11 | 12
    <day>      ::= 0<nonzero> | <nonzero> | 10 | 11 | 12 | 13 | 14 | 15 | 16 | 17 | 18 | 19 | 20 | 21 | 22 | 23 | 24 | 25 | 26 | 27 | 28 | 29 | 30 | 31
    <nonzero>  ::= 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9
    <digit>    ::= 0 | <nonzero>
    <string>   ::= <letter> <string> | <letter>
    <letter>   ::= [a-zA-Z0-9_]
```

#### Tokenizers and Parsers

- [Tokenizer](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Tokenizer.java):

  - Implemented in `Tokenizer.java` to convert query strings into `Token` objects.
  - **Logical Operators:** Supports both symbol-based (`&`, `|`) and word-based (`and`, `or`) logical operators. Users can input any of these four options interchangeably. If no logical operator is specified between terms, the tokenizer **defaults to `AND`**, treating consecutive terms as conjunctive conditions. If the user inputs **two consecutive logical operators**, the tokenizer **defaults to the first operator**, ensuring consistent logical evaluation.
  - **Keywords and Tags:** Identifies keywords and tags such as `#expired`.
  - **Time:** Processes time values in formats like `@2025`, `@2025-5-05+expiryDate`. Both month and day can be in single (`5`) or double-digit (`05`) format. Additionally, fields can be appended (e.g., `+expiryDate`) to limit the search to a specific field, or omitted to search across all time fields. If any segment of the date (year, month, day) is **out of the valid range**, the tokenizer will **skip that segment and only process the valid parts**. For example, `@2024-888` will only search for the year `2024`, ignoring the invalid month `888`.
  - **Sorting:** Supports sorting directives like `#asc+firstname` and `#desc+expiryDate`, allowing users to sort query results in ascending or descending order based on a specific field.
  - **Parentheses:** Handles nested logical expressions using parentheses `( ... )`, ensuring proper precedence and grouping. If the user inputs an **incorrect number of parentheses** or omits them entirely, the tokenizer will apply a **right-to-left precedence order**, interpreting nested expressions in reverse order to maintain logical consistency.
  - **Case Insensitivity:** The tokenizer is designed to be **case-insensitive**, allowing inputs like `AND`, `and`, `Or`, `or` to be processed uniformly.
  - **Fuzzy Matching:** Implements fuzzy matching using the [Levenshtein Distance Algorithm](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/util/LevenshteinDistanceUtil.java), allowing partially incorrect or misspelled terms to be accurately identified and processed.
- [Parser](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Parser.java):

  - Implemented in `Parser.java` as a recursive descent parser.
  - Converts token streams into hierarchical expression trees.
  - Handles nested logical expressions and sorting directives, ensuring precedence and associativity.
  - The parser structure is modular, allowing independent expansion of data types.

#### FieldAccessor

- [SearchFieldAccessor](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/accessor/SearchFieldAccessor.java):
  - Implemented as a generic interface for accessing specific fields of data model objects dynamically.
  - Defines methods for retrieving field accessors as functional interfaces (`Function<T, String>`), promoting flexibility in query processing.
  - Supports multiple data models through type parameterization, allowing the same interface to handle various data structures.
  - Centralizes field access logic, ensuring a unified access pattern across all data models, reducing code duplication.
  - Provides the foundation for implementing specific field accessors (`PassportFieldAccessor`), promoting modular and reusable design.
  - Facilitates the integration with the `SearchEngineFactory`, allowing new data models to be easily added and accessed through specific field accessors, enhancing the extensibility of the search engine.
- [PassportFieldAccessor](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/accessor/PassportFieldAccessor.java):
  - Implements `SearchFieldAccessor` for the `PassportInfo` data model, providing access to key fields (`firstName`, `lastName`, `expiryDate`).
  - Defines specific field getters as `Function<PassportInfo, String>` mappings, allowing dynamic field retrieval during query evaluation.
  - Encapsulates field access logic within a single class, ensuring consistent access patterns and reducing direct dependencies on `PassportInfo`.
  - Facilitates query processing by allowing field-based sorting and filtering through a unified access interface.
  - Adheres to the Strategy Pattern, treating each field accessor as a distinct functional strategy, enabling flexible and modular query construction.
- [TaxFieldAccessor](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/accessor/TaxFieldAccessor.java):
  - Implements `SearchFieldAccessor` for the `TaxInfo` data model, providing access to key fields (`Name`, `Year`).

<hr>

### Data Structures

1. *ArrayList*

   * *Objective: used for storing `Token` objects during the tokenization process for the search feature.*
   * *Code Locations: defined in [Class Tokenizer, lines 73](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Tokenizer.java#L73); processed using [Class Tokenizer, method tokenizeAll](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Tokenizer.java#L113) and [Class Tokenizer, method getTokens](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Tokenizer.java#L88)*
   * *Reasons:*
     * *ArrayList provides dynamic resizing, allowing efficient addition of tokens as they are generated during tokenization.*
     * *Sequential access is achieved in linear time O(n), making it suitable for processing tokens in order during parsing and evaluation.*
     * *Unlike LinkedList, ArrayList has lower memory overhead and better cache locality, optimizing performance for read-heavy operations.*
     * *The predictable iteration order ensures consistent token processing, aligning with the logical flow of parsing where tokens are processed in the order they are generated.*
2. *BTree*

   * *Objective: used for representing the hierarchical structure of expressions during parsing in the search module.*
   * *Code Locations: defined in [AndExp.java, lines 29](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/exp/AndExp.java#L29) and [OrExp.java ,lines 29](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/exp/OrExp.java#L29); processed using [class Parser, method parseExp](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Parser.java#L126)*
   * *Reasons:*
     * *The tree structure allows hierarchical representation of logical operations (`AND`, `OR`) and nested expressions, enabling recursive parsing and evaluation.*
     * *Each node in the tree is an `Exp` object, representing a logical or value-based expression, such as `ValueExp`, `AndExp`, or `OrExp`.*
     * *The tree structure maintains logical grouping, ensuring that nested expressions are evaluated in the correct order, preserving operator precedence.*
     * *By using a tree, the parser can traverse nodes to evaluate logical conditions, apply sorting directives, and handle nested expressions efficiently.*
3. *HashMap*

   * *Objective: Used for storing user chat records and unread message counts.*
   * *Code Locations: defined in [Class MessageToMapForFirebase](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/turn/util/MessageToMapForFirebase.java) and [Class RelayClient](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/turn/network/RelayClient.java); processed using [sendMessage(MessageDTO messageDTO), lines 71](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/turn/network/RelayClient.javaL71)*
   * *Reasons:*
     * *Provides fast key-value lookups with O(1) time complexity.*
     * *Ideal for mapping user IDs to their corresponding chat data.*
     * *Facilitates efficient retrieval of chat history and sending messages.*
4. *Set*

   * *Objective:* Used for storing and validating unique fields, tags, and keywords in the search module, ensuring no duplicates and enabling fast lookups.
   * *Code Locations:* Defined in [`ValidDictionary.java`](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/util/ValidDictionary.java); processed using the `getValidFields()`, `getValidTags()`, and `getValidKeywords()` methods.
   * *Reasons:*
     * *Ensures data uniqueness, preventing duplicate field names, tags, or keywords during parsing and validation.*
     * *Provides O(n) time complexity for sequential access.*
     * *Facilitates membership checks for keywords, allowing efficient implementation of fuzzy matching and keyword correction.*
     * *Maintains data integrity by enforcing immutability, ensuring that the dictionary content remains unchanged after construction.*
     * *Reduces memory overhead compared to lists by storing only unique values, optimizing space usage for large datasets.*

<hr>

### Design Patterns

1. *MVP Pattern*

   * *Objective: Decouples the frontend and backend logic, making the codebase more modular and testable.*
   * *Code Locations: defined in [Class ChatContract](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/turn/ChatContract.java) and  [Class ChatPresenter](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/turn/presenter/ChatPresenter.java) ,  [Class MessageActivity](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/view/activity/ChatActivity.java), [Class ChatActivity](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/view/activity/MessageActivity.java)  ;
   * *Reasons:*
     * *Facilitates unit testing by isolating the View and Presenter.*
     * *Improves maintainability by separating concerns between UI and business logic.*
     * *Allows for easier mocking of dependencies during testing.*
2. *Observer Pattern*

   * *Objective: Used for observing changes in chat messages and notifying the presenter to update the UI.*
   * *Code Locations: Defined in [Class ChatPresenter, methods onMessageReceived(), onMessageUpdated()](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/turn/presenter/ChatPresenter.java) and [Class MessageReceiveService, method handleMessage()](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/turn/service/MessageReceiveService.java#L112); processed using [MessageCallback interface](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/turn/callback/MessageCallback.java).*
   * *Reasons:*
   * *Ensures real-time updates to the UI when new messages are received or existing messages are modified.*
   * *Decouples the message handling logic from the UI logic, improving maintainability and testability.*
3. *Factory Pattern*

   * *Objective: used for storing `SearchEngine` for Search feature.*
   * *Code Locations: defined in [Class SearchEngineFactory](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/engine/SearchEngineFactory.java); processed using [SearchPresenter](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/presenter/SearchPresenter.java)*
   * *Reasons:*
     * *Centralizes object creation logic, ensuring consistency in the creation of `SearchEngine` instances.*
     * *Promotes loose coupling by hiding the implementation details of `SearchEngineImpl` from the client code.*
     * *Facilitates easy extension for new data models (e.g., `User`, `Transaction`) without modifying existing logic.*
     * *Improves code readability by providing named factory methods (`forPassport()`), making the API more intuitive.*
     * *Supports the Open/Closed Principle by allowing the addition of new data models without altering the factory structure.*

<hr>

### Others

None.
<br>

<hr>

## Implemented Features

Implemented features in this project are as follows.

### Basic Features

1. [LogIn]. The app must support user login functionality using existing credentials. User registration (sign-up) is not required.  (easy)

   * Code: [Authentication](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/authentication)
   * Link to the minio repo: https://minio.govease.zelanhome.com/browser/pocketgov-production-bucket/5f394af3-a5bd-3f7c-a898-5fc1d1aa8030, username: govease, password: goveaseAdmin
   * Description of your implementation: Users can input username and passwords and press login button to login. Users adopt a globally unified identity system, using their personal identification number as the index, check the implementation in [DataInitializer.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/3e683717cd5d05c24b0b47f1dfd324a3dd6fae90/app/src/main/java/com/pocketgov/init/DataInitializer.java). User authentication information is a series of structured file and using storage middleware to store as a XML file. The authentication module is responsible for managing user uniqueness, user authentication, and user-associated data management.
2. [DataFiles]. The application must utilize a dataset — either provided or created by the development team — where each entry represents a meaningful piece of information relevant to the app's functionality. The dataset must be stored in a structured format, consistent with the representations taught in the course (e.g., JSON, XML). It must include a minimum of 2,500 valid entries. (easy)

   * Link to the minio repo: https://minio.govease.zelanhome.com/browser/pocketgov-production-bucket/f0d58687-f64d-3d94-aa4f-045cb7ce10df, username: govease, password: goveaseAdmin
   * Description of your implementation: The json file we use to store passport data contains more that 2500 entries as project request. All passport data is link to authentication information, check the implementation in [DataInitializer.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/3e683717cd5d05c24b0b47f1dfd324a3dd6fae90/app/src/main/java/com/pocketgov/init/DataInitializer.java)
3. [LoadShowData]. The app must load and display data instances from the data set. Data must be retrieved from either a local file (e.g., JSON, XML) or Firebase. (easy)

   * Code: Load and display data implemented in [Passport Package](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/passport),
   * Retrieve data from minio implemented in [Storage Package](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/storage)
   * Convert json files into java objects implemented in [FileDataStorageRepository.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/3e683717cd5d05c24b0b47f1dfd324a3dd6fae90/app/src/main/java/com/pocketgov/repository/datastructured/file/FileDataStorageRepository.java)
   * Link to the minio repo: https://minio.govease.zelanhome.com/, username: govease, password: goveaseAdmin
   * Description of your implementation: The passport page load data from the json file, and display data into a list table form. The data is stored in a structured format, and the app can retrieve and display it using the storage middleware. The app uses a `RecyclerView` to display the data in a list format, with each item representing a passport entry.
4. [DataStream]. The app must simulate user interactions through data streams. These data streams must be used to feed the app so that when a user is logged in (or enters a specific activity), the data is loaded at regular time intervals and the app is updated automatically. (medium)

   * Code: Load at regular interval implemented in[PassportActivity](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/passport/view/activity/PassportActivity).
   * Link to the minio repo: https://minio.govease.zelanhome.com/, username: govease, password: goveaseAdmin
   * Description of your implementation: In the passport page, data in the passport list will update regularly after user enter the page. The app uses a `Handler` to schedule periodic updates, ensuring that the displayed data remains current. The update interval is set to 5 seconds, but this can be adjusted as needed. The app create the latest data and send storage resquest to storage middleware and refreshes the UI accordingly.
5. [Search]. The app must allow users to search for information. Based on the user's input, adhering to pre-defined grammar(s), a query processor must interpret the input and retrieve relevant information matching the user's query. The implementation of this functionality should align with the app's theme. The application must incorporate a tokenizer and parser utilizing a formal grammar created specifically for this purpose. (medium)

   * Code: [Search](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/search)
   * Description of your implementation: When users type a keyword or label and press the search button, the search function will return the result, and the displayed passport list will update according to the result. More details are in the [search section](#Search).
6. [UXUI]. The app must maintain a consistent design language throughout, including colors, fonts, and UI element styles, to provide a cohesive user experience. The app must also handle orientation changes (portrait to landscape and vice versa) gracefully, ensuring that the layout adjusts appropriately. (easy)

   * Code: [res directory](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/res).
   * Description of your implementation: The app maintains a consistent design language using a gray background with blue accents. For some pages, layout-land xml files are used to rearrange components for better display in landscape mode.
7. [UIFeedback]. The UI must provide clear and informative feedback for user actions, including error messages to guide users effectively. (easy)

   * Code: [Package View in most parent packages](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/authentication/view), (https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/main/view), etc.
   * Description of your implementation: This app provides UI feedback like switch to certain page when user cilcks a function button. It also pops up useful messages. When you log in and uses the wrong account information, it will pop up wrong password or invalid account. When you do search, it will pop up the number of items found.
     <br>

### Custom Features

Feature Category: Peer to Peer Messaging <br>

1. [P2P-DM]. The app must provide users with the ability to send direct, private messages to each other. (hard)

   * Code: [Package message](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/message)
   * Description of your implementation: Users can view existing chats they have created and initiate a new chat by entering the receiver's ID. The chat interface supports real-time messaging and displays the chat history for better user experience. <br>
     <br>

Feature Category: Search-related features <br>

2. [Search-Invalid]. The search functionality must not only provide results for valid search queries (extension of the basic [Search] feature) but also process and correctly handle partially invalid search queries, returning meaningful results. Refer to the Feature Request Example for further explanation of this feature. (medium)

- **Code:**
  - Implemented in [Tokenizer.java, methods `tokenizeAll`](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Tokenizer.java#L113)
  - Fuzzy matching logic implemented in [Class LevenshteinDistanceUtil](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/util/LevenshteinDistanceUtil.java)
- **Description of Implementation:**
  - The `Tokenizer` class applies the **Levenshtein Distance algorithm** during tokenization to detect and correct partially invalid keywords.
  - If a token is invalid but closely matches a known keyword or tag or field, the search engine replaces the invalid token with the closest valid keyword, maintaining query robustness.
  - In addition to fuzzy matching, the `Tokenizer` also detects and filters out various invalid user inputs, such as consecutive logical operators, unmatched parentheses, and invalid date formats. (Refer to the Tokenizer section for detailed error handling mechanisms.)

3. [Search-Filter]. The app must provide functionality to sort and filter a list of items returned from searches using appropriate UI components. (easy)

   - **Code:**
     - Sorting logic implemented in [SearchEngine.java, method `search`](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/engine/SearchEngine.java#L75)
     - Sorting and filtering applied in [SearchEngineImpl.java, lines l98](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/engine/SearchEngineImpl.java#L98)
     - Filtering logic implemented in [Class Tokenizer](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Tokenizer.java) and [Class Parser](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Parser.java)
     - UI feedback implemented in [PassportActivity](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/passport/view/activity/PassportActivity.java)
   - **Description of Implementation:**
     - Sorting Directives: Sorting directives (`#asc+field` and `#desc+field`) are parsed during query processing and stored in the `sortField` and `sortDirection` attributes in the `Parser`.
     - Filtering Logic: Field-specific tokens (e.g., `#expired``@date+expiryDate`) are parsed to extract matching records, allowing users to apply dynamic filters to search results.
     - UI Integration: UI components provide sorting options and dynamic filters, allowing users to refine search results based on selected fields and conditions.
       <br><br>

Feature Category:Greater Data Usage, Handling and Sophistication <br>

4. [Data-Formats] The app must read data from local files in at least two different formats, such as JSON, XML, etc. (easy)

   * Code:
     * For structured data, storage module can store it to either Json file or XMl file, and the serialize and deserialize precess it implemented in [FileDataStorageRepository.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/3e683717cd5d05c24b0b47f1dfd324a3dd6fae90/app/src/main/java/com/pocketgov/repository/datastructured/file/FileDataStorageRepository.java), inside [datastructured module](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/repository/datastructured)
     * For unstructured data, storage module can handle almost all file types, and the upload and download process is implemented in [objectstorage module](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/repository/objectstorage)
   * Description of your implementation: To build a general-purpose storage module, we introduced the concept of a **storage abstraction layer**. A unified storage interaction API is defined within the application, allowing other modules to perform data read, write, update, and delete operations through an interface such as `storageRequest`. Whether the data is in file form or structured format, most data types and structures within the application can be persistently stored in a consistent manner, effectively decoupling the modules from the underlying storage implementation.
   * Link to the minio repo: https://minio.govease.zelanhome.com/browser/pocketgov-production-bucket/
   * username: govease, password: goveaseAdmin
     <br>
5. [Data-Profile] The app must include a Profile Page for users (or any relevant entity within your app's theme) that displays a media file, such as an image, animation (e.g., GIF), or video. (easy)

   * Code: Profile page implemented in [ProfileFragment](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/profile/view/fragment/ProfileFragment.java)
   * Avatar image download and update implemented in [FullscreenImageActivity](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/profile/view/activity/FullscreenImageActivity.java)
   * Description of your implementation: When user clicks the top left avatar button, or click the profile buttion on navigation bar at the bottom of the application, it will switch to the user profile page. In the profile page, you can see the user's avatar, username, real name, personal identity id and user identity type. When you click the avatar image in this profile page, you can enter the full screen image page, and download this avatar, or upload a new image as your avatar. <br>

<hr>

### Surprise Feature

- LLM Module: Modularity and Replace ability

  - The LLM module within the PocketGov application, known as aiassitant, is designed for modularity and replaceability using a combination of the Strategy and Factory design patterns.
    We define an IApiService interface, which establishes a clear contract for all AI model API interactions. This interface includes methods such as sendMessage(String message, ApiServiceFactory.ApiCallback callback) and sendMessageWithHistory(java.util.List<ChatMessage> messages, ApiServiceFactory.ApiCallback callback). Concrete classes, for example, HuggingFaceApiService, implement this IApiService interface, encapsulating the specific logic required to communicate with a particular LLM provider (e.g., Hugging Face, an OpenAI-compatible API).
    The ApiServiceFactory class is then responsible for instantiating and providing the appropriate IApiService implementation. The rest of the application interacts with the LLM through the IApiService interface, decoupled from the concrete implementation details.
  - Rationale for Design Pattern Choice:
    This "Strategy + Factory" design decouples LLM service selection from its usage within PocketGov. The IApiService interface provides a stable contract, enabling easy substitution or addition of different LLM providers (e.g., switching from Hugging Face to another service, or supporting multiple providers) by simply creating new implementations and updating the factory. The ApiServiceFactory centralizes the creation logic, enhancing modularity. This approach significantly improves maintainability and flexibility, allowing PocketGov to adapt to evolving LLM technologies or changing service requirements without major refactoring of the core application code, ensuring long-term viability and vendor independence.
- License Rationale for the PocketGov Prototype

  - The PocketGov Android application integrates third-party libraries that are uniformly released under the Apache License 2.0, with the sole exception of its object-storage component. By selecting the melkopisi/minio-java-android 8.5.5-android fork—explicitly retained under Apache 2.0 —our dependency stack remains permissive and patent-safe. Consequently, releasing PocketGov under Apache License 2.0 provides the optimal balance between compliance, transparency, and operational flexibility.
  - Apache 2.0 aligns with the Australian Digital Service Standard, which requires government digital services to "make source code open" while still permitting downstream proprietary enhancements. The license's explicit patent grant reduces intellectual-property exposure for both the commissioning agency and future integrators, an aspect absent from simpler MIT terms.
  - The application's use of Google Gemini 2.5 Flash via the Gemini API is governed by Google's API Terms and Gemini Additional Terms; these service contracts do not propagate software copyleft and therefore do not conflict with Apache 2.0. All user queries and large-language-model responses are transient and processed in accordance with agency data-handling policies.
  - In summary, Apache License 2.0 enables PocketGov to remain fully open source, ensures patent peace, simplifies third-party contribution, and accommodates the agency's need for long-term vendor independence without imposing the reciprocal obligations inherent in strong-copyleft licenses such as the AGPL.
- Primary Ethical Concern and Discussion

  - A primary ethical concern with using an LLM in PocketGov, a government service application handling public information, is the accuracy and reliability of the information provided, and the potential for misinformation.
  - LLMs can generate "hallucinations"—plausible but incorrect information. In a government context, inaccurate advice on critical services like passport renewals or tax information could directly harm citizens, waste public resources, and erode trust in public institutions. This contravenes fundamental ethical principles, such as those in the IEEE Code of Ethics, which emphasizes (1) holding paramount "the safety, health, and welfare of the public," and (7) being "honest and realistic in stating claims or estimates based on available data."
    While our prompt engineering (e.g., "Strictly answer questions based ONLY on the following background information...") is a crucial first step to constrain the LLM, it must be complemented by:
    Clear disclaimers: Informing users that content is AI-generated and may contain errors, advising verification for critical information.
    Continuous monitoring and evaluation: Regularly reviewing model performance and user feedback.
    Human intervention: Ensuring government employees make final decisions on sensitive or complex matters, with the LLM serving as an assistant.

## Testing Summary

1. Tests for Search

- **Code**: [LevenshteinDistanceUtilTest Class, entire file](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/test/java/pocketgov/search/LevenshteinDistanceUtilTest.java) for the [LevenshteinDistanceUtil Class, entire file](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/search/util/LevenshteinDistanceUtil.java)
- **Number of test cases**: 10
- **Code coverage**:

  - Class Coverage: 100%
  - Method Coverage: 100%
  - Line Coverage: 100%
  - Branch Coverage: 100%
- **Types of tests created and descriptions**:
  Unit tests.
  10 test cases for the `LevenshteinDistanceUtil` class, including test cases for the `getDistance()` method and `getSimilarity()` method.
- **Code**: [ParserTest  Class, entire file]() for the [Parser Class, entire file]()
- **Number of test cases**: 11
- **Code coverage**:

  - Class Coverage: 50%
  - Method Coverage: 85%
  - Line Coverage: 88%
  - Branch Coverage: 75%
- **Types of tests created and descriptions**:
  Unit tests.
  10 test cases for the `Parser` class, including test cases for the `parse()` method and `getTokens()` method.
- **Code**: [SearchEngineTest Class, entire file](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/test/java/pocketgov/search/SearchEngineTest.java) for the [SearchEngine Class, entire file](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/search/model/engine/SearchEngineImpl.java)
- **Number of test cases**: 9
- **Code coverage**:

  - Class Coverage: 100%
  - Method Coverage: 66%
  - Line Coverage: 90%
  - Branch Coverage: 75%
- **Types of tests created and descriptions**:
  Unit tests.
  9 test cases for the `SearchEngine` class, including test cases for the `search()` method and `getSearchResult()` method.
- **Code**: [TokenizerTest Class, entire file]() for the [Tokenizer Class, entire file]()
- **Number of test cases**: 18
- **Code coverage**:

  - Class Coverage: 100%
  - Method Coverage: 100%
  - Line Coverage: 93%
  - Branch Coverage: 86%
- **Types of tests created and descriptions**:
  Unit tests.
  18 test cases for the `Tokenizer` class, including test cases for the `tokenize()` method and `getTokens()` method.

2. **Tests for P2P-DM**

- **Code**: [MessageRepositoryTest Class, entire file](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/test/java/pocketgov/message/MessageRepositoryTest.java) for the [MessageRepository Class, entire file](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/turn/repository/MessageRepository.java)
- **Number of test cases**: 5
- **Code coverage**:

  - Class Coverage: 100%
  - Method Coverage: 75%
  - Line Coverage: 74%
  - Branch Coverage: 50%
- **Types of tests created and descriptions**:
  Unit tests.
  5 test cases for the `MessageRepository` class, including test cases for the `getMessageList()` method, `getMessageById()` method, and `sendMessage()` method.
  The test cases cover both positive and negative scenarios, ensuring that the methods behave as expected under different conditions.
- Code: [ChatPresenterTest Class, entire file](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/test/java/pocketgov/message/ChatPresenterTest.java) for the [ChatPresenter Class, entire file](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/turn/presenter/ChatPresenter.java)
- *Number of test cases: 5*
- *Code coverage*：

  - Class Coverage: 66%
  - Method Coverage: 44%
  - Line Coverage: 38%
  - Branch Coverage: 27%
- **Types of tests created and descriptions**:
  Unit tests.
  5 test cases for the `ChatPresenter` class, including test cases for the `onSendMessage()` method, `onReceiveMessage()` method, and `onError()` method.
- Code: [IdEncodeAndDecodeTest Class, entire file](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/test/java/pocketgov/message/util/IdEncodeAndDecodeTest.java) for the [IdEncodeAndDecode Class, entire file](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/turn/util/IdEncodeAndDecode.java)

  - *Number of test cases: 6*
  - *Code coverage*：
    - Class Coverage: 100%
    - Method Coverage: 100%
    - Line Coverage: 100%
    - Branch Coverage: 66%
  - **Types of tests created and descriptions**:
    Unit tests.
    6 test cases for the `IdEncodeAndDecode` class, including test cases for the `encodeId()` method and `decodeId()` method.
- Code: [ChatIdGeneratorTest Class, entire file](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/test/java/pocketgov/message/util/ChatIdGeneratorTest.java) for the [ChatIdGenerator Class, entire file](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/feature/message/app/src/main/java/com/pocketgov/message/turn/util/ChatIdGenerator.java)

  - *Number of test cases: 6*
  - *Code coverage*：
    - Class Coverage: 100%
    - Method Coverage: 75%
    - Line Coverage: 66%
    - Branch Coverage: 75%
  - **Types of tests created and descriptions**:
    Unit tests.
    6 test cases for the `ChatIdGeneratorTest` class, including test cases for the `generateChatId()` method and `generateMessageId()` method.

3. **Tests for AIAssistant**

- **Code**: [ChatMessageTest.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/test/java/pocketgov/aiassitant/model/ChatMessageTest.java) for the [ChatMessage.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/aiassitant/model/ChatMessage.java)
- **Number of test cases**: 3
- *Code coverage*:
  - Class Coverage: 100%
  - Method Coverage: 100%
  - Line Coverage: 95%
  - Branch Coverage: 90%

- **Types of tests created and descriptions**:
  Unit tests.
  3 test cases for the `ChatMessage` class, including test cases for creating user and AI messages, and verifying message properties using the custom constructor.

4. **Tests for Authentication**

- **Code**: [AuthenticationTest.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/test/java/pocketgov/authentication/model/AuthenticationTest.java) for the [Authentication.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/authentication/model/Authentication.java)
- **Number of test cases**: 12
- **Code coverage**:
  - Class Coverage: 100%
  - Method Coverage: 95%
  - Line Coverage: 90%
  - Branch Coverage: 85%
- **Types of tests created and descriptions**:
  Unit tests.
  12 test cases for the `Authentication` class, covering functionalities like user authentication, login/logout, user management, and storage operations.

- **Code**: [UserTest.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/test/java/pocketgov/authentication/model/UserTest.java) for the [User.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/authentication/model/User.java)
- **Number of test cases**: 20
- **Code coverage**:
  - Class Coverage: 100%
  - Method Coverage: 100%
  - Line Coverage: 95%
  - Branch Coverage: 90%
- **Types of tests created and descriptions**:
  Unit tests.
  20 test cases for the `User` class, including tests for user properties, credentials management, equality comparison, and toString method.

- **Code**: [CredentialTest.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/test/java/pocketgov/authentication/model/CredentialTest.java) for the [Credential.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/authentication/model/Credential.java)
- **Number of test cases**: 15
- **Code coverage**:
  - Class Coverage: 100%
  - Method Coverage: 100%
  - Line Coverage: 95%
  - Branch Coverage: 90%
- **Types of tests created and descriptions**:
  Unit tests.
  15 test cases for the `Credential` class, covering password hashing, validation, username handling, and security considerations.

- **Code**: [AuthPresenterTest.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/test/java/pocketgov/authentication/presenter/AuthPresenterTest.java) for the [AuthPresenter.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/authentication/presenter/AuthPresenter.java)
- **Number of test cases**: 8
- **Code coverage**:
  - Class Coverage: 100%
  - Method Coverage: 90%
  - Line Coverage: 85%
  - Branch Coverage: 80%
- **Types of tests created and descriptions**:
  Unit tests.
  8 test cases for the `AuthPresenter` class, focusing on login logic, view interactions, error handling, and integration with real dependencies.

5. **Tests for Repository**

- **Code**: [FileDataStorageRepositoryTest.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/test/java/pocketgov/repository/datastructured/file/FileDataStorageRepositoryTest.java) for the [FileDataStorageRepository.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/repository/datastructured/file/FileDataStorageRepository.java)
- **Number of test cases**: 5
- **Code coverage**:
  - Class Coverage: 100%
  - Method Coverage: 85%
  - Line Coverage: 80%
  - Branch Coverage: 75%
- **Types of tests created and descriptions**:
  Unit tests.
  5 test cases for `FileDataStorageRepository`, including tests for CRUD operations with different data types (String, List, complex objects), and error handling scenarios.

- **Code**: [LocalStorageRepositoryTest.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/test/java/pocketgov/repository/objectstorage/local/LocalStorageRepositoryTest.java) for the [LocalStorageRepository.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/repository/objectstorage/local/LocalStorageRepository.java)
- **Number of test cases**: 6
- **Code coverage**:
  - Class Coverage: 100%
  - Method Coverage: 90%
  - Line Coverage: 85%
  - Branch Coverage: 80%
- **Types of tests created and descriptions**:
  Unit tests.
  6 test cases for `LocalStorageRepository`, covering file operations (save, load, delete), metadata management, and file existence checks.

- **Code**: [MinioStorageRepositoryTest.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/test/java/pocketgov/repository/objectstorage/minio/MinioStorageRepositoryTest.java) for the [MinioStorageRepository.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/repository/objectstorage/minio/MinioStorageRepository.java)
- **Number of test cases**: 6
- **Code coverage**:
  - Class Coverage: 100%
  - Method Coverage: 90%
  - Line Coverage: 85%
  - Branch Coverage: 80%
- **Types of tests created and descriptions**:
  Unit tests.
  6 test cases for `MinioStorageRepository`, testing MinIO object storage interactions including file operations, metadata updates, and error scenarios.

- **Code**: [FileTypeUtilTest.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/test/java/pocketgov/repository/util/FileTypeUtilTest.java) for the [FileTypeUtil.java](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/repository/util/FileTypeUtil.java)
- **Number of test cases**: 3
- **Code coverage**:
  - Class Coverage: 100%
  - Method Coverage: 100%
  - Line Coverage: 95%
  - Branch Coverage: 90%
- **Types of tests created and descriptions**:
  Unit tests.
  3 test cases for `FileTypeUtil`, focusing on file type identification from extensions, MIME types, and filenames, including edge cases.

<br> <hr>

## Summary of Known Errors and Bugs

1. *Bug 1:*

   - The current application does exhibit noticeable performance issues. Due to the absence of a backend server, all user authentication data must be downloaded during a cold start. Even after entering the main interface, additional program data still needs to be loaded, resulting in a brief period—about one second—during which the interface is unresponsive.I have implemented several performance optimizations, such as lazy loading, multithreaded data fetching, and loading animations. While these measures have alleviated the problem to some extent, they are not sufficient. Relying solely on object storage is clearly inadequate for a robust application. Code-level optimizations are also needed to ensure that the UI remains responsive during the loading process. There are undoubtedly more advanced optimization techniques to explore, and this is an area where I need to continue learning and improving.
2. *Bug 2:*

   - If the user exits the app from the passport list page, whether using Android back button, home or task, when he/she reopens the app, the login status will not be restored, and the user needs to login again. This is because we set user identity restrictions for the passport page, whenever someones opens passport page, a login user identity will be required, but currently we remove the status when exiting passport page. This may not be a serious problem, but we may do better.

<br> <hr>

## Team Management

### Meeting_Minutes

- [Team Meeting 1](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/items/2025-04-11-first-meeting.md)
- [Team Meeting 2](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/items/2025-04-15-second-meeting.md)
- [Team Meeting 3](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/items/2025-04-20-third-meeting.md)
- [Team Meeting 4](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/items/2025-05-01-forth-meeting.md)
- [Team Meeting 5](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/items/2025-05-02-fifth-meeting.md)

<hr>

### Conflict Resolution Protocol

1. **Team management process**

- Our team follows a centralized management process. Zerun Li is our team leader, he decides the overall structure of our project, and divides tasks into multiple modules, and we choose a designated part of the project. Each member is responsible for his/her own module to reduce potential conflicts. We hold regular meetings to track our process and to keep everyone aligned.

2. **Unexpected incidents and workload redistribution**

- When unexpected situations arise (e.g., illness or personal emergencies), the affected member is expected to promptly inform the Team Leader. The team will then hold a short meeting to re-discuss and adjust task allocations based on current capacity and project priorities. The impacted tasks will be reallocated accordingly, and the team will offer support to the member in difficulty, while striving to maintain the overall project timeline as closely as possible.

3. **Unreachable member and uncompleted tasks**

- If a feature cannot be fully completed by a checkpoint, we will prioritize the basic implementation of required features. The Team Leader help identify the essential scope to be completed before the checkpoint. We will also document incomplete areas for following improvements.

4. **Multiunderstanding of tasks**

- We will discuss our understanding in wechat(our communication channel) or hold an online meeting to discuss the problem. If we cannot reach a consensus, one or more of us will enquire the tutor or post on Ed for answer. The final direction will be based on the tutor's guidance to ensure alignment with expectations.
