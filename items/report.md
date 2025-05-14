# [pocketgov] Report

The following is a report template to help your team successfully provide all the details necessary for your report in a structured and organised manner. Please give a straightforward and concise report that best demonstrates your project. Note that a good report will give a better impression of your project to the reviewers.


## Table of Contents

1. [Team Members and Roles](#team-members-and-roles)
2. [Summary of Individual Contributions](#summary-of-individual-contributions)
3. [Application Description](#application-description)
4. [Application UML](#application-uml)
5. [Application Design and Decisions](#application-design-and-decisions)
6. [Summary of Known Errors and Bugs](#summary-of-known-errors-and-bugs)
7. [Testing Summary](#testing-summary)
8. [Implemented Features](#implemented-features)
9. [Team Meetings](#team-meetings)
10. [Conflict Resolution Protocol](#conflict-resolution-protocol)

## Administrative

*Instruction: please place the CORRECT link to your firebase repository here (with comp21006442@gmail.com added as an Editor)*

- Firebase Repository Link: <insert-link-to-firebase-repository OR write "I do not use Firebase"> // TODO
   - Confirm: [x] I have already added comp21006442@gmail.com as a Editor to the Firebase project prior to due date.
- Two user accounts for markers' access are usable on the app's APK (do not change the username and password unless there are exceptional circumstances. Note that they are not real e-mail addresses in use):
   - Username: comp2100@anu.edu.au	Password: comp2100 [ ] // TODO: check if done
   - Username: comp6442@anu.edu.au	Password: comp6442 [ ] // TODO: check if done

## Team Members and Roles


| UID        |  Name  |                                Role |
|:-----------|:------:|------------------------------------:|
| [uid]      | [Zerun Li] | [Document & Form Module Developing] |
| [u7832189] | [Jinrui Liu] |          [Search Module Developing] |
| [uid]      | [Ying Chang] |   [User Identity Module Developing] |
| [uid]      | [Junling Yu] |              [UI Module Developing] |
| [u7873779] | [Zhongwei Zhang] |   [P2P Messaging Module Developing] |


## Summary of Individual Contributions


1. **u7873779, Zhongwei Zhang**  I have  % contribution, as follows: <br>
- **Code Contribution in the final App**
    - Feature Messahe - Package message: (https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/message?ref_type=heads)
    - MVP Design Pattern -  class ChatContract: [functionOne()](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/message/turn/ChatContract.java)
    - ... (any other contribution in the code, including UI and data files) ... [Student class](../src/path/to/class/Student.java), ..., etc.*, [LanguageTranslator class](../src/path/to/class/LanguageTranslator.java): function1(), function2(), ... <br><br>

2. **u7832189, Jinrui Liu**  I have % contribution, as follows: <br>
- **Code Contribution in the final App**
    - Feature Search - class Dummy: [Dummy.java](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java)
    - XYZ Design Pattern -  class AnotherClass: [functionOne()](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43), [function2()](the-URL)
    - ... (any other contribution in the code, including UI and data files) ... [Student class](../src/path/to/class/Student.java), ..., etc.*, [LanguageTranslator class](../src/path/to/class/LanguageTranslator.java): function1(), function2(), ... <br><br>

- **Code and App Design**
    - [What design patterns, data structures, did the involved member propose?]*
    - [UI Design. Specify what design did the involved member propose? What tools were used for the design?]* <br><br>

- **Others**: (only if significant and significantly different from an "average contribution")
    - [Report Writing?] [Slides preparation?]*
    - [You are welcome to provide anything that you consider as a contribution to the project or team.] e.g., APK, setups, firebase* <br><br>


## Application Description


*PocketGov is a government service application targetting public service for individual person and companies, it provides passport request, tax service, DM for staffs, searching TODO, 


### Problem Statement

*[Problem statement that defines the purpose of your App]*


### Application Use Cases and/or Examples

*Alex wants to shout out a Problem about tax policy
1. *Alex notices there is some problem about the tax policy
2. *He fing the staff who is handle tax policy
3. *Bella is the staff handling tax policy
4. *Alex send a DM to Bella about tax policy
5. *Bella response Alex about processing 
6. *tax issues is fixed



<hr> 

### Application UML

![ClassDiagramExample](media/_examples/ClassDiagramExample.png) <br>
*[Replace the above with a class diagram. You can look at how we have linked an image here as an example of how you can do it too.]*

<hr>

## Code Design and Decisions

Message
- The MVP pattern decouples the frontend and backend code, reducing overall code complexity.

- Interfaces are designed for the main classes to facilitate testing and the creation of mock classes.

- Other classes return data to the presenter through custom callbacks, avoiding direct calls.

- Chat and Message model is designed for data encapsulate

- Separate the Repository layer and Network layer to enhance architecture clarity and scalability.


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
  - **Logical Operators:** Supports both symbol-based (`&`, `|`) and word-based (`and`, `or`) logical operators. Users can input any of these four options interchangeably. If no logical operator is specified between terms, the tokenizer **defaults to `AND`**, treating consecutive terms as conjunctive conditions.
  - **Keywords and Tags:** Identifies keywords and tags such as `#expired`.
  - **Time:** Processes time values in formats like `@2025`, `@2025-5-05+expiryDate`. Both month and day can be in single (`5`) or double-digit (`05`) format. Additionally, fields can be appended (e.g., `+expiryDate`) to limit the search to a specific field, or omitted to search across all time fields.
  - **Sorting:** Supports sorting directives like `#asc+firstname` and `#desc+expiryDate`, allowing users to sort query results in ascending or descending order based on a specific field.
  - **Parentheses:** Handles nested logical expressions using parentheses `( ... )`, ensuring proper precedence and grouping. If the user inputs an **incorrect number of parentheses** or omits them entirely, the tokenizer will apply a **right-to-left precedence order**, interpreting nested expressions in reverse order to maintain logical consistency.
  - **Case Insensitivity:** The tokenizer is designed to be **case-insensitive**, allowing inputs like `AND`, `and`, `Or`, `or` to be processed uniformly.
  - Provides a modular preprocessing step, separating lexical analysis from parsing

- [Parser](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Parser.java):
  - Implemented in `Parser.java` as a recursive descent parser.
  - Converts token streams into hierarchical expression trees using the composite pattern.
  - Handles nested logical expressions and sorting directives, ensuring precedence and associativity.
  - Recursive descent parsing aligns naturally with the nested grammar structure, simplifying implementation.
  - The parser structure is modular, allowing independent expansion of data types.


#### Data Structures

1. *ArrayList*
   * *Objective: used for storing `Token` objects during the tokenization process for the search feature.*
   * *Code Locations: defined in [Class Tokenizer, lines 73](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Tokenizer.java#L73); processed using [Class Tokenizer, method tokenizeAll](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Tokenizer.java#L113) and [Class Tokenizer, method getTokens](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/parser/Tokenizer.java#L88)*
   * *Reasons:*
      * *ArrayList provides dynamic resizing, allowing efficient addition of tokens as they are generated during tokenization.*
      * *Random access is achieved in constant time O(1), making it suitable for sequential processing of tokens in parsing and evaluation.*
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



<hr>

### Design Patterns
*[What design patterns did your team utilise? Where and why?]*
1. *MVP Pattern*
    * *Objective: used for storing xxxx for xxx feature.*
    * *Code Locations: defined in [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and [class AnotherClass, lines l1-l2](url); processed using [dataStructureHandlerMethod](url) and ...
    * *Reasons:*
        * ...
2. *Factory Pattern*
   * *Objective: used for storing `SearchEngine` for Search feature.*
   * *Code Locations: defined in [Class SearchEngineFactory](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/model/engine/SearchEngineFactory.java); processed using [SearchPresenter](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/blob/dev/app/src/main/java/com/pocketgov/search/presenter/SearchPresenter.java)*
          * *Reasons:*
* *Centralizes object creation logic, ensuring consistency in the creation of `SearchEngine` instances.*
  * *Promotes loose coupling by hiding the implementation details of `SearchEngineImpl` from the client code.*
  * *Facilitates easy extension for new data models (e.g., `User`, `Transaction`) without modifying existing logic.*
  * *Improves code readability by providing named factory methods (`forPassport()`), making the API more intuitive.*
  * *Supports the Open/Closed Principle by allowing the addition of new data models without altering the factory structure.*
  
3. *Observer Pattern*
    * *Objective: used for storing xxxx for xxx feature.*
    * *Code Locations: defined in [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and [class AnotherClass, lines l1-l2](url); processed using [dataStructureHandlerMethod](url) and ...
    * *Reasons:*
        * ...
<hr>

### Parser

### <u>Grammar(s)</u>
*[How do you design the grammar? What are the advantages of your designs?]*
*If there are several grammars, list them all under this section and what they relate to.*

Production Rules:
```
    <Non-Terminal> ::= <some output>
    <Non-Terminal> ::= <some output>
```

### <u>Tokenizers and Parsers</u>

*[Where do you use tokenisers and parsers? How are they built? What are the advantages of the designs?]*

<hr>

### Others

*[What other design decisions have you made which you feel are relevant? Feel free to separate these into their own subheadings.]*

<br>
<hr>

## Implemented Features
*[What features have you implemented? where, how, and why?]* <br>
*List all features you have completed in their separate categories with their featureId. THe features must be one of the basic/custom features, or an approved feature from Voice Four Feature.*


### Basic Features
1. [LogIn]. Description of the feature ... (easy)
   * Code: [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and Class Y, ...
   * Description of feature: ... <br>
   * Description of your implementation: ... <br>

2. [DataFiles]. Description  ... ... (...)
   * Code to the Data File [users_interaction.json](link-to-file), [search-queries.xml](link-to-file), ...
   * Link to the Firebase repo: ...

3. ...
   <br>

### Custom Features
Feature Category: P2P <br>
1. [P2P Messaging].   (hard)
    * Code: [Package message](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/app/src/main/java/com/pocketgov/message) 
    * Description of your implementation: U <br>
      <br>

Feature Category: Privacy <br>
1. [Privacy-Request]. Description of the feature  (easy)
   * Code: [Class X, methods Z, Y](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and Class Y, ...
   * Description of your implementation: ... <br>
     <br>

2. [Privacy-Block]. Description ... ... (medium)
   ... ...
   <br><br>

Feature Category: Firebase Integration <br>
3. [FB-Auth] Description of the feature (easy)
   * Code: [Class X, entire file](https://gitlab.cecs.anu.edu.au/comp2100/group-project/ga-23s2/-/blob/main/items/media/_examples/Dummy.java#L22-43) and Class Y, ...
   * [Class B](../src/path/to/class/file.java#L30-85): methods A, B, C, lines of code: 30 to 85
   * Description of your implementation: ... <br>

<hr>

### Surprise Feature

*Instructions:*
- If implemented, explain how your solution addresses the task (any detail requirements will be released with the surprise feature specifications).
- State that "Surprise feature is not implemented" otherwise.

<br> <hr>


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

<br> <hr>



## Summary of Known Errors and Bugs

*[Where are the known errors and bugs? What consequences might they lead to?]*
*List all the known errors and bugs here. If we find bugs/errors that your team does not know of, it shows that your testing is not thorough.*

*Here is an example:*

1. *Bug 1:*
    - *A space bar (' ') in the sign in email will crash the application.*
    - ...

2. *Bug 2:*
3. ...
4. callbacks reasorce cleaning

<br> <hr>


## Team Management

### Meeting Minutes



- *[Team Meeting 1](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/items/meeting-minutes/2025-04-11-first-meeting.md)*
- [Team Meeting 2](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/items/meeting-minutes/2025-04-15-second-meeting.md)
- [Team Meeting 3](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/items/meeting-minutes/2025-04-20-third-meeting.md)
- [Team Meeting 4](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/items/meeting-minutes/2025-05-01-forth-meeting.md)
- [Team Meeting 5](https://gitlab.cecs.anu.edu.au/u8014096/gp-25s1/-/tree/dev/items/meeting-minutes/2025-05-10-fifth-meeting.md)


<hr>

### Conflict Resolution Protocol
*[Write a well defined protocol your team can use to handle conflicts. That is, if your group has problems, what is the procedure for reaching consensus or solving a problem?
(If you choose to make this an external document, link to it here)]*

*If your group has issues, how will your group reach consensus or solve the problem?*
*- e.g., if a member gets sick, what is the solution? Alternatively, what is your plan to mitigate the impact of unforeseen incidents for this 6-to-8-week project?*

This shall include an agreed procedure for situations including (but not limited to):
- A member is sick in the final week of the project.
- A member didn't complete the assigned task which should've been completed before the checkpoint, and the checkpoint is approaching.
- A member is unreachable (didn't respond messages in your agreed communication channels and emails in two days).
- The team have different understandings toward the requirement of the assignment.


