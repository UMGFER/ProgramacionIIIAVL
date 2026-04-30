package vista;

import javax.swing.*;
import java.awt.*;
import modelo.Nodo;

public class PanelArbol extends JPanel{

    Nodo raiz;

    public void setRaiz(Nodo raiz){
        this.raiz = raiz;
        repaint();
    }

    protected void paintComponent(Graphics g){

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint fondo = new GradientPaint(
            0, 0, new Color(240, 240, 240),
            0, getHeight(), new Color(210, 220, 240)
        );

        g2.setPaint(fondo);
        g2.fillRect(0, 0, getWidth(), getHeight());

        dibujar(g, raiz, getWidth() / 2, 40, getWidth() / 4);
    }

    private void dibujar(Graphics g, Nodo nodo, int x, int y, int separacion){

        if(nodo == null)
            return;

        if(nodo.recorrido)
            g.setColor(Color.ORANGE);
        else if(nodo.resaltado)
            g.setColor(Color.RED);
        else if(nodo.animado)
            g.setColor(new Color(0, 160, 0));
        else
            g.setColor(new Color(30, 100, 200));

        g.fillOval(x - 22, y - 22, 44, 44);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 11));

        // Mostrar solo el ID dentro del nodo
        String idStr = String.valueOf(nodo.cancion.id);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(idStr, x - fm.stringWidth(idStr) / 2, y + 5);

        // Mostrar nombre debajo del nodo
        g.setColor(new Color(20, 20, 120));
        g.setFont(new Font("Arial", Font.PLAIN, 9));
        String nombre = nodo.cancion.nombre.length() > 12
                ? nodo.cancion.nombre.substring(0, 12) + "..."
                : nodo.cancion.nombre;
        FontMetrics fm2 = g.getFontMetrics();
        g.drawString(nombre, x - fm2.stringWidth(nombre) / 2, y + 35);

        g.setColor(Color.BLACK);

        if(nodo.izquierdo != null){
            g.drawLine(x, y, x - separacion, y + 70);
            dibujar(g, nodo.izquierdo, x - separacion, y + 70, separacion / 2);
        }

        if(nodo.derecho != null){
            g.drawLine(x, y, x + separacion, y + 70);
            dibujar(g, nodo.derecho, x + separacion, y + 70, separacion / 2);
        }
    }
}
