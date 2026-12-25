package io.github.pricelan.nexttask.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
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
        statusFilter.setItemLabelGenerator(this::statusAnzeigename);
        statusFilter.addValueChangeListener(e -> ladeAufgaben());

        grid.addColumn(MeineAufgabenDto::name).setHeader("Aufgabe");
        grid.addColumn(MeineAufgabenDto::projektName).setHeader("Projekt");
        grid.addColumn(dto -> statusAnzeigename(dto.status())).setHeader("Status");
        grid.setItemDetailsRenderer(new ComponentRenderer<>(dto ->
                new Span(Objects.requireNonNullElse(dto.beschreibung(), "Keine Beschreibung"))));
        grid.addItemDoubleClickListener(e ->
                UI.getCurrent().navigate(ProjektDetailView.class, e.getItem().projektId().toString()));

        add(new H2("Meine Aufgaben"), statusFilter, grid);
        ladeAufgaben();
    }

    private void ladeAufgaben() {
        AufgabenStatusDto gewaehlt = statusFilter.getValue();      // null = "Alle"
        grid.setItems(aufgabeService.findeMeineAufgaben(email).stream()
                .filter(dto -> gewaehlt == null || dto.status() == gewaehlt)
                .toList());
    }

    private String statusAnzeigename(AufgabenStatusDto status) {
        if (status == null) {
            return "Alle";
        }
        return switch (status) {
            case OFFEN -> "offen";
            case IN_BEARBEITUNG -> "in Bearbeitung";
            case ERLEDIGT -> "erledigt";
        };

    }
}
