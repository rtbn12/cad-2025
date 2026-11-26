package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RegistrarApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {

        Label loginLabel = new Label("Логин");
        Label passwordLabel = new Label("Пароль");
        TextField loginDefaultText = new TextField();
        loginDefaultText.setPromptText("Введите логин");
        PasswordField passwordDefaultText = new  PasswordField();
        passwordDefaultText.setPromptText("Введите пароль");
        Button autarizationButton = new Button("Войти");
        Button exitButton = new Button("Отмена");



        VBox firstForm = new VBox(8);
        firstForm.getChildren().add(loginLabel);
        firstForm.getChildren().add(loginDefaultText);
        firstForm.getChildren().add(passwordLabel);
        firstForm.getChildren().add(passwordDefaultText);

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
            if(loginDefaultText.getText().isBlank() || passwordDefaultText.getText().isBlank()){

                System.out.println("Вход не возможен");
            }else{

                System.out.println("Ну тут пока что не придумал");
            }
        });

        exitButton.setOnAction(actionEvent -> {stage.close();});

        stage.show();

    }

    static void main(String[] args) {
        launch(args);
    }
}
