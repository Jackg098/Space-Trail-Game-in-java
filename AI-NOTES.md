# AI Notes

## Tools I used

I used ChatGPT to help develop Galactic Trail and IntelliJ IDEA to run and debug the program. ChatGPT generated most of the Java code, while I provided the game's ideas, mechanics, requirements, and feedback. I also used GitHub to store and document the project.

## What it got right

One thing that surprised me was how quickly ChatGPT could turn my ideas into a functional graphical user interface using Java Swing. It saved me a significant amount of time when creating the resource management system, purchasing system, random encounters, and spaceship customization.

It was also helpful when implementing more complicated features, such as the alien quick-time events, crew sickness, game-over screens, and difficulty selection. I could explain how I wanted a feature to work, and ChatGPT would attempt to incorporate it into the existing program.

## What it got wrong

### Failure 1: Missing methods and compilation errors

- **What I asked for:** I asked ChatGPT to create a complete Java game that contained all the necessary methods in a single Java file.
- **What it gave me:** It provided code that referenced methods such as `travel()`, `rest()`, `explore()`, `repair()`, `trade()`, and `report()`, but IntelliJ could not resolve these methods. There was also an error involving a missing closing brace.
- **Why it was wrong:** Java cannot compile a program when required methods are missing or when the class structure is incorrect. Even though ChatGPT presented the code as complete, it was not ready to run.
- **How I figured out it was wrong:** IntelliJ highlighted several errors in the source code. When I attempted to run the program, the compilation failed.
- **How I fixed it:** went through the code line by line, reviewing each error that IntelliJ identified. I checked the method declarations, class structure, and missing brackets to understand what was causing the compilation errors. I worked through the problems myself, using ChatGPT primarily as a reference for Java syntax when I was unsure how to correctly write certain sections of code. This helped me improve my debugging skills and better understand how the different parts of my program worked together.

### Failure 2: Unbalanced resource management

- **What I asked for:** I wanted a space survival game inspired by Oregon Trail that was challenging but enjoyable to play.
- **What it gave me:** ChatGPT created a resource management system where traveling consumed fuel, food, and oxygen. However, the original resource consumption made the game more difficult than I wanted.
- **Why it was wrong:** Although the resource management system worked as a game mechanic, the difficulty was not balanced for the experience I wanted. Players could run out of essential resources too quickly.
- **How I figured out it was wrong:** I realized that the original resource requirements and consumption rates made the game too challenging.
- **How I fixed it:** I requested two difficulty settings. Hard mode maintained the original resource consumption, while Easy mode reduced fuel, food, and oxygen consumption by approximately 50%. This allowed players to choose their preferred difficulty without removing the original survival experience.

### Failure 3: Inconvenient starting supply system

- **What I asked for:** I wanted players to purchase their starting supplies before beginning their journey.
- **What it gave me:** The original purchasing system required players to manually select the minimum quantities of fuel, food, and oxygen before they could launch.
- **Why it was wrong:** This created unnecessary steps for the player. Since these resources were required, the minimum quantities could have been selected automatically.
- **How I figured out it was wrong:** I noticed that the purchasing system could be made simpler and more user-friendly.
- **How I fixed it:** I requested that the minimum required resources be automatically entered based on the selected difficulty. Players could then purchase additional supplies without being able to reduce their quantities below the required minimum.

## What I had to understand myself

I had to understand how Java methods, variables, conditional statements, and classes worked together. When the program produced compilation errors, I needed to recognize what IntelliJ was telling me rather than assuming the generated code was correct.

I also had to understand how the different game mechanics affected each other. Changing fuel consumption, for example, affected how far the player could travel and how many resources they needed to purchase.

Simply asking ChatGPT to fix the program was not always enough. I had to identify specific problems, explain what was happening, and describe how I wanted the program to behave.

## What I'd do differently

For my next project, I would break the development process into smaller sections instead of asking AI to generate an entire game at once. I would compile and test each feature before adding another one.

I would also organize the program into separate Java classes for the player, spaceship, crew, inventory, and random encounters. This would make the code easier to understand, maintain, and debug.

Finally, I would use GitHub throughout the development process rather than waiting until the project was nearly complete. This would allow me to track changes and return to a previous working version whenever a new feature introduced an error.
