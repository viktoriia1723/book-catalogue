package com.catalogue;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class BookGUI extends Application {

    private Catalogue catalogue = new Catalogue();
    private ObservableList<String> displayList = FXCollections.observableArrayList();

    private TextField titleField;
    private TextField authorField;
    private TextField publisherField;
    private TextField yearField;
    private TextField genreField;
    private TextField searchField;

    private ListView<String> bookListView;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Каталог книг");

        // --- Форма введення ---
        Label formTitle = new Label("Дані книги");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        titleField     = createField("Назва *");
        authorField    = createField("Автор *");
        publisherField = createField("Видавництво");
        yearField      = createField("Рік видання *");
        genreField     = createField("Жанр");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.setPadding(new Insets(10));

        form.add(new Label("Назва:"),       0, 0); form.add(titleField,     1, 0);
        form.add(new Label("Автор:"),       0, 1); form.add(authorField,    1, 1);
        form.add(new Label("Видавництво:"), 0, 2); form.add(publisherField, 1, 2);
        form.add(new Label("Рік:"),         0, 3); form.add(yearField,      1, 3);
        form.add(new Label("Жанр:"),        0, 4); form.add(genreField,     1, 4);

        // --- Кнопки ---
        Button addBtn    = createButton("Додати",           "#27ae60");
        Button removeBtn = createButton("Видалити",         "#e74c3c");
        Button updateBtn = createButton("Оновити",          "#f39c12");
        Button saveBtn   = createButton("Зберегти у файл",  "#2980b9");
        Button loadBtn   = createButton("Завантажити",      "#8e44ad");
        Button clearBtn  = createButton("Очистити форму",   "#7f8c8d");

        addBtn.setOnAction(e    -> handleAdd());
        removeBtn.setOnAction(e -> handleRemove());
        updateBtn.setOnAction(e -> handleUpdate());
        saveBtn.setOnAction(e   -> handleSave(primaryStage));
        loadBtn.setOnAction(e   -> handleLoad(primaryStage));
        clearBtn.setOnAction(e  -> clearForm());

        FlowPane actionButtons = new FlowPane(8, 8,
            addBtn, removeBtn, updateBtn, saveBtn, loadBtn, clearBtn);
        actionButtons.setPadding(new Insets(5, 0, 5, 0));

        // --- Пошук ---
        searchField = new TextField();
        searchField.setPromptText("Введіть назву для пошуку...");
        searchField.setPrefWidth(220);

        Button searchBtn = createButton("Пошук",  "#16a085");
        Button resetBtn  = createButton("Скинути", "#95a5a6");

        searchBtn.setOnAction(e -> handleSearch());
        resetBtn.setOnAction(e  -> handleReset());

        HBox searchBox = new HBox(8, new Label("Пошук:"), searchField, searchBtn, resetBtn);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(5, 0, 5, 0));

        // --- Список книг ---
        bookListView = new ListView<>(displayList);
        bookListView.setPrefHeight(280);
        bookListView.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");
        bookListView.setOnMouseClicked(e -> fillFormFromSelected());

        Label listTitle = new Label("Список книг:");
        listTitle.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        // --- Статус ---
        statusLabel = new Label("Готово.");
        statusLabel.setTextFill(Color.web("#27ae60"));

        // --- Компонування ---
        VBox leftPanel = new VBox(10, formTitle, form, actionButtons, new Separator(), searchBox);
        leftPanel.setPadding(new Insets(15));
        leftPanel.setStyle("-fx-background-color: #f4f6f8;");
        leftPanel.setPrefWidth(420);

        VBox rightPanel = new VBox(8, listTitle, bookListView, statusLabel);
        rightPanel.setPadding(new Insets(15));
        rightPanel.setPrefWidth(500);

        HBox root = new HBox(leftPanel, rightPanel);

        Scene scene = new Scene(root, 940, 470);
        primaryStage.setScene(scene);
        primaryStage.show();

        refreshList(catalogue.getAllPublications());
    }

    // --- Обробники ---

    private void handleAdd() {
        String title  = titleField.getText().trim();
        String author = authorField.getText().trim();
        String pub    = publisherField.getText().trim();
        String genre  = genreField.getText().trim();
        int year;

        if (title.isEmpty() || author.isEmpty()) {
            showError("Назва та автор є обов'язковими полями.");
            return;
        }

        try {
            year = Integer.parseInt(yearField.getText().trim());
            if (year < 1 || year > 2100) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showError("Рік має бути числом від 1 до 2100.");
            return;
        }

        if (catalogue.findPublicationByTitle(title) != null) {
            showError("Книга з такою назвою вже існує. Використайте «Оновити».");
            return;
        }

        catalogue.addPublication(new Book(title, year, author, pub, genre));
        refreshList(catalogue.getAllPublications());
        showSuccess("Книгу \"" + title + "\" додано.");
        clearForm();
    }

    private void handleRemove() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showError("Введіть назву книги для видалення.");
            return;
        }
        try {
            catalogue.removePublicationByTitle(title);
            refreshList(catalogue.getAllPublications());
            showSuccess("Книгу \"" + title + "\" видалено.");
            clearForm();
        } catch (BookNotFoundException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUpdate() {
        String title  = titleField.getText().trim();
        String author = authorField.getText().trim();
        String pub    = publisherField.getText().trim();
        String genre  = genreField.getText().trim();
        int year;

        if (title.isEmpty() || author.isEmpty()) {
            showError("Назва та автор є обов'язковими полями.");
            return;
        }

        try {
            year = Integer.parseInt(yearField.getText().trim());
            if (year < 1 || year > 2100) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showError("Рік має бути числом від 1 до 2100.");
            return;
        }

        try {
            catalogue.updatePublication(title, new Book(title, year, author, pub, genre));
            refreshList(catalogue.getAllPublications());
            showSuccess("Книгу \"" + title + "\" оновлено.");
            clearForm();
        } catch (BookNotFoundException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleSave(Stage stage) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Зберегти каталог");
        fc.setInitialFileName("catalogue.dat");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Файл даних", "*.dat"));
        File file = fc.showSaveDialog(stage);
        if (file != null) {
            try {
                catalogue.saveToFile(file.getAbsolutePath());
                showSuccess("Збережено: " + file.getName());
            } catch (Exception ex) {
                showError("Помилка збереження: " + ex.getMessage());
            }
        }
    }

    private void handleLoad(Stage stage) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Завантажити каталог");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Файл даних", "*.dat"));
        File file = fc.showOpenDialog(stage);
        if (file != null) {
            try {
                catalogue.loadFromFile(file.getAbsolutePath());
                refreshList(catalogue.getAllPublications());
                showSuccess("Завантажено " + catalogue.getAllPublications().size() + " книг.");
            } catch (Exception ex) {
                showError("Помилка завантаження: " + ex.getMessage());
            }
        }
    }

    private void handleSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            showError("Введіть запит для пошуку.");
            return;
        }
        List<Publication> results = catalogue.searchByTitle(query);
        refreshList(results);
        if (results.isEmpty()) {
            showError("Нічого не знайдено за запитом: \"" + query + "\".");
        } else {
            showSuccess("Знайдено: " + results.size() + " книг(и).");
        }
    }

    private void handleReset() {
        searchField.clear();
        refreshList(catalogue.getAllPublications());
        showSuccess("Фільтр скинуто.");
    }

    // --- Допоміжні методи ---

    private void refreshList(List<Publication> list) {
        displayList.clear();
        if (list.isEmpty()) {
            displayList.add("(каталог порожній)");
        } else {
            for (Publication p : list) {
                displayList.add(p.toString());
            }
        }
    }

    private void fillFormFromSelected() {
        String selected = bookListView.getSelectionModel().getSelectedItem();
        if (selected == null || selected.startsWith("(")) return;

        for (Publication p : catalogue.getAllPublications()) {
            if (p.toString().equals(selected)) {
                titleField.setText(p.getTitle());
                yearField.setText(String.valueOf(p.getYear()));
                if (p instanceof Book book) {
                    authorField.setText(book.getAuthor());
                    publisherField.setText(book.getPublisher());
                    genreField.setText(book.getGenre());
                }
                break;
            }
        }
    }

    private void clearForm() {
        titleField.clear();
        authorField.clear();
        publisherField.clear();
        yearField.clear();
        genreField.clear();
    }

    private void showError(String msg) {
        statusLabel.setTextFill(Color.web("#e74c3c"));
        statusLabel.setText("Помилка: " + msg);
    }

    private void showSuccess(String msg) {
        statusLabel.setTextFill(Color.web("#27ae60"));
        statusLabel.setText(msg);
    }

    private TextField createField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefWidth(250);
        return tf;
    }

    private Button createButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: " + color + "; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 12px; " +
            "-fx-padding: 6 12; " +
            "-fx-background-radius: 4;"
        );
        return btn;
    }

    public static void main(String[] args) {
        launch(args);
    }
}