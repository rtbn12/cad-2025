package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.CookieManager;
import java.net.Inet4Address;
import java.net.URI;
import java.net.http.HttpClient;
import java.util.concurrent.CompletableFuture;

import static org.example.DesktopUi.*;

public class RegistrarApplication extends Application {

    private Stage window;
    private RegistrarApiClient apiClient;

    @Override
    public void start(Stage stage) {
        showLogin(stage);
    }

    void showLogin(Stage stage) {
        window = stage;
        Scene scene = scene(createLogin(), 1000, 646);
        window.setScene(scene);
        window.getIcons().add(windowIcon());
        window.setTitle("Вход в регистратуру");
        window.setMinWidth(800);
        window.setMinHeight(580);
        window.show();
    }

    private StackPane createLogin() {
        StackPane artwork = medicalOrbit();
        VBox cover = new VBox(14, brand(true), artwork, label("Рабочее место\nрегистратора", "cover-title"));
        cover.getStyleClass().add("login-cover");
        cover.setPrefWidth(388);
        cover.setMinWidth(300);
        VBox.setVgrow(artwork, Priority.ALWAYS);

        TextField login = new TextField();
        login.setId("login");
        login.setPromptText("Введите логин");
        TextField serverIp = new TextField("127.0.0.1");
        PasswordField password = new PasswordField();
        password.setId("password");
        password.setPromptText("Введите пароль");
        Feedback feedback = new Feedback();

        Button signIn = button("Войти", "primary-button");
        signIn.setId("sign-in");
        signIn.setDefaultButton(true);
        signIn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(signIn, Priority.ALWAYS);
        Button cancel = button("Отмена", "secondary-button");
        cancel.setCancelButton(true);
        cancel.setOnAction(event -> window.close());
        HBox actions = new HBox(12, signIn, cancel);

        Region accent = new Region();
        accent.getStyleClass().add("heading-accent");
        VBox introduction = new VBox(12, accent, label("Вход", "login-title"),
                wrappedLabel("Войдите под учётной записью регистратора.", "muted"));
        VBox fields = new VBox(14,field("IP сервера", serverIp), field("Логин", login), field("Пароль", password), feedback);
        VBox form = new VBox(24, introduction, fields, actions);
        form.getStyleClass().add("login-form");
        form.setAlignment(Pos.CENTER_LEFT);
        form.setMinWidth(342);
        HBox.setHgrow(form, Priority.ALWAYS);

        HBox shell = new HBox(cover, form);
        shell.getStyleClass().add("login-shell");
        shell.setMaxSize(924, 526);
        StackPane page = new StackPane(shell);
        page.getStyleClass().addAll("page", "login-page");
        enter(shell, 0);
        enter(introduction, 90);
        enter(fields, 130);
        enter(actions, 175);

        signIn.setOnAction(event -> signIn(serverIp, login, password, signIn, feedback));

        return page;
    }

    private void signIn(TextField serverIpField, TextField loginField, PasswordField passwordField, Button button, Feedback feedback) {
        String login = loginField.getText();
        String password = passwordField.getText();
        if (login.isBlank() || password.isBlank()) {
            feedback.show("error", "Введите логин и пароль.");
            TextField missingField = login.isBlank() ? loginField : passwordField;
            missingField.requestFocus();
            return;
        }


        URI serverUri;
        try {
            Inet4Address ip = Inet4Address.ofLiteral(serverIpField.getText().strip());
            serverUri = URI.create("http://" + ip.getHostAddress() + ":6767");
        } catch (IllegalArgumentException exception) {
            feedback.show("error", "Введите IPv4-адрес, например 192.168.0.101.");
            serverIpField.requestFocus();
            return;
        }

        HttpClient httpClient = HttpClient.newBuilder()
                .cookieHandler(new CookieManager())
                .connectTimeout(java.time.Duration.ofSeconds(5))
                .build();

        apiClient = new RegistrarApiClient(httpClient, serverUri);

        button.setDisable(true);
        loginField.setDisable(true);
        passwordField.setDisable(true);
        serverIpField.setDisable(true);
        feedback.show("loading", "Проверяем учётную запись…");
        apiClient.fetchCsrf()
                .thenCompose(csrf -> apiClient.goLogin(login, password, csrf))
                .thenCompose(response -> {
                    String location = response.headers().firstValue("Location").orElse("");
                    if (response.statusCode() != 302 || location.isBlank() || location.contains("/login")) {
                        return CompletableFuture.failedFuture(new SignInRejectedException());
                    }
                    return apiClient.fetchProfile();
                })
                .whenComplete((profile, error) -> Platform.runLater(() -> {
                    if (!window.isShowing()) {
                        return;
                    }
                    if (error == null) {
                        passwordField.clear();
                        openWorkspace(profile);
                        return;
                    }

                    button.setDisable(false);
                    loginField.setDisable(false);
                    passwordField.setDisable(false);
                    serverIpField.setDisable(false);
                    passwordField.requestFocus();
                    Throwable cause = RegistrarApiClient.requestCause(error);
                    if (cause instanceof SignInRejectedException) {
                        feedback.show("error", "Проверьте логин и пароль.");
                    } else if (cause instanceof RegistrarApiClient.RequestFailure failure
                            && failure.statusCode() == 403) {
                        feedback.show("error", "Вход доступен только регистратору.");
                    } else {
                        feedback.show("error", "Не удалось войти. Проверьте подключение к серверу.");
                    }

                }));
    }

    private void openWorkspace(RegistrarProfile profile) {
        Scene scene = window.getScene();
        FadeTransition leave = new FadeTransition(Duration.millis(170), scene.getRoot());
        leave.setToValue(0);
        leave.setOnFinished(event -> {
            if (window.isShowing()) {
                scene.setRoot(createWorkspace(profile));
                window.setTitle("Рабочее место регистратора");
            }
        });
        leave.play();
    }

    private BorderPane createWorkspace(RegistrarProfile profile) {
        Label name = label(fullName(profile.lastName(), profile.firstName(), profile.middleName()), "account-name");
        Label account = label("Регистратор  ·  " + profile.login(), "muted", "account-login");
        HBox identity = new HBox(12, avatar(profile.lastName(), profile.firstName(), "account-avatar"),
                new VBox(2, name, account));
        identity.setAlignment(Pos.CENTER_LEFT);
        identity.getStyleClass().add("account");

        HBox header = new HBox(18, brand(false), spacer(), identity);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("top-bar");

        Label title = wrappedLabel("Рабочее место регистратора", "workspace-title");
        HBox banner = new HBox(20, title, spacer(), medicalBadge("banner-mark", 34));
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.getStyleClass().addAll("blue-panel", "workspace-banner");

        TextField oms = new TextField();
        VBox search = createSearchCard(oms);
        VBox content = new VBox(22, banner, search);
        content.setMaxWidth(930);
        content.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane body = new StackPane(content);
        body.setAlignment(Pos.TOP_CENTER);
        body.getStyleClass().add("workspace-body");

        BorderPane page = new BorderPane();
        page.getStyleClass().add("page");
        page.setTop(header);
        page.setCenter(body);
        enter(identity, 0);
        enter(banner, 30);
        enter(search, 110);
        Platform.runLater(oms::requestFocus);
        return page;
    }

    private VBox createSearchCard(TextField oms) {
        Label title = label("Поиск пациента", "section-title");
        StackPane symbol = new StackPane(searchMark());
        symbol.getStyleClass().add("search-symbol");
        HBox heading = new HBox(14, symbol, title);
        heading.setAlignment(Pos.CENTER_LEFT);

        oms.setId("oms");
        oms.setPromptText("16 цифр без пробелов");
        oms.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(oms, Priority.ALWAYS);
        Label description = label("Номер полиса ОМС", "field-label");
        description.setLabelFor(oms);
        Button find = button("Найти пациента", "primary-button");
        find.setId("find-patient");
        find.setDefaultButton(true);
        Feedback feedback = new Feedback();
        oms.textProperty().addListener((observable, oldText, newText) -> feedback.clear());
        find.setOnAction(event -> findPatient(oms, find, feedback));

        HBox controls = new HBox(12, oms, find);
        controls.setAlignment(Pos.CENTER_LEFT);
        VBox field = new VBox(9, description, controls, feedback);
        VBox card = new VBox(22, heading, field);
        card.getStyleClass().addAll("surface", "search-card");
        return card;
    }

    private void findPatient(TextField omsField, Button button, Feedback feedback) {
        String oms = omsField.getText().strip();
        if (!oms.matches("[0-9]{16}")) {
            feedback.show("error", "Введите 16 цифр номера полиса ОМС.");
            omsField.requestFocus();
            return;
        }

        omsField.setDisable(true);
        button.setDisable(true);
        feedback.show("loading", "Ищем пациента…");
        apiClient.searchPatientByOms(oms).whenComplete((patient, error) -> Platform.runLater(() -> {
            if (!window.isShowing()) {
                return;
            }

            omsField.setDisable(false);
            button.setDisable(false);
            if (error == null) {
                feedback.show("success", "Пациент найден.");
                PatientWindow.show(window, patient);
                return;
            }

            Throwable cause = RegistrarApiClient.requestCause(error);
            if (cause instanceof RegistrarApiClient.RequestFailure failure && failure.statusCode() == 404) {
                feedback.show("error", "Пациент с таким номером полиса не найден.");
            } else {
                feedback.show("error", "Не удалось загрузить карточку пациента. Повторите поиск.");
            }
        }));
    }

    private static final class SignInRejectedException extends RuntimeException {
    }

    public static void main(String[] args) {
        launch(args);
    }
}
