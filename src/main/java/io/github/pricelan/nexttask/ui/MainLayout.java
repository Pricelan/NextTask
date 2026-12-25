package io.github.pricelan.nexttask.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.spring.security.AuthenticationContext;
import io.github.pricelan.nexttask.service.BenutzerkontoService;
import io.github.pricelan.nexttask.service.dto.BenutzerInfoDto;
import jakarta.annotation.security.PermitAll;

@Layout
@PermitAll
public class MainLayout extends AppLayout {

    private final AuthenticationContext authenticationContext;
    private final BenutzerkontoService benutzerkontoService;

    public MainLayout(AuthenticationContext authenticationContext, BenutzerkontoService benutzerkontoService) {
        this.authenticationContext = authenticationContext;
        this.benutzerkontoService = benutzerkontoService;

        addToNavbar(erstelleKopfzeile());
        addToDrawer(erstelleSeitenleiste());
    }

    private Component erstelleKopfzeile() {
        H1 title = new H1("NextTask");
        String email = authenticationContext.getPrincipalName().orElse("");
        BenutzerInfoDto info = benutzerkontoService.findeBenutzerInfo(email);
        Span mandant = new Span(info.mandant());
        Span name = new Span(info.benutzername());
        Span systemrolle = new Span(rolleAnzeigename(info.rolle()));
        Button abmelden = new Button("Abmelden", e -> authenticationContext.logout());
        Avatar avatar = new Avatar(info.benutzername());
        Span logo = new Span("NT");
        VerticalLayout benutzer = new VerticalLayout(name, systemrolle);
        benutzer.setPadding(false);
        benutzer.setSpacing(false);
        HorizontalLayout links = new HorizontalLayout(logo, title, mandant);
        HorizontalLayout rechts = new HorizontalLayout(avatar, benutzer, abmelden);
        HorizontalLayout layout = new HorizontalLayout(links, rechts);
        layout.setWidthFull();
        layout.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        return layout;
    }

    private String rolleAnzeigename(String rolle) {
        return switch (rolle) {
            case "ADMIN" -> "Admin";
            case "PROJEKTLEITUNG" -> "Projektleitung";
            case "MITARBEITENDE" -> "Mitarbeitende";
            default -> rolle;
        };
    }

    private Component erstelleSeitenleiste() {
        SideNav sideNav = new SideNav();
        sideNav.addItem(new SideNavItem("Startseite", ""));
        sideNav.addItem(new SideNavItem("Projekte", "projekte"));
        sideNav.addItem(new SideNavItem("Aufgaben", "aufgaben"));

        if (authenticationContext.hasRole("ADMIN")) {
            sideNav.addItem(new SideNavItem("Benutzerverwaltung", "benutzer"));
        }
        return sideNav;
    }
}
