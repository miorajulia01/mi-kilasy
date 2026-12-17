package hei.school.notifier;

/**
 * Données envoyées aux canaux de notification de note (email, SMS, WhatsApp...).
 */
public class GradeNotification {

    private final String firstName;
    private final String title;
    private final double grade;
    private final String feedback;
    private final String email;
    private final String phone;

    public GradeNotification(String firstName, String title, double grade, String feedback, String email, String phone) {
        this.firstName = firstName;
        this.title = title;
        this.grade = grade;
        this.feedback = feedback;
        this.email = email;
        this.phone = phone;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getTitle() {
        return title;
    }

    public double getGrade() {
        return grade;
    }

    public String getFeedback() {
        return feedback;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }
}
