package pro.sky.telegrambot.scheduler;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.repositori.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NotificationScheduler {

    @Autowired
    private NotificationTaskRepository repository;

    @Autowired
    private TelegramBot telegramBot;

    // Запуск каждую минуту
    @Scheduled(cron = "0 0/1 * * * *")
    public void sendNotifications() {
        // Обрезаем время до минут
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

        List<NotificationTask> tasks = repository.findAllByScheduledDateBefore(now);

        for (NotificationTask task : tasks) {
            telegramBot.execute(new SendMessage(task.getChatId(), task.getText()));
            // Удаляем задачу после отправки
            repository.delete(task);
        }
    }
}