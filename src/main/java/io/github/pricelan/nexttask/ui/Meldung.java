package io.github.pricelan.nexttask.ui;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import io.github.pricelan.nexttask.service.KeineBerechtigungException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Meldung {

    private Meldung() {
    }
    private static final Logger LOG = LoggerFactory.getLogger(Meldung.class);

    public static void erfolg(String text) {
        Notification meldung = Notification.show(text, 3000, Notification.Position.TOP_CENTER);
        meldung.addThemeVariants(NotificationVariant.SUCCESS);
    }

    public static void fehler(String text) {
        Notification meldung = Notification.show(text, 5000, Notification.Position.TOP_CENTER);
        meldung.addThemeVariants(NotificationVariant.ERROR);
    }

    public static void fehler(RuntimeException ex){
        if (ex instanceof IllegalArgumentException
        || ex instanceof IllegalStateException
        || ex instanceof KeineBerechtigungException) {
            fehler(ex.getMessage());
        } else {
            LOG.error("Unerwarteter Fehler", ex);
            fehler("Aktion fehlgeschlagen. Bitte erneut versuchen.");
        }
    }

}
