package hei.school.notifier;

import org.springframework.stereotype.Component;

@Component
public class SmsGradeNotifier implements GradeNotifier {

    @Override
    public void send(GradeNotification notification) {
        System.out.println("[SMS] " + notification.getPhone() + " : Votre note pour « " + notification.getTitle()
                + " » est disponible : " + String.valueOf(notification.getGrade()).replace('.', ',') + "/20.");
    }
}
