package com.construction.utils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

public class CaptchaUtil {
    public static final String RANDOM_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjklmnpqrstuvwxyz0123456789";
    public static final String FONT = "Arial";
    private static final SecureRandom random = new SecureRandom();

    private CaptchaUtil() {
    }

    /**
     * Generates a random alphanumeric string of a specified length.
     *
     * @param length The number of characters in the CAPTCHA text.
     * @return A random string for CAPTCHA challenge.
     */
    public static String randomText(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(RANDOM_CHARS.charAt(random.nextInt(RANDOM_CHARS.length())));
        }
        return sb.toString();
    }

    /**
     * Creates a CAPTCHA image with the given text.
     * The image includes basic obfuscation techniques like random character rotation
     * and multi-color rendering.
     *
     * @param text The challenge text to render.
     * @return A {@link BufferedImage} containing the visual CAPTCHA challenge.
     */
    public static BufferedImage createImage(String text) {
        int width = 300;
        int height = 60;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        // Enable anti-aliasing
        setRenderingHints(g2d);

        // Draw background
        drawBackground(g2d, width, height);

        // Draw captcha text
        drawText(g2d, text);

        // Draw main noise curve
        //    drawNoiseCurve(g2d, width, height);
        //
        //    // Draw random noise lines
        //    drawNoiseLines(g2d, width, height, 10);

        g2d.dispose();
        return image;
    }

    /**
     * Configures rendering hints for optimal text quality and anti-aliasing.
     */
    private static void setRenderingHints(Graphics2D g2d) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    /**
     * Fills the image background with a solid white color.
     */
    private static void drawBackground(Graphics2D g2d, int width, int height) {
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
    }

    /**
     * Renders each character of the CAPTCHA text with random rotation and alternating colors.
     * This increases the difficulty for basic OCR (Optical Character Recognition) software.
     *
     * @param g2d  The graphics context.
     * @param text The text to be drawn.
     */
    private static void drawText(Graphics2D g2d, String text) {
        Font font = new Font(FONT, Font.BOLD, 40);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics(font);

        int x = 6;
        for (char c : text.toCharArray()) {
            g2d.setColor(random.nextBoolean() ? Color.RED : Color.BLACK);

            AffineTransform original = g2d.getTransform();
            double angle = (random.nextDouble() - 0.5) * 0.4;
            g2d.rotate(angle, x, 45);
            g2d.drawString(String.valueOf(c), x, 45);
            g2d.setTransform(original);

            x += fm.charWidth(c) + 5 + random.nextInt(3);
        }
    }

    /**
     * Converts a {@link BufferedImage} to a Base64 encoded PNG string.
     * This is commonly used to send images directly to a web frontend.
     *
     * @param bufferedImage The image to convert.
     * @return A Base64 string representing the PNG image data.
     * @throws IOException If image writing fails.
     */
    public static String getImageBase64(BufferedImage bufferedImage) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "png", bos);
        return Base64.getEncoder().encodeToString(bos.toByteArray());
    }
}
