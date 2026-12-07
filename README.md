# আবুল ভাইয়ের রান্না (Abul Bhaiyer Ranna)

A simple 2D food-shop management game made in Java using object-oriented programming and Swing.

Customers arrive at Abul Bhai's shop and order one of four foods. Press the matching number key to serve the order. Abul moves to collect and serve the food, receives ৳100, and the customer leaves. The round ends when more than five orders are pending.

## Features

- Java Swing desktop interface with a start screen and game-over screen
- Animated customers and Abul Bhai
- Four foods: চা, খিচুড়ি, চপ, and চটপটি
- Keyboard controls for serving orders
- Pending/completed order counts, best score, and earnings
- ৳100 payment animation after serving
- Bengali text and customer image background cleanup

## Requirements

- JDK 8 or newer
- Windows, macOS, or Linux with a desktop environment for the Swing window

## Project files

```text
project-root/
├── Main.java
├── GamePanel.java
├── GameAssets.java
├── Food.java
├── Order.java
└── assets/
    ├── start-screen.jpeg
    ├── game-background-with-chef.jpeg
    ├── cha.jpeg
    ├── khichuri.jpeg
    ├── chop.jpeg
    ├── chotpoti.jpeg
    ├── customer-boy.jpeg
    ├── customer-girl.jpeg
    ├── customer-glasses.jpeg
    └── money-100-taka.jpg
```

Keep `assets/` in the project root, beside the Java files. The image filenames and extensions must match exactly because the game loads them with relative paths.

## Compile and run

Open a terminal in the project root (the folder containing `Main.java` and `assets/`) and run:

```powershell
javac -encoding UTF-8 -d out GameAssets.java Food.java Order.java GamePanel.java Main.java
java -cp out Main
```

The commands work in PowerShell. The current working directory must remain the project root so the relative `assets/...` image paths resolve correctly.

## Controls

| Key | Action |
| --- | --- |
| `1` | Serve চা |
| `2` | Serve খিচুড়ি |
| `3` | Serve চপ |
| `4` | Serve চটপটি |
| `Enter` or `Space` | Start or restart the game |

The number row and supported numpad keys can be used. You can also click the start/restart button.

## Class responsibilities

- `Main.java` creates the Swing window and starts the game.
- `GamePanel.java` manages the game state, keyboard/mouse input, timers, animation, and drawing.
- `GameAssets.java` loads images, selects a Bengali font, and removes the near-white backgrounds from customer images.
- `Food.java` stores a food name, its serving key, and its image.
- `Order.java` stores a customer's food request and movement state.

## OOP concepts used

- **Inheritance:** `GamePanel` extends `JPanel` and overrides `paintComponent` for custom drawing.
- **Encapsulation:** game state is kept in fields and updated through game methods.
- **Composition:** `GamePanel` contains food and order lists, images, and Swing timers; each `Order` refers to a `Food`.
- **Abstraction:** `GameAssets` keeps image/font preparation in helper methods.

## Assets

The game needs the image files listed above. Commit the image files inside `assets/` to GitHub along with the Java source files so the project works after cloning or downloading.
