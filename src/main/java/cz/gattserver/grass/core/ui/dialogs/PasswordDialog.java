package cz.gattserver.grass.core.ui.dialogs;

import com.vaadin.flow.component.Unit;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import cz.gattserver.common.spring.SpringContextHelper;
import cz.gattserver.common.vaadin.dialogs.WebDialog;
import cz.gattserver.grass.core.interfaces.UserInfoTO;
import cz.gattserver.grass.core.modules.register.ModuleRegister;
import cz.gattserver.grass.core.security.Role;
import cz.gattserver.grass.core.services.SecurityService;
import cz.gattserver.grass.core.ui.util.UIUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Set;
import java.util.function.Consumer;

public class PasswordDialog extends WebDialog {

    public PasswordDialog(UserInfoTO user, Consumer<String> onSave) {
        super("Heslo");
        setWidth(300, Unit.PIXELS);

        PasswordField currentPasswordField = new PasswordField("Aktuální heslo");
        currentPasswordField.setWidthFull();

        PasswordField newPasswordField = new PasswordField("Nové heslo");
        newPasswordField.setWidthFull();

        PasswordField confirmPasswordField = new PasswordField("Nové heslo (kontrola)");
        confirmPasswordField.setWidthFull();

        VerticalLayout verticalLayout =
                new VerticalLayout(currentPasswordField, newPasswordField, confirmPasswordField);
        verticalLayout.setPadding(false);
        add(verticalLayout);

        SecurityService securityService = SpringContextHelper.getBean(SecurityService.class);

        Button saveButton = new Button("Uložit", event -> {
            if (StringUtils.isBlank(currentPasswordField.getValue()) ||
                    StringUtils.isBlank(newPasswordField.getValue()) ||
                    StringUtils.isBlank(confirmPasswordField.getValue())) {
                UIUtils.showError("Nejsou vyplněna všechna pole");
                return;
            }

            if (!securityService.checkPassword(user.getId(), currentPasswordField.getValue())) {
                UIUtils.showError("Špatné aktuální heslo");
                return;
            }

            if (!newPasswordField.getValue().equals(confirmPasswordField.getValue())) {
                UIUtils.showError("Nové heslo a jeho kontrola nejsou stejné");
                return;
            }

            onSave.accept(newPasswordField.getValue());
            close();
        });
        saveButton.addThemeVariants(ButtonVariant.PRIMARY);

        Button stornoButton = new Button("Storno", event -> close());

        getFooter().add(new HorizontalLayout(saveButton, stornoButton));
    }
}