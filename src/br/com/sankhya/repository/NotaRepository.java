package br.com.sankhya.main.repository;

import br.com.sankhya.extensions.actionbutton.Registro;
import br.com.sankhya.main.model.Nota;

import java.math.BigDecimal;

public interface NotaRepository {
    Nota getNota();
    BigDecimal getTotalValue();
    int getItemsQty();
    BigDecimal getPoints();
    BigDecimal getCredito();
    BigDecimal getManualDiscount();
    Registro getRegistro();

    void updatePoints(Nota nota);
    void updateProperties(Nota nota);
}
