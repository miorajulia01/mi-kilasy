package hei.school.notifier;

/**
 * Port de notification de note : le service métier dépend de cette abstraction,
 * pas d'un canal technique concret (email, SMS, WhatsApp...).
 */
public interface GradeNotifier {
    void send(GradeNotification notification);
}
