package com.itpc.server.utils;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileUtils {
    public static byte[] readFileContent(MultipartFile file) throws IOException {
        return file.getBytes();
    }
    
    public static void saveFile(byte[] content, String filePath) throws IOException {
        Path path = Paths.get(filePath);
        Files.write(path, content);
    }
}