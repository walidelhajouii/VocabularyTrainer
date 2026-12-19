package app.vocab.ui;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** A round progress indicator with the percentage in the middle. */
public class ProgressRing extends Canvas {

    public ProgressRing(double size, double progress, Color color, Color track, Color text,
                        String caption) {
        super(size, size);
        GraphicsContext g = getGraphicsContext2D();
        double stroke = Math.max(6, size / 10);
        double pad = stroke / 2 + 1;
        double inner = size - pad * 2;

        g.setLineCap(StrokeLineCap.ROUND);
        g.setLineWidth(stroke);
        g.setStroke(track);
        g.strokeArc(pad, pad, inner, inner, 0, 360, ArcType.OPEN);
        if (progress > 0) {
            g.setStroke(color);
            g.strokeArc(pad, pad, inner, inner, 90, -360 * Math.min(1, progress), ArcType.OPEN);
        }

        g.setFill(text);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        int percent = (int) Math.round(progress * 100);
        double y = caption == null ? size / 2 : size / 2 - size * 0.07;
        double fontSize = size * (caption == null ? 0.26 : 0.22);
        if (percent >= 100) {
            fontSize *= 0.78;   // three digits need a little more room
        }
        g.setFont(Font.font("System", FontWeight.BOLD, fontSize));
        g.fillText(percent + "%", size / 2, y);
        if (caption != null) {
            g.setFont(Font.font("System", FontWeight.NORMAL, Math.max(11, size * 0.085)));
            g.setFill(text.deriveColor(0, 1, 1, 0.65));
            g.fillText(caption, size / 2, size / 2 + size * 0.14);
        }
    }
}
