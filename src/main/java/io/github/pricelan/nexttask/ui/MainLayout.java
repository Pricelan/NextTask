package io.github.pricelan.nexttask.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;

@Layout
@PermitAll
public class MainLayout extends AppLayout {

    private final AuthenticationContext authenticationContext;

    public MainLayout(AuthenticationContext authenticationContext) {
        this.authenticationContext = authenticationContext;

        addToNavbar(erstelleKopfzeile());
        addToDrawer(erstelleSeitenleiste());
    }

    private Component erstelleKopfzeile() {
        H1 title = new H1("NextTask");
        Span benutzer = new Span(authenticationContext.getPrincipalName().orElse(""));
        Button abmelden = new Button("Abmelden", e -> authenticationContext.logout());

        HorizontalLayout layout = new HorizontalLayout(title, benutzer, abmelden);
        layout.setWidthFull();
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        return layout;
    }

    private Component erstelleSeitenleiste() {
        SideNav sideNav = new SideNav();
        sideNav.addItem(new SideNavItem("Startseite", ""));
        sideNav.addItem(new SideNavItem("Projekte", "projekte"));
        sideNav.addItem(new SideNavItem("Aufgaben", "aufgaben"));

        if (authenticationContext.hasRole("ADMIN")){
            sideNav.addItem(new SideNavItem("Benutzerverwaltung", "benutzer"));
        }
        return sideNav;
    }
}
