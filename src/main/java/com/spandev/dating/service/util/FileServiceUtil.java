//package com.spandev.dating.service.util;
//
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//
//import javax.imageio.ImageIO;
//import java.awt.*;
//import java.awt.image.BufferedImage;
//import java.io.ByteArrayInputStream;
//import java.io.ByteArrayOutputStream;
//import java.io.IOException;
//
//@Slf4j
//@Service
//public class FileServiceUtil {
//
//    public byte[] createBlurredImage(byte[] imageBytes, int blurRadius) {
//
//        try {
//            // Читаем исходное изображение
//            BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
//            if (originalImage == null) {
//                throw new IOException("Failed to read image for blurring");
//            }
//
//            int width = originalImage.getWidth();
//            int height = originalImage.getHeight();
//
//            // Уменьшаем для усиления эффекта блюра
//            int smallWidth = width / 4;
//            int smallHeight = height / 4;
//
//            BufferedImage smallImage = new BufferedImage(smallWidth, smallHeight, BufferedImage.TYPE_INT_RGB);
//            Graphics2D g2d = smallImage.createGraphics();
//            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
//            g2d.drawImage(originalImage, 0, 0, smallWidth, smallHeight, null);
//            g2d.dispose();
//
//            // Применяем Box Blur
//            BufferedImage blurredSmall = applyBoxBlur(smallImage, blurRadius);
//
//            // Увеличиваем обратно
//            BufferedImage finalBlurred = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
//            g2d = finalBlurred.createGraphics();
//            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
//            g2d.drawImage(blurredSmall, 0, 0, width, height, null);
//            g2d.dispose();
//
//            // Сохраняем как JPEG (Java поддерживает из коробки)
//            ByteArrayOutputStream baos = new ByteArrayOutputStream();
//            ImageIO.write(finalBlurred, "jpg", baos);
//
//            byte[] result = baos.toByteArray();
//            log.debug("Created blurred JPEG: {} bytes", result.length);
//
//            return result;
//
//        } catch (IOException e) {
//            log.error("Failed to create blurred image: {}", e.getMessage(), e);
//            throw new RuntimeException("Blur processing failed", e);
//        }
//    }
//
//    /**
//     * Простой Box Blur
//     */
//    private BufferedImage applyBoxBlur(BufferedImage src, int radius) {
//
//        int width = src.getWidth();
//        int height = src.getHeight();
//
//        BufferedImage temp = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
//        BufferedImage dest = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
//
//        // Горизонтальное размытие
//        for (int y = 0; y < height; y++) {
//            for (int x = 0; x < width; x++) {
//                int r = 0, g = 0, b = 0, count = 0;
//
//                for (int dx = -radius; dx <= radius; dx++) {
//                    int nx = Math.clamp(x + dx, 0, width - 1);
//                    int rgb = src.getRGB(nx, y);
//                    r += (rgb >> 16) & 0xFF;
//                    g += (rgb >> 8) & 0xFF;
//                    b += rgb & 0xFF;
//                    count++;
//                }
//
//                r /= count;
//                g /= count;
//                b /= count;
//                temp.setRGB(x, y, (r << 16) | (g << 8) | b);
//            }
//        }
//
//        // Вертикальное размытие
//        for (int y = 0; y < height; y++) {
//            for (int x = 0; x < width; x++) {
//                int r = 0, g = 0, b = 0, count = 0;
//
//                for (int dy = -radius; dy <= radius; dy++) {
//                    int ny = Math.clamp(y + dy, 0, height - 1);
//                    int rgb = temp.getRGB(x, ny);
//                    r += (rgb >> 16) & 0xFF;
//                    g += (rgb >> 8) & 0xFF;
//                    b += rgb & 0xFF;
//                    count++;
//                }
//
//                r /= count;
//                g /= count;
//                b /= count;
//                dest.setRGB(x, y, (r << 16) | (g << 8) | b);
//            }
//        }
//
//        return dest;
//    }
//}
