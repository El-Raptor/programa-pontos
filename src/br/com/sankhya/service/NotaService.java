package br.com.sankhya.main.service;

import br.com.sankhya.main.model.Nota;
import br.com.sankhya.main.repository.NotaRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NotaService {
    private final NotaRepository notaRepo;
    private final Nota nota;
    private final BigDecimal VALID_OPERATION_TYPE = new BigDecimal("2");
    private final BigDecimal MIN_POINTS_REQUIRED = new BigDecimal("5");

    public NotaService(NotaRepository notaRepo) {
        this.notaRepo = notaRepo;
        this.nota = notaRepo.getNota();
    }

    public boolean validate() {
        return checkTOP(nota.getCodtipoper()) && checkPoints(nota.getPoints());
    }

    public boolean isThereItem() {
        return nota.getItemsQty() > 0;
    }

    public void applyDiscount() {
        nota.setDescontoPts(calculateDiscount());
    }

    public void updateTotals() {
        nota.setAdVlrdesc(notaRepo.getManualDiscount());
        nota.setVlrtot(notaRepo.getTotalValue());
        applyDiscount();
        nota.setVlrdesctot(calculateTotalDiscount());
        nota.setPercdesc(nota.getVlrdesctot().divide(nota.getVlrtot(), 4, RoundingMode.HALF_UP).multiply(new BigDecimal(100)));
    }

    private BigDecimal calculateDiscount() {
        return nota.getPoints().compareTo(nota.getVlrtot()) > 0
                ? nota.getVlrtot()
                : nota.getPoints();
    }

    private boolean checkPoints(BigDecimal points) {
        return points.compareTo(MIN_POINTS_REQUIRED) >= 0;
    }

    private boolean checkTOP(BigDecimal codtipoper) {
        return codtipoper.equals(VALID_OPERATION_TYPE);
    }

    public void persistNota() {
        notaRepo.updatePoints(nota);
        notaRepo.updateProperties(nota);
    }

    public BigDecimal calculateTotalDiscount() {

        if (nota.getVlrtot().equals(nota.getDescontoPts())) {
            if (notaRepo.getCredito().equals(BigDecimal.ZERO))
                return nota.getVlrtot();
            return nota.getVlrtot().subtract(notaRepo.getCredito());
        }
        return nota.getDescontoPts().add(nota.getAdVlrdesc());
    }
}


