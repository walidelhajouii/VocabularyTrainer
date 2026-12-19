package app.vocab.ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;

/**
 * Simple icons drawn with shapes, so they look the same on every computer
 * (symbol fonts differ between Windows, macOS and Linux).
 */
public final class Icons {

    private Icons() {
    }

    /** Two stacked cards. */
    public static Node cards(Color color) {
        Rectangle back = new Rectangle(8, 2, 20, 26);
        back.setArcWidth(8);
        back.setArcHeight(8);
        back.setFill(Color.TRANSPARENT);
        back.setStroke(color);
        back.setStrokeWidth(2.5);
        back.setOpacity(0.5);
        Rectangle front = new Rectangle(2, 8, 20, 26);
        front.setArcWidth(8);
        front.setArcHeight(8);
        front.setFill(color.deriveColor(0, 1, 1, 0.15));
        front.setStroke(color);
        front.setStrokeWidth(2.5);
        return new Group(back, front);
    }

    /** A keyboard. */
    public static Node keyboard(Color color) {
        Rectangle body = new Rectangle(1, 7, 32, 22);
        body.setArcWidth(8);
        body.setArcHeight(8);
        body.setFill(color.deriveColor(0, 1, 1, 0.15));
        body.setStroke(color);
        body.setStrokeWidth(2.5);
        Group group = new Group(body);
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 4; col++) {
                Rectangle key = new Rectangle(6 + col * 6.5, 12 + row * 6, 3.5, 3);
                key.setFill(color);
                group.getChildren().add(key);
            }
        }
        Line space = new Line(10, 24.5, 24, 24.5);
        space.setStroke(color);
        space.setStrokeWidth(2.5);
        space.setStrokeLineCap(StrokeLineCap.ROUND);
        group.getChildren().add(space);
        return group;
    }

    /** A list with radio circles: multiple choice. */
    public static Node choices(Color color) {
        Group group = new Group();
        for (int i = 0; i < 3; i++) {
            double y = 6 + i * 11;
            Circle dot = new Circle(5, y, 3.5);
            dot.setFill(i == 1 ? color : Color.TRANSPARENT);
            dot.setStroke(color);
            dot.setStrokeWidth(2);
            Line line = new Line(13, y, i == 1 ? 32 : 28, y);
            line.setStroke(color);
            line.setStrokeWidth(2.5);
            line.setStrokeLineCap(StrokeLineCap.ROUND);
            group.getChildren().addAll(dot, line);
        }
        return group;
    }
}
