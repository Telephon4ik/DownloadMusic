import java.io.*;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    private static final String IN_FILE_TXT = "inFile.txt";
    private static final String PATH_TO_MUSIC = "music/";
    public static void main(String[] args) {
        try {
            Files.createDirectories(Paths.get(PATH_TO_MUSIC));
            try (BufferedReader reader = new BufferedReader(new FileReader(IN_FILE_TXT))) {
                String musicUrl;
                int count = 1;
                while ((musicUrl = reader.readLine()) != null) {
                    String fileName = PATH_TO_MUSIC + "track_" + count + ".mp3";
                    System.out.println("Скачиваю: " + musicUrl);
                    downloadUsingNIO(musicUrl, fileName);
                    System.out.println("Файл сохранён: " + fileName);
                    long durationMs = getTrackDuration(count);
                    playMusic(fileName, durationMs);
                    count++;
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка: " + e.getMessage());
        }
    }
    private static void downloadUsingNIO(String strUrl, String file) throws IOException {
        URL url = new URL(strUrl);
        try (ReadableByteChannel byteChannel = Channels.newChannel(url.openStream());
             FileOutputStream stream = new FileOutputStream(file)) {
            stream.getChannel().transferFrom(byteChannel, 0, Long.MAX_VALUE);
        }
    }
    private static long getTrackDuration(int trackNumber) {
        switch (trackNumber) {
            case 1: return 389000;
            case 2: return 420000;
            case 3: return 325000;
            default: return 30000;
        }
    }
    private static void playMusic(String filePath, long durationMs) {
        try {
            File file = new File(filePath);
            String absolutePath = file.getAbsolutePath();
            System.out.println("Воспроизведение через WMP: " + absolutePath);
            String wmp = "C:\\Program Files\\Windows Media Player\\wmplayer.exe";
            ProcessBuilder pb = new ProcessBuilder(
                    wmp,
                    absolutePath
            );
            Process process = pb.start();
            Thread.sleep(durationMs);
            process.destroy();
            System.out.println("Трек завершён: " + absolutePath);
        } catch (Exception e) {
            System.err.println("Ошибка при запуске плеера: " + e.getMessage());
        }
    }
}