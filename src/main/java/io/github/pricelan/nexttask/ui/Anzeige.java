package io.github.pricelan.nexttask.ui;

import com.vaadin.flow.component.html.Span;
import io.github.pricelan.nexttask.service.dto.AufgabenStatusDto;

import java.util.Locale;

public class Anzeige {

    private Anzeige() {
    }

    public static String status(AufgabenStatusDto status) {
        if (status == null) {
            return "Alle";
        }
        return switch (status) {
            case OFFEN -> "offen";
            case IN_BEARBEITUNG -> "in Bearbeitung";
            case ERLEDIGT -> "erledigt";
        };
    }

    public static String rolle(String rolle) {
            return switch (rolle) {
                case "ADMIN" -> "Admin";
                case "PROJEKTLEITUNG" -> "Projektleitung";
                case "MITARBEITENDE" -> "Mitarbeitende";
                default -> rolle;
            };
    }

    public static Span statusBadge(AufgabenStatusDto status) {
        Span badge = new Span(status(status));
        badge.addClassNames("nt-badge", "nt-badge-" + status.name().toLowerCase(Locale.ROOT).replace("_", "-"));
        return badge;
    }


}
