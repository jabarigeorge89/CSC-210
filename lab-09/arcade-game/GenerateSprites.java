import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class GenerateSprites {

    public static void main(String[] args) throws Exception {
        generate("wolfSheet.png", true);
        generate("rabbitSheet.png", false);
        System.out.println("Sprite sheets created successfully!");
    }

    static void generate(String name, boolean wolf)
            throws Exception {

        BufferedImage sheet = new BufferedImage(
            256, 64, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = sheet.createGraphics();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        for (int frame = 0; frame < 4; frame++) {

            int x = frame * 64;
            int movement = frame % 2 == 0 ? 0 : 5;

            if (wolf) {
                g.setColor(Color.GRAY);

                // Body and head
                g.fillOval(x + 8, 25, 38, 23);
                g.fillOval(x + 35, 15, 23, 23);

                // Ears
                g.fillPolygon(
                    new int[]{x+36, x+40, x+46},
                    new int[]{19, 4, 19}, 3
                );

                // Tail and legs
                g.fillOval(x + 1, 18, 15, 9);
                g.fillRect(x + 14, 43, 7, 12-movement);
                g.fillRect(x + 34, 43, 7, 7+movement);

                // Eye and nose
                g.setColor(Color.BLACK);
                g.fillOval(x + 48, 21, 4, 4);
                g.fillOval(x + 54, 29, 7, 6);

            } else {
                g.setColor(Color.WHITE);

                // Body and head
                g.fillOval(x + 10, 28-movement, 34, 25);
                g.fillOval(x + 34, 18-movement, 22, 23);

                // Ears
                g.fillOval(x + 35, 1-movement, 8, 25);
                g.fillOval(x + 46, 2-movement, 8, 25);

                // Tail and feet
                g.fillOval(x + 3, 30-movement, 13, 13);
                g.fillOval(x + 19, 47-movement, 22, 9);

                // Eye
                g.setColor(Color.BLACK);
                g.fillOval(x + 48, 24-movement, 4, 4);
            }
        }

        g.dispose();

        ImageIO.write(sheet, "png",
            new File("src/main/resources/" + name));
    }
}