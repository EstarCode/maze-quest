<div align="center">

# 🎮 MazeQuest

**A Pac-Man inspired maze game demonstrating clean OOP architecture**

[![Java](https://img.shields.io/badge/Java-17+-orange?style=flat&logo=java)](https://openjdk.org/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](CONTRIBUTING.md)

[Features](#-features) • [Quick Start](#-quick-start) • [Architecture](#-architecture) • [Documentation](#-documentation) • [Testing](#-testing)

</div>

---

## 📖 Overview

MazeQuest is a text-based maze game featuring a player navigating through a maze while collecting items and avoiding ghost entities. This project showcases professional software engineering principles including **SOLID design patterns**, **clean architecture**, and **comprehensive testing**.

### Key Highlights

- 🏗️ **Clean Architecture** - Layered design with clear separation of concerns
- 🎯 **Strategy Pattern** - Pluggable movement behaviors for ghost entities
- 🧪 **40+ Unit Tests** - Comprehensive test coverage including robustness and solvability tests
- 🔄 **Deterministic Testing** - Reproducible game behavior with seed support
- 📦 **Zero Dependencies** - Pure Java implementation (tests require JUnit 4)

---

## ✨ Features

### Gameplay
- 🎮 **Player Control** - Navigate using WASD keys
- 👻 **Ghost Movement** - Chase and random movement strategies
- 💎 **Collectibles** - Coins (10 points) and gems (50 points)
- 🏆 **Win Condition** - Collect all items without getting caught
- 🔄 **Restart** - Quick restart functionality

### Technical
- 🧩 **Modular Design** - Clean package structure following Java conventions
- 🎲 **Configurable Strategies** - Level files specify ghost behaviors (C=chase, R=random, G=legacy)
- 🔬 **Testable** - Deterministic mode with seed support for reproducible testing
- 📊 **Performance** - Simulation mode runs 1,000+ games for statistical analysis

---

## 🚀 Quick Start

### Prerequisites

- **Java 17+** (JDK)
- **JUnit 4.13.2** and **Hamcrest 1.3** (for tests only)

### Installation

```bash
# Clone the repository
git clone https://github.com/EstarCode/maze-quest.git
cd maze-quest

# Compile the project
mkdir -p out
javac -d out $(find src -name "*.java")
```

### Run the Game

```bash
# Start playing with default level
java -cp out mazequest.console.ConsoleApp resources/level1.txt
```

### Controls

| Key | Action |
|-----|--------|
| `W` | Move Up |
| `A` | Move Left |
| `S` | Move Down |
| `D` | Move Right |
| `R` | Restart Level |
| `Q` | Quit Game |

---

## 🏛️ Architecture

### Package Structure

```
mazequest/
├── console/      # Text-based UI (Presentation Layer)
├── controller/   # Game rules and state management (Application Layer)
├── level/        # Level loading and validation (Infrastructure Layer)
├── model/        # Domain entities and game logic (Domain Layer)
└── strategy/     # Movement strategies (Strategy Pattern)
```

### Design Patterns

- **Strategy Pattern** - Ghost movement behaviors
- **Template Method** - Item collection effects
- **MVC Pattern** - Separation of UI, logic, and data
- **Dependency Inversion** - Strategy interface in model package

### Class Diagram (Simplified)

```
┌─────────────────┐
│  ConsoleApp     │ (Presentation)
└────────┬────────┘
         │
┌────────▼────────┐
│ GameController  │ (Application)
└────────┬────────┘
         │
┌────────▼────────┐
│     Level       │ (Domain)
├─────────────────┤
│ • Maze          │
│ • Player        │
│ • Ghost[]       │
│ • Item[]        │
└─────────────────┘
```

---

## 📚 Documentation

### Level File Format

Create custom levels using a simple text format:

```
###############
#P..o...#..C..#  ← P=Player, C=Chase Ghost
#.##.##.#.##.##
#o#...R...#...#  ← R=Random Ghost
#.#.#.###.#.#.#
#...#..G..#.#o#  ← G=Legacy Ghost (alternates)
#.###.###.#.#.#
#o....#*#...#.#  ← o=Coin (10pts), *=Gem (50pts)
#.##.##.##.##.#
#..o..C...o...#
###############
```

#### Symbols

| Symbol | Description | Points |
|--------|-------------|--------|
| `#` | Wall | - |
| `.` | Path | - |
| `P` | Player start | - |
| `C` | Chase ghost | - |
| `R` | Random ghost | - |
| `G` | Legacy ghost | - |
| `o` | Coin | 10 |
| `*` | Gem | 50 |

#### Rules
- Exactly **one player** (P) required
- At least **one ghost** (C/R/G) required
- At least **one item** (o/*) required
- Outer boundary must be walls (#)
- All rows must have equal length

---

## 🧪 Testing

### Run Unit Tests

```bash
# Compile with test dependencies
javac -d out -cp junit-4.13.2.jar:hamcrest-core-1.3.jar \
    $(find src test -name "*.java")

# Run all tests
java -cp out:junit-4.13.2.jar:hamcrest-core-1.3.jar \
    org.junit.runner.JUnitCore \
    mazequest.ModelTest \
    mazequest.LevelAndGameTest \
    mazequest.RobustnessTest \
    mazequest.SolvabilityTest
```

> **Note:** On Windows, use `;` instead of `:` in classpath

### Test Coverage

- **ModelTest** - Domain entity behavior
- **LevelAndGameTest** - Level loading and game rules
- **RobustnessTest** - Invariant checks during random play
- **SolvabilityTest** - Pathfinding and game completion

### Simulation Mode

Run 1,000 automated games for statistical analysis:

```bash
java -cp out mazequest.Simulation
```

### Deterministic Testing

For reproducible test scenarios:

```java
// Use seed for deterministic ghost behavior
GameController game = new GameController(layout, 42L);
```

---

## 🛠️ Development

### Project Structure

```
MazeQuest/
├── src/
│   └── mazequest/
│       ├── console/      # UI implementation
│       ├── controller/   # Game controller
│       ├── level/        # Level loading
│       ├── model/        # Core domain
│       └── strategy/     # Movement strategies
├── test/
│   └── mazequest/        # Unit tests
├── resources/
│   └── level1.txt        # Sample level
└── README.md
```

### Code Quality

- ✅ **Zero compiler warnings**
- ✅ **SOLID principles** throughout
- ✅ **Clean code** with minimal comments
- ✅ **Professional structure** following Java conventions

### Contributing

Contributions are welcome! Please ensure:
1. Code follows existing style conventions
2. All tests pass
3. New features include tests
4. Commits are well-documented

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Author

**Estar** - [GitHub](https://github.com/EstarCode)

---

## 🙏 Acknowledgments

- Inspired by Pac-Man game mechanics
- Built as a demonstration of OOP principles
- Developed with focus on clean architecture and testability

---

<div align="center">

**[⬆ Back to Top](#-mazequest)**

Made with ❤️ and Java

</div>
