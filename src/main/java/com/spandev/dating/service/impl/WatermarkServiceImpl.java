package com.spandev.dating.service.impl;

import com.spandev.dating.service.iface.WatermarkService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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

    // Форматтер для чисел с точкой
    private final DecimalFormat decimalFormat;

    public WatermarkServiceImpl() {
        // Устанавливаем американскую локаль для точек вместо запятых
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
            // 1. Проверяем FFmpeg
            checkFfmpeg();

            // 2. Загружаем водяной знак
            loadWatermark();

            // 3. Создаем временную директорию
            createTempDirectory();

            initialized = true;

            log.info("✅ Сервис водяных знаков инициализирован");
            log.info("FFmpeg доступен: {}", ffmpegAvailable);
            log.info("Водяной знак загружен: {}",
                    watermarkFile != null ? watermarkFile.getAbsolutePath() : "НЕТ");

        } catch (Exception e) {
            log.error("❌ Ошибка инициализации сервиса водяных знаков: {}", e.getMessage(), e);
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
                    if (line.contains("ffmpeg version")) {
                        break;
                    }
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
                // Загружаем из classpath
                String resourcePath = watermarkPath.substring("classpath:".length());
                Resource resource = new ClassPathResource(resourcePath);

                if (resource.exists()) {
                    // Копируем ресурс во временный файл
                    watermarkFile = File.createTempFile("watermark_", ".png");
                    try (InputStream inputStream = resource.getInputStream()) {
                        Files.copy(inputStream, watermarkFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                    log.info("✅ Водяной знак загружен из classpath: {} ({} байт)",
                            watermarkFile.getAbsolutePath(), watermarkFile.length());
                    return;
                } else {
                    log.warn("Файл водяного знака не найден в classpath: {}", resourcePath);
                }
            } else {
                // Загружаем как обычный файл
                File file = new File(watermarkPath);
                if (file.exists() && file.isFile()) {
                    watermarkFile = file;
                    log.info("✅ Водяной знак загружен из файла: {} ({} байт)",
                            file.getAbsolutePath(), file.length());
                    return;
                } else {
                    log.warn("Файл водяного знака не найден: {}", watermarkPath);
                }
            }

            // Если файл не найден, создаем простой водяной знак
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

            // Создаем простое изображение с текстом
            int width = 300;
            int height = 100;

            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();

            // Настраиваем сглаживание
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Полупрозрачный черный фон
            graphics.setColor(new Color(0, 0, 0, 150));
            graphics.fillRect(0, 0, width, height);

            // Белый текст
            graphics.setColor(Color.WHITE);
            graphics.setFont(new Font("Arial", Font.BOLD, 24));

            // Центрируем текст
            String text = "DATING APP";
            FontMetrics metrics = graphics.getFontMetrics();
            int x = (width - metrics.stringWidth(text)) / 2;
            int y = ((height - metrics.getHeight()) / 2) + metrics.getAscent();

            graphics.drawString(text, x, y);
            graphics.dispose();

            // Сохраняем изображение
            ImageIO.write(image, "PNG", watermarkFile);

            log.info("✅ Создан простой водяной знак: {} ({} байт)",
                    watermarkFile.getAbsolutePath(), watermarkFile.length());

        } catch (Exception e) {
            log.error("❌ Ошибка при создании водяного знака: {}", e.getMessage(), e);
            watermarkFile = null;
        }
    }

    private void createTempDirectory() {
        try {
            Path tempPath = Paths.get(tempDir);
            if (!Files.exists(tempPath)) {
                Files.createDirectories(tempPath);
                log.info("✅ Создана временная директория: {}", tempDir);
            }
        } catch (IOException e) {
            log.error("❌ Ошибка при создании временной директории: {}", e.getMessage(), e);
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
                initialized ? "✅ ДА" : "❌ НЕТ",
                ffmpegAvailable ? "✅ ДА" : "❌ НЕТ",
                watermarkFile != null ? watermarkFile.getAbsolutePath() : "не загружен",
                watermarkFile != null && watermarkFile.exists() ? watermarkFile.length() + " байт" : "0 байт",
                tempDir,
                watermarkPath
        );
    }

    @Override
    public MultipartFile addWatermark(MultipartFile videoFile, String position, float opacity) throws IOException {
        log.info("🎬 Наложение водяного знака на видео: {} ({} байт)",
                videoFile.getOriginalFilename(), videoFile.getSize());

        if (!isWatermarkAvailable()) {
            throw new IOException("Сервис водяных знаков недоступен. FFmpeg: " + ffmpegAvailable +
                    ", файл: " + (watermarkFile != null));
        }

        File inputFile = null;
        File outputFile = null;

        try {
            // 1. Сохраняем входное видео во временный файл
            inputFile = saveToTempFile(videoFile, "input_");
            log.info("Входной файл сохранен: {} ({} байт)",
                    inputFile.getAbsolutePath(), inputFile.length());

            // 2. Создаем выходной файл
            String outputFileName = "watermarked_" + UUID.randomUUID() + ".mp4";
            outputFile = new File(tempDir, outputFileName);

            // 3. Строим команду FFmpeg
            String command = buildFfmpegCommand(
                    inputFile.getAbsolutePath(),
                    outputFile.getAbsolutePath(),
                    watermarkFile.getAbsolutePath(),
                    position,
                    opacity
            );

            log.info("Команда FFmpeg: {}", command);

            // 4. Выполняем команду
            executeCommand(command);

            // 5. Проверяем результат
            if (!outputFile.exists()) {
                throw new IOException("Выходной файл не создан");
            }

            if (outputFile.length() == 0) {
                throw new IOException("Выходной файл пуст");
            }

            log.info("✅ Водяной знак успешно наложен!");
            log.info("Входной размер: {} байт, выходной: {} байт",
                    inputFile.length(), outputFile.length());

            // 6. Конвертируем результат в MultipartFile
            return convertToMultipartFile(outputFile,
                    addWatermarkSuffix(videoFile.getOriginalFilename()));

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Процесс наложения водяного знака прерван", e);
        } catch (Exception e) {
            log.error("❌ Ошибка при наложении водяного знака: {}", e.getMessage(), e);
            throw new IOException("Не удалось наложить водяной знак: " + e.getMessage(), e);
        } finally {
            // Очищаем временные файлы
            deleteTempFile(inputFile);
        }
    }

    private String buildFfmpegCommand(String inputPath, String outputPath,
                                      String watermarkPath, String position, float opacity) {
        // Определяем позицию водяного знака
        String positionParam = getPosition(position);

        // Форматируем opacity с точкой
        String opacityFormatted = decimalFormat.format(opacity);

        // Строим фильтр с учетом прозрачности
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

        return String.format(
                "%s -y -i \"%s\" -i \"%s\" " +
                        "-filter_complex \"%s\" " +
                        "-c:v libx264 -preset fast -crf 23 " +
                        "-c:a copy " +
                        "-movflags +faststart " +
                        "\"%s\"",
                ffmpegPath, inputPath, watermarkPath, filter, outputPath
        );
    }

//    private String getPosition(String position) {
//        switch (position.toLowerCase()) {
//            case "top-left":
//                return "10:10";  // 10 пикселей от краев
//            case "top-right":
//                return "main_w-overlay_w-10:10";  // Правильный синтаксис
//            case "bottom-left":
//                return "10:main_h-overlay_h-10";
//            case "center":
//                return "(main_w-overlay_w)/2:(main_h-overlay_h)/2";
//            default: // bottom-right
//                return "main_w-overlay_w-10:main_h-overlay_h-10";  // Используем main_w/main_h
//        }
//    }

    private String getPosition(String position) {
        switch (position.toLowerCase()) {
            case "top-left":
                return "100:70";  // x=10, y=10
            case "top-right":
                return "W-w-10:10";  // Ширина основного - ширина оверлея - 10
            case "bottom-left":
                return "10:H-h-10";  // Высота основного - высота оверлея - 10
            case "center":
                return "(W-w)/2:(H-h)/2";  // Центр по обоим осям
            default: // bottom-right
                return "W-w-10:H-h-10";  // Правый нижний угол
        }
    }

    private void executeCommand(String command) throws IOException, InterruptedException {
        log.info("Выполнение команды FFmpeg...");

        ProcessBuilder processBuilder = new ProcessBuilder("sh", "-c", command);
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();

        // Читаем вывод команды для отладки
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
            log.error("❌ FFmpeg завершился с ошибкой. Код: {}", exitCode);
            log.error("Вывод FFmpeg:\n{}", output);
            throw new IOException("FFmpeg завершился с ошибкой. Код: " + exitCode);
        }

        log.info("✅ FFmpeg выполнен успешно");
    }

    private File saveToTempFile(MultipartFile file, String prefix) throws IOException {
        String originalName = file.getOriginalFilename();
        String extension = getFileExtension(originalName);

        File tempFile = File.createTempFile(prefix, extension, new File(tempDir));
        file.transferTo(tempFile);
        return tempFile;
    }

    private String getFileExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf('.'));
        }
        return ".mp4";
    }

    private String addWatermarkSuffix(String originalName) {
        if (originalName == null) {
            return "video_watermarked.mp4";
        }

        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex > 0) {
            return originalName.substring(0, dotIndex) + "_watermarked" +
                    originalName.substring(dotIndex);
        }

        return originalName + "_watermarked.mp4";
    }

    private MultipartFile convertToMultipartFile(File file, String filename) throws IOException {
        byte[] fileData = Files.readAllBytes(file.toPath());

        // Удаляем временный файл
        if (!file.delete()) {
            log.warn("Не удалось удалить временный файл: {}", file.getAbsolutePath());
            file.deleteOnExit();
        }

        return new MultipartFile() {
            @Override
            public String getName() {
                return "video";
            }

            @Override
            public String getOriginalFilename() {
                return filename;
            }

            @Override
            public String getContentType() {
                return "video/mp4";
            }

            @Override
            public boolean isEmpty() {
                return fileData.length == 0;
            }

            @Override
            public long getSize() {
                return fileData.length;
            }

            @Override
            public byte[] getBytes() throws IOException {
                return fileData;
            }

            @Override
            public InputStream getInputStream() throws IOException {
                return new ByteArrayInputStream(fileData);
            }

            @Override
            public void transferTo(File dest) throws IOException, IllegalStateException {
                Files.write(dest.toPath(), fileData);
            }
        };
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
    public MultipartFile addWatermark(MultipartFile videoFile) throws IOException {
        return addWatermark(videoFile, "bottom-right", 0.7f);
    }
}