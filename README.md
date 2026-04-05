# Course Prerequisites System (Java)

A graph-based console application developed for **CSC301: Data Structures and Algorithms** at **Abu Dhabi University** to model course prerequisites and help validate/plan course sequences.

## 🧠 Core Logic & Algorithms
- **Directed Graph (DAG)**: Models courses as nodes and prerequisites as directed edges.
- **Topological Sorting (Kahn’s Algorithm)**: Generates a valid chronological order for taking courses based on dependencies.
- **Cycle Detection (DFS)**: Detects circular dependencies that make a course plan impossible.
- **Course Recommendation Logic**: Determines the next eligible courses by validating completed coursework against prerequisite dependencies.
- **Prerequisite Traversal**: Retrieves all direct and indirect prerequisites using iterative DFS over dependency paths.

## 📋 Requirements
- **Java 22** (`javac` / `java`)

## 💻 How to Run (Terminal)

### Option A — compile and run (single folder, default package)
From the project root (where the `.java` files are):

```bash
javac *.java
java CoursePrerequisitesApp
```

### Option B — compile into an output folder
```bash
mkdir -p out
javac -d out *.java
java -cp out CoursePrerequisitesApp
```

## Usage
This is an **interactive console menu** program. Run it, then follow the on-screen prompts and enter the requested numbers/text in the terminal.

## ⚠️ Notes
- This repository is shared publicly as a portfolio/class-project reference. If you’re currently taking a similar course, please follow your course’s academic integrity policy.
