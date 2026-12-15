# Epedemic Simulator

This program is a simulator for how epidemics/infections spread. The program is built on the SEIRD-model, a model that estimates the odds of someone getting infected, and that a person goes through the different stages of an infection:
S- Susceptible
E- exposed
I- Infected
R- Resistent
D- Dead

To run the program, type ./mvnw compile exec:java, or run the file Main.java
You will be prompted to write a city name in the terminal. That's where you choose what city you would like to simulate in. When writing this, do not use any special characters, including å, ä, ö, since these don't work

You can start the program by clicking the play-button on the left side of the program. It will then use some standard values, if you have not tweaked them. You can change the parameters during the run, and you can pause and play as you like. If you would like to save a run, to be able to compare with other runs, there is a save button on the left side of the screen. The run will be saved locally.

The screen is divided into three parts. The part on the left is where you can control the infectivity of an infection, as well as what symptoms the infection gives a person. The middle is the map, which is a visual indicator for how many people, and in which area, are infected. On the right, there are more statistics, such as total population, amount of infected, amount of dead people, and more.
