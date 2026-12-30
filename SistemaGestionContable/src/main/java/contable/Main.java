package contable;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;
import javax.swing.*;

public class Main extends JFrame implements ActionListener {
    private final JTextField[] first = new JTextField[5];
    private final JTextField[] second = new JTextField[5];
    private final JLabel[] results = new JLabel[5];

    public Main() {
        super("Sistema de Gestion Contable v1.0");
        setDefaultCloseOperation(3);
        JTabbedPane t = new JTabbedPane();
        t.addTab("Facturación", panel(0, "Subtotal ($)", "Descuento ($)", "500", "50", "Total = base imponible + IVA (15% de la base). Base = subtotal - descuento."));
        t.addTab("Descuentos", panel(1, "Precio ($)", "Descuento (%)", "100", "10", "Precio final = precio original menos el descuento porcentual."));
        t.addTab("Nómina", panel(2, "Sueldo ($)", "Aporte personal ($)", "600", "60", "Sueldo neto = sueldo menos aporte personal."));
        t.addTab("Inventario", panel(3, "Stock inicial", "Unidades vendidas", "100", "20", "Stock final = stock inicial menos unidades vendidas."));
        t.addTab("Utilidades", panel(4, "Ingresos ($)", "Gastos ($)", "1000", "400", "Utilidad = ingresos menos gastos."));
        add(t);
        setSize(690, 350);
        setLocationRelativeTo(null);
    }

    private JPanel panel(int i, String a, String b, String x, String y, String r) {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JPanel g = new JPanel(new GridLayout(2, 2, 8, 8));
        JTextField f = new JTextField(x), s = new JTextField(y);
        g.add(new JLabel(a)); g.add(f); g.add(new JLabel(b)); g.add(s);
        p.add(g, "North");
        JPanel c = new JPanel(new GridLayout(2, 1, 8, 8));
        c.add(new JLabel("<html>Regla: " + r + "</html>"));
        JLabel res = new JLabel("Resultado: —");
        res.setFont(new Font("SansSerif", 1, 22));
        c.add(res);
        p.add(c, "Center");
        JPanel bs = new JPanel();
        JButton calc = new JButton("Calcular"), l = new JButton("Limpiar");
        bs.add(calc); bs.add(l);
        p.add(bs, "South");
        first[i] = f; second[i] = s; results[i] = res;
        calc.setActionCommand("C" + i); l.setActionCommand("L" + i);
        calc.addActionListener(this); l.addActionListener(this);
        return p;
    }

    public void actionPerformed(ActionEvent e) {
        String c = e.getActionCommand();
        int i = Integer.parseInt(c.substring(1));
        if (c.startsWith("L")) {
            first[i].setText(""); second[i].setText(""); results[i].setText("Resultado: —");
            return;
        }
        try {
            double a = Double.parseDouble(first[i].getText().trim());
            double b = Double.parseDouble(second[i].getText().trim());
            validar(i, a, b);
            double r = calcular(i, a, b);
            String f = "$%.2f";
            if (i == 3) f = "%.0f unidades";
            results[i].setText("Resultado: " + String.format(Locale.US, f, r));
        } catch (IllegalArgumentException ex) {
            results[i].setText("Resultado: —");
            JOptionPane.showMessageDialog(this, "Ingrese valores numéricos válidos.");
        }
    }

    private void validar(int i, double a, double b) {
        if (!Double.isFinite(a) || !Double.isFinite(b) || a < 0 || b < 0
            || (i == 1 && b > 100) || (i == 0 && b > a) || (i == 2 && b > a) || (i == 3 && b > a)
            || (i == 3 && a != Math.rint(a)) || (i == 3 && b != Math.rint(b))) throw new IllegalArgumentException();
    }

    private double calcular(int i, double a, double b) {
        if (i == 0) return Facturacion.calcular(a, b);
        if (i == 1) return Descuentos.calcular(a, b);
        if (i == 2) return Nomina.calcular(a, b);
        if (i == 3) return Inventario.calcular(a, b);
        return Utilidades.calcular(a, b);
    }

    public static void main(String[] args) { new Main().setVisible(true); }
}
