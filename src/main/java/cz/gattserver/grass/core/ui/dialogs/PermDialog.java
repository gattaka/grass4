package cz.gattserver.grass.core.ui.dialogs;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import cz.gattserver.common.spring.SpringContextHelper;
import cz.gattserver.common.vaadin.dialogs.WebDialog;
import cz.gattserver.grass.core.interfaces.UserInfoTO;
import cz.gattserver.grass.core.modules.register.ModuleRegister;
import cz.gattserver.grass.core.security.Role;

import java.util.Set;
import java.util.function.Consumer;

public class PermDialog extends WebDialog {

    public PermDialog(UserInfoTO user, Consumer<Set<Role>> onSave) {
        super("Uživatelské role");
        setWidth("300px");

        Set<Role> roles = user.getRoles();

        ModuleRegister moduleRegister = SpringContextHelper.getBean(ModuleRegister.class);
        for (final Role role : moduleRegister.getRoles()) {
            final Checkbox checkbox = new Checkbox(role.getRoleName());
            checkbox.setValue(user.getRoles().contains(role));
            checkbox.addValueChangeListener(event -> {
                if (checkbox.getValue()) {
                    roles.add(role);
                } else {
                    roles.remove(role);
                }
            });
            addComponent(checkbox);
        }

        HorizontalLayout btnLayout = new HorizontalLayout();
        btnLayout.setSizeFull();
        btnLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        getFooter().add(btnLayout);

        btnLayout.add(new Button("Upravit oprávnění", event -> {
            onSave.accept(roles);
            close();
        }));

        btnLayout.add(new Button("Storno", event -> close()));
    }
}