import database.InMemoryDatabase;
import parser.CommandParser;
import model.Command;
import model.CommandType;
import exceptions.DatabaseException;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Command-Driven In-Memory Database ===");
        System.out.println("Commands: PUT, GET, DELETE, STOP, START, EXIT");

        InMemoryDatabase<String> database = new InMemoryDatabase<>();
        Scanner scanner = new Scanner(System.in);

        // Phase 5: Multi-threaded execution demonstration
        ExecutorService executorService = null;

        try {
            while (true) {
                System.out.print("\n> ");
                String inputLine = scanner.nextLine();

                try {
                    Command command = CommandParser.parse(inputLine);

                    switch (command.getType()) {
                        case PUT:
                            if (command.getTtl() != null) {
                                database.put(command.getKey(), command.getRawValue(), command.getTtl());
                                System.out.println("OK - Key " + command.getKey() + " set with TTL");
                            } else {
                                database.put(command.getKey(), command.getRawValue());
                                System.out.println("OK - Key " + command.getKey() + " set");
                            }
                            break;

                        case GET:
                            try {
                                String value = database.get(command.getKey());
                                System.out.println("Value: " + value);
                            } catch (DatabaseException e) {
                                System.out.println("ERROR: " + e.getMessage());
                            }
                            break;

                        case DELETE:
                            try {
                                database.delete(command.getKey());
                                System.out.println("OK - Key " + command.getKey() + " deleted");
                            } catch (DatabaseException e) {
                                System.out.println("ERROR: " + e.getMessage());
                            }
                            break;

                        case STOP:
                            database.stop();
                            System.out.println("Database stopped");
                            break;

                        case START:
                            database.start();
                            System.out.println("Database started");
                            break;

                        case EXIT:
                            System.out.println("Exiting...");
                            if (executorService != null) {
                                executorService.shutdown();
                            }
                            return;

                        default:
                            System.out.println("Unknown command");
                    }

                } catch (DatabaseException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }

                // Demo multi-threaded execution
                if ("demo".equalsIgnoreCase(inputLine)) {
                    runMultiThreadedDemo(database);
                }
            }
        } finally {
            scanner.close();
            if (executorService != null) {
                executorService.shutdown();
            }
        }
    }

    private static void runMultiThreadedDemo(InMemoryDatabase<String> database) {
        System.out.println("\n=== Starting Multi-threaded Demo ===");

        ExecutorService executor = Executors.newFixedThreadPool(5);

      
        for (int i = 0; i < 10; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                
                    database.put(threadId, "Value-" + threadId);
                    System.out.println("Thread " + threadId + ": PUT key " + threadId);

                    Thread.sleep(100);

                    if (threadId % 2 == 0) {
                        database.put(threadId, "Updated-" + threadId, 2000);
                        System.out.println("Thread " + threadId + ": Updated with TTL");
                    }

                    String value = database.get(threadId);
                    System.out.println("Thread " + threadId + ": GET returned " + value);

                    if (threadId % 3 == 0) {
                        database.delete(threadId);
                        System.out.println("Thread " + threadId + ": DELETE key " + threadId);
                    }

                } catch (Exception e) {
                    System.out.println("Thread " + threadId + " error: " + e.getMessage());
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Database size after demo: " + database.size());
        System.out.println("=== Multi-threaded Demo Complete ===");
    }
}