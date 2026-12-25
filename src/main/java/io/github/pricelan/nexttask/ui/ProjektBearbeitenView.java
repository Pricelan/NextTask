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
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import io.github.pricelan.nexttask.service.ProjektService;
import io.github.pricelan.nexttask.service.dto.ProjektDetailDto;
import jakarta.annotation.security.RolesAllowed;

import java.util.Objects;
import java.util.UUID;

@Route("projekte/bearbeiten")
@PageTitle("Projekt bearbeiten | NextTask")
@RolesAllowed("PROJEKTLEITUNG")
public class ProjektBearbeitenView extends VerticalLayout implements HasUrlParameter<String> {

    private final ProjektService projektService;
    private final String email;
    private UUID projektId;

    private final TextField nameFeld = new TextField("Projektname");
    private final TextField kundeFeld = new TextField("Kunde");
    private final TextArea beschreibungFeld = new TextArea("Beschreibung");

    public ProjektBearbeitenView(AuthenticationContext authenticationContext, ProjektService projektService) {
        this.projektService = projektService;
        this.email = authenticationContext.getPrincipalName().orElse("");

        Button speichern = new Button("Speichern", e -> {
            try {
                projektService.projektBearbeiten(email, projektId, nameFeld.getValue(), kundeFeld.getValue(), beschreibungFeld.getValue());
                Notification.show("Projekt bearbeitet");
                UI.getCurrent().navigate(ProjekteView.class);
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage());
            }
        });

        Button abbrechen = new Button("Abbrechen", e -> UI.getCurrent().navigate(ProjekteView.class));

        add(new H2("Projekt bearbeiten"),
                new FormLayout(nameFeld, kundeFeld, beschreibungFeld),
                new HorizontalLayout(abbrechen, speichern));


    }


    @Override
    public void setParameter(BeforeEvent event, String parameter) {
        try {
            projektId = UUID.fromString(parameter);
            ProjektDetailDto projekt = projektService.findeProjekt(email, projektId);
            if (!projekt.istLeitung() || projekt.archiviert()) {
                throw new IllegalStateException("Bearbeiten nicht erlaubt");
            }
            nameFeld.setValue(projekt.name());
            kundeFeld.setValue(Objects.requireNonNullElse(projekt.kunde(), ""));
            beschreibungFeld.setValue(Objects.requireNonNullElse(projekt.beschreibung(), ""));
        } catch (RuntimeException ex) {
            Notification.show("Projekt nicht verfügbar", 5000, Notification.Position.TOP_CENTER);
            event.forwardTo(StartseiteView.class);
        }
    }

}
