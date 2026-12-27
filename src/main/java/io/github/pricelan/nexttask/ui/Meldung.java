package io.github.pricelan.nexttask.ui;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

public final class Meldung {

    private Meldung() {
    }

    public static void erfolg(String text) {
        Notification meldung = Notification.show(text, 3000, Notification.Position.TOP_CENTER);
        meldung.addThemeVariants(NotificationVariant.SUCCESS);
    }

    public static void fehler(String text) {
        Notification meldung = Notification.show(text, 5000, Notification.Position.TOP_CENTER);
        meldung.addThemeVariants(NotificationVariant.ERROR);
    }
}
