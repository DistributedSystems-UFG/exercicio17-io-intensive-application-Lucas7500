import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ClientBenchmark {
    public static void main(String[] args) throws InterruptedException {
        int durationSeconds = 10;
        int numThreads = 100; // number of concurrent clients

        System.out.println("Warmup...");
        Thread.sleep(1000);

        System.out.println("Benchmarking SingleThreadedServer (Port 8081)...");
        long singleThroughput = runBenchmark(8081, durationSeconds, numThreads);
        System.out.println("SingleThreadedServer Throughput: " + singleThroughput + " req/s\n");

        System.out.println("Benchmarking MultiThreadedServer - Thread per request (Port 8082)...");
        long multiThroughput = runBenchmark(8082, durationSeconds, numThreads);
        System.out.println("MultiThreadedServer Throughput: " + multiThroughput + " req/s\n");

        System.out.println("Benchmarking ThreadPoolServer (Port 8083)...");
        long poolThroughput = runBenchmark(8083, durationSeconds, numThreads);
        System.out.println("ThreadPoolServer Throughput: " + poolThroughput + " req/s\n");

        stopServer(8081);
        stopServer(8082);
        stopServer(8083);
    }

    private static long runBenchmark(int port, int durationSeconds, int numThreads) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        long startTime = System.currentTimeMillis();
        long endTime = startTime + (durationSeconds * 1000);

        Runnable task = () -> {
            while (System.currentTimeMillis() < endTime) {
                try (Socket socket = new Socket("localhost", port);
                     PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                     BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                    out.println("READ");
                    String response = in.readLine();
                    if (response != null) {
                        successCount.incrementAndGet();
                    }
                } catch (IOException e) {
                    // Ignored
                }
            }
        };

        for (int i = 0; i < numThreads; i++) {
            executor.submit(task);
        }

        executor.shutdown();
        executor.awaitTermination(durationSeconds + 5, TimeUnit.SECONDS);

        long actualDuration = System.currentTimeMillis() - startTime;
        return (long) (successCount.get() / (actualDuration / 1000.0));
    }

    private static void stopServer(int port) {
        try (Socket socket = new Socket("localhost", port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out.println("STOP");
            in.readLine();
        } catch (IOException e) {
            // Server stopped
        }
    }
}
