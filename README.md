# Java File System Simulator

A command-line, in-memory file system simulator developed by a team of three female students for **ICS 202 – Data Structures and Algorithms** at KFUPM (December 2025). The application models a hierarchical file system and provides familiar shell-style commands for navigation, directory management, file content operations, and string searching.

## Features

- Create nested directories and files, navigate relative and absolute directory paths, and list contents.
- Write text into simulated files, delete files or directory subtrees, and display the directory tree.
- Recursively calculate directory storage usage.
- Search a file's content using the Knuth–Morris–Pratt (KMP) string matching algorithm.
- Interactive help and ANSI-colored terminal messages.

## Design

```mermaid
classDiagram
    Node <|-- Directory
    Node <|-- FileNode
    Directory "1" o-- "0..*" Node : children
    FileSystem --> Directory : manages root and current
    Main --> FileSystem : command dispatch
    Main --> Color
    FileSystem --> Color
```

| Class | Responsibility |
| --- | --- |
| `Node` | Abstract parent for files and directories; name and parent reference |
| `Directory` | Stores child nodes in a LinkedHashMap and computes subtree size |
| `FileNode` | Stores simulated file content and size |
| `FileSystem` | File operations, navigation, tree traversal, and KMP search |
| `Main` | Command parsing and interactive command loop |
| `Color` | ANSI terminal formatting |

## Data structures and algorithms

| Concept | Application |
| --- | --- |
| Inheritance and polymorphism | File and directory nodes share a common abstract interface |
| Composite design | Files and directories form a hierarchical tree |
| LinkedHashMap | Average O(1) lookup by name within a directory; preserves insertion order |
| Recursion | Directory-tree display and subtree size calculation |
| KMP | Pattern matching in O(n + m) time for text length n and pattern length m |

## Supported commands

| Command | Purpose |
| --- | --- |
| `pwd` | Display current directory |
| `ls` | List the current directory contents |
| `mkdir folder` / `mkdir -p path/to/folder` | Create directories |
| `cd folder` / `cd ..` / `cd /` | Navigate directories |
| `touch notes.txt 10` | Create or update a simulated file's size |
| `echo "hello java" > notes.txt` | Write text to a simulated file |
| `grep "java" notes.txt` | Search for text in a file using KMP |
| `rm notes.txt` / `rm -r folder` | Remove files or directory subtrees |
| `tree` | Display the hierarchy |
| `du` | Calculate total simulated size |
| `help` | Display available commands |
| `quit` / `exit` | Exit the program |

## Run locally

A Java JDK is required. The source has been successfully compiled and tested using OpenJDK 21. No external Java dependencies are needed.

From the repository root, open a terminal and run:

```bash
mkdir out
javac -encoding UTF-8 -d out src/Node.java src/Directory.java src/FileNode.java src/Color.java src/FileSystem.java src/Main.java
java -cp out Main
```

## Example session

```text
/$ mkdir -p projects/course
/$ cd projects/course
/projects/course$ touch notes.txt 10
/projects/course$ echo "hello java world" > notes.txt
/projects/course$ grep "java" notes.txt
Pattern "java" found in notes.txt.
/projects/course$ du
Total size: 16B
/projects/course$ cd /
/$ tree
.
└── projects/
    └── course/
        └── notes.txt (16B)
```

See the [demo commands](examples/demo-commands.txt) and [captured terminal output](examples/demo-output.txt) from a fresh source compilation and execution. The smoke test exercised nested directory creation, navigation, file creation and text writing, matching and non-matching KMP searches, listing, size calculation, tree traversal, non-recursive deletion protection, recursive removal and an invalid path. ANSI color codes were stripped in the saved transcript for readability. It is a demonstration, not an exhaustive automated test suite.

## Scope and limitations

The program simulates its own file system in memory; it does not modify the host operating system's files and does not persist data between sessions. The simulated size after `echo` is measured using Java string length, not an encoded byte count. The command set implements a small educational subset of shell operations.

## Attribution

Collaborative coursework by a team of three female students. The original Java source is unchanged; the README and demo transcript were prepared for the portfolio. Compiled files, IDE metadata, and the report containing personal identifiers were excluded. Publication is subject to team permission and course policies. No open-source license is granted by this repository.
