package com.wish.watermarkposition;

import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.File;

public class WatermarkController {

    @FXML private ComboBox<WatermarkPosition> positionBox;
    @FXML private Slider marginXSlider;
    @FXML private Slider marginYSlider;
    @FXML private Slider scaleSlider;

    @FXML private ImageView baseImageView;
    @FXML private ImageView watermarkView;

    private Image baseImage;
    private Image watermarkImage;

    @FXML
    public void initialize() {
        positionBox.getItems().addAll(WatermarkPosition.values());
        positionBox.setValue(WatermarkPosition.BOTTOM_RIGHT);

        // listeners → realtime update
        positionBox.valueProperty().addListener((a,b,c)-> update());
        marginXSlider.valueProperty().addListener((a,b,c)-> update());
        marginYSlider.valueProperty().addListener((a,b,c)-> update());
        scaleSlider.valueProperty().addListener((a,b,c)-> update());
    }

    @FXML
    private void onLoadBase() {
        File file = chooseFile();
        if (file != null) {
            baseImage = new Image(file.toURI().toString());
            baseImageView.setImage(baseImage);
            baseImageView.setFitWidth(800);
            baseImageView.setFitHeight(600);
            update();
        }
    }

    @FXML
    private void onLoadWatermark() {
        File file = chooseFile();
        if (file != null) {
            watermarkImage = new Image(file.toURI().toString());
            watermarkView.setImage(watermarkImage);
            update();
        }
    }

    private File chooseFile() {
        FileChooser fc = new FileChooser();
        return fc.showOpenDialog(null);
    }

    private void update() {
        if (baseImage == null || watermarkImage == null) return;

        double imgW = baseImageView.getFitWidth();
        double imgH = baseImageView.getFitHeight();

        // scale watermark
        double scaleRatio = scaleSlider.getValue();
        double wmWidth = imgW * scaleRatio;

        watermarkView.setFitWidth(wmWidth);
        watermarkView.setPreserveRatio(true);

        double wmW = wmWidth;
        double wmH = watermarkImage.getHeight() * (wmW / watermarkImage.getWidth());

        double marginX = imgW * marginXSlider.getValue();
        double marginY = imgH * marginYSlider.getValue();

        double x = 0, y = 0;

        switch (positionBox.getValue()) {
            case TOP_LEFT:
                x = marginX;
                y = marginY;
                break;

            case TOP_CENTER:
                x = (imgW - wmW) / 2;
                y = marginY;
                break;

            case TOP_RIGHT:
                x = imgW - wmW - marginX;
                y = marginY;
                break;

            case CENTER:
                x = (imgW - wmW) / 2;
                y = (imgH - wmH) / 2;
                break;

            case BOTTOM_RIGHT:
                x = imgW - wmW - marginX;
                y = imgH - wmH - marginY;
                break;

            case BOTTOM_LEFT:
                x = marginX;
                y = imgH - wmH - marginY;
                break;

            case BOTTOM_CENTER:
                x = (imgW - wmW) / 2;
                y = imgH - wmH - marginY;
                break;

            case CENTER_LEFT:
                x = marginX;
                y = (imgH - wmH) / 2;
                break;

            case CENTER_RIGHT:
                x = imgW - wmW - marginX;
                y = (imgH - wmH) / 2;
                break;
        }

        watermarkView.setTranslateX(x - imgW / 2);
        watermarkView.setTranslateY(y - imgH / 2);
    }

    @FXML
    private void onExport() {
        try {
            Config config = new Config(
                    positionBox.getValue().name(),
                    marginXSlider.getValue(),
                    marginYSlider.getValue(),
                    scaleSlider.getValue()
            );

            ObjectMapper mapper = new ObjectMapper();
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File("watermark.json"), config);

            System.out.println("Config exported!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
