package io.github.pricelan.nexttask.ui;


import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import io.github.pricelan.nexttask.service.ProjektService;
import io.github.pricelan.nexttask.service.dto.ProjektUebersichtDto;
import jakarta.annotation.security.PermitAll;

@Route("projekte")
@PageTitle("Projekte | NextTask")
@PermitAll
public class ProjekteView extends VerticalLayout {

    private final ProjektService projektService;
    private final String email;
    private final Grid<ProjektUebersichtDto> grid = new Grid<>(ProjektUebersichtDto.class, false);
    private final RadioButtonGroup<String> filter = new RadioButtonGroup<>();


    public ProjekteView(AuthenticationContext authenticationContext, ProjektService projektService) {
        this.projektService = projektService;
        this.email = authenticationContext.getPrincipalName().orElse("");

        boolean istProjektleitung = authenticationContext.hasRole("PROJEKTLEITUNG");
        filter.setItems("Aktiv", "Archiviert");
        filter.setValue("Aktiv");
        filter.addValueChangeListener(e -> ladeProjekt());

        grid.addColumn(ProjektUebersichtDto::name).setHeader("Projekt");
        grid.addColumn(ProjektUebersichtDto::projektleitung).setHeader("Projektleitung");
        grid.addColumn(dto -> dto.fortschritt() + " %").setHeader("Fortschritt");
        grid.addColumn(ProjektUebersichtDto::offeneAufgaben).setHeader("Offene Aufgaben");
        Grid.Column<ProjektUebersichtDto> aktion = grid.addComponentColumn(dto -> {
            Button bearbeiten = new Button("Bearbeiten", e -> UI.getCurrent().navigate(ProjektBearbeitenView.class, dto.id().toString()));
            bearbeiten.setVisible(!dto.archiviert());
            Button umschalten = new Button(dto.archiviert() ? "Reaktivieren" : "Archivieren", e -> {
                try {
                    if (dto.archiviert()) {
                        projektService.projektReaktivieren(email, dto.id());
                    } else {
                        projektService.projektArchivieren(email, dto.id());
                    }
                    Notification.show(dto.archiviert() ? "Projekt reaktiviert" : "Projekt archiviert",3000,Notification.Position.TOP_CENTER);
                    ladeProjekt();
                } catch (RuntimeException ex) {
                    Notification.show(ex.getMessage());
                }
            });
            return new HorizontalLayout(bearbeiten, umschalten);
        }).setHeader("Aktion");
        aktion.setVisible(istProjektleitung);
        grid.addItemClickListener(e -> UI.getCurrent().navigate(ProjektDetailView.class, e.getItem().id().toString()));
        Button neu = new Button("Projekt anlegen", e -> UI.getCurrent().navigate(ProjektAnlegenView.class));
        neu.setVisible(istProjektleitung);

        add(new H2("Projekte"), neu, filter, grid);
        ladeProjekt();

    }

    private void ladeProjekt() {
        boolean archiviert = "Archiviert".equals(filter.getValue());
        grid.setItems(projektService.findeMeineProjekte(email, archiviert));
    }


}
