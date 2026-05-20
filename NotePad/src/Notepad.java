import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.util.Scanner;

public class Notepad extends Application{
    private TextArea textArea;
    private Stage primaryStage;
    private File currentFile;


    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        primaryStage.setTitle("Notepad");
        textArea = new TextArea();
        textArea.setWrapText(true);

        MenuBar menuBar = createMenuBar();
        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        root.setCenter(textArea);

        Scene scene = new Scene(root, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.show();

    }

    private MenuBar createMenuBar(){
        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("File");
        MenuItem newItem = new MenuItem("New");
        newItem.setOnAction(e->newFile());

        MenuItem openItem = new MenuItem("Open");
        openItem.setOnAction(e->openFile());

        MenuItem saveItem= new MenuItem("Save");
        saveItem.setOnAction(e->saveFile());

        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e->primaryStage.close());

        fileMenu.getItems().addAll(newItem, openItem, saveItem, new SeparatorMenuItem(), exitItem);

        Menu editMenu = new Menu("Edit");
        MenuItem copyItem = new MenuItem("Copy");
        copyItem.setOnAction(e->textArea.copy());

        MenuItem cutItem = new MenuItem("Cut");
        cutItem.setOnAction(e->textArea.cut());

        MenuItem pasteItem = new MenuItem("Paste");
        pasteItem.setOnAction((e->textArea.paste()));
        MenuItem selectAllItem = new MenuItem("Select All");
        selectAllItem.setOnAction(e->textArea.selectAll());

        editMenu.getItems().addAll(copyItem, cutItem, pasteItem, new SeparatorMenuItem(), selectAllItem);

        menuBar.getMenus().addAll(fileMenu, editMenu);

        return menuBar;
    }

    private void newFile(){
        textArea.clear();
        currentFile = null;
        primaryStage.setTitle("Notepad - New File");
    }

    private void openFile(){
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Opend file");

        File file = fileChooser.showOpenDialog(primaryStage);

        if(file != null){
            try{
                String content = "";
                Scanner reader = new Scanner(file);
                while(reader.hasNextLine()){
                    content += reader.nextLine() + "\n";
                }
                reader.close();

                textArea.setText(content);
                currentFile = file;
                primaryStage.setTitle("Notepad: " + file.getName());
            }catch (IOException e){
                showError("Couldn't opem file: " + e.getMessage());
            }

        }
    }

    private void saveFile(){
        if(currentFile == null){
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save file");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Text Files", ".txt")
            );

            currentFile = fileChooser.showSaveDialog(primaryStage);
        }

        if(currentFile != null){
            try {
                FileWriter writer = new FileWriter(currentFile);
                writer.write(textArea.getText());
                writer.close();
                primaryStage.setTitle("Note pad - " + currentFile.getName());
            }catch (IOException e){
                showError("Could not Save file: " + e.getMessage());
            }
        }
    }

    private void showError(String message){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    public static void main(String[] args) {
        launch(args);  // Start the JavaFX application
    }
}
