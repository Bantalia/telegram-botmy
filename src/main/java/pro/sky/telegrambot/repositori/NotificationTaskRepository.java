package pro.sky.telegrambot.repositori;

import org.springframework.data.jpa.repository.JpaRepository;
import pro.sky.telegrambot.entity.NotificationTask;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationTaskRepository extends JpaRepository<NotificationTask, Long> {
    // Ищем все задачи, у которых дата выполнения меньше или равна текущему времени
    List<NotificationTask> findAllByScheduledDateBefore(LocalDateTime dateTime);
}