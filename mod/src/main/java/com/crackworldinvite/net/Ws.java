package com.crackworldinvite.net;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

final class Ws {
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    /** base jaise wss://host ya wss://host/?key=abc ; path jaise /tunnel */
    static WebSocket open(String base, String path, WebSocket.Listener listener) throws Exception {
        URI u = URI.create(base.trim());
        String query = u.getRawQuery() == null ? "" : "?" + u.getRawQuery();
        URI full = URI.create(u.getScheme() + "://" + u.getRawAuthority() + path + query);
        // Free hosting ko jaagne mein ~1 minute lag sakta hai
        return HTTP.newWebSocketBuilder().connectTimeout(Duration.ofSeconds(90))
                .buildAsync(full, listener).get(90, TimeUnit.SECONDS);
    }
}
