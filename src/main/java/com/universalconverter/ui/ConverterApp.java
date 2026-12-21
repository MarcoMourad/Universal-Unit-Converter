package com.universalconverter.ui;

import java.util.List;

import com.universalconverter.core.ConversionResult;
import com.universalconverter.patterns.observer.ConversionObserver;
import com.universalconverter.patterns.singleton.ConversionManager;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ConverterApp extends Application implements ConversionObserver {
    private final ConversionManager manager = ConversionManager.getInstance();
    private final VBox navigation = new VBox(8);
    private final Label categoryName = new Label();
    private final Label categoryHint = new Label();
    private final Label resultValue = new Label("0");
    private final Label resultUnit = new Label("Select units and enter a value");
    private final Label status = new Label("Ready to convert");
    private final TextField input = new TextField();
    private final ComboBox<String> from = new ComboBox<>();
    private final ComboBox<String> to = new ComboBox<>();
    private String category = "Length";
    private boolean syncing;

    @Override
    public void start(Stage stage) {
        manager.addObserver(this);
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");
        root.setLeft(buildSidebar());
        root.setCenter(buildWorkspace());
        Scene scene = new Scene(root, 1180, 780);
        scene.getStylesheets().add(getClass().getResource("/app.css").toExternalForm());
        stage.setTitle("Forma — Universal Unit Converter");
        stage.setMinWidth(900);
        stage.setMinHeight(660);
        stage.setScene(scene);
        showCategory("Length");
        stage.show();
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(28);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(28, 17, 22, 17));
        HBox brand = new HBox(11, new Label("◈"), new VBox(2, new Label("forma"), new Label("UNIT CONVERTER")));
        brand.getStyleClass().add("brand");
        VBox section = new VBox(8, new Label("WORKSPACE"));
        section.getStyleClass().add("nav-section");
        navigation.setFillWidth(true);
        for (String item : List.of("Length", "Weight", "Temperature", "Time", "Data Storage")) {
            Button button = new Button(icon(item) + "   " + item);
            button.getStyleClass().add("nav-button");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(event -> showCategory(item));
            navigation.getChildren().add(button);
        }
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        VBox footer = new VBox(5, new Label("PRECISION, SIMPLIFIED"), new Label("A focused space for everyday conversions."));
        footer.getStyleClass().add("sidebar-footer");
        sidebar.getChildren().addAll(brand, section, navigation, spacer, footer);
        sidebar.setPrefWidth(242);
        return sidebar;
    }

    private BorderPane buildWorkspace() {
        BorderPane workspace = new BorderPane();
        workspace.setPadding(new Insets(26, 50, 40, 50));
        HBox top = new HBox(new Label("CONVERTER"), new Region(), new Label("●  ALL SYSTEMS READY"));
        top.getStyleClass().add("topbar");
        HBox.setHgrow(top.getChildren().get(1), Priority.ALWAYS);
        VBox header = new VBox(8, categoryName, categoryHint);
        header.getStyleClass().add("page-header");
        VBox center = new VBox(25, header, buildCard());
        center.setMaxWidth(850);
        VBox.setVgrow(center.getChildren().get(1), Priority.ALWAYS);
        StackPane holder = new StackPane(center);
        holder.setPadding(new Insets(24, 0, 20, 0));
        workspace.setTop(top);
        workspace.setCenter(holder);
        workspace.setBottom(new HBox(new Label("Built for clarity. Powered by precision."), new Region(), new Label("FORMA  /  01")) {{
            getStyleClass().add("bottom-bar");
            HBox.setHgrow(getChildren().get(1), Priority.ALWAYS);
        }});
        return workspace;
    }

    private VBox buildCard() {
        VBox card = new VBox(23);
        card.getStyleClass().add("converter-card");
        card.setPadding(new Insets(28));
        HBox cardHeading = new HBox(new VBox(5, new Label("Convert between units"), new Label("Enter a value and choose your units below.")), new Region(), new Label("✦  LIVE CONVERSION"));
        cardHeading.getStyleClass().add("card-heading");
        HBox.setHgrow(cardHeading.getChildren().get(1), Priority.ALWAYS);
        input.setPromptText("0.00");
        input.getStyleClass().add("value-input");
        input.textProperty().addListener((obs, oldValue, newValue) -> convert());
        from.setMaxWidth(Double.MAX_VALUE);
        to.setMaxWidth(Double.MAX_VALUE);
        from.getStyleClass().add("unit-picker");
        to.getStyleClass().add("unit-picker");
        from.setOnAction(event -> convert());
        to.setOnAction(event -> convert());
        Button swap = new Button("⇄");
        swap.getStyleClass().add("swap-button");
        swap.setOnAction(event -> {
            String selectedFrom = from.getValue();
            String selectedTo = to.getValue();
            syncing = true;
            from.setValue(selectedTo);
            to.setValue(selectedFrom);
            syncing = false;
            convert();
        });
        VBox inputBox = fieldBlock("AMOUNT", input);
        VBox fromBox = fieldBlock("FROM", from);
        VBox toBox = fieldBlock("TO", to);
        HBox units = new HBox(12, fromBox, swap, toBox);
        units.setAlignment(Pos.BOTTOM_CENTER);
        HBox.setHgrow(fromBox, Priority.ALWAYS);
        HBox.setHgrow(toBox, Priority.ALWAYS);
        VBox result = new VBox(12, new HBox(new Label("RESULT"), new Region(), new Label("INSTANT")) {{
            getStyleClass().add("result-top");
            HBox.setHgrow(getChildren().get(1), Priority.ALWAYS);
        }}, new HBox(8, resultValue, resultUnit));
        result.getStyleClass().add("result-panel");
        resultValue.getStyleClass().add("result-value");
        resultUnit.getStyleClass().add("result-unit");
        VBox actionRow = new VBox(10);
        status.getStyleClass().add("status-label");
        Button clear = new Button("↺    Clear values");
        clear.getStyleClass().add("clear-button");
        clear.setOnAction(event -> {
            input.clear();
        });
        actionRow.getChildren().addAll(clear, status);
        actionRow.setAlignment(Pos.CENTER);
        card.getChildren().addAll(cardHeading, inputBox, units, result, actionRow);
        return card;
    }

    private VBox fieldBlock(String title, javafx.scene.Node field) {
        VBox box = new VBox(9, new Label(title), field);
        box.getStyleClass().add("field-block");
        return box;
    }

    private String icon(String name) {
        return switch (name) {
            case "Length" -> "↔";
            case "Weight" -> "◉";
            case "Temperature" -> "◌";
            case "Time" -> "◷";
            default -> "▤";
        };
    }

    private void showCategory(String selected) {
        category = selected;
        categoryName.setText(selected);
        categoryHint.setText(switch (selected) {
            case "Length" -> "Measure every distance with ease.";
            case "Weight" -> "From light to heavy, in an instant.";
            case "Temperature" -> "Switch scales with accurate formulas.";
            case "Time" -> "Make time units easier to compare.";
            default -> "Move between digital storage units.";
        });
        for (javafx.scene.Node node : navigation.getChildren()) {
            node.getStyleClass().remove("selected");
            if (((Button) node).getText().contains(selected)) node.getStyleClass().add("selected");
        }
        syncing = true;
        from.getItems().setAll(manager.unitsFor(selected));
        to.getItems().setAll(manager.unitsFor(selected));
        from.setValue(from.getItems().get(0));
        to.setValue(to.getItems().get(1));
        input.clear();
        resultValue.setText("0");
        resultUnit.setText(from.getValue() + "  →  " + to.getValue());
        status.setText("Ready to convert");
        syncing = false;
    }

    private void convert() {
        if (syncing || from.getValue() == null || to.getValue() == null) return;
        manager.convert(category, input.getText(), from.getValue(), to.getValue());
    }

    @Override
    public void onConversionUpdated(ConversionResult result) {
        if (result.error() != null) {
            resultValue.setText("—");
            resultUnit.setText("Enter a valid number");
            status.setText(result.error());
        } else if (result.value() == null) {
            resultValue.setText("0");
            resultUnit.setText(from.getValue() + "  →  " + to.getValue());
            status.setText("Ready to convert");
        } else {
            resultValue.setText(result.value());
            resultUnit.setText(from.getValue() + "  →  " + to.getValue());
            status.setText("Conversion complete");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
