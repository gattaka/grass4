package cz.gattserver.grass.core.ui.pages.settings.factories;

import java.util.List;
import java.util.stream.Collectors;

import com.vaadin.copilot.shaded.checkerframework.checker.units.qual.A;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import cz.gattserver.common.ui.ComponentFactory;
import cz.gattserver.common.vaadin.dialogs.WebDialog;
import cz.gattserver.grass.core.interfaces.UserInfoTO;
import cz.gattserver.grass.core.modules.register.ModuleRegister;
import cz.gattserver.grass.core.security.Role;
import cz.gattserver.grass.core.services.SecurityService;
import cz.gattserver.grass.core.services.UserService;
import cz.gattserver.grass.core.ui.dialogs.PasswordDialog;
import cz.gattserver.grass.core.ui.dialogs.PermDialog;
import cz.gattserver.grass.core.ui.pages.settings.AbstractPageFragmentFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.Grid.SelectionMode;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.data.renderer.LocalDateTimeRenderer;
import cz.gattserver.grass.core.ui.util.UIUtils;

public class UsersSettingsPageFragmentFactory extends AbstractPageFragmentFactory {

    @Autowired
    private UserService userService;

    @Autowired
    private SecurityService securityService;

    private Grid<UserInfoTO> grid;

    @Override
    public void createFragment(Div layout) {
        grid = new Grid<>();

        layout.add(new H2("Správa uživatelů"));
        layout.add(grid);

        UIUtils.applyGrassDefaultStyle(grid);
        grid.setSelectionMode(SelectionMode.SINGLE);

        grid.addColumn(UserInfoTO::getName).setHeader("Jméno");
        grid.addColumn(u -> u.getRoles().stream().map(Role::getRoleName).collect(Collectors.joining(", ")))
                .setHeader("Role");
        grid.addColumn(new LocalDateTimeRenderer<>(UserInfoTO::getRegistrationDate, "dd.MM.yyyy"))
                .setHeader("Registrován");
        grid.addColumn(new LocalDateTimeRenderer<>(UserInfoTO::getLastLoginDate, "dd.MM.yyyy"))
                .setHeader("Naposledy přihlášen");
        grid.addColumn(UserInfoTO::getEmail).setHeader("Email");
        grid.addColumn(u -> u.isConfirmed() ? "Ano" : "Ne").setHeader("Aktivní");

        List<UserInfoTO> users = userService.getUserInfoFromAllUsers();
        grid.setItems(users);

        HorizontalLayout buttonLayout = new HorizontalLayout();
        buttonLayout.addClassName(UIUtils.TOP_MARGIN_CSS_CLASS);
        buttonLayout.setSpacing(true);
        layout.add(buttonLayout);

        ComponentFactory componentFactory = new ComponentFactory();
        buttonLayout.add(componentFactory.createGridSetButton("Aktivovat", VaadinIcon.UNLOCK.create(),
                selectedUsers -> selectedUsers.forEach(u -> {
                    u.setConfirmed(true);
                    userService.activateUser(u.getId());
                    grid.getDataProvider().refreshItem(u);
                }), grid, selectedUsers -> !selectedUsers.isEmpty() && !selectedUsers.iterator().next().isConfirmed()));

        buttonLayout.add(componentFactory.createGridSetButton("Zablokovat", VaadinIcon.LOCK.create(),
                selectedUsers -> selectedUsers.forEach(user -> {
                    user.setConfirmed(false);
                    userService.banUser(user.getId());
                    grid.getDataProvider().refreshItem(user);
                }), grid, selectedUsers -> !selectedUsers.isEmpty() && selectedUsers.iterator().next().isConfirmed()));

        buttonLayout.add(componentFactory.createGridSingleButton("Změnit heslo", VaadinIcon.PENCIL.create(),
                u -> new PasswordDialog(u, newPass -> securityService.changePassword(u.getId(), newPass)).open(),
                grid));

        buttonLayout.add(componentFactory.createGridSingleButton("Upravit oprávnění", VaadinIcon.PENCIL.create(),
                u -> new PermDialog(u, roles -> {
                    userService.changeUserRoles(u.getId(), roles);
                    grid.getDataProvider().refreshItem(u);
                }).open(), grid));
    }
}
