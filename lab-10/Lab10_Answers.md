# Lab 10 - Answers

## 1. Plotting Circles with the Mouse

a. The CirclePlotter class contains the main() method.

b. The circles are drawn on the CirclePanel class.

c. CirclePanel is a JPanel.

d. The panel implements the MouseListener interface.

e. The g.drawOval() function draws the circle.

f. The line private final int radius = 20; determines the size of the circle. The diameter is 40 pixels.

g. The circleCenters variable stores the center points of all the circles.

h. The paintComponent() method draws all the circles.

i. The required methods are mouseClicked(), mousePressed(), mouseReleased(), mouseEntered(), and mouseExited().

j. The mouseClicked() method responds to mouse clicks, stores the location, and calls repaint().

## 2. Moving Squares with the Mouse

a. Both programs use mouse input to draw shapes. However, SquarePlotter draws squares and allows the user to move them by dragging the mouse.

b. The program implements MouseListener and MouseMotionListener.

c. The methods are mousePressed(), mouseReleased(), mouseClicked(), and mouseDragged().

d. The mouseDragged() method allows the user to move squares around the screen.

e. The mouseReleased() method clears the selected square so it stops following the mouse.

f. The insideExisting flag checks whether the user clicked inside an existing square. If false, a new square is created. If true, no new square is created. It becomes true when the user clicks inside an existing square.

g. The MouseMotionListener methods are mouseDragged() and mouseMoved().

## 3. Rotating and Resizing with the Mouse

a. The two new manipulations are rotating and resizing squares using the mouse.

b. The line selectedSquare.size = Math.max(newSize, AdvancedSquare.MIN_SIZE); changes the size of the square.

The line selectedSquare.angle = initialSquareAngle + angleDelta; changes the rotation angle.

I added print statements to both sections and successfully verified the output in the terminal.

c. No new interfaces are implemented. The program still uses MouseListener and MouseMotionListener. The existing mousePressed(), mouseDragged(), and mouseReleased() methods have been updated to handle the new behavior.

## 4. Introducing JavaFX

a. The program displays "Hello, JavaFX!" in a window.

b. The text stays centered when the window is resized.

c. The program imports Application to run JavaFX, Scene to hold the content, Label to display text, StackPane to organize the content, and Stage to create the window.

d. The superclass is Application.

e. The start() method is overridden.

f. Label label = new Label("Hello, JavaFX!");

g. primaryStage.setTitle("My First JavaFX App");

h. Commenting out primaryStage.show() prevents the window from appearing.

JavaFX was changed from version 24 to version 21 in pom.xml for compatibility with the installed Java version.

## 5. Playing Videos with JavaFX

a. Yes, the program uses the JavaFX library.

b. The packages used are javafx.application, javafx.scene, javafx.scene.layout, javafx.scene.media, javafx.stage, and java.io.

c. The java.io package is not part of JavaFX. It is used to access the video file.

d. The FileChooser object allows the user to select a video file.

e. The MediaPlayer object plays the video.

f. The main() method calls launch(), which starts JavaFX. JavaFX then calls the start() method to create and display the application.

I successfully loaded and played the test.mp4 video.
