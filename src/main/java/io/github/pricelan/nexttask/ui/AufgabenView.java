package io.github.pricelan.nexttask.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import io.github.pricelan.nexttask.service.AufgabeService;
import io.github.pricelan.nexttask.service.dto.AufgabenStatusDto;
import io.github.pricelan.nexttask.service.dto.MeineAufgabenDto;
import jakarta.annotation.security.PermitAll;

import java.util.Objects;

@Route("aufgaben")
@PageTitle("Meine Aufgaben | NextTask")
@PermitAll
public class AufgabenView extends VerticalLayout {

    private final AufgabeService aufgabeService;
    private final String email;
    private final Grid<MeineAufgabenDto> grid = new Grid<>(MeineAufgabenDto.class, false);
    private final Select<AufgabenStatusDto> statusFilter = new Select<>();

    public AufgabenView(AuthenticationContext authenticationContext, AufgabeService aufgabeService) {
        this.aufgabeService = aufgabeService;
        this.email = authenticationContext.getPrincipalName().orElse("");


        statusFilter.setLabel("Status");
        statusFilter.setItems(AufgabenStatusDto.values());
        statusFilter.setEmptySelectionAllowed(true);
        statusFilter.setEmptySelectionCaption("Alle");
        statusFilter.setItemLabelGenerator(Anzeige::status);
        statusFilter.addValueChangeListener(e -> ladeAufgaben());
        grid.setAllRowsVisible(true);
        grid.addColumn(MeineAufgabenDto::name).setHeader("Aufgabe");
        grid.addColumn(MeineAufgabenDto::projektName).setHeader("Projekt");
        grid.addComponentColumn(dto -> Anzeige.statusBadge(dto.status())).setHeader("Status");
        grid.addComponentColumn(dto -> {
            Select<AufgabenStatusDto> auswahl = new Select<>();
            auswahl.setItems(AufgabenStatusDto.values());
            auswahl.setItemLabelGenerator(Anzeige::status);
            auswahl.setValue(dto.status());
            auswahl.addValueChangeListener(e -> {
                try {
                    aufgabeService.statusAendern(email, dto.id(), e.getValue());
                    Meldung.erfolg("Status geändert");
                    ladeAufgaben();
                } catch (RuntimeException ex) {
                    Meldung.fehler(ex.getMessage());
                    ladeAufgaben();
                }
            });
            return auswahl;
        }).setHeader("Status ändern");
        grid.setItemDetailsRenderer(new ComponentRenderer<>(dto ->
                new Span(Objects.requireNonNullElse(dto.beschreibung(), "Keine Beschreibung"))));
        grid.addItemDoubleClickListener(e ->
                UI.getCurrent().navigate(ProjektDetailView.class, e.getItem().projektId().toString()));

        Span untertitel = new Span("Ihnen zugewiesene Aufgaben aus aktiven Projekten");
        untertitel.addClassName("nt-untertitel");
        HorizontalLayout kopf = new HorizontalLayout(new H2("Meine Aufgaben"), untertitel);
        kopf.setAlignItems(FlexComponent.Alignment.BASELINE);
        Div karte = new Div(statusFilter, grid);
        karte.addClassName("nt-karte");
        add(kopf, karte);

        ladeAufgaben();
    }

    private void ladeAufgaben() {
        AufgabenStatusDto gewaehlt = statusFilter.getValue();      // null = "Alle"
        grid.setItems(aufgabeService.findeMeineAufgaben(email).stream()
                .filter(dto -> gewaehlt == null || dto.status() == gewaehlt)
                .toList());
    }

}
