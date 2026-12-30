import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URL;
import java.util.List;

public class InputPanel extends GridPane implements Clearable {

    Label inputLabel = new Label("Insert URL: ");
    TextField inputTextField = new TextField();
    Button submitButton = new Button("Submit");
    CheckBox twitterCheckBox = new CheckBox("Twitter");
    CheckBox facebookCheckBox = new CheckBox("Facebook");
    CheckBox instagramCheckBox = new CheckBox("Instagram");
    CheckBox mlbCheckBox = new CheckBox("MLB");
    CheckBox milbCheckBox = new CheckBox("MiLB");
    CheckBox dailyMotionCheckBox = new CheckBox("Dailymotion");
    private String urlDownload = new String("");
    JSONObject twitterUrlStreamsJson = new JSONObject();

    // TwitterParser twitterParser = new TwitterParser();
    URLParser urlParser = new URLParser();
    HTMLParser htmlParser = new HTMLParser();
    TwitterXParser twitterXParser = new TwitterXParser();
    MLBParser mlbParser = new MLBParser();
    MiLBParser milbParser = new MiLBParser();
    DailyMotionParser dailyMotionParser = new DailyMotionParser();

    private final ContentPanel contPanel;
    private final FileStructure structure;

    InputPanel(ContentPanel contentPanel, FileStructure fs) {
        this.contPanel = contentPanel;
        this.structure = fs;
        HBox contentRow = new HBox(10);
        HBox checkboxRow = new HBox(10);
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

        inputLabel.setMaxWidth(Double.MAX_VALUE);
        inputTextField.setMaxWidth(280);
        HBox.setHgrow(inputTextField, Priority.SOMETIMES);
        // submitButton.setMaxWidth(Double.MAX_VALUE);

        submitButton.setOnAction(this::submitButtonClick);

        contentRow.getChildren().addAll(inputLabel, inputTextField, submitButton);
        contentRow.getChildren().addAll(twitterCheckBox, facebookCheckBox, instagramCheckBox, mlbCheckBox, milbCheckBox, dailyMotionCheckBox);

        Label paneTitle = new Label(" Input "); // Spaces prevent line collision
        paneTitle.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        paneTitle.setStyle("-fx-background-color: -fx-background;");

        StackPane fieldset = new StackPane();
        fieldset.setStyle("-fx-border-color: #b0b0b0; -fx-border-width: 1px; -fx-border-radius: 3px;");
        fieldset.getChildren().addAll(contentRow, paneTitle);

        // StackPane fieldsetCheckbox = new StackPane();
        // fieldsetCheckbox.getChildren().addAll(checkboxRow);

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

    private void submitButtonClick(ActionEvent event) {
        System.out.println("submitButton clicked via method reference!");

        if(inputTextField.getText().isEmpty()){
            errorMessage("Please fill all the fields");
            return;
        }

        if(!isURL(inputTextField.getText())){
            errorMessage("Not a valid URL");
            return;
        }

        String urlLink = inputTextField.getText().trim();
        String getHtmlStr = urlParser.getStringFromURL(urlLink);

        if(twitterCheckBox.isSelected())
        {
            try{
                System.out.println("Twitter Checkbox is checked: ");

                String tweetId = urlLink.replaceAll(".*?/status/(\\d+).*", "$1");
                String syndicationUrl = "https://twimg.com/" + tweetId + "&token=a";
                String json = urlParser.getStringFromURL(syndicationUrl).replace("\\/", "/");

                System.out.println("JSON: " + json);

                List<String> videoUrls = TwitterXParser.extractVideoUrls(urlLink);
                videoUrls.forEach(System.out::println);

                if(urlLink.contains("?s=20")){
                    urlLink = urlLink.replace("?s=20","/video/1");
                }

                getHtmlStr = urlParser.getStringFromURL(urlLink);
                System.out.println("HTML String: "+  getHtmlStr);
                String description = htmlParser.getMetaProperty(htmlParser.getHtmlDocument(getHtmlStr), "description");
                String urlImageTwitter =  htmlParser.getMetaProperty(htmlParser.getHtmlDocument(getHtmlStr), "image");

                if(urlImageTwitter.contains("?format=webp&name=large")){
                    urlImageTwitter = urlImageTwitter.replace("?format=webp&name=large",".jpg");
                }

                String dataRawStream = htmlParser.getMediaDataScriptType(htmlParser.getHtmlDocument(getHtmlStr));
                JSONObject twitterXJson = twitterXParser.TwitterXParserFile(dataRawStream);

                // populate Combobox
                contPanel.setItemsIntoCombobox(twitterXJson);
                setTwitterJson(twitterXJson);

                String videoTwitterLink = twitterXJson.getString(contPanel.getFileResolution());
                videoTwitterLink = videoTwitterLink.replaceAll("\\?tag=\\d+", "");

                //SEND CONTENT TO ContentPanel class.
                FileStructure fileStructure = new FileStructure("N/A",
                        videoTwitterLink,
                        twitterXJson,
                        "N/A",
                        description,
                        urlImageTwitter, "", "", "", "");

                setUrlText(fileStructure.getUrlMp4());
                structure.setStreams(twitterXJson);
                // fileStructure.setStreams(twitterXJson);

                contPanel.setName("N/A");
                contPanel.setDescription(description);
                contPanel.setThumbnailUrl(twitterXJson.getString(contPanel.getFileResolution()));
                contPanel.setImage(urlImageTwitter);
            } catch (IOException e) {
                e.printStackTrace();
                // Optional: show an error message on your UI
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                e.printStackTrace();
            }

        } else if(facebookCheckBox.isSelected())
        {
            System.out.println("Facebook Checkbox is checked");
            // Do Facebook parser
        } else if(instagramCheckBox.isSelected())
        {
            System.out.println("Instagram Checkbox is checked");
            // Do Instagram parser
        } else if(mlbCheckBox.isSelected())
        {
            System.out.println("MLB Checkbox is checked");
            // Do MLB parser
            String title = htmlParser.getTitle(htmlParser.getHtmlDocument(getHtmlStr));
            String mlbJsonRaw = htmlParser.getMetaContentByScriptType(htmlParser.getHtmlDocument(getHtmlStr),"application/ld+json");

            JSONObject mlbJson = mlbParser.mlbParserFile(getHtmlStr);

            System.out.println("Title: " + title);
            System.out.println("JSON MLB name: " + mlbJson.getString("name"));
            System.out.println("JSON MLB link: " + mlbJson.getString("link"));
            System.out.println("JSON MLB image: " + mlbJson.getString("image"));
            System.out.println("JSON MLB description: " + mlbJson.getString("description"));

            //SEND CONTENT TO ContentPanel class.
            FileStructure fileStructure = new FileStructure(title,
                    mlbJson.getString("link"),
                    mlbJson,
                    mlbJson.getString("name"),
                    mlbJson.getString("description"),
                    mlbJson.getString("image"), "", "", "", "");

            setUrlText(fileStructure.getUrlMp4());

            contPanel.setName(mlbJson.getString("name"));
            contPanel.setDescription(mlbJson.getString("description"));
            contPanel.setThumbnailUrl(mlbJson.getString("link"));
            contPanel.setImage(mlbJson.getString("image"));

        } else if(milbCheckBox.isSelected()) {
            System.out.println("MiLB Checkbox is checked");
            // String mlbJsonRaw = htmlParser.getMetaContentByScriptType(htmlParser.getHtmlDocument(getHtmlStr),"application/ld+json");
            String [] milbScriptRaw = htmlParser.getContentByScript(htmlParser.getHtmlDocument(getHtmlStr));
            String milbJsonRaw = milbParser.getJSONString(milbScriptRaw);
            milbJsonRaw = milbParser.removeInitData(milbJsonRaw);

            JSONObject milbJson = milbParser.milbParserFile(milbJsonRaw);

            FileStructure fileStructure = new FileStructure(milbJson.getString("name"),
                    milbJson.getString("link"),
                    milbJson,
                    milbJson.getString("name"),
                    milbJson.getString("description"),
                    milbJson.getString("image"), "", "", "", "");

            setUrlText(fileStructure.getUrlMp4());

            // ContentPanel contentPanel = new ContentPanel();
            contPanel.setName(milbJson.getString("name"));
            contPanel.setDescription(milbJson.getString("description"));
            contPanel.setThumbnailUrl(milbJson.getString("link"));
            // contPanel.setImage(milbJson.getString("image"));
            contPanel.setImage(milbJson.getString("link"));
        } else if(dailyMotionCheckBox.isSelected()) {
            String dailyMotionID = dailyMotionParser.getDailyMotionID(urlLink);
            String dailyMotionAPIUrl = dailyMotionParser.getDailyMotionURLApi(dailyMotionID);
            String dailyMotionJsonRaw = urlParser.getStringFromURL(dailyMotionAPIUrl);

            // @ Testing prints
            // System.out.println("dailyMotionID= " + dailyMotionID);
            // System.out.println("dailyMotionAPIUrl= " + dailyMotionAPIUrl);
            // System.out.println("dailyMotionJsonRaw= " + dailyMotionJsonRaw);

            JSONObject dailyMotionJson = dailyMotionParser.dailyMotionParserFile(dailyMotionJsonRaw, urlLink);

            FileStructure fileStructure = new FileStructure(dailyMotionJson.getString("name"),
                    dailyMotionJson.getString("link"),
                    dailyMotionJson,
                    dailyMotionJson.getString("name"),
                    dailyMotionJson.getString("description"),
                    dailyMotionJson.getString("image"), "", "", "", "");

            setUrlText(fileStructure.getUrlMp4());

            contPanel.setName(dailyMotionJson.getString("name"));
            contPanel.setDescription(dailyMotionJson.getString("description"));
            contPanel.setThumbnailUrl(dailyMotionJson.getString("link"));
            contPanel.setImage(dailyMotionJson.getString("image"));
        }
    }

        /* @ FileStructure
            public FileStructure(String title,
                            String urlMp4,
                            String name,
                            String description,
                            String thumbnailUrl,
                            String uploadDate,
                            String duration,
                            String contentUrl,
                            String embedUrl)
          */

    public void errorMessage(String message){
        Alert a = new Alert(Alert.AlertType.NONE);
        a.setAlertType(Alert.AlertType.ERROR);
        a.setContentText(message);
        a.show();
    }

    public static boolean isURL(String str) {
        try {
            new URL(str).toURI();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void setUrlText(String url){
        System.out.println("File resolution url- : " + url);
        urlDownload = url;
    }

    public JSONObject getTwitterJson(){
        return twitterUrlStreamsJson;
    }

    public void setTwitterJson(JSONObject twitterJson){
        System.out.println("Twitter JSON - : " + twitterJson);
        twitterUrlStreamsJson = twitterJson;
    }

    public String getUrlText(){
        return urlDownload;
    }

    @Override
    public void clearSourceInputs(){
        inputTextField.clear();
        twitterCheckBox.setSelected(false);
        facebookCheckBox.setSelected(false);
        instagramCheckBox.setSelected(false);
        mlbCheckBox.setSelected(false);
        milbCheckBox.setSelected(false);
        dailyMotionCheckBox.setSelected(false);
    }
}
