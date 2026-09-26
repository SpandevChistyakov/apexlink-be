package com.spandev.dating.service.impl;

import com.spandev.dating.service.iface.WatermarkService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
public class WatermarkServiceImpl implements WatermarkService {

    @Value("${app.ffmpeg.path:ffmpeg}")
    private String ffmpegPath;

    @Value("${app.watermark.path:classpath:img/watermark.png}")
    private String watermarkPath;

    @Value("${app.video.temp.dir:/tmp/video_processing}")
    private String tempDir;

    private boolean ffmpegAvailable = false;
    private File watermarkFile = null;
    private boolean initialized = false;

    private final DecimalFormat decimalFormat;

    public WatermarkServiceImpl() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setDecimalSeparator('.');
        decimalFormat = new DecimalFormat("#0.##", symbols);
        decimalFormat.setMinimumFractionDigits(2);
        decimalFormat.setMaximumFractionDigits(2);
    }

    @PostConstruct
    public void init() {
        log.info("Инициализация сервиса водяных знаков...");

        try {
            checkFfmpeg();
            loadWatermark();
            createTempDirectory();

            initialized = true;

            log.info("Сервис водяных знаков инициализирован");
            log.info("FFmpeg доступен: {}", ffmpegAvailable);
            log.info("Водяной знак загружен: {}",
                    watermarkFile != null ? watermarkFile.getAbsolutePath() : "НЕТ");

        } catch (Exception e) {
            log.error("Ошибка инициализации сервиса водяных знаков: {}", e.getMessage(), e);
            initialized = false;
        }
    }

    private void checkFfmpeg() {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(ffmpegPath, "-version");
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line);
                    if (line.contains("ffmpeg version")) break;
                }
            }

            int exitCode = process.waitFor();

            if (exitCode == 0 && output.toString().contains("ffmpeg version")) {
                ffmpegAvailable = true;
                log.info("FFmpeg найден: {}", output.toString().split("\n")[0]);
            } else {
                log.error("FFmpeg не найден или недоступен");
                ffmpegAvailable = false;
            }
        } catch (Exception e) {
            log.error("Ошибка при проверке FFmpeg: {}", e.getMessage());
            ffmpegAvailable = false;
        }
    }

    private void loadWatermark() {
        log.info("Загрузка водяного знака из: {}", watermarkPath);

        try {
            if (watermarkPath.startsWith("classpath:")) {
                String resourcePath = watermarkPath.substring("classpath:".length());
                Resource resource = new ClassPathResource(resourcePath);

                if (resource.exists()) {
                    watermarkFile = File.createTempFile("watermark_", ".png");
                    try (InputStream inputStream = resource.getInputStream()) {
                        Files.copy(inputStream, watermarkFile.toPath(),
                                StandardCopyOption.REPLACE_EXISTING);
                    }
                    log.info("Водяной знак загружен из classpath: {} ({} байт)",
                            watermarkFile.getAbsolutePath(), watermarkFile.length());
                    return;
                } else {
                    log.warn("Файл водяного знака не найден в classpath: {}", resourcePath);
                }
            } else {
                File file = new File(watermarkPath);
                if (file.exists() && file.isFile()) {
                    watermarkFile = file;
                    log.info("Водяной знак загружен из файла: {} ({} байт)",
                            file.getAbsolutePath(), file.length());
                    return;
                } else {
                    log.warn("Файл водяного знака не найден: {}", watermarkPath);
                }
            }

            log.info("Создание простого водяного знака...");
            createSimpleWatermark();

        } catch (Exception e) {
            log.error("Ошибка при загрузке водяного знака: {}", e.getMessage(), e);
            createSimpleWatermark();
        }
    }

    private void createSimpleWatermark() {
        try {
            watermarkFile = File.createTempFile("watermark_", ".png");

            int width = 300;
            int height = 100;

            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();

            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(0, 0, 0, 150));
            graphics.fillRect(0, 0, width, height);
            graphics.setColor(Color.WHITE);
            graphics.setFont(new Font("Arial", Font.BOLD, 24));

            String text = "DATING APP";
            FontMetrics metrics = graphics.getFontMetrics();
            int x = (width - metrics.stringWidth(text)) / 2;
            int y = ((height - metrics.getHeight()) / 2) + metrics.getAscent();

            graphics.drawString(text, x, y);
            graphics.dispose();

            ImageIO.write(image, "PNG", watermarkFile);

            log.info("Создан простой водяной знак: {} ({} байт)",
                    watermarkFile.getAbsolutePath(), watermarkFile.length());

        } catch (Exception e) {
            log.error("Ошибка при создании водяного знака: {}", e.getMessage(), e);
            watermarkFile = null;
        }
    }

    private void createTempDirectory() {
        try {
            Path tempPath = Paths.get(tempDir);
            if (!Files.exists(tempPath)) {
                Files.createDirectories(tempPath);
                log.info("Создана временная директория: {}", tempDir);
            }
        } catch (IOException e) {
            log.error("Ошибка при создании временной директории: {}", e.getMessage(), e);
        }
    }

    @Override
    public boolean isWatermarkAvailable() {
        return initialized && ffmpegAvailable && watermarkFile != null && watermarkFile.exists();
    }

    @Override
    public String getServiceStatus() {
        return String.format(
                "Статус сервиса водяных знаков:\n" +
                        "--------------------------------\n" +
                        "Инициализирован: %s\n" +
                        "FFmpeg доступен: %s\n" +
                        "Файл водяного знака: %s\n" +
                        "Размер файла: %s\n" +
                        "Временная директория: %s\n" +
                        "Конфигурационный путь: %s",
                initialized ? "ДА" : "НЕТ",
                ffmpegAvailable ? "ДА" : "НЕТ",
                watermarkFile != null ? watermarkFile.getAbsolutePath() : "не загружен",
                watermarkFile != null && watermarkFile.exists()
                        ? watermarkFile.length() + " байт" : "0 байт",
                tempDir,
                watermarkPath
        );
    }

    @Override
    public File addWatermark(File videoFile, String position, float opacity) throws IOException {
        log.info("Наложение водяного знака на файл: {} ({} байт)",
                videoFile.getName(), videoFile.length());

        if (!isWatermarkAvailable()) {
            throw new IOException("Сервис водяных знаков недоступен. FFmpeg: " + ffmpegAvailable);
        }

        File outputFile = null;

        try {
            String outputFileName = "watermarked_" + UUID.randomUUID() + ".mp4";
            outputFile = new File(tempDir, outputFileName);

            String[] args = buildFfmpegArgs(
                    videoFile.getAbsolutePath(),
                    outputFile.getAbsolutePath(),
                    watermarkFile.getAbsolutePath(),
                    position,
                    opacity
            );

            log.info("Запускаю FFmpeg с {} аргументами", args.length);

            executeCommand(args);

            if (!outputFile.exists() || outputFile.length() == 0) {
                throw new IOException("Выходной файл не создан или пуст");
            }

            log.info("Водяной знак наложен. Выходной размер: {} байт", outputFile.length());

            return outputFile;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            if (outputFile != null) deleteTempFile(outputFile);
            throw new IOException("Процесс прерван", e);
        } catch (Exception e) {
            if (outputFile != null) deleteTempFile(outputFile);
            log.error("Ошибка при наложении водяного знака: {}", e.getMessage(), e);
            throw new IOException("Не удалось наложить водяной знак: " + e.getMessage(), e);
        }
    }

    private String[] buildFfmpegArgs(String inputPath, String outputPath,
                                     String watermarkPath, String position, float opacity) {
        String positionParam = getPosition(position);
        String opacityFormatted = decimalFormat.format(opacity);

        String filter;
        if (opacity < 1.0f) {
            filter = String.format(
                    "[1:v]format=rgba,colorchannelmixer=aa=%s[wm];" +
                            "[0:v][wm]overlay=%s",
                    opacityFormatted, positionParam
            );
        } else {
            filter = String.format("[1:v]format=rgba[wm];[0:v][wm]overlay=%s", positionParam);
        }

        return new String[]{
                ffmpegPath, "-y",
                "-i", inputPath,
                "-i", watermarkPath,
                "-filter_complex", filter,
                "-c:v", "libx264", "-preset", "fast", "-crf", "23",
                "-c:a", "copy",
                "-movflags", "+faststart",
                outputPath
        };
    }

    private String getPosition(String position) {
        switch (position.toLowerCase()) {
            case "top-left":
                return "100:70";
            case "top-right":
                return "W-w-10:10";
            case "bottom-left":
                return "10:H-h-10";
            case "center":
                return "(W-w)/2:(H-h)/2";
            default:
                return "W-w-10:H-h-10";
        }
    }

    private void executeCommand(String... args) throws IOException, InterruptedException {
        log.info("Выполнение FFmpeg с {} аргументами", args.length);

        ProcessBuilder processBuilder = new ProcessBuilder(args);
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();

        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                log.debug("FFmpeg: {}", line);
            }
        }

        int exitCode = process.waitFor();

        if (exitCode != 0) {
            log.error("FFmpeg завершился с ошибкой. Код: {}", exitCode);
            log.error("Вывод FFmpeg:\n{}", output);
            throw new IOException("FFmpeg завершился с ошибкой. Код: " + exitCode);
        }

        log.info("FFmpeg выполнен успешно");
    }

    private void deleteTempFile(File file) {
        if (file != null && file.exists()) {
            try {
                if (!file.delete()) {
                    log.warn("Не удалось удалить файл: {}", file.getAbsolutePath());
                    file.deleteOnExit();
                }
            } catch (Exception e) {
                log.warn("Ошибка при удалении файла: {}", e.getMessage());
            }
        }
    }

    @Override
    public File addWatermark(File videoFile) throws IOException {
        return addWatermark(videoFile, "bottom-right", 0.7f);
    }
}