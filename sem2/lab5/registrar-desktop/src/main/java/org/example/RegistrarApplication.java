package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.CookieManager;
import java.net.http.HttpClient;

public class RegistrarApplication extends Application {



    @Override
    public void start(Stage stage) throws Exception {

        HttpClient httpClient = HttpClient.newBuilder()
                .cookieHandler(new CookieManager())
                .build();

        RegistrarApiClient registrarApiClient = new RegistrarApiClient(httpClient);

        Label loginLabel = new Label("Логин");
        Label passwordLabel = new Label("Пароль");
        TextField loginDefaultText = new TextField();
        loginDefaultText.setPromptText("Введите логин");
        PasswordField passwordDefaultText = new  PasswordField();
        passwordDefaultText.setPromptText("Введите пароль");
        Button autarizationButton = new Button("Войти");
        Button exitButton = new Button("Отмена");
        Label httpResponseLabel = new Label("Ожидание запроса");



        VBox firstForm = new VBox(8);
        firstForm.getChildren().add(loginLabel);
        firstForm.getChildren().add(loginDefaultText);
        firstForm.getChildren().add(passwordLabel);
        firstForm.getChildren().add(passwordDefaultText);
        firstForm.getChildren().add(httpResponseLabel);

        HBox twoForm = new HBox(10);
        twoForm.getChildren().add(autarizationButton);
        twoForm.getChildren().add(exitButton);

        VBox threeForm = new VBox(8);
        threeForm.getChildren().add(firstForm);
        threeForm.getChildren().add(twoForm);

        Scene  firstScene = new Scene(threeForm, 500, 500);

        firstScene.getStylesheets().add(RegistrarApplication.class.getResource("/login.css").toExternalForm());
        autarizationButton.setDefaultButton(true);

        stage.setScene(firstScene);
        stage.setTitle("Вход в регистратуру");

        autarizationButton.setOnAction(event -> {
            String login = loginDefaultText.getText();
            String password = passwordDefaultText.getText();

            if (login.isBlank() || password.isBlank()) {
                httpResponseLabel.setText("Введите логин и пароль");
                return;
            }

            registrarApiClient.fetchCsrf()
                    .thenCompose(csrf -> registrarApiClient.goLogin(login, password, csrf))
                    .whenComplete((loginResponse, error) -> {
                        if (error != null) {
                            Platform.runLater(() ->
                                    httpResponseLabel.setText("Не удалось выполнить запрос"));
                            return;
                        }

                        String location = loginResponse.headers()
                                .firstValue("Location")
                                .orElse("нет");
                        System.out.println("HTTP " + loginResponse.statusCode()
                                + ", Location: " + location);

                        if (loginResponse.statusCode() != 302 || location.contains("/login")) {
                            Platform.runLater(() -> httpResponseLabel.setText("Вход не выполнен"));
                            return;
                        }

                        registrarApiClient.fetchProfile().whenComplete((profile, profileError) -> {
                            Platform.runLater(() -> {
                                if (profileError != null) {
                                    httpResponseLabel.setText("Не удалось открыть профиль регистратора");
                                    return;
                                }

                                firstScene.setRoot(createWorkspace(profile, registrarApiClient));
                                stage.setTitle("Рабочее место регистратора");


                            });
                        });
                    });
        });

        exitButton.setOnAction(actionEvent -> {stage.close();});

        stage.show();

    }

    private VBox createWorkspace(RegistrarProfile profile, RegistrarApiClient registrarApiClient) {
        Label title = new Label("Рабочее место регистратора");
        Label name = new Label(profile.lastName() + " " + profile.firstName());
        Label account = new Label("Логин: " + profile.login());

        TextField omsField = new TextField();
        omsField.setPromptText("Введите номер полиса ОМС");

        Button searchButton = new Button("Найти пациента по ОМС");

        TextField resultRequest = new TextField();
        resultRequest.setPromptText("Ожидание поиска");

        resultRequest.setEditable(false);

        searchButton.setOnAction(event -> {
            String oms = omsField.getText().strip();

            if (oms.isEmpty()) {
                resultRequest.setText("Введите номер полиса ОМС");
                return;
            }

            if(!oms.matches("[0-9]{16}")){
                resultRequest.setText("Номер полиса ОМС должен состоять из 16 цифр!");
                return;
            }
            registrarApiClient.searchPatientByOms(oms).whenComplete((patient, error) -> {
                Platform.runLater(() -> {
                    if (error != null) {
                        resultRequest.setText("Не удалось открыть профиль регистратора");
                        return;
                    }

                    resultRequest.setText("Name: " + patient.patientFirstName());
                });
            });
        });


        return new VBox(12, title, name, account, omsField, searchButton, resultRequest);
    }

    static void main(String[] args) {
        launch(args);
    }
}
