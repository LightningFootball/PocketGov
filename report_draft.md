# Project Design Report Draft

## Overview

This report outlines the key design decisions, architectural structure, and data management strategies used in the project. The project adopts the **Model-View-Presenter (MVP)** design pattern, which decouples the application logic from the user interface, promoting a modular and maintainable codebase.

---

## Design Decisions

### 1. **MVP Architecture**

The project is structured using the **MVP (Model-View-Presenter)** architecture:

* **Model**: Manages data storage and business logic.
* **View**: Represents the UI components, receiving updates from the Presenter.
* **Presenter**: Acts as the intermediary, handling UI logic and data synchronization.

This design choice improves **separation of concerns**, making it easier to test individual components and maintain scalability as features are added.

### 2. **Storage Separation**

Data storage is designed with a **structured and unstructured** separation:

* **Structured Storage**: Handled by structured data models, managed through the `repository` package.
* **Unstructured Storage**: Handled by `MinIO` object storage for large files and raw documents.
* **Middleware (Storage Package)**: Acts as a bridge to determine the storage type based on data characteristics. This abstraction allows the application to seamlessly handle data across different storage types.

### 3. **Modular Package Design**

The project is divided into distinct modules for clarity and maintainability:

* **authentication**: Manages user login, session, and credential validation.
* **passport**: Handles user information and verification.
* **search**: Implements optimized search algorithms for data retrieval.
* **storage**: Manages both structured and unstructured data interaction.
* **ui**: Represents the graphical user interface, but it's integrated into each module right now.

Each module is self-contained, encapsulating its logic and dependencies to reduce coupling.

---

## Design Patterns

### 1. **Singleton Pattern**

The **Singleton Pattern** is applied for components that require a single instance throughout the application, such as:

* **Database Connections**
* **Configuration Loaders**
* **Storage Middleware Initialization**

This ensures resource efficiency and consistency during application runtime.

### 2. **Factory Pattern**

The **Factory Pattern** is employed for:

* **Object Creation**: Dynamic instantiation of different types of objects based on input parameters.
* **Search Trees**: Different search algorithms can be instantiated depending on the query complexity.

The factory pattern abstracts object creation, enabling loose coupling and enhancing scalability.

---

## Data Structures

### 1. **Search Trees**

* Utilized in the **search** module for efficient querying and data retrieval.
* Structures include:

    * **Trie**: For prefix-based search operations.
    * **B-Tree**: For range queries and sorted data access.

### 2. **HashMap and HashSet**

* Used extensively for **fast lookups** and **uniqueness checks**.
* Applied in authentication for session management and user validation.

