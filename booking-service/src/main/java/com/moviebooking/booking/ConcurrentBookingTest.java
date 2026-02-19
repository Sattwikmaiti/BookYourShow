package com.moviebooking.booking;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConcurrentBookingTest {

    private static final String URL =
            "http://localhost:8082/api/bookings/lock";

    public static void main(String[] args) throws Exception {

        int threadCount = 2;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);

        HttpClient client = HttpClient.newHttpClient();

        String[] users = {
                "712bcd93-4794-4716-afaa-a11585e61d46",
                "bbc0d465-b292-4adb-b6d4-bbdc70eadb68"
        };

        for (String userId : users) {
            executor.submit(() -> {
                try {
                    readyLatch.countDown();      // Thread ready
                    startLatch.await();          // Wait for signal

                    sendRequest(client, userId);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        // Wait until all threads are ready
        readyLatch.await();

        System.out.println("🔥 Sending concurrent requests...");
        startLatch.countDown();   // Release all threads at same time

        executor.shutdown();
    }

    private static void sendRequest(HttpClient client, String userId) throws Exception {

        String json = """
                {
                  "showId": "021de359-5e57-4554-9314-172dddbdee74",
                  "seatIds": ["B2"],
                  "userId": "%s"
                }
                """.formatted(userId);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println(Thread.currentThread().getName()
                + " → Status: " + response.statusCode()
                + " → Body: " + response.body());
    }
}
