package io.github.ratewio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

public class Main {
    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();


    public static void main(String[] args) throws InterruptedException, ExecutionException {
        String letters = "RLRFR";
        int length = 100;
        int races = 1_000;

        int cpuCores = Runtime.getRuntime().availableProcessors();
        ExecutorService executor = Executors.newFixedThreadPool(cpuCores);


        List<Callable<Integer>> task = new ArrayList<>(races);

        for (int i = 0; i != races; ++i) {
            task.add(() -> {
                String route = DeliverRobot.generateRoute(letters, length);
                return calcR(route);
            });
        }


        for (Future<Integer> result : executor.invokeAll(task)) {
            System.out.printf("R matches in the route: %d\n", result.get());
        }

        executor.close();

        printSizeToFreq();
    }

    public static int calcR(String route) {
        int totalMatches = 0;
        int matches = 0;
        for (int i = 0; i != route.length(); ++i) {
            if (route.charAt(i) == 'R') {
                ++matches;
                ++totalMatches;
            } else {
                if (matches != 0) {
                    synchronized (sizeToFreq) {
                        sizeToFreq.merge(matches, 1, Integer::sum);
                    }
                    matches = 0;
                }
            }
        }
        if (matches != 0) {
            synchronized (sizeToFreq) {
                sizeToFreq.merge(matches, 1, Integer::sum);
            }
        }
        return totalMatches;
    }

    public static void printSizeToFreq() {
        System.out.println("===SizeToFreq===");

        Map.Entry<Integer, Integer> max = sizeToFreq
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .get();

        System.out.printf("Самое частое количество повторений %d (встретилось %d раз)\nДругие размеры:\n", max.getKey(), max.getValue());

        for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
            if (entry == max) {
                continue;
            }
            System.out.printf("- %d (%d раз)\n", entry.getKey(), entry.getValue());
        }
    }
}