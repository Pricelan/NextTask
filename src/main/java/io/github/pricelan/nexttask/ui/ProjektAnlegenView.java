package io.github.pricelan.nexttask.ui;


import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import io.github.pricelan.nexttask.service.ProjektService;
import jakarta.annotation.security.RolesAllowed;

@Route("projekte/neu")
@PageTitle("Projekt anlegen | NextTask")
@RolesAllowed("PROJEKTLEITUNG")
public class ProjektAnlegenView extends VerticalLayout {

    private final ProjektService projektService;
    private final String email;

    public ProjektAnlegenView(AuthenticationContext authenticationContext, ProjektService projektService) {
        this.projektService = projektService;
        this.email = authenticationContext.getPrincipalName().orElse("");

        TextField nameFeld = new TextField("Projektname");
        TextField kundeFeld = new TextField("Kunde");
        TextArea beschreibungFeld = new TextArea("Beschreibung");

        Button speichern = new Button("Speichern", e -> {
            try {
                projektService.projektAnlegen(email, nameFeld.getValue(), kundeFeld.getValue(), beschreibungFeld.getValue());
                Notification.show("Projekt angelegt");
                UI.getCurrent().navigate(ProjekteView.class);
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage());
            }
        });

        Button abbrechen = new Button("Abbrechen", e -> UI.getCurrent().navigate(ProjekteView.class));

        add(new H2("Projekt anlegen"),
                new FormLayout(nameFeld, kundeFeld, beschreibungFeld),
                new HorizontalLayout(abbrechen, speichern));


    }

}
