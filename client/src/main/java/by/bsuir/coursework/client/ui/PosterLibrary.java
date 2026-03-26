package by.bsuir.coursework.client.ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;


public final class PosterLibrary {

    public static final class Meta {
        public final String age;
        public final String lang;
        public final String genre;
        public final String duration;
        public final boolean premiere;
        public final String posterResource;

        public Meta(String age, String lang, String genre, String duration, boolean premiere, String posterResource) {
            this.age = age;
            this.lang = lang;
            this.genre = genre;
            this.duration = duration;
            this.premiere = premiere;
            this.posterResource = posterResource;
        }
    }

    private static final Map<String, Meta> META = new LinkedHashMap<String, Meta>();

    static {
        put("Крик 7", "18+", "RU", "ужасы, детектив", "2 ч", true, "/posters/poster_01.png");
        put("К себе нежно", "12+", "RU", "мелодрама, комедия", "1 ч 55 мин", true, "/posters/poster_02.png");
        put("Царевна-лягушка 2", "6+", "RU", "фэнтези, семейный, приключения", "1 ч 45 мин", true, "/posters/poster_03.png");
        put("Ограбление в Лос-Анджелесе", "16+", "RU", "криминал, триллер, драма", "2 ч 20 мин", false, "/posters/poster_04.png");
        put("Драники", "6+", "RU", "комедия, семейный", "1 ч 30 мин", false, "/posters/poster_05.png");
        put("Дюна: Часть вторая", "12+", "EN", "фантастика, приключения", "2 ч 46 мин", true, "/posters/poster_06.png");
        put("Город теней", "16+", "RU", "триллер, драма", "2 ч 05 мин", false, "/posters/poster_07.png");
        put("Полет на Марс", "12+", "EN", "фантастика", "1 ч 58 мин", false, "/posters/poster_08.png");
        put("Снежный экспресс", "6+", "RU", "семейный, приключения", "1 ч 40 мин", false, "/posters/poster_09.png");
        put("Код: Ночь", "18+", "RU", "детектив, триллер", "2 ч 10 мин", true, "/posters/poster_10.png");
        put("Комната смеха", "12+", "RU", "комедия", "1 ч 25 мин", false, "/posters/poster_11.png");
        put("Легенда о воде", "6+", "RU", "приключения, семейный", "1 ч 50 мин", false, "/posters/poster_12.png");
        put("Вторая смена", "16+", "RU", "драма", "1 ч 52 мин", false, "/posters/poster_13.png");
        put("Пиксели 3", "6+", "RU", "анимация", "1 ч 20 мин", true, "/posters/poster_14.png");
        put("Ночной рейс", "18+", "EN", "боевик, триллер", "2 ч 03 мин", false, "/posters/poster_15.png");
    }

    private static void put(String title, String age, String lang, String genre, String duration, boolean premiere, String res) {
        META.put(title, new Meta(age, lang, genre, duration, premiere, res));
    }

    public static Meta metaFor(String title) {
        Meta m = META.get(title);
        if (m != null) return m;
        return new Meta("12+", "RU", "фильм", "", false, "/posters/poster_01.png");
    }

    public static ImageIcon loadPosterIcon(String resourcePath, int w, int h) {
        return loadPosterIconFit(resourcePath, w, h);
    }

    public static BufferedImage loadPosterImage(String resourcePath) {
        try {
            return readPoster(resourcePath);
        } catch (Exception e) {
            return null;
        }
    }

    public static ImageIcon loadPosterIconFit(String resourcePath, int w, int h) {
        try {
            BufferedImage img = readPoster(resourcePath);
            if (img == null) return null;
            if (img == null) return null;

            double scale = Math.min(w / (double) img.getWidth(), h / (double) img.getHeight());
            int scaledW = Math.max(1, (int) Math.round(img.getWidth() * scale));
            int scaledH = Math.max(1, (int) Math.round(img.getHeight() * scale));

            Image scaled = img.getScaledInstance(scaledW, scaledH, Image.SCALE_SMOOTH);
            BufferedImage canvas = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = canvas.createGraphics();
            try {
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g.setComposite(AlphaComposite.Clear);
                g.fillRect(0, 0, w, h);
                g.setComposite(AlphaComposite.SrcOver);
                int x = (w - scaledW) / 2;
                int y = (h - scaledH) / 2;
                g.drawImage(scaled, x, y, null);
            } finally {
                g.dispose();
            }
            return new ImageIcon(canvas);
        } catch (Exception e) {
            return null;
        }
    }

    public static ImageIcon loadPosterIconCover(String resourcePath, int w, int h) {
        try {
            BufferedImage img = readPoster(resourcePath);
            if (img == null) return null;
            if (img == null) return null;

            double scale = Math.max(w / (double) img.getWidth(), h / (double) img.getHeight());
            int scaledW = Math.max(1, (int) Math.round(img.getWidth() * scale));
            int scaledH = Math.max(1, (int) Math.round(img.getHeight() * scale));

            Image scaled = img.getScaledInstance(scaledW, scaledH, Image.SCALE_SMOOTH);
            BufferedImage canvas = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = canvas.createGraphics();
            try {
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g.setComposite(AlphaComposite.Clear);
                g.fillRect(0, 0, w, h);
                g.setComposite(AlphaComposite.SrcOver);
                int x = (w - scaledW) / 2;
                int y = (h - scaledH) / 2;
                g.drawImage(scaled, x, y, null);
            } finally {
                g.dispose();
            }
            return new ImageIcon(canvas);
        } catch (Exception e) {
            return null;
        }
    }

    private static BufferedImage readPoster(String resourcePath) throws Exception {
        if (resourcePath == null || resourcePath.trim().isEmpty()) return null;
        BufferedImage img = null;
        if (resourcePath.startsWith("/")) {
            try (InputStream in = PosterLibrary.class.getResourceAsStream(resourcePath)) {
                img = in == null ? null : ImageIO.read(in);
            }
        } else {
            File file = new File(resourcePath);
            if (file.exists() && file.isFile()) {
                img = ImageIO.read(file);
            }
        }
        img = trimUniformBorder(img);
        img = trimEmbeddedMatte(img);
        return img;
    }

    private static BufferedImage trimUniformBorder(BufferedImage src) {
        if (src == null) return null;
        int w = src.getWidth();
        int h = src.getHeight();
        if (w < 10 || h < 10) return src;

        int bg = src.getRGB(0, 0);
        int bgA = (bg >>> 24) & 0xFF;
        int bgR = (bg >>> 16) & 0xFF;
        int bgG = (bg >>> 8) & 0xFF;
        int bgB = bg & 0xFF;

        int left = w, right = -1, top = h, bottom = -1;
        int threshold = 28;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = src.getRGB(x, y);
                int a = (rgb >>> 24) & 0xFF;
                int r = (rgb >>> 16) & 0xFF;
                int g = (rgb >>> 8) & 0xFF;
                int b = rgb & 0xFF;
                int diff = Math.abs(a - bgA) + Math.abs(r - bgR) + Math.abs(g - bgG) + Math.abs(b - bgB);
                if (diff > threshold) {
                    if (x < left) left = x;
                    if (x > right) right = x;
                    if (y < top) top = y;
                    if (y > bottom) bottom = y;
                }
            }
        }

        if (right <= left || bottom <= top) return src;

        int padX = Math.max(2, (right - left) / 50);
        int padY = Math.max(2, (bottom - top) / 50);
        left = Math.max(0, left - padX);
        top = Math.max(0, top - padY);
        right = Math.min(w - 1, right + padX);
        bottom = Math.min(h - 1, bottom + padY);

        int cropW = right - left + 1;
        int cropH = bottom - top + 1;
        if (cropW < w * 0.35 || cropH < h * 0.35) {
            return src.getSubimage(left, top, cropW, cropH);
        }
        return src;
    }

    private static BufferedImage trimEmbeddedMatte(BufferedImage src) {
        if (src == null) return null;
        int w = src.getWidth();
        int h = src.getHeight();
        if (w < 50 || h < 50) return src;

        int left = 0;
        int right = w - 1;
        int top = 0;
        int bottom = h - 1;

        while (left < right && !hasContentColumn(src, left, h)) left++;
        while (right > left && !hasContentColumn(src, right, h)) right--;
        while (top < bottom && !hasContentRow(src, top, w)) top++;
        while (bottom > top && !hasContentRow(src, bottom, w)) bottom--;

        int cropW = right - left + 1;
        int cropH = bottom - top + 1;
        if (cropW <= 0 || cropH <= 0) return src;

        boolean shrunkEnough = cropW < w * 0.92 || cropH < h * 0.92;
        boolean stillReasonable = cropW > w * 0.28 && cropH > h * 0.28;
        if (shrunkEnough && stillReasonable) {
            int padX = Math.max(2, cropW / 80);
            int padY = Math.max(2, cropH / 80);
            left = Math.max(0, left - padX);
            top = Math.max(0, top - padY);
            right = Math.min(w - 1, right + padX);
            bottom = Math.min(h - 1, bottom + padY);
            cropW = right - left + 1;
            cropH = bottom - top + 1;
            return src.getSubimage(left, top, cropW, cropH);
        }
        return src;
    }

    private static boolean hasContentColumn(BufferedImage src, int x, int h) {
        int strong = 0;
        for (int y = 0; y < h; y += 2) {
            int rgb = src.getRGB(x, y);
            int a = (rgb >>> 24) & 0xFF;
            int r = (rgb >>> 16) & 0xFF;
            int g = (rgb >>> 8) & 0xFF;
            int b = rgb & 0xFF;
            int lum = (r * 299 + g * 587 + b * 114) / 1000;
            int max = Math.max(r, Math.max(g, b));
            if (a > 24 && (lum > 42 || max > 70)) strong++;
            if (strong >= Math.max(6, h / 45)) return true;
        }
        return false;
    }

    private static boolean hasContentRow(BufferedImage src, int y, int w) {
        int strong = 0;
        for (int x = 0; x < w; x += 2) {
            int rgb = src.getRGB(x, y);
            int a = (rgb >>> 24) & 0xFF;
            int r = (rgb >>> 16) & 0xFF;
            int g = (rgb >>> 8) & 0xFF;
            int b = rgb & 0xFF;
            int lum = (r * 299 + g * 587 + b * 114) / 1000;
            int max = Math.max(r, Math.max(g, b));
            if (a > 24 && (lum > 42 || max > 70)) strong++;
            if (strong >= Math.max(6, w / 45)) return true;
        }
        return false;
    }

    private PosterLibrary() {}
}
