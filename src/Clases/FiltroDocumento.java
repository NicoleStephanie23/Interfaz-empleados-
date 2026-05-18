package Clases;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class FiltroDocumento extends DocumentFilter {
    public enum Tipo { ALFABETICO, NUMERICO, ALFANUMERICO_DIRECCION }

    private final Tipo tipo;
    private final int maximo;

    public FiltroDocumento(Tipo tipo, int maximo) {
        this.tipo = tipo;
        this.maximo = maximo;
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        reemplazar(fb, offset, 0, string, attr);
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        reemplazar(fb, offset, length, text, attrs);
    }

    private void reemplazar(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        if (text == null) return;
        String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
        String nuevo = actual.substring(0, offset) + text + actual.substring(offset + length);
        if (nuevo.length() > maximo) return;
        if (esValido(text)) {
            super.replace(fb, offset, length, text, attrs);
        }
    }

    private boolean esValido(String texto) {
        switch (tipo) {
            case ALFABETICO:
                return texto.matches("[A-Za-zÁÉÍÓÚáéíóúÑñ ]*");
            case NUMERICO:
                return texto.matches("[0-9]*");
            case ALFANUMERICO_DIRECCION:
                return texto.matches("[A-Za-z0-9ÁÉÍÓÚáéíóúÑñ #.,/]*");
            default:
                return false;
        }
    }
}
