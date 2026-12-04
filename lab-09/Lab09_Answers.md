# Lab 09 - Exploration Answers

## 1. CircleDisplay

a. The constructor sets the panel size to 400 by 400 pixels and makes the background white.

b. The paintComponent() method runs whenever Swing needs to draw or repaint the panel.

c. JPanel is a Java Swing container used to display graphics and GUI components.

Reference: https://docs.oracle.com/en/java/javase/17/docs/api/java.desktop/javax/swing/JPanel.html

d. I changed the circle from blue to red and increased its diameter from 100 to 200 pixels.

## 2. Continuous Logistic Growth

a. The term (1 - x/K) limits population growth.

b. The population grows smoothly and does not behave chaotically under the values tested.

c. The population approaches the carrying capacity.

d. The population did not collapse with the values tested.

e. The carrying capacity prevents unlimited growth in the continuous model.

I changed the growth rate to 2.0, carrying capacity to 2.0, and initial population to 0.5.

## 4. Sierpinski Triangle

a. Recursion repeats the triangle pattern at smaller sizes until the depth reaches zero.

b. The fillTriangle() method draws each individual triangle.

c. The drawSierpinski() method creates the entire pattern.

d. Both use repeated calculations where one step determines the next step.

## 6. CarrotGenerator

a. The numbers are pseudorandom because Java's Random class is used.

b. The values determine the x and y coordinates of each carrot.

c. The timer executes every 2 seconds.

d. The actionPerformed() method generates coordinates, adds a carrot, and repaints the screen.

e. The carrots list keeps track of all the carrots.

## 9. Sprite Loading

a. The image variable is of type BufferedImage.

b. The image is located in sketches/resources/sprite.png. It is a 64 by 64 pixel video game character wearing blue clothing and holding a sword.

c. The SpritePanel object extends JPanel and is added to the window. It displays the BufferedImage.

## 11. Multispecies Continuous Simulation

a. The program uses Euler's method to approximate population changes.

b. The initial values represent the starting populations of carrots, rabbits, and wolves.

c. The curves are smooth because the program uses small time steps of 0.01 and connects the calculated points.

I changed the initial carrot population to 0.5, rabbits to 0.3, and wolves to 0.1. All three populations eventually stabilized.
