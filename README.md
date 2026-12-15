# Meetly

**Meetly** is a terminal-run desktop application for writing and organising meeting notes as a part of an OOP university project.

Users write notes and include keywords such as TODO, DUE, DECISION and COMPLETED. The application recognises these keywords as tags, highlights them, and categorises them accordingly.

- [System requirements](#system-requirements)
- [How to run](#how-to-run)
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
   > **Keep the terminal open while using the application.** <br>
   > To end the session, close the application window. If necessary, press `Ctrl+C` in the terminal to stop the running process.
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
    |           ├── controller/                 # java class files for button, keyboard and text area controls
    |           |    .....
    |           |
    |           ├── model/                      # main backend logics of the system
    |           |   ├── loading/                # logic for loading lines from notes
    |           |   |   ....
    |           |   ├── parse/                  # logic for parsing the notes text into segments
    |           |   |   ....
    |           |   ├── segment/                # text segment classes representing words/ tokens in the notes text
    |           |   |   ....
    |           |   |    
    |           |   ├── HighlightedPiece.java   # a single highlighted tag/keyword piece
    |           |   ├── Highlighter.java        # finds highlighted pieces in the segments
    |           |   ├── NoteLine.java           # a single line in the meeting note comprising of text segments
    |           |   ├── Tag.java                # stores all tag-words/ keywords
    |           |   ├── TempListener.java       # listener interface for model observers
    |           |   └── TextModel.java          # notifier for changes to the note text
    |           |   
    |           ├── persistence/                
    |           |   └── FileService.java        # handles reading/ writing to files.
    |           |
    |           ├── view/                       # javafx/ visual components and stylings.
    |           |   ....
    |           |   
    |           └── Main.java                   # app entry point. executable.
    |
    └── test/                                   # JUnit test files
        ....          
```



