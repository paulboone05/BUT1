package fr.ulille.view.components;

import java.util.ArrayList;
import java.util.List;

import fr.ulille.modele.TypeCout;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Double slider pour permettre une séléction min max
 *
 * @author Paul Boone &amp; Lucas Dubois
 * @version 1.0
 */
public class ContrastRangeFilter extends VBox {

    private double currentMinValue;
    private double currentMaxValue;
    private final TypeCout typeCout;

    /**
     * Construit un filtre à double poignée pour un critère donné.
     *
     * @param mainTitle  titre principal (ex. "Temps (en minutes)")
     * @param subTitle   sous-titre (ex. "Temps maximal : ")
     * @param min        borne minimale absolue
     * @param max        borne maximale absolue
     * @param initMin    position initiale de la poignée gauche
     * @param initMax    position initiale de la poignée droite
     * @param unit       suffixe d'unité affiché (" min", " kg", etc.)
     * @param filtersBox la VBox parente, support du réordonnancement par drag
     * @param typeCout   le critère représenté par ce slider
     */
    public ContrastRangeFilter(String mainTitle, String subTitle, double min, double max, double initMin,
            double initMax, String unit, VBox filtersBox, TypeCout typeCout) {

        super(20);

        this.currentMinValue = initMin;
        this.currentMaxValue = initMax;
        this.typeCout = typeCout;

        this.setPadding(new Insets(18, 14, 18, 14));

        String baseStyle = "-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: transparent; -fx-border-width: 1; -fx-border-radius: 12;";
        String activeStyle = "-fx-background-color: #F1F3F5; -fx-background-radius: 12; -fx-border-color: #006D14; -fx-border-width: 1; -fx-border-radius: 12;";
        this.setStyle(baseStyle);

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label lblTitle = new Label(mainTitle);
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label dragHandle = new Label("☰");
        dragHandle.setStyle("-fx-text-fill: #BBBBBB; -fx-font-size: 20; -fx-cursor: move;");
        topRow.getChildren().addAll(lblTitle, spacer, dragHandle);

        HBox infoRow = new HBox(5);
        Label lblSub = new Label(subTitle);
        lblSub.setFont(Font.font("Arial", 12));
        lblSub.setTextFill(Color.GRAY);
        Label lblValue = new Label((int) initMin + "-" + (int) initMax + unit);
        lblValue.setFont(Font.font("Arial", 12));
        lblValue.setTextFill(Color.web("#555555"));
        infoRow.getChildren().addAll(lblSub, lblValue);

        double trackWidth = 240;
        Pane sliderPane = new Pane();
        sliderPane.setPrefHeight(20);
        sliderPane.setPrefWidth(trackWidth);

        Rectangle bgTrack = new Rectangle(trackWidth, 5, Color.web("#E8ECEF"));
        bgTrack.setArcHeight(5);
        bgTrack.setArcWidth(5);
        bgTrack.setY(7);

        Rectangle activeTrack = new Rectangle(0, 5, Color.web("#006D14"));
        activeTrack.setArcHeight(5);
        activeTrack.setArcWidth(5);
        activeTrack.setY(7);

        Circle thumbMin = new Circle(7, Color.WHITE);
        thumbMin.setStroke(Color.web("#006D14"));
        thumbMin.setStrokeWidth(2.5);
        thumbMin.setCenterY(9);

        Circle thumbMax = new Circle(7, Color.WHITE);
        thumbMax.setStroke(Color.web("#006D14"));
        thumbMax.setStrokeWidth(2.5);
        thumbMax.setCenterY(9);

        double initialXMin = ((initMin - min) / (max - min)) * trackWidth;
        double initialXMax = ((initMax - min) / (max - min)) * trackWidth;
        thumbMin.setCenterX(initialXMin);
        thumbMax.setCenterX(initialXMax);
        activeTrack.setX(initialXMin);
        activeTrack.setWidth(initialXMax - initialXMin);

        thumbMin.setOnMouseDragged(e -> {
            double newX = e.getX();
            if (newX >= 0 && newX <= thumbMax.getCenterX() - 15) {
                thumbMin.setCenterX(newX);
                activeTrack.setX(newX);
                activeTrack.setWidth(thumbMax.getCenterX() - newX);

                currentMinValue = min + (newX / trackWidth) * (max - min);
                currentMaxValue = min + (thumbMax.getCenterX() / trackWidth) * (max - min);

                lblValue.setText((int) currentMinValue + "-" + (int) currentMaxValue + unit);
            }
        });

        thumbMax.setOnMouseDragged(e -> {
            double newX = e.getX();
            if (newX >= thumbMin.getCenterX() + 15 && newX <= trackWidth) {
                thumbMax.setCenterX(newX);
                activeTrack.setWidth(newX - thumbMin.getCenterX());

                currentMinValue = min + (thumbMin.getCenterX() / trackWidth) * (max - min);
                currentMaxValue = min + (newX / trackWidth) * (max - min);

                lblValue.setText((int) currentMinValue + "-" + (int) currentMaxValue + unit);
            }
        });

        sliderPane.getChildren().addAll(bgTrack, activeTrack, thumbMin, thumbMax);
        this.getChildren().addAll(topRow, infoRow, sliderPane);

        dragHandle.setOnMousePressed(event -> this.setStyle(activeStyle));

        dragHandle.setOnMouseDragged(event -> {
            double sceneY = event.getSceneY();
            double localYInBox = filtersBox.sceneToLocal(0, sceneY).getY();
            int currentIdx = filtersBox.getChildren().indexOf(this);

            if (currentIdx > 0) {
                Node nodeAbove = filtersBox.getChildren().get(currentIdx - 1);
                double thresholdAbove = nodeAbove.getBoundsInParent().getMinY()
                        + (nodeAbove.getBoundsInParent().getHeight() * 0.4);
                if (localYInBox < thresholdAbove) {
                    List<Node> currentNodes = new ArrayList<>(filtersBox.getChildren());
                    currentNodes.remove(this);
                    currentNodes.add(currentIdx - 1, this);
                    filtersBox.getChildren().setAll(currentNodes);
                    filtersBox.requestLayout();
                    return;
                }
            }

            if (currentIdx < filtersBox.getChildren().size() - 1) {
                Node nodeBelow = filtersBox.getChildren().get(currentIdx + 1);
                double thresholdBelow = nodeBelow.getBoundsInParent().getMinY()
                        + (nodeBelow.getBoundsInParent().getHeight() * 0.6);
                if (localYInBox > thresholdBelow) {
                    List<Node> currentNodes = new ArrayList<>(filtersBox.getChildren());
                    currentNodes.remove(this);
                    currentNodes.add(currentIdx + 1, this);
                    filtersBox.getChildren().setAll(currentNodes);
                    filtersBox.requestLayout();
                }
            }
        });

        dragHandle.setOnMouseReleased(event -> this.setStyle(baseStyle));

    }

    /**
     * Renvoie la borne minimale sélectionnée.
     *
     * @return la borne minimale actuellement sélectionnée
     */
    public double getCurrentMinValue() {
        return currentMinValue;
    }

    /**
     * Renvoie la borne maximale sélectionnée.
     *
     * @return la borne maximale actuellement sélectionnée
     */
    public double getCurrentMaxValue() {
        return currentMaxValue;
    }

    /**
     * Renvoie le critère réglé par ce filtre.
     *
     * @return le critère réglé par ce slider
     */
    public TypeCout getTypeCout() {
        return typeCout;
    }

}
