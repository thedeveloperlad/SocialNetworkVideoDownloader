import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.json.JSONObject;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class ContentPanel extends GridPane {

    String userHome = System.getProperty("user.home");
    File file = new File(userHome + "/Downloads/HR8eJuVb0AAIs7S.jfif");
    String imageUrl = file.toURI().toString();
    Image image = new Image(imageUrl);
    // Image image = new Image(getClass().getResourceAsStream("/images/logo.png"));
    Label name = new Label("Name");
    Label description = new Label("Description");
    Label title = new Label("Title");
    Label resolutionsBox = new Label("File Resolutions: ");
    Label thumbnailUrl = new Label("Image URL");
    ImageView imageView = new ImageView(image);
    ObservableList<String> resolutions = FXCollections.observableArrayList();
    ComboBox<String> resolutionsComboBox = new ComboBox<>(resolutions);
    String resolution = "";


    private final FileStructure fileStructure;

    ContentPanel(FileStructure fs) {
        this.fileStructure = fs;
        // HBox contentRow = new HBox(10);
        VBox contentRow = new VBox(10);
        GridBagConstraints gbc = new GridBagConstraints();
        // GridPane innerGrid = new GridPane();

        // Label paneTitle = new Label(" - Input - ");
        // paneTitle.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 16));

        contentRow.setPadding(new Insets(8, 20, 10, 20));
        contentRow.setAlignment(Pos.CENTER);
        // contentRow.setFillWidth(true);

        /*BorderStroke stroke = new BorderStroke(
                Color.DARKGREY,
                BorderStrokeStyle.DASHED,
                CornerRadii.EMPTY,
                new BorderWidths(3)
        );

        contentRow.setBorder(new Border(stroke));*/

        imageView.setFitWidth(300);
        imageView.setFitHeight(200);
        imageView.setPreserveRatio(true); // Maintain layout proportions
        imageView.setSmooth(true);

        // inputLabel.setMaxWidth(Double.MAX_VALUE);
        // inputTextField.setMaxWidth(280);
        // HBox.setHgrow(inputTextField, Priority.SOMETIMES);
        // submitButton.setMaxWidth(Double.MAX_VALUE);

        // submitButton.setOnAction(this::submitButtonClick);

        // contentRow.getChildren().addAll(name, description, title, thumbnailUrl, imageView);

        resolutionsComboBox.setOnAction(this::setResolutionsComboboxValue);

        contentRow.getChildren().addAll(name);
        contentRow.getChildren().addAll(description);
        contentRow.getChildren().addAll(resolutionsBox, resolutionsComboBox);
        // contentRow.getChildren().addAll(title);
        contentRow.getChildren().addAll(thumbnailUrl);

        contentRow.getChildren().addAll(imageView);

        // setName(fileStructure.getName());

        Label paneTitle = new Label(" Video - Image "); // Spaces prevent line collision
        paneTitle.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        paneTitle.setStyle("-fx-background-color: -fx-background;");

        StackPane fieldset = new StackPane();
        fieldset.setStyle("-fx-border-color: #b0b0b0; -fx-border-width: 1px; -fx-border-radius: 3px;");
        fieldset.getChildren().addAll(contentRow, paneTitle);

        StackPane.setAlignment(paneTitle, Pos.TOP_LEFT);
        StackPane.setMargin(paneTitle, new Insets(-9, 0, 0, 15));

        this.setMaxWidth(Double.MAX_VALUE);
        this.setPadding(new Insets(15));

        ColumnConstraints colConstraints = new ColumnConstraints();
        colConstraints.setHgrow(Priority.ALWAYS);
        colConstraints.setFillWidth(true);
        this.getColumnConstraints().add(colConstraints);

        // innerGrid.setMaxWidth(Double.MAX_VALUE);
        this.add(fieldset, 0,0);
    }

    public void setResolutionsComboboxValue(ActionEvent actionEvent) {
        resolution = resolutionsComboBox.getValue();
        // setResolution(resolution);
        System.out.println("File resolution - : " + resolution);

        System.out.println("Twitter JSON - : " + fileStructure.getStreams().get(resolution));
        //System.out.println("Twitter JSON - : " + inputPane.getTwitterJson().getString(resolution));
        // Do: inputPane.setUrlText(fileStructure.getStreams().get(resolution).toString());
        fileStructure.setUrlMp4(fileStructure.getStreams().get(resolution).toString().replaceAll("\\?tag=\\d+", ""));
        // inputPane.setUrlText(fileStructure.getStreams().get(resolution).toString());
    }

    public String getFileResolution(){
        System.out.println("File resolution - : " + resolution);
        return resolution;
    }

    public void setImage(String imageUrl){
        // sFile file = new File(imageUrl);
        System.out.println("imageUrl - : " + imageUrl);
        Image image = new Image(imageUrl);
        imageView.setImage(image);
    }

    public void setItemsIntoCombobox(JSONObject resolutionsObject){
        resolutions.clear();
        for(int row = 0; row < Config.twitterResolutions.length; row++){
            if(resolutionsObject.has(Config.twitterResolutions[row])){
                String fileResolution = Config.twitterResolutions[row];
                resolutions.add(fileResolution);
            }
        }

        // set default to avoid crash
        resolution = resolutions.get(resolutions.size() - 1);
    }

    public void setName(String text){
        name.setText(text);
    }

    public void setDescription(String text){
        description.setText(text);
    }

    public void setTitle(String text){
        title.setText(text);
    }

    public void setThumbnailUrl(String text){
        thumbnailUrl.setText(text);
    }

    public void setResolution(String text) {
        resolutionsComboBox.setValue(text);
    }

    private GridPane videoPane() {
        HBox contentRow = new HBox(10);
        GridPane innerGrid = new GridPane();

        // Label paneTitle = new Label(" - Input - ");
        // paneTitle.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 16));

        contentRow.setPadding(new Insets(8, 20, 10, 20));
        contentRow.setAlignment(Pos.CENTER);
        // contentRow.setFillWidth(true);

        /*BorderStroke stroke = new BorderStroke(
                Color.DARKGREY,
                BorderStrokeStyle.DASHED,
                CornerRadii.EMPTY,
                new BorderWidths(3)
        );

        contentRow.setBorder(new Border(stroke));*/

        imageView.setFitWidth(300);
        imageView.setFitHeight(200);
        imageView.setPreserveRatio(true); // Maintain layout proportions
        imageView.setSmooth(true);

        // inputLabel.setMaxWidth(Double.MAX_VALUE);
        // inputTextField.setMaxWidth(280);
        // HBox.setHgrow(inputTextField, Priority.SOMETIMES);
        // submitButton.setMaxWidth(Double.MAX_VALUE);

        // submitButton.setOnAction(this::submitButtonClick);

        contentRow.getChildren().addAll(imageView);

        Label paneTitle = new Label(" Video - Image "); // Spaces prevent line collision
        paneTitle.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        paneTitle.setStyle("-fx-background-color: -fx-background;");

        StackPane fieldset = new StackPane();
        fieldset.setStyle("-fx-border-color: #b0b0b0; -fx-border-width: 1px; -fx-border-radius: 3px;");
        fieldset.getChildren().addAll(contentRow, paneTitle);

        StackPane.setAlignment(paneTitle, Pos.TOP_LEFT);
        StackPane.setMargin(paneTitle, new Insets(-9, 0, 0, 15));

        innerGrid.setMaxWidth(Double.MAX_VALUE);
        innerGrid.setPadding(new Insets(15));

        ColumnConstraints colConstraints = new ColumnConstraints();
        colConstraints.setHgrow(Priority.ALWAYS);
        colConstraints.setFillWidth(true);
        innerGrid.getColumnConstraints().add(colConstraints);

        // innerGrid.setMaxWidth(Double.MAX_VALUE);
        innerGrid.add(fieldset, 0,0);

        return innerGrid;
    }
}
