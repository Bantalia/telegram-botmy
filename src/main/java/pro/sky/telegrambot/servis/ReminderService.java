package pro.sky.telegrambot.servis;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.repositori.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderService {

    private final NotificationTaskRepository notificationTaskRepository;
    private final TelegramBot bot;

    // Запуск задачи каждую минуту
    @Scheduled(fixedDelay = 60000)
    public void sendReminders() {
        // 1. Получаем задачи, время которых пришло
        List<NotificationTask> tasks = notificationTaskRepository.findAllByScheduledDateBefore(LocalDateTime.now());
        for (NotificationTask task : tasks) {
            try {
                // 2. Создаем сообщение
                SendMessage sendMessage = new SendMessage(
                        task.getChatId().toString(),
                        task.getText()
                );

                // 3. Отправляем
                bot.execute(sendMessage);
                log.info("Уведомление отправлено в чат: {}", task.getChatId());

                // 4. Удаляем задачу, чтобы не отправить повторно
                notificationTaskRepository.delete(task);

            } catch (Exception e) {
                log.error("Ошибка при отправке сообщения в чат {}: {}",
                        task.getChatId(), e.getMessage());
            }
        }
    }
}