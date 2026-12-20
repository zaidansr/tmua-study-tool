package io.github.zaidansr.tmua;

import android.content.res.AssetManager;
import android.webkit.WebResourceResponse;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

final class OfficialPaperDownloads {
    static final String PATH = "/official-pdfs/";
    private static final String PUBLISHER_HOST = "uat-wp.s3.eu-west-2.amazonaws.com";
    private static final Map<String, String> NO_CACHE = Collections.singletonMap("Cache-Control", "no-store");

    private final AssetManager assets;
    private Map<String, JSONObject> papers;

    OfficialPaperDownloads(AssetManager assets) {
        this.assets = assets;
    }

    private synchronized JSONObject paperFor(String filename) throws IOException, JSONException {
        if (papers == null) {
            try (InputStream stream = assets.open("data/sources.json")) {
                ByteArrayOutputStream manifest = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int count;
                while ((count = stream.read(buffer)) != -1) manifest.write(buffer, 0, count);
                JSONArray sources = new JSONObject(manifest.toString("UTF-8")).getJSONArray("sources");
                Map<String, JSONObject> entries = new HashMap<>();
                for (int index = 0; index < sources.length(); index++) {
                    JSONObject source = sources.getJSONObject(index);
                    String path = source.getString("path");
                    if (path.matches("papers/[A-Za-z0-9._-]+\\.pdf")) {
                        entries.put(path.substring("papers/".length()), source);
                    }
                }
                papers = entries;
            }
        }
        return papers.get(filename);
    }

    WebResourceResponse download(String filename) {
        try {
            JSONObject paper = paperFor(filename);
            if (paper == null) return failed(404, "Unknown paper");
            URL url = new URL(paper.getString("url"));
            if (!"https".equals(url.getProtocol()) || !PUBLISHER_HOST.equals(url.getHost())
                    || url.getPort() != -1 || url.getUserInfo() != null) {
                return failed(403, "Invalid publisher address");
            }
            HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
            try {
                connection.setInstanceFollowRedirects(false);
                connection.setConnectTimeout(12000);
                connection.setReadTimeout(12000);
                if (connection.getResponseCode() != 200) return failed(502, "Publisher unavailable");
                byte[] bytes = new byte[paper.getInt("bytes")];
                try (DataInputStream input = new DataInputStream(connection.getInputStream())) {
                    input.readFully(bytes);
                    if (input.read() != -1) return failed(502, "Unexpected PDF size");
                }
                return new WebResourceResponse("application/pdf", null, 200, "OK",
                    NO_CACHE, new ByteArrayInputStream(bytes));
            } finally {
                connection.disconnect();
            }
        } catch (IOException | JSONException error) {
            return failed(502, "Publisher download failed");
        }
    }

    private static WebResourceResponse failed(int status, String reason) {
        return new WebResourceResponse("text/plain", "UTF-8", status, reason,
            NO_CACHE, new ByteArrayInputStream(new byte[0]));
    }
}
