package com.fitness;

import com.fitness.model.Client;
import com.fitness.model.Trainer;
import com.fitness.model.Training;
import com.fitness.repository.InMemoryTrainingRepository;
import com.fitness.repository.TrainingRepository;
import com.fitness.service.TrainingService;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

public class Main {
    public static void main(String[] args) {
        String configPath = System.getProperty("app.config", "config/dev.properties");

        System.out.println("=== Конфигурация приложения ===");
        ApplicationConfig config = new ApplicationConfig(configPath);
        System.out.println("Environment: " + config.getEnvironment());
        System.out.println("Max participants: " + config.getMaxParticipants());
        System.out.println("Secret Token: " + config.getSecretToken()); // Вывод секрета
        System.out.println();

        TrainingRepository repository = new InMemoryTrainingRepository();
        TrainingService service = new TrainingService(repository, new SimpleMeterRegistry(), config);

        Trainer trainer = new Trainer(1, "Денисенко Надежда", "Йога");
        Training yoga = new Training(100, "Утренняя йога", trainer, 10);
        repository.save(yoga);

        Client anna = new Client(1, "Анна");
        Client boris = new Client(2, "Борис");
        Client viktor = new Client(3, "Виктор");

        service.enrollClient(100, anna);
        service.enrollClient(100, boris);

        try {
            service.enrollClient(100, viktor);
            System.out.println("Виктор записан (лимит конфига позволяет)");
        } catch (IllegalStateException e) {
            System.out.println("Ожидаемая ошибка: " + e.getMessage());
        }

        System.out.println("Итог: " + service.getTraining(100));
    }
}


