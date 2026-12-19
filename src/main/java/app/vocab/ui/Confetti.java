package app.vocab.ui;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** A see-through layer that rains confetti over the window for a moment. */
public class Confetti extends Pane {

    private static final class Piece {
        double x, y, vx, vy, size, spin, angle;
        Color color;
        boolean round;
    }

    private final Canvas canvas = new Canvas();
    private final List<Piece> pieces = new ArrayList<>();
    private final Random random = new Random();
    private AnimationTimer timer;

    public Confetti() {
        setMouseTransparent(true);   // clicks go through to the app
        setPickOnBounds(false);
        getChildren().add(canvas);
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());
    }

    public void burst(List<Color> colors) {
        double w = Math.max(getWidth(), 600);
        for (int i = 0; i < 160; i++) {
            Piece p = new Piece();
            p.x = random.nextDouble() * w;
            p.y = -20 - random.nextDouble() * 300;
            p.vx = (random.nextDouble() - 0.5) * 3;
            p.vy = 2 + random.nextDouble() * 4;
            p.size = 6 + random.nextDouble() * 7;
            p.spin = (random.nextDouble() - 0.5) * 12;
            p.angle = random.nextDouble() * 360;
            p.color = colors.get(random.nextInt(colors.size()));
            p.round = random.nextDouble() < 0.3;
            pieces.add(p);
        }
        if (timer == null) {
            timer = new AnimationTimer() {
                @Override
                public void handle(long now) {
                    step();
                }
            };
        }
        timer.start();
    }

    /** Remove all confetti right away (e.g. when leaving the results screen). */
    public void clear() {
        pieces.clear();
        if (timer != null) {
            timer.stop();
        }
        canvas.getGraphicsContext2D().clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }

    private void step() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        double bottom = getHeight() + 20;
        pieces.removeIf(p -> p.y > bottom);
        for (Piece p : pieces) {
            p.x += p.vx + Math.sin(p.y / 30) * 0.8;
            p.y += p.vy;
            p.vy = Math.min(p.vy + 0.05, 7);
            p.angle += p.spin;
            g.save();
            g.translate(p.x, p.y);
            g.rotate(p.angle);
            g.setFill(p.color);
            if (p.round) {
                g.fillOval(-p.size / 2, -p.size / 2, p.size, p.size);
            } else {
                g.fillRect(-p.size / 2, -p.size / 4, p.size, p.size / 2);
            }
            g.restore();
        }
        if (pieces.isEmpty()) {
            timer.stop();
        }
    }
}
