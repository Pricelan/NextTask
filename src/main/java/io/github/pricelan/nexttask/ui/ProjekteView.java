package io.github.pricelan.nexttask.ui;


import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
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

        filter.setItems("Aktiv", "Archiviert");
        filter.setValue("Aktiv");
        filter.addValueChangeListener(e -> ladeProjekt());

        grid.addColumn(ProjektUebersichtDto::name).setHeader("Projekt");
        grid.addColumn(ProjektUebersichtDto::projektleitung).setHeader("Projektleitung");
        grid.addColumn(dto -> dto.fortschritt() + " %").setHeader("Fortschritt");
        grid.addColumn(ProjektUebersichtDto::offeneAufgaben).setHeader("Offene Aufgaben");

        add(new H2("Projekte"), filter, grid);
        ladeProjekt();

    }

    private void ladeProjekt() {
        boolean archiviert = "Archiviert".equals(filter.getValue());
        grid.setItems(projektService.findeMeineProjekte(email, archiviert));
    }

}
