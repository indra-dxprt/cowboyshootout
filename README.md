# Cowboy Shootout Simulation

This project is a simulation of a Wild West shootout written in Java.

A group of cowboys stand in a circle. Each Cowboy starts with 10 health points. One random Cowboy begins the shootout and fires at one of his immediate neighbors.

The shooting direction depends on the current health of the shooter-
- If the shooter's health is even, he shoots the right neighbor.
- If the shooter's health is odd, he shoots the left neighbor.

The target loses a random amount of health between 1 and 5 points.

If the target's health drops to zero or below, the target is removed from the circle and the shooter immediately takes another shot.  
If the target survives, the target becomes the next active shooter.

The shootout continues until only one cowboy remains.

For every shot, the program records-
- Who fired the shot
- Who was hit
- How much damage was dealt
- How many health points the target has left

The complete protocol is written to a valid UTF8 JSON file. After the file is created, a SHA256 checksum of the file is calculated and printed.

This project uses Java 17, Gradle, and the Jackson library for JSON handling.

To run the program, make sure Java 17 is installed. You can check this by running:

    java -version

It should display version 17.

Then navigate to the project directory and run:

    ./gradlew run --args="10"

Here, 10 represents the number of cowboys. You can replace it with any number greater than or equal to 2.

If you want reproducible results, you can provide an additional random seed:

    ./gradlew run --args="10 12345"

The program will print the shootout progress to the console and generate the JSON protocol file in the project directory.
