package com.wish.watermarkposition;

import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;

import java.io.File;

public class WatermarkController {

    @FXML private ComboBox<WatermarkPosition> positionBox;
    @FXML private Slider marginXSlider;
    @FXML private Slider marginYSlider;
    @FXML private Slider scaleSlider;

    @FXML private ImageView baseImageView;
    @FXML private ImageView watermarkView;
    @FXML private StackPane previewPane;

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

        // re-layout when container resizes
        previewPane.widthProperty().addListener((a,b,c) -> fitToContainer());
        previewPane.heightProperty().addListener((a,b,c) -> fitToContainer());
    }

    private void fitToContainer() {
        double pw = previewPane.getWidth();
        double ph = previewPane.getHeight();
        if (pw > 0 && ph > 0) {
            baseImageView.setFitWidth(pw);
            baseImageView.setFitHeight(ph);
            update();
        }
    }

    @FXML
    private void onLoadBase() {
        File file = chooseFile();
        if (file != null) {
            baseImage = new Image(file.toURI().toString());
            baseImageView.setImage(baseImage);
            fitToContainer();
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

        double fitW = baseImageView.getFitWidth();
        double fitH = baseImageView.getFitHeight();

        // Calculate actual displayed image dimensions respecting aspect ratio
        double origW = baseImage.getWidth();
        double origH = baseImage.getHeight();
        double scaleX = fitW / origW;
        double scaleY = fitH / origH;
        double effectiveScale = Math.min(scaleX, scaleY);

        double imgW = origW * effectiveScale;
        double imgH = origH * effectiveScale;

        // scale watermark relative to actual displayed image size
        double scaleRatio = scaleSlider.getValue();
        double wmWidth = imgW * scaleRatio;

        watermarkView.setFitWidth(wmWidth);
        watermarkView.setPreserveRatio(true);

        double wmW = wmWidth;
        double wmH = watermarkImage.getHeight() * (wmW / watermarkImage.getWidth());

        // clamp watermark so it never exceeds the displayed image bounds
        if (wmW > imgW) {
            wmW = imgW;
            wmH = watermarkImage.getHeight() * (wmW / watermarkImage.getWidth());
            watermarkView.setFitWidth(wmW);
        }
        if (wmH > imgH) {
            wmH = imgH;
            wmW = watermarkImage.getWidth() * (wmH / watermarkImage.getHeight());
            watermarkView.setFitWidth(wmW);
        }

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

            case LEFT_CENTER:
                x = marginX;
                y = (imgH - wmH) / 2;
                break;

            case RIGHT_CENTER:
                x = imgW - wmW - marginX;
                y = (imgH - wmH) / 2;
                break;
        }

        // clamp position so watermark stays within the displayed image bounds
        x = Math.max(0, Math.min(x, imgW - wmW));
        y = Math.max(0, Math.min(y, imgH - wmH));

        // StackPane centers both children, so (0,0) translate = centered.
        // To place watermark top-left at (x,y) relative to image top-left:
        //   offsetX = (x + wmW/2) - imgW/2  = x - (imgW - wmW) / 2
        //   offsetY = (y + wmH/2) - imgH/2  = y - (imgH - wmH) / 2
        watermarkView.setTranslateX(x - (imgW - wmW) / 2.0);
        watermarkView.setTranslateY(y - (imgH - wmH) / 2.0);
    }

    @FXML
    private void onExport() {
        try {
            Config config = new Config(
                    positionBox.getValue().getLabel(),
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
