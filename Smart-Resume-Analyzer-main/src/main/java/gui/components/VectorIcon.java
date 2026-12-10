package gui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Crisp Java2D vector icons matching the SmartHire reference design.
 */
public class VectorIcon implements Icon {

    public enum Type {
        LOGO,
        DASHBOARD,
        USERS,
        JOBS,
        UPLOAD,
        ANALYSIS,
        RECOMMENDATIONS,
        RANKING,
        REPORTS,
        SETTINGS,
        BELL,
        SEARCH,
        CHECK_CIRCLE,
        PLUS,
        USER_BADGE
    }

    private final Type type;
    private final int size;
    private final Color color;

    public VectorIcon(Type type, int size, Color color) {
        this.type = type;
        this.size = size;
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);

        float s = size / 20.0f;
        g2.scale(s, s);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (type) {
            case LOGO -> paintLogo(g2);
            case DASHBOARD -> paintDashboard(g2);
            case USERS -> paintUsers(g2);
            case JOBS -> paintJobs(g2);
            case UPLOAD -> paintUpload(g2);
            case ANALYSIS -> paintAnalysis(g2);
            case RECOMMENDATIONS -> paintLightbulb(g2);
            case RANKING -> paintTrophy(g2);
            case REPORTS -> paintReports(g2);
            case SETTINGS -> paintSettings(g2);
            case BELL -> paintBell(g2);
            case SEARCH -> paintSearch(g2);
            case CHECK_CIRCLE -> paintCheckCircle(g2);
            case PLUS -> paintPlus(g2);
            case USER_BADGE -> paintUserBadge(g2);
        }

        g2.dispose();
    }

    private void paintLogo(Graphics2D g2) {
        g2.setColor(Theme.PRIMARY);
        g2.fill(new RoundRectangle2D.Float(0, 0, 20, 20, 6, 6));
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new RoundRectangle2D.Float(4.5f, 7f, 11f, 8f, 2f, 2f));
        g2.draw(new Arc2D.Float(7.5f, 4.5f, 5f, 5f, 0, 180, Arc2D.OPEN));
        g2.draw(new Line2D.Float(4.5f, 10.5f, 15.5f, 10.5f));
    }

    private void paintDashboard(Graphics2D g2) {
        g2.draw(new RoundRectangle2D.Float(3, 3, 5.5f, 5.5f, 1.5f, 1.5f));
        g2.draw(new RoundRectangle2D.Float(11.5f, 3, 5.5f, 5.5f, 1.5f, 1.5f));
        g2.draw(new RoundRectangle2D.Float(3, 11.5f, 5.5f, 5.5f, 1.5f, 1.5f));
        g2.draw(new RoundRectangle2D.Float(11.5f, 11.5f, 5.5f, 5.5f, 1.5f, 1.5f));
    }

    private void paintUsers(Graphics2D g2) {
        g2.draw(new Ellipse2D.Float(5, 4, 4.5f, 4.5f));
        g2.draw(new Arc2D.Float(2.5f, 11, 9.5f, 8, 0, 180, Arc2D.OPEN));
        g2.draw(new Arc2D.Float(11.5f, 4.5f, 4, 4, -70, 180, Arc2D.OPEN));
        g2.draw(new Arc2D.Float(12, 11.5f, 5.5f, 7, 15, 100, Arc2D.OPEN));
    }

    private void paintJobs(Graphics2D g2) {
        g2.draw(new RoundRectangle2D.Float(3, 6.5f, 14, 10, 2.2f, 2.2f));
        g2.draw(new Arc2D.Float(7, 3.5f, 6, 6, 0, 180, Arc2D.OPEN));
        g2.draw(new Line2D.Float(3f, 10.5f, 17f, 10.5f));
    }

    private void paintUpload(Graphics2D g2) {
        g2.draw(new Line2D.Float(10f, 13f, 10f, 4f));
        g2.draw(new Line2D.Float(6.5f, 7.5f, 10f, 4f));
        g2.draw(new Line2D.Float(13.5f, 7.5f, 10f, 4f));
        Path2D tray = new Path2D.Float();
        tray.moveTo(4, 12.5f);
        tray.lineTo(4, 16);
        tray.lineTo(16, 16);
        tray.lineTo(16, 12.5f);
        g2.draw(tray);
    }

    private void paintAnalysis(Graphics2D g2) {
        g2.draw(new RoundRectangle2D.Float(3.5f, 10, 3, 6.5f, 1, 1));
        g2.draw(new RoundRectangle2D.Float(8.5f, 4.5f, 3, 12, 1, 1));
        g2.draw(new RoundRectangle2D.Float(13.5f, 7.5f, 3, 9, 1, 1));
    }

    private void paintLightbulb(Graphics2D g2) {
        g2.draw(new Arc2D.Float(5.5f, 4, 9, 9, -45, 270, Arc2D.OPEN));
        g2.draw(new Line2D.Float(8f, 13f, 8f, 15.5f));
        g2.draw(new Line2D.Float(12f, 13f, 12f, 15.5f));
        g2.draw(new Line2D.Float(8f, 16.5f, 12f, 16.5f));
        g2.draw(new Line2D.Float(10f, 1.5f, 10f, 2.5f));
        g2.draw(new Line2D.Float(3f, 8.5f, 4f, 8.5f));
        g2.draw(new Line2D.Float(16f, 8.5f, 17f, 8.5f));
    }

    private void paintTrophy(Graphics2D g2) {
        g2.draw(new Arc2D.Float(6, 3.5f, 8, 9, 180, 180, Arc2D.OPEN));
        g2.draw(new Line2D.Float(6f, 3.5f, 14f, 3.5f));
        g2.draw(new Line2D.Float(6f, 3.5f, 6f, 8f));
        g2.draw(new Line2D.Float(14f, 3.5f, 14f, 8f));
        g2.draw(new Arc2D.Float(3.5f, 4.5f, 2.5f, 4, 90, 180, Arc2D.OPEN));
        g2.draw(new Arc2D.Float(14, 4.5f, 2.5f, 4, -90, 180, Arc2D.OPEN));
        g2.draw(new Line2D.Float(10f, 12.5f, 10f, 16f));
        g2.draw(new Line2D.Float(7f, 16.5f, 13f, 16.5f));
    }

    private void paintReports(Graphics2D g2) {
        g2.draw(new RoundRectangle2D.Float(4.5f, 3, 11, 14, 2, 2));
        g2.draw(new Line2D.Float(7.5f, 7f, 12.5f, 7f));
        g2.draw(new Line2D.Float(7.5f, 10f, 12.5f, 10f));
        g2.draw(new Line2D.Float(7.5f, 13f, 10.5f, 13f));
    }

    private void paintSettings(Graphics2D g2) {
        g2.draw(new Ellipse2D.Float(7, 7, 6, 6));
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4.0;
            float x1 = (float) (10 + Math.cos(angle) * 5.2);
            float y1 = (float) (10 + Math.sin(angle) * 5.2);
            float x2 = (float) (10 + Math.cos(angle) * 7.2);
            float y2 = (float) (10 + Math.sin(angle) * 7.2);
            g2.draw(new Line2D.Float(x1, y1, x2, y2));
        }
    }

    private void paintBell(Graphics2D g2) {
        g2.draw(new Arc2D.Float(5, 4, 10, 10, 0, 180, Arc2D.OPEN));
        g2.drawLine(5, 9, 4, 14);
        g2.drawLine(15, 9, 16, 14);
        g2.drawLine(4, 14, 16, 14);
        g2.draw(new Arc2D.Float(8.2f, 14.5f, 3.6f, 2.5f, 180, 180, Arc2D.OPEN));
    }

    private void paintSearch(Graphics2D g2) {
        g2.draw(new Ellipse2D.Float(3.5f, 3.5f, 10.5f, 10.5f));
        g2.draw(new Line2D.Float(12.5f, 12.5f, 16.5f, 16.5f));
    }

    private void paintCheckCircle(Graphics2D g2) {
        g2.draw(new Ellipse2D.Float(3, 3, 14, 14));
        Path2D check = new Path2D.Float();
        check.moveTo(6.8f, 10.2f);
        check.lineTo(9.1f, 12.5f);
        check.lineTo(13.5f, 7.6f);
        g2.draw(check);
    }

    private void paintPlus(Graphics2D g2) {
        g2.draw(new Line2D.Float(10f, 4.5f, 10f, 15.5f));
        g2.draw(new Line2D.Float(4.5f, 10f, 15.5f, 10f));
    }

    private void paintUserBadge(Graphics2D g2) {
        g2.draw(new Ellipse2D.Float(6.5f, 4, 7, 7));
        g2.draw(new Arc2D.Float(4, 12, 12, 7, 0, 180, Arc2D.OPEN));
    }
}
