# Essay

In June 2026 I moved from Sri Lanka to Finland to continue my studies. I had completed three years of a Computer Science degree in Colombo and worked as a project management intern at the London Stock Exchange Group. Now I study Information Technology at Metropolia University of Applied Sciences in Espoo. A new country felt like the right time for another fresh start: my first project in Kotlin.

Before Nibble I had written programs in Python, Java and JavaScript, including small games in Java Swing. Kotlin felt familiar after Java, but null safety, `when` expressions and extension functions made me rethink how I write code. The hardest part was Kotlin Multiplatform itself: understanding source sets, getting Gradle to build every target, and finding out why something worked on one platform but not on another.

Nibble is a tiny fantasy console with a 128 × 128 pixel screen, 16 colours and six buttons. It comes with four games: Pong, Snake, a sliding puzzle and LOOPY, where you write a short program with loops to guide a robot to its goal. LOOPY is my favourite, because it turns nested loops, which confused me as a beginner, into a game. The idea and design are mine. I used AI tools to help with parts of the code and debugging, and I tested every game myself.

I built Nibble with Kotlin Multiplatform and Compose Multiplatform. The whole console is written once in shared code. It runs on Android, on desktop through the JVM, and in the browser through Kotlin/Wasm, with Kotlin/JS as a fallback for older browsers.

My best moment was seeing the same code run on my laptop, on Android and in Safari on my iPhone. This project showed me that I can learn a new language on my own, and I want to keep building with Kotlin.
