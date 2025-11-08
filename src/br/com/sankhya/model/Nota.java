package br.com.sankhya.model;

import java.math.BigDecimal;

/**
 * Modelo da entidade Nota, modelado ao redor da tabela TGFCAB (Cabeçalho de Notas) do sistema EIP SankhyaOm.
 *
 */
public class Nota {
    private BigDecimal nunota;
    private BigDecimal vlrdesctot;
    private BigDecimal percdesc;
    private BigDecimal adVlrdesc;
    private BigDecimal vlrtot;
    private BigDecimal codtipoper;
    private BigDecimal points; // Pontos já convertidos para moeda
    private BigDecimal descontoPts;
    private int itemsQty;

    public BigDecimal getAdVlrdesc() {
        return adVlrdesc;
    }

    public void setAdVlrdesc(BigDecimal adVlrdesc) {
        this.adVlrdesc = adVlrdesc;
    }

    public BigDecimal getNunota() {
        return nunota;
    }

    public void setNunota(BigDecimal nunota) {
        this.nunota = nunota;
    }

    public BigDecimal getVlrdesctot() {
        return vlrdesctot;
    }

    public void setVlrdesctot(BigDecimal vlrdesctot) {
        this.vlrdesctot = vlrdesctot;
    }

    public BigDecimal getPercdesc() {
        return percdesc;
    }

    public void setPercdesc(BigDecimal percdesc) {
        this.percdesc = percdesc;
    }

    public BigDecimal getVlrtot() {
        return vlrtot;
    }

    public void setVlrtot(BigDecimal vlrtot) {
        this.vlrtot = vlrtot;
    }

    public BigDecimal getCodtipoper() {
        return codtipoper;
    }

    public void setCodtipoper(BigDecimal codtipoper) {
        this.codtipoper = codtipoper;
    }

    public BigDecimal getPoints() {
        return points;
    }

    public void setPoints(BigDecimal points) {
        this.points = points;
    }

    public BigDecimal getDescontoPts() {
        return descontoPts;
    }

    public void setDescontoPts(BigDecimal descontoPts) {
        this.descontoPts = descontoPts;
    }

    public int getItemsQty() {
        return itemsQty;
    }

    public void setItemsQty(int itemsQty) {
        this.itemsQty = itemsQty;
    }
}
