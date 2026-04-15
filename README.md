# Connect Four (Compose HTML)

This project is a web-based implementation of the classic Connect Four game, built with Kotlin Multiplatform and Compose HTML.

It includes:
- configurable board size (rows/columns)
- configurable connect target (4 to 10)
- turn-based local multiplayer (Red vs Blue)
- gravity-based piece placement
- win/draw detection
- responsive UI for desktop and mobile
- browser persistence in LocalStorage (resume after refresh)

## Run the application

From the project root, start the development server with:

```bash
./gradlew :composeApp:jsBrowserDevelopmentRun
```

Then open the local URL shown in the Gradle output (usually `http://localhost:8080`).