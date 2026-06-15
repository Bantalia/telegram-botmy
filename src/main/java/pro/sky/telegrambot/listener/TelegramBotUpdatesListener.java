package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.repositori.NotificationTaskRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@EnableScheduling
@Component
@RequiredArgsConstructor
public class TelegramBotUpdatesListener implements UpdatesListener {

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private NotificationTaskRepository repository;

    private static final Pattern TASK_PATTERN = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");


    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);
            if (update.message() != null && update.message().text() != null) {
                String text = update.message().text();
                long chatId = update.message().chat().id();

                // 2. Проверяем, является ли текст командой /start
                if ("/start".equals(text)) {
                    // 3. Отправляем приветствие
                    telegramBot.execute(new SendMessage(chatId, "Привет! Я твой бот-помощник! 👋. Пришли мне дату и текст в формате: 01.01.2024 20:00 Текст сообщения "));
                } else {
                    Matcher matcher = TASK_PATTERN.matcher(text);
                    if (matcher.find()) {
                        String dateTimeStr = matcher.group(1);
                        String taskText = matcher.group(3);
                        LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr, DATE_FORMATTER);

                        NotificationTask task = new NotificationTask();
                        task.setChatId(chatId);
                        task.setText(taskText);
                        task.setScheduledDate(dateTime);

                        repository.save(task);
                        telegramBot.execute(new SendMessage(chatId, "Ок, я запомнил!"));
                    }
                }
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

}
