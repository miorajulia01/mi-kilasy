package hei.school.notifier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailGradeNotifier implements GradeNotifier {

    @Autowired
    private JavaMailSender mailSender;

    @Override
    public void send(GradeNotification notification) {
        String fullText = "Bonjour " + notification.getFirstName() + ",\n\n"
                + "Ta note pour « " + notification.getTitle() + " » est disponible : " + notification.getGrade() + "/20.\n";
        if (notification.getFeedback() != null && !notification.getFeedback().isBlank()) {
            fullText += "\nCommentaire de l'enseignant : " + notification.getFeedback() + "\n";
        }
        fullText += "\nL'équipe Kilasy";

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("notes@kilasy.test");
        message.setTo(notification.getEmail());
        message.setSubject("Kilasy : nouvelle note pour " + notification.getTitle());
        message.setText(fullText);
        mailSender.send(message);
        System.out.println("Email de note envoyé à " + notification.getEmail());
    }
}
