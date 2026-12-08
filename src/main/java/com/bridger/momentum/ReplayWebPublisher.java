package com.bridger.momentum;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Uploads the privacy-reviewed portable archive only after the player asks. */
final class ReplayWebPublisher {
    private static final String SITE = "https://bridgetap.vercel.app";
    static final int LIMIT = 4 * 1024 * 1024;
    private static final Pattern ID = Pattern.compile("\\s*\\{\\s*\"id\"\\s*:\\s*\"([a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12})\"\\s*}\\s*");

    static String publish(byte[] archive) throws IOException {
        return publish(new URL(SITE), archive);
    }

    static String publish(URL site, byte[] archive) throws IOException {
        if (archive.length > LIMIT) throw new IOException("Replay trop volumineux (4 Mio maximum).");
        HttpURLConnection request = (HttpURLConnection) new URL(site, "/api/replay").openConnection();
        request.setInstanceFollowRedirects(false);
        request.setConnectTimeout(10000);
        request.setReadTimeout(30000);
        request.setRequestMethod("POST");
        request.setRequestProperty("Content-Type", "application/octet-stream");
        request.setFixedLengthStreamingMode(archive.length);
        request.setDoOutput(true);
        try {
            try (OutputStream out = request.getOutputStream()) {
                out.write(archive);
            }
            int status = request.getResponseCode();
            if (status == 503) throw new IOException("Le stockage des replays n’est pas connecté au site.");
            if (status != 201) throw new IOException("Publication indisponible (HTTP " + status + ").");
            try (InputStream in = request.getInputStream()) {
                ByteArrayOutputStream response = new ByteArrayOutputStream();
                byte[] buffer = new byte[256];
                int count;
                while ((count = in.read(buffer)) != -1) {
                    if (response.size() + count > 1024) throw new IOException("Réponse du site trop longue.");
                    response.write(buffer, 0, count);
                }
                Matcher id = ID.matcher(new String(response.toByteArray(), StandardCharsets.UTF_8));
                if (!id.matches()) throw new IOException("Lien de replay invalide.");
                return new URL(site, "/replay/" + id.group(1)).toExternalForm();
            }
        } finally {
            request.disconnect();
        }
    }

    private ReplayWebPublisher() {}
}
