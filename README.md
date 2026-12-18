# Meetly

**Meetly** is a terminal-run desktop application for writing and organising meeting notes as a part of an OOP university project.

Users write notes and include keywords such as TODO, DUE, DECISION and COMPLETED. The application recognises these keywords as tags, highlights them, and categorises them accordingly.

- [System requirements](#system-requirements)
- [How to run](#how-to-run)
- [Navigating the app](#navigating-the-app)
- [UML Diagram](#uml-diagram)
- [Repo structure](#repo-structure)

## System requirements
1. [JDK 21](https://www.oracle.com/java/technologies/javase/jdk21-archive-downloads.html)

    Check your Java installation by opening a terminal and running:
    ```bash
    java -version
    javac -version
    ```
   Both commands should be available. If javac is missing, make sure that a JDK is installed rather than only a Java runtime. <br><br>

2. A laptop/ desktop.

## How to run
1. **Download the latest release version.**
   <br>
    Can be found in [Releases](https://github.com/Shrinidhi253/OOPP/releases). <br><br>

2. **Extract the downloaded `.zip` folder to your preferred directory**<br><br>

> [!TIP]
>
> Alternatively, you can also clone the repository by running<br>
> `git clone https://github.com/Shrinidhi253/OOPP.git` on your terminal  in your preferred directory.

3. **Open the directory where the code resides on your terminal**
    ```bash
    # go to the directory where you extracted the code.
    cd <path of the chosen directory>
    
    # go to the project folder
    cd OOPP
    
    # compile the application - successful compilation returns BUILD SUCCESS
    .\mvnw.cmd clean compile
    
    # run the application
    .\mvnw.cmd clean javafx:run   
    ```
> [!IMPORTANT]
>
> **Keep the terminal open while using the application.** <br>
> To end the session, close the application window. If necessary, press `Ctrl+C` in the terminal to stop the running process.

## Navigating the app
Once you have run the application successfully, you can click on the "?" icon to get help on how to use the app.
![img.png](src/main/java/org/group/oopp/note_editor/resources/help_view_screen.png)


## UML diagram
![uml.png](src/main/java/org/group/oopp/note_editor/resources/uml.png)


## Repo structure
| File/ Folder | Purpose |
| --------------- | ----------------------------------------------- |
| `src/`       | App source code, resources, tests |
| `pom.xml`    | Java version, dependencies, build configuration |
| `mvnw.cmd`  | Maven wrapper for windows|
| `mvnw`| Maven wrapper for macOS and Linux |
| `.mvn/wrapper/` | Maven wrapper configuration |

```tree
├── src/
    ├── main/
    |   └── java/
    |       └── org.group.oopp.note_editor/
    |           ├── controller/                 # controllers for buttons, keyboard shortcuts and the text area
    |           |   └── ....
    |           |
    |           ├── model/                      # main backend logic of the system
    |           |   ├── highlight/              # builds highlighted ranges from parsed segments
    |           |   |   └── ....
    |           |   |
    |           |   ├── loading/                # loads note lines from the active note or a directory
    |           |   |   └── ....
    |           |   |
    |           |   ├── parse/                  # parses the note text into tags and segments
    |           |   |   └── ....
    |           |   |
    |           |   ├── segment/                # segment classes representing words/tokens in a note
    |           |   |   └── ....
    |           |   |
    |           |   ├── tag/                    # tag value object and in-memory tag catalogue
    |           |   |   └── ....
    |           |   |
    |           |   ├── Note.java               # a single note and its parsed content
    |           |   ├── NoteLine.java           # a single line in a note, made of text segments
    |           |   ├── NoteListener.java       # listener interface for model observers
    |           |   └── TextModel.java          # shared model and change notifier
    |           |
    |           ├── persistence/
    |           |   ├── FileService.java        # handles reading/writing note files
    |           |   └── TagFileService.java     # handles reading/writing the tags file
    |           |
    |           ├── view/                       # javafx/ visual components and stylings
    |           |   ├── BoardView.java
    |           |   ├── EditorView.java
    |           |   ├── HelpView.java
    |           |   ├── ManageTagsView.java
    |           |   ├── SidebarView.java
    |           |   ├── TagRowsView.java
    |           |   ├── TagStyle.java
    |           |   └── ToolbarButtons.java
    |           |
    |           └── Main.java                   # app entry point. executable.
    |
    └── test/                                   # JUnit test files
        ....          
```



