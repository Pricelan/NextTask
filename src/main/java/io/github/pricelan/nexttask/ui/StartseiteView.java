package io.github.pricelan.nexttask.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import io.github.pricelan.nexttask.service.ProjektService;
import io.github.pricelan.nexttask.service.dto.ProjektUebersichtDto;
import jakarta.annotation.security.PermitAll;

@Route("")
@PageTitle("Startseite | NextTask")
@PermitAll
public class StartseiteView extends VerticalLayout {

    private final AuthenticationContext authenticationContext;
    private final ProjektService projektService;

    public StartseiteView(AuthenticationContext authenticationContext, ProjektService projektService) {
        this.authenticationContext = authenticationContext;
        this.projektService = projektService;
        String email = authenticationContext.getPrincipalName().orElse("");

        Grid<ProjektUebersichtDto> grid = new Grid<>(ProjektUebersichtDto.class, false);
        grid.addColumn(ProjektUebersichtDto::name).setHeader("Projekt");
        grid.addColumn(ProjektUebersichtDto::projektleitung).setHeader("Projektleitung");
        grid.addColumn(dto -> dto.fortschritt() + " %").setHeader("Fortschritt");
        grid.addColumn(ProjektUebersichtDto::offeneAufgaben).setHeader("Offene Aufgaben");
        grid.addItemClickListener(e -> UI.getCurrent().navigate(ProjektDetailView.class, e.getItem().id().toString()));
        grid.setItems(projektService.findeMeineAktivenProjekte(email));
        add(new H2("Meine Projekte"));
        add(grid);
        add(new H2("Meine Aufgaben"));

    }


}
