package br.com.sankhya.repository;

import br.com.sankhya.extensions.actionbutton.Registro;
import br.com.sankhya.model.Nota;

import java.math.BigDecimal;

public interface NotaRepository {
    Nota getNota();
    BigDecimal getTotalValue();
    int getItemsQty();
    BigDecimal getPoints();
    BigDecimal getCredito();
    BigDecimal getManualDiscount();

    void updateClaimedPoints(BigDecimal points);
    void updateProperties(Nota nota);
}
