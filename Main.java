import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        int numberOfThreads = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);

        // Запускаем 1000 потоков
        for (int i = 0; i < numberOfThreads; i++) {
            executor.submit(() -> {
                // Генерируем маршрут
                String route = Robot.generateRoute("RLRFR", 100);

                // Считаем количество 'R'
                int countR = 0;
                for (char c : route.toCharArray()) {
                    if (c == 'R') {
                        countR++;
                    }
                }

                // Потокобезопасное обновление мапы
                synchronized (Robot.sizeToFreq) {
                    Robot.sizeToFreq.put(countR, Robot.sizeToFreq.getOrDefault(countR, 0) + 1);
                }
            });
        }

        // Завершаем работу пула потоков
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        // Находим самое частое количество повторений
        int mostFrequentCount = -1;
        int maxFrequency = -1;

        for (Map.Entry<Integer, Integer> entry : Robot.sizeToFreq.entrySet()) {
            if (entry.getValue() > maxFrequency) {
                maxFrequency = entry.getValue();
                mostFrequentCount = entry.getKey();
            }
        }
        final  int finalMostFrequentCount = mostFrequentCount;

        // Выводим результат
        System.out.println("Самое частое количество повторений " + mostFrequentCount +
                " (встретилось " + maxFrequency + " раз)");

        System.out.println("Другие размеры:");
        // Сортируем остальные по частоте (по убыванию)
        Robot.sizeToFreq.entrySet().stream()
                .filter(entry -> entry.getKey() != finalMostFrequentCount)
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(entry ->
                        System.out.println("- " + entry.getKey() + " (" + entry.getValue() + " раз)"));
    }
}

