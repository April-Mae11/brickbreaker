
# 🧱 Brick Breaker – Levels & Endless Mode

A modern **Brick Breaker** game built in **Java Swing**.  
Use your paddle to bounce the ball, destroy bricks, collect power-ups, and climb through levels — or play endlessly as the game keeps generating new challenges.

---

## 🎮 How to Play

1. **Move the paddle:**  
   - Left / Right Arrow keys  
   - or A / D keys  

2. **Launch the ball:**  
   - Press **Enter**

3. **Pause / Resume:**  
   - Press **Space**

4. **Restart the game:**  
   - Press **R**

5. **Toggle sound icon:**  
   - Click the speaker icon (top-right)

---

## 💡 Features

- **Multiple Levels:**  
  Each level has a unique brick pattern and increasing difficulty.

- **Endless Mode:**  
  After the built-in levels, the game continues generating random layouts indefinitely.

- **Power-ups:**  
  - 🟢 **E** – Expand paddle size  
  - 🔴 **S** – Shrink paddle size  
  - 🔵 **L** – Gain an extra life  

- **Timer & Score Display:**  
  Shows elapsed time and your total score at the top of the screen.

- **Lives Indicator:**  
  White dots in the top-left corner represent remaining lives.

- **Game Over Panel:**  
  Displays score and total time, with buttons to restart or exit.

---

## 🧰 Requirements

- Java JDK 8 or later
- Any IDE (e.g., IntelliJ, Eclipse, NetBeans) **or** command line

---

## ⚙️ How to Run

### Option 1: Using Command Line

1. Save the code as `BrickBreaker.java`
2. Open a terminal in that folder
3. Compile the game:
   ```bash
   javac BrickBreaker.java
   ```
4. Run it:
   ```bash
   java BrickBreaker
   ```

### Option 2: Using an IDE
1. Create a new Java project.
2. Add `BrickBreaker.java` to the project.
3. Run the `main` method inside the `BrickBreaker` class.

---

## 🧩 Code Overview

| Class | Purpose |
|-------|----------|
| **BrickBreaker** | Main window setup and game entry point |
| **GamePanel** | Handles rendering, updates, input, and level logic |
| **Paddle** | Player-controlled paddle |
| **Ball** | Moves around and bounces off surfaces |
| **Brick** | Represents breakable and unbreakable blocks |
| **PowerUp** | Falling bonuses that affect gameplay |

---

## 🏁 Future Ideas
- Add sound effects and background music  
- Introduce new power-ups (multi-ball, slow motion, laser)  
- Add a main menu and settings screen  
- Include high score tracking  
