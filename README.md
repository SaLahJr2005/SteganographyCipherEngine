# Steganography & Cipher Engine

A Java desktop application that hides encrypted text messages inside digital images without visibly altering them, combining a SHA-256 key-derived XOR cipher with Least Significant Bit (LSB) steganography.

## Key Features
* **Two-Layer Security:** Encrypts plaintext with a SHA-256 key-derived XOR cipher (including password verification) before embedding.
* **Lossless LSB Steganography:** Embeds a 4-byte length header and encrypted payload into the Least Significant Bit of each pixel's Blue channel in 32-bit ARGB images, strictly outputting lossless `.png` files.
* **Real-Time Capacity Check:** Automatically calculates and displays the maximum storable payload in bytes (`(width × height) / 8 - 4`) when a cover image is selected.
* **Clean MVC Architecture:** Strictly separates cryptographic/bitwise logic (`model`), file I/O (`controller`), and the Swing UI (`view`).
* **Automated Test Suite:** JUnit 5 unit and integration tests covering encryption round-trips, wrong-password rejection, capacity limits, and disk I/O via `@TempDir`.

## Architecture
The project follows the **Model-View-Controller (MVC)** pattern:
* **`model` (`CipherEngine`, `SteganographyEngine`):** Pure cryptographic and bit-level pixel manipulation with zero UI or file I/O dependencies.
* **`controller` (`SteganographyController`):** Coordinates `ImageIO` disk operations and connects the View to the Model engines.
* **`view` (`MainFrame`, `Main`):** Swing GUI launched on the Event Dispatch Thread (EDT) with dedicated Encode and Decode tabs.

![Class Diagram](docs/class-diagram.png)

## Tech Stack
* **Language:** Java 21
* **Build Tool:** Maven
* **GUI:** Java Swing
* **Testing:** JUnit 5 (Jupiter)

## Getting Started

### Prerequisites
* JDK 21 or higher
* Maven 3.8+ (or IntelliJ IDEA with bundled Maven)

### Clone & Run Tests
```bash
git clone [https://github.com/SaLahJr2005/SteganographyCipherEngine.git](https://github.com/SaLahJr2005/SteganographyCipherEngine.git)
cd SteganographyCipherEngine
mvn test