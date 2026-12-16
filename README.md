<div align="center">

# 🎮 MazeQuest

**A maze navigation game demonstrating enterprise-grade Java architecture and design patterns**

[![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Architecture](https://img.shields.io/badge/Architecture-Clean-blue?style=for-the-badge)](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
[![Patterns](https://img.shields.io/badge/Design-SOLID-green?style=for-the-badge)](https://en.wikipedia.org/wiki/SOLID)
[![Tests](https://img.shields.io/badge/Tests-40+-success?style=for-the-badge)](test/)

[Architecture](#-architecture) • [Design Patterns](#-design-patterns) • [Getting Started](#-getting-started) • [Documentation](#-documentation)

![Gameplay Demo](https://via.placeholder.com/800x200/1a1a1a/00ff00?text=MazeQuest+%7C+Navigate+%E2%80%A2+Collect+%E2%80%A2+Survive)

</div>

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Architecture](#-architecture)
- [Design Patterns](#-design-patterns)
- [Getting Started](#-getting-started)
- [Project Structure](#-project-structure)
- [Level Design](#-level-design)
- [Testing Strategy](#-testing-strategy)
- [Technical Decisions](#-technical-decisions)
- [Contributing](#-contributing)

---

## 🎯 Overview

MazeQuest is a Pac-Man-inspired maze game engineered as a demonstration of **production-grade software architecture**. The project emphasizes clean code principles, testability, and maintainability over graphical complexity.

### Core Design Principles

```
┌─────────────────────────────────────────────────────────┐
│  Separation of Concerns  │  Dependency Inversion         │
│  Single Responsibility   │  Interface Segregation        │
│  Open/Closed Principle   │  Liskov Substitution          │
└─────────────────────────────────────────────────────────┘
```

### Technical Highlights

- **🏛️ Layered Architecture** - Clean separation between presentation, application, and domain layers
- **🔄 Strategy Pattern** - Runtime-configurable ghost movement behaviors
- **📦 Zero External Dependencies** - Pure Java implementation (JUnit only for tests)
- **🧪 Comprehensive Testing** - 40+ unit tests covering edge cases and invariants
- **🎲 Deterministic Simulation** - Seed-based reproducibility for testing and debugging
- **📐 SOLID Compliance** - All five principles applied throughout the codebase

---

## 🏛️ Architecture

### High-Level Architecture

```
┌───────────────────────────────────────────────────────────┐
│                    Presentation Layer                      │
│                   ┌─────────────────┐                     │
│                   │   ConsoleApp    │                     │
│                   └────────┬────────┘                     │
└────────────────────────────┼──────────────────────────────┘
                             │
┌────────────────────────────▼──────────────────────────────┐
│                   Application Layer                        │
│                   ┌─────────────────┐                     │
│                   │ GameController  │                     │
│                   └────────┬────────┘                     │
└────────────────────────────┼──────────────────────────────┘
                             │
┌────────────────────────────▼──────────────────────────────┐
│                     Domain Layer                           │
│   ┌───────┐  ┌────────┐  ┌───────┐  ┌──────────────┐   │
│   │ Player│  │  Ghost │  │  Maze │  │ MovementStrategy│ │
│   └───────┘  └────────┘  └───────┘  └──────────────┘   │
└───────────────────────────────────────────────────────────┘
```

### Package Organization

```
src/mazequest/
│
├── console/              Presentation Layer
│   └── ConsoleApp       Text-based UI, rendering, input handling
│
├── controller/          Application Layer
│   ├── GameController   Orchestrates game flow, enforces rules
│   └── GameState        Enum for game states (RUNNING, WON, LOST)
│
├── level/               Infrastructure Layer
│   ├── Level            Aggregates game entities
│   ├── LevelLoader      Parses and validates level files
│   └── LevelLoadException  Custom exception for loading errors
│
├── model/               Domain Layer
│   ├── GameEntity       Abstract base for positioned entities
│   ├── Player           Player-controlled character
│   ├── Ghost            Autonomous opponent with strategy
│   ├── Item             Abstract collectible (Template Method)
│   ├── Coin             Concrete item (10 points)
│   ├── Gem              Concrete item (50 points)
│   ├── Maze             Grid topology and walkability
│   ├── Position         Immutable value object
│   ├── Direction        Enum with delta vectors
│   └── MovementStrategy Interface for ghost algorithms (DIP)
│
└── strategy/            Strategy Implementations
    ├── ChaseMovement    Greedy pathfinding (Manhattan distance)
    └── RandomMovement   Uniform random neighbor selection
```

### Dependency Flow

```
console ──────────▶ controller ──────────▶ level
   │                                         │
   └──────────────────────┬──────────────────┘
                          ▼
                        model ◀──────────── strategy
```

**Key principle:** Dependencies point inward. The domain layer (`model`) has zero dependencies on other packages.

---

## 🎨 Design Patterns

### 1. Strategy Pattern

**Problem:** Ghost movement behavior needs to be configurable and extensible.

**Solution:**
```java
// Interface defined in domain layer (Dependency Inversion)
public interface MovementStrategy {
    Position nextPosition(Ghost ghost, Maze maze, Player player);
}

// Implementations in strategy package
public class ChaseMovement implements MovementStrategy { ... }
public class RandomMovement implements MovementStrategy { ... }

// Runtime configuration
Ghost ghost = new Ghost(position, new ChaseMovement());
ghost.setStrategy(new RandomMovement()); // Can change at runtime
```

**Benefits:**
- Open/Closed: Add new strategies without modifying Ghost
- Testability: Mock strategies for unit tests
- Flexibility: Configure per level or change dynamically

### 2. Template Method Pattern

**Problem:** Items have common collection logic but different effects.

**Solution:**
```java
public abstract class Item extends GameEntity {
    public final void collect(Player player) {
        if (collected) return;
        applyEffect(player);  // Template method hook
        collected = true;
    }
    protected abstract void applyEffect(Player player);
}

public class Coin extends Item {
    protected void applyEffect(Player player) {
        player.addScore(10);
    }
}
```

**Benefits:**
- Code reuse: Collection logic centralized
- Consistency: Prevents double-collection
- Extensibility: New items only implement effect logic

### 3. MVC (Model-View-Controller)

**Separation:**
- **Model:** `mazequest.model` - Pure domain logic
- **View:** `mazequest.console` - Rendering and input
- **Controller:** `mazequest.controller` - Game rules and state

**Benefit:** Easily swap UI (console → GUI) without touching game logic.

### 4. Value Object Pattern

```java
public final class Position {
    private final int row, col;
    
    public Position translate(Direction d) {
        return new Position(row + d.getRowDelta(), col + d.getColDelta());
    }
    // Immutable, equals/hashCode implemented
}
```

**Benefits:**
- Thread-safe
- Hashable (can use as map keys)
- Prevents accidental mutation

### 5. Dependency Inversion Principle

```
Strategy implementations depend on model interface
         (not the other way around)

    strategy ──────▶ model.MovementStrategy
                           ▲
                           │
                      model.Ghost
```

**Benefit:** Domain layer remains independent and reusable.

---

## 🚀 Getting Started

### Prerequisites

```bash
Java 17+          # Required for compilation and runtime
JUnit 4.13.2      # Optional, only for running tests
Hamcrest 1.3      # Optional, only for running tests
```

### Quick Start

```bash
# 1. Clone repository
git clone https://github.com/EstarCode/maze-quest.git
cd maze-quest

# 2. Compile
mkdir -p out
javac -d out $(find src -name "*.java")

# 3. Run
java -cp out mazequest.console.ConsoleApp resources/level1.txt
```

### Controls

```
W/A/S/D  - Move (Up/Left/Down/Right)
R        - Restart current level
Q        - Quit game
```

---

## 📁 Project Structure

```
MazeQuest/
│
├── src/
│   └── mazequest/              # Source root (follows Java conventions)
│       ├── console/            # Presentation layer
│       ├── controller/         # Application layer
│       ├── level/              # Infrastructure layer
│       ├── model/              # Domain layer (core business logic)
│       └── strategy/           # Strategy implementations
│
├── test/
│   └── mazequest/              # Mirrors src structure
│       ├── ModelTest           # Domain entity tests
│       ├── LevelAndGameTest    # Integration tests
│       ├── RobustnessTest      # Invariant checks
│       ├── SolvabilityTest     # Path-finding validation
│       └── Simulation          # 1000-game statistical analysis
│
├── resources/
│   └── level1.txt              # Sample level (text format)
│
├── out/                        # Compiled classes (gitignored)
├── .gitignore
└── README.md
```

---

## 🗺️ Level Design

### File Format Specification

Levels are defined using ASCII art in a rectangular grid:

```
###############
#P..o...#..C..#    Legend:
#.##.##.#.##.##    # = Wall (impassable)
#o#...R...#...#    . = Open path
#.#.#.###.#.#.#    P = Player start (exactly 1)
#...#..G..#.#o#    C = Chase ghost
#.###.###.#.#.#    R = Random ghost
#o....#*#...#.#    G = Legacy ghost (alternates)
#.##.##.##.##.#    o = Coin (10 points)
#..o..C...o...#    * = Gem (50 points)
###############
```

### Validation Rules

The `LevelLoader` enforces:
- ✅ Rectangular grid (all rows equal length)
- ✅ Exactly one player start position
- ✅ At least one ghost
- ✅ At least one collectible item
- ✅ Outer boundary must be walls
- ✅ Only valid characters

**Invalid levels throw `LevelLoadException` with descriptive error messages.**

### Ghost Behavior Types

| Symbol | Strategy | Algorithm |
|--------|----------|-----------|
| `C` | Chase | Greedy selection of neighbor with minimum Manhattan distance to player |
| `R` | Random | Uniform random selection among walkable neighbors |
| `G` | Legacy | Alternates between Chase and Random (even/odd index) |

---

## 🧪 Testing Strategy

### Test Suite Overview

```
40+ Unit Tests across 4 test classes:
├── ModelTest           Domain logic (Position, Maze, entities)
├── LevelAndGameTest    Level loading, game rules, scoring
├── RobustnessTest      300-turn simulations with invariant checks
└── SolvabilityTest     Pathfinding and win-condition validation
```

### Running Tests

```bash
# Compile with test dependencies
javac -d out -cp junit-4.13.2.jar:hamcrest-core-1.3.jar \
    $(find src test -name "*.java")

# Run all test suites
java -cp out:junit-4.13.2.jar:hamcrest-core-1.3.jar \
    org.junit.runner.JUnitCore \
    mazequest.ModelTest \
    mazequest.LevelAndGameTest \
    mazequest.RobustnessTest \
    mazequest.SolvabilityTest

# Windows: Use semicolons in classpath
java -cp "out;junit-4.13.2.jar;hamcrest-core-1.3.jar" ...
```

### Deterministic Testing

For reproducible test scenarios:

```java
// Seed-based initialization ensures identical ghost behavior
GameController game = new GameController(layout, 42L);
```

### Statistical Simulation

```bash
# Run 1000 automated games
java -cp out mazequest.Simulation
```

Validates:
- Score consistency (equals sum of collected items)
- Win condition correctness (all items collected)
- No crashes during random play

---

## 🧠 Technical Decisions

### Why Text-Based UI?

**Rationale:** Focus on **architecture and design patterns** rather than graphics libraries.

**Benefits:**
- Zero external dependencies
- Easier to test (no GUI mocking)
- Clear separation of concerns
- Demonstrates portability (easy to add GUI layer later)

### Why Strategy Pattern for Ghost Movement?

**Alternatives considered:**
- Inheritance (GhostChase, GhostRandom) - Rejected due to inflexibility
- Conditional logic in Ghost class - Rejected violates Open/Closed

**Decision:** Strategy pattern with interface in domain layer.

**Result:**
- Runtime configurability
- Testable in isolation
- Respects Dependency Inversion

### Why Immutable Position?

**Rationale:** Prevent bugs from shared mutable state.

**Benefits:**
- Thread-safe (future-proof for concurrency)
- Can use as HashMap keys
- Clearer intent (translate returns new Position)

### Why Template Method for Items?

**Rationale:** Eliminate code duplication while maintaining extensibility.

**Benefits:**
- Prevents double-collection bugs
- Single responsibility (Item handles collection state, subclasses handle effects)
- Easy to add new item types (PowerUp, Trap, etc.)

### Why Optional\<Item\> Instead of Nullable?

**Rationale:** Explicit handling of "no item present" case.

**Benefits:**
- Compiler-enforced null safety
- Self-documenting code
- Prevents NullPointerException

---

## 🤝 Contributing

### Code Standards

- **Style:** Follow existing conventions (2-space indentation, concise comments)
- **Testing:** New features require unit tests
- **SOLID:** Respect architectural boundaries
- **Commits:** Clear, atomic commits with descriptive messages

### Pull Request Process

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

---

## 📊 Metrics

| Metric | Value |
|--------|-------|
| Lines of Code | ~1200 (excluding tests) |
| Packages | 5 |
| Classes | 20+ |
| Test Coverage | 40+ unit tests |
| Compiler Warnings | 0 |
| External Dependencies | 0 (runtime) |

---

## 📚 Learning Resources

This project demonstrates concepts from:

- **Design Patterns** - Gang of Four (Strategy, Template Method)
- **Clean Architecture** - Robert C. Martin
- **Domain-Driven Design** - Eric Evans
- **SOLID Principles** - Robert C. Martin
- **Effective Java** - Joshua Bloch (Item immutability, builder pattern)

---

## 📄 License

This project is licensed under the MIT License - see [LICENSE](LICENSE) for details.

---

## 👨‍💻 Author

**Estar** - [GitHub](https://github.com/EstarCode)

---

## 🙏 Acknowledgments

- Architecture inspired by Clean Architecture principles
- Game mechanics inspired by Pac-Man
- Developed as a portfolio demonstration of enterprise Java development

---

<div align="center">

**[⬆ Back to Top](#-mazequest)**

Built with ☕ and professional software engineering principles

</div>
