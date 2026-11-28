package org.example;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.example.DesktopUi.*;

final class PatientWindow {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private PatientWindow() {
    }

    static void show(Stage owner, PatientProfile patient) {
        Stage window = new Stage();
        window.initOwner(owner);
        window.getIcons().setAll(owner.getIcons());
        window.setTitle("Карточка пациента");
        window.setMinWidth(704);
        window.setMinHeight(500);

        Button close = button("Закрыть", "light-button");
        close.setCancelButton(true);
        close.setOnAction(event -> window.close());
        HBox header = createHeader(patient, close);
        HBox facts = createFacts(patient);

        List<AppointmentDTO> appointments = patient.patientMiniAppointmentsView();
        VBox visits = createVisits(appointments == null ? List.of() : appointments);
        VBox content = new VBox(24, facts, visits);
        content.getStyleClass().add("patient-content");
        content.setMaxWidth(960);
        StackPane scrollBody = new StackPane(content);
        scrollBody.setAlignment(Pos.TOP_CENTER);
        ScrollPane scroll = new ScrollPane(scrollBody);
        scroll.getStyleClass().add("patient-scroll");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        BorderPane page = new BorderPane();
        page.setTop(header);
        page.setCenter(scroll);
        page.getStyleClass().add("page");

        window.setScene(scene(page, 930, 670));
        enter(header, 0);
        enter(facts, 65);
        enter(visits, 125);
        window.show();
    }

    private static HBox createHeader(PatientProfile patient, Button close) {
        String fullName = fullName(patient.patientLastName(), patient.patientFirstName(), patient.patientMiddleName());
        VBox title = new VBox(4, label("Карточка пациента", "patient-caption"),
                wrappedLabel(fullName, "patient-title"));
        HBox.setHgrow(title, Priority.ALWAYS);
        StackPane avatar = avatar(patient.patientLastName(), patient.patientFirstName(), "patient-avatar");
        close.setMinWidth(Region.USE_PREF_SIZE);

        HBox header = new HBox(18, avatar, title, close);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().addAll("blue-panel", "patient-banner");
        return header;
    }

    private static HBox createFacts(PatientProfile patient) {
        String birthday = patient.patientBirthday() == null ? "—" : patient.patientBirthday().format(DATE);
        VBox policy = fact("Полис ОМС", patient.patientOms());
        policy.getStyleClass().add("last-fact");
        HBox facts = new HBox(
                fact("Дата рождения", birthday),
                fact("Телефон", patient.patientPhone()),
                policy
        );
        facts.getStyleClass().addAll("surface", "patient-facts");
        return facts;
    }

    private static VBox fact(String caption, String value) {
        Label detail = wrappedLabel(value == null || value.isBlank() ? "—" : value, "fact-value");
        VBox fact = new VBox(5, label(caption, "muted", "fact-caption"), detail);
        HBox.setHgrow(fact, Priority.ALWAYS);
        fact.setMaxWidth(Double.MAX_VALUE);
        fact.getStyleClass().add("patient-fact");
        return fact;
    }

    private static VBox createVisits(List<AppointmentDTO> appointments) {
        Label count = label(Integer.toString(appointments.size()), "visit-count");
        HBox heading = new HBox(12, label("Посещения", "section-title"), count);
        heading.setAlignment(Pos.CENTER_LEFT);

        VBox cards = new VBox(12);
        if (appointments.isEmpty()) {
            Label empty = wrappedLabel("У пациента пока нет записей на приём.", "muted", "empty-visits");
            empty.setMaxWidth(Double.MAX_VALUE);
            cards.getChildren().add(empty);
        } else {
            for (int index = 0; index < appointments.size(); index++) {
                HBox card = appointmentCard(appointments.get(index));
                cards.getChildren().add(card);
                if (index < 4) {
                    enter(card, 165 + index * 38);
                }
            }
        }
        return new VBox(14, heading, cards);
    }

    private static HBox appointmentCard(AppointmentDTO appointment) {
        String date = appointment.date().format(DATE);
        String time = appointment.startAppointment().format(TIME) + " — " + appointment.endAppointment().format(TIME);
        VBox when = new VBox(4, label(date, "visit-date"), label(time, "visit-time"));
        when.getStyleClass().add("visit-schedule");
        when.setMinWidth(Region.USE_PREF_SIZE);

        String name = fullName(appointment.doctorLastName(), appointment.doctorFirstName(),
                appointment.doctorMiddleName());
        VBox doctor = new VBox(4, wrappedLabel(appointment.specialityName(), "visit-speciality"),
                wrappedLabel(name, "visit-doctor"));
        HBox.setHgrow(doctor, Priority.ALWAYS);
        doctor.setMaxWidth(Double.MAX_VALUE);

        Label status = appointmentStatus(appointment.status());
        status.setMinWidth(Region.USE_PREF_SIZE);
        status.setMaxWidth(160);
        HBox card = new HBox(16, when, doctor, status);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("visit-card");
        return card;
    }

    private static Label appointmentStatus(String status) {
        return switch (status) {
            case "CREATED" -> wrappedLabel("Запись активна", "visit-status", "status-active");
            case "COMPLETED" -> wrappedLabel("Приём завершён", "visit-status", "status-completed");
            case "CANCELLED_BY_PATIENT" -> wrappedLabel("Отменена пациентом", "visit-status", "status-cancelled");
            case "CANCELLED_BY_REGISTRAR" -> wrappedLabel("Отменена регистратором", "visit-status", "status-cancelled");
            case null, default -> wrappedLabel("Статус неизвестен", "visit-status", "status-unknown");
        };
    }
}
