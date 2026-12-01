package banking;

import java.math.BigDecimal;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/*
 * BOUNDARY / VIEW LAYER
 * Displays screens and collects what the user types.
 * Business rules are handled by BankingController, not in this GUI.
 */
public class BankingApp extends Application {
    private final BankingController controller = new BankingController();
    private Stage window;
    private int customerId;
    private ComboBox<Account> accountList;
    private Label message;

    @Override
    public void start(Stage stage) {
        window = stage;
        showLogin();
    }

    private void showLogin() {
        TextField username = new TextField();
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        message = new Label();

        Button login = new Button("Login");
        Button register = new Button("Register");

        login.setOnAction(e -> {
            try {
                customerId = controller.login(username.getText(),password.getText().toCharArray());
                showDashboard();
            } catch (Exception ex) { message.setText(ex.getMessage()); }
        });
        register.setOnAction(e -> showRegistration());

        VBox layout = new VBox(10,new Label("BANKING SYSTEM"),username,password,login,register,message);
        layout.setPadding(new Insets(25));
        window.setTitle("Banking System - Login");
        window.setScene(new Scene(layout,380,280));
        window.show();
    }

    private void showRegistration() {
        TextField first = field("First name");
        TextField surname = field("Surname");
        TextField address = field("Address");
        TextField phone = field("Phone number");
        TextField email = field("Email");
        CheckBox employed = new CheckBox("I am employed");
        TextField employer = field("Employer name");
        TextField employerAddress = field("Employer address");
        employer.disableProperty().bind(employed.selectedProperty().not());
        employerAddress.disableProperty().bind(employed.selectedProperty().not());
        TextField username = field("Create username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password (8 characters minimum)");
        Label info = new Label();

        Button submit = new Button("Create account");
        Button back = new Button("Back");
        submit.setOnAction(e -> {
            try {
                controller.register(first.getText(),surname.getText(),address.getText(),phone.getText(),
                        email.getText(),employed.isSelected(),employer.getText(),employerAddress.getText(),
                        username.getText(),password.getText().toCharArray());
                info.setText("Registration complete. Go back and log in.");
            } catch (Exception ex) { info.setText(ex.getMessage()); }
        });
        back.setOnAction(e -> showLogin());

        VBox layout = new VBox(8,new Label("CUSTOMER REGISTRATION"),first,surname,address,phone,email,
                employed,employer,employerAddress,username,password,submit,back,info);
        layout.setPadding(new Insets(18));
        ScrollPane scroll = new ScrollPane(layout);
        scroll.setFitToWidth(true);
        window.setTitle("Customer Registration");
        window.setScene(new Scene(scroll,430,620));
    }

    private TextField field(String hint) {
        TextField field = new TextField();
        field.setPromptText(hint);
        return field;
    }

    private void showDashboard() {
        accountList = new ComboBox<>();
        accountList.setPrefWidth(520);
        message = new Label();

        Button refresh = new Button("Refresh");
        Button open = new Button("Open account");
        Button deposit = new Button("Deposit");
        Button withdraw = new Button("Withdraw");
        Button history = new Button("Transaction history");
        Button interest = new Button("Apply monthly interest");
        Button logout = new Button("Logout");

        refresh.setOnAction(e -> refreshAccounts());
        open.setOnAction(e -> openAccount());
        deposit.setOnAction(e -> doTransaction(true));
        withdraw.setOnAction(e -> doTransaction(false));
        history.setOnAction(e -> showHistory());
        interest.setOnAction(e -> applyInterest());
        logout.setOnAction(e -> showLogin());

        VBox layout = new VBox(12,new Label("CUSTOMER DASHBOARD"),accountList,
                refresh,open,deposit,withdraw,history,interest,logout,message);
        layout.setPadding(new Insets(22));
        window.setTitle("Banking System - Dashboard");
        window.setScene(new Scene(layout,580,430));
        refreshAccounts();
    }

    private void refreshAccounts() {
        try { accountList.setItems(FXCollections.observableArrayList(controller.accounts(customerId))); }
        catch (Exception ex) { message.setText(ex.getMessage()); }
    }

    private void openAccount() {
        ChoiceDialog<String> type = new ChoiceDialog<>("SAVINGS","SAVINGS","INVESTMENT","CHEQUE");
        type.setHeaderText("Select the account type");
        type.showAndWait().ifPresent(selected -> {
            TextInputDialog amount = new TextInputDialog(selected.equals("INVESTMENT") ? "500.00" : "0.00");
            amount.setHeaderText("Opening deposit amount (BWP)");
            amount.showAndWait().ifPresent(value -> {
                try {
                    controller.openAccount(customerId,selected,new BigDecimal(value));
                    message.setText("Account opened.");
                    refreshAccounts();
                } catch (Exception ex) { message.setText(ex.getMessage()); }
            });
        });
    }

    private void doTransaction(boolean deposit) {
        Account selected = accountList.getValue();
        if (selected == null) { message.setText("Select an account first."); return; }
        TextInputDialog dialog = new TextInputDialog();
        dialog.setHeaderText("Enter amount (BWP)");
        dialog.showAndWait().ifPresent(value -> {
            try {
                BigDecimal amount = new BigDecimal(value);
                if (deposit) controller.deposit(selected,amount);
                else controller.withdraw(selected,amount);
                message.setText(deposit ? "Deposit successful." : "Withdrawal successful.");
                refreshAccounts();
            } catch (Exception ex) { message.setText(ex.getMessage()); }
        });
    }

    private void showHistory() {
        Account selected = accountList.getValue();
        if (selected == null) { message.setText("Select an account first."); return; }
        try {
            TextArea area = new TextArea(String.join("\n",controller.history(selected)));
            area.setEditable(false);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Transaction history");
            alert.setHeaderText(selected.number);
            alert.getDialogPane().setContent(area);
            alert.showAndWait();
        } catch (Exception ex) { message.setText(ex.getMessage()); }
    }

    private void applyInterest() {
        Account selected = accountList.getValue();
        if (selected == null) { message.setText("Select an account first."); return; }
        try {
            controller.applyInterest(selected);
            message.setText("Interest applied.");
            refreshAccounts();
        } catch (Exception ex) { message.setText(ex.getMessage()); }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
