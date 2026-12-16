package br.edu.ifpb.donodopedaco.ui.components;

import br.edu.ifpb.donodopedaco.ui.apresentacao.FichaDeJogador;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.RectangularShape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;

/** Desenha um peão: círculo para quem está livre, quadrado com "P" para o preso, anel grosso na vez. */
class PintorDeFichas {

    void pintar(Graphics2D g, FichaDeJogador ficha, Rectangle area) {
        RectangularShape forma = ficha.preso() ? new Rectangle2D.Double() : new Ellipse2D.Double();
        forma.setFrame(area);
        g.setColor(ficha.cor());
        g.fill(forma);
        g.setColor(ficha.daVez() ? Color.BLACK : ficha.cor().darker());
        g.setStroke(new BasicStroke(ficha.daVez() ? 3f : 1f));
        g.draw(forma);
        g.setStroke(new BasicStroke(1f));

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, Math.max(6, area.height - 6)));
        centralizar(g, ficha.inicial(), area);
        if (ficha.preso()) {
            marcarPreso(g, area);
        }
    }

    private void marcarPreso(Graphics2D g, Rectangle area) {
        int lado = Math.max(5, area.height / 2);
        Rectangle selo = new Rectangle(area.x + area.width - lado + 2, area.y - 3, lado, lado);
        g.setColor(Color.BLACK);
        g.fill(selo);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, lado));
        centralizar(g, "P", selo);
    }

    private void centralizar(Graphics2D g, String texto, Rectangle area) {
        FontMetrics medidas = g.getFontMetrics();
        g.drawString(texto, area.x + (area.width - medidas.stringWidth(texto)) / 2,
                area.y + (area.height - medidas.getHeight()) / 2 + medidas.getAscent());
    }
}
