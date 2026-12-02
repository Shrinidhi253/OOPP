import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class TextEditor extends Application {

    @Override
    public void start(Stage primaryStage) {

        // ===== VÄNSTER PANEL =====
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(200);
        sidebar.setStyle("-fx-background-color: #F3F4F8;");

        Label appName = new Label("SKIP");
        appName.setFont(Font.font("Arial", 22));

        Button newNote = new Button("+  New note");
        newNote.setMaxWidth(Double.MAX_VALUE);

        TextField searchField = new TextField();
        searchField.setPromptText("Search notes...");

        Label projectsTitle = new Label("PROJECTS");

        Button project1 = new Button("📁  OOP Project");
        Button meeting = new Button("    Spring kickoff meeting");
        Button planning = new Button("    Project planning");
        Button research = new Button("    User research");

        Label recentTitle = new Label("RECENT NOTES");

        Button weekly = new Button("    Weekly catch-up");
        Button workshop = new Button("    Design workshop");
        Button course = new Button("    Course meeting");

        sidebar.getChildren().addAll(
                appName,
                newNote,
                searchField,
                projectsTitle,
                project1,
                meeting,
                planning,
                research,
                recentTitle,
                weekly,
                workshop,
                course
        );

        // ===== MITTENPANEL: TEXTEDITOR =====
        VBox editor = new VBox(10);
        editor.setPadding(new Insets(20));
        editor.setStyle("-fx-background-color: white;");

        // Övre verktygsrad
        HBox toolbar = new HBox();
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(5));

        Label fileName = new Label("Spring kickoff meeting.txt");
        fileName.setFont(Font.font("Arial", 14));

        Region toolbarSpacer = new Region();
        HBox.setHgrow(toolbarSpacer, Priority.ALWAYS);

        Button openButton = new Button("Open");
        Button saveButton = new Button("Save");

        toolbar.getChildren().addAll(
                fileName,
                toolbarSpacer,
                openButton,
                saveButton
        );

        // Själva textrutan
        TextArea textArea = new TextArea();
        textArea.setPromptText("Write your notes here...");
        textArea.setWrapText(true);
        textArea.setFont(Font.font("Arial", 16));

        textArea.setStyle(
                "-fx-control-inner-background: white;" +
                "-fx-background-color: white;" +
                "-fx-border-color: #EEEEEE;" +
                "-fx-border-radius: 5px;"
        );

        VBox.setVgrow(textArea, Priority.ALWAYS);

        editor.getChildren().addAll(toolbar, textArea);

        // ===== HÖGER PANEL =====
        VBox rightPanel = new VBox(15);
        rightPanel.setPadding(new Insets(20));
        rightPanel.setPrefWidth(270);
        rightPanel.setStyle("-fx-background-color: #F8F9FB;");

        // Tag overview
        VBox tagOverview = new VBox(12);
        tagOverview.setPadding(new Insets(15));
        tagOverview.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 6px;"
        );

        Label tagTitle = new Label("Tag overview");
        tagTitle.setFont(Font.font("Arial", 17));

        Label decisionLabel = new Label("DECISION");
        Label todoLabel = new Label("TODO");
        Label deadlineLabel = new Label("DEADLINE");
        Label dueLabel = new Label("DUE");
        Label completedLabel = new Label("COMPLETED");

        tagOverview.getChildren().addAll(
                tagTitle,
                decisionLabel,
                todoLabel,
                deadlineLabel,
                dueLabel,
                completedLabel
        );

        // Extra panel för framtida funktioner
        VBox extraPanel = new VBox(10);
        extraPanel.setPadding(new Insets(15));
        extraPanel.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 6px;"
        );

        Label extraTitle = new Label("Additional panel");
        extraTitle.setFont(Font.font("Arial", 17));

        Label extraDescription = new Label(
                "Future functionality"
        );

        extraPanel.getChildren().addAll(
                extraTitle,
                extraDescription
        );

        rightPanel.getChildren().addAll(
                tagOverview,
                extraPanel
        );

        // ===== HUVUDLAYOUT =====
        BorderPane root = new BorderPane();

        root.setLeft(sidebar);
        root.setCenter(editor);
        root.setRight(rightPanel);

        // ===== FÖNSTER =====
        Scene scene = new Scene(root, 1200, 750);

        primaryStage.setTitle("SKIP - Text Editor");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
