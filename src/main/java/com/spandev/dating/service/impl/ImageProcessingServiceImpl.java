package com.spandev.dating.service.impl;

import com.spandev.dating.dto.photo.FaceBox;
import com.spandev.dating.enums.PhotoCropVariant;
import com.spandev.dating.exception.photo.NotCorrectImageException;
import com.spandev.dating.service.iface.ImageProcessingService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Slf4j
@Service
public class ImageProcessingServiceImpl implements ImageProcessingService {

    private static final float WEBP_QUALITY = 0.9f;

    @PostConstruct
    public void init() {

        ImageIO.scanForPlugins();

        boolean webpWriter = ImageIO.getImageWritersByFormatName("webp").hasNext();
        boolean webpReader = ImageIO.getImageReadersByFormatName("webp").hasNext();

        log.info("=== ImageIO init ===");
        log.info("WebP writer available: {}", webpWriter);
        log.info("WebP reader available: {}", webpReader);
        log.info("All writer formats: {}", String.join(", ", ImageIO.getWriterFormatNames()));

        if (!webpWriter) {
            log.error("!!! WebP writer NOT FOUND. Проверь, что org.sejda.imageio:webp-imageio:0.1.6 в classpath.");
        }
    }

    @Override
    public byte[] process(byte[] sourceBytes, PhotoCropVariant variant, FaceBox faceBox) {

        try {
            BufferedImage src = ImageIO.read(new ByteArrayInputStream(sourceBytes));
            if (src == null) {
                throw new NotCorrectImageException("Не удалось прочитать исходное изображение");
            }

            BufferedImage result = switch (variant) {
                case ORIGIN -> resizeToMax(src, 0);   // без ресайза, только пережать
                case VIEW_2X -> resizeToMax(src, 2000);
                case VIEW_3X -> resizeToMax(src, 3000);
                default -> cropAndResize(src, variant, faceBox);
            };

            return encodeWebp(result);

        } catch (IOException e) {
            log.error("Ошибка обработки изображения (variant={}): {}", variant, e.getMessage(), e);
            throw new NotCorrectImageException("Ошибка обработки изображения: " + e.getMessage());
        }
    }

    /**
     * Ресайз без кропа, сохраняя пропорции. Если maxSide == 0 или сторона <= maxSide — возвращаем исходник.
     */
    private BufferedImage resizeToMax(BufferedImage src, int maxSide) {

        int srcW = src.getWidth();
        int srcH = src.getHeight();
        int longer = Math.max(srcW, srcH);

        if (maxSide == 0 || longer <= maxSide) {
            return src;
        }

        float scale = (float) maxSide / longer;
        int dstW = Math.round(srcW * scale);
        int dstH = Math.round(srcH * scale);

        return scaleImage(src, dstW, dstH);
    }

    /**
     * Кроп по face box (или center) + ресайз до outputW × outputH.
     */
    private BufferedImage cropAndResize(BufferedImage src, PhotoCropVariant variant, FaceBox faceBox) {

        int srcW = src.getWidth();
        int srcH = src.getHeight();

        // 1. Считаем размер кропа в исходнике по aspect ratio
        float targetRatio = variant.getAspectRatio();

        int cropW, cropH;
        if ((float) srcW / srcH > targetRatio) {
            // исходник шире, чем нужно → по высоте
            cropH = srcH;
            cropW = Math.round(cropH * targetRatio);
        } else {
            // исходник выше, чем нужно → по ширине
            cropW = srcW;
            cropH = Math.round(cropW / targetRatio);
        }

        // 2. Центр кропа
        int centerX = srcW / 2;
        int centerY = srcH / 2;

        if (faceBox != null && variant.isFaceBased()) {
            centerX = faceBox.getX() + faceBox.getWidth() / 2;
            centerY = faceBox.getY() + faceBox.getHeight() / 2;
        }

        // 3. Левый верхний угол, с ограничением по границам исходника
        int x = Math.max(0, Math.min(centerX - cropW / 2, srcW - cropW));
        int y = Math.max(0, Math.min(centerY - cropH / 2, srcH - cropH));

        // 4. Кроп
        BufferedImage cropped = src.getSubimage(x, y, cropW, cropH);

        // 5. Ресайз до целевого размера
        int dstW = variant.getOutputW();
        int dstH = variant.getOutputH() > 0
                ? variant.getOutputH()
                : Math.round(dstW * (float) cropH / cropW);

        return scaleImage(cropped, dstW, dstH);
    }

    /**
     * Качественный ресайз через Graphics2D.
     */
    private BufferedImage scaleImage(BufferedImage src, int dstW, int dstH) {

        BufferedImage dst = new BufferedImage(dstW, dstH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = dst.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(src, 0, 0, dstW, dstH, null);
        g.dispose();
        return dst;
    }

    private byte[] encodeWebp(BufferedImage img) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        boolean written = ImageIO.write(img, "webp", out);

        if (!written) {
            throw new RuntimeException("WebP writer не зарегистрирован. " +
                    "Available writers: " + String.join(", ", ImageIO.getWriterFormatNames()));
        }

        byte[] bytes = out.toByteArray();
        if (bytes.length == 0) {
            throw new RuntimeException("WebP encoder вернул 0 байт");
        }
        return bytes;
    }
}