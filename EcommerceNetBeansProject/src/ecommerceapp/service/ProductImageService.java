package ecommerceapp.service;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class ProductImageService {
    public static String download(String imageUrl, int productId) throws IOException {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return null;
        }

        URL url = new URL(imageUrl.trim());
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        connection.setRequestProperty("User-Agent", "JavaShop/1.0");
        connection.setInstanceFollowRedirects(true);

        int status = connection.getResponseCode();
        if (status < 200 || status >= 300) {
            throw new IOException("Server returned HTTP " + status);
        }

        String contentType = connection.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            throw new IOException("URL does not contain an image.");
        }

        String extension = ".jpg";
        if (contentType.contains("png")) extension = ".png";
        else if (contentType.contains("gif")) extension = ".gif";
        else if (contentType.contains("jpeg")) extension = ".jpg";

        String fileName = "product-" + productId + extension;
        Path sourceDir = Paths.get("src", "ecommerceapp", "resources", "images");
        Files.createDirectories(sourceDir);
        Path sourceFile = sourceDir.resolve(fileName);

        try (InputStream input = connection.getInputStream()) {
            Files.copy(input, sourceFile, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            connection.disconnect();
        }

        Path buildDir = Paths.get("build", "classes", "ecommerceapp", "resources", "images");
        if (Files.isDirectory(buildDir.getParent().getParent())) {
            Files.createDirectories(buildDir);
            Files.copy(sourceFile, buildDir.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING);
        }

        return "/ecommerceapp/resources/images/" + fileName;
    }
}
