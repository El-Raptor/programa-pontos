package br.com.sankhya.main.repository;

import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.extensions.actionbutton.Registro;
import br.com.sankhya.main.exception.NotaNotFoundException;
import br.com.sankhya.main.model.Nota;

import java.math.BigDecimal;
import java.util.Arrays;

public class NotaRepositoryImpl implements NotaRepository {

    private final Registro notaReg;
    private final NotaQueryRepository queryRepository;
    private final PointsQueryRepository pointsRepository;
    private final NotaPersistenceRepository persistenceRepository;

    public NotaRepositoryImpl(ContextoAcao ctx) {
        this.notaReg = Arrays.stream(ctx.getLinhas())
                .findFirst()
                .orElseThrow(() -> new NotaNotFoundException("Nenhuma nota encontrada para este contexto."));

        this.queryRepository = new NotaQueryRepository(ctx, notaReg);
        this.pointsRepository = new PointsQueryRepository(ctx, notaReg);
        this.persistenceRepository = new NotaPersistenceRepository(ctx, notaReg);
    }

    @Override
    public Nota getNota() {
        Nota nota = new Nota();
        nota.setNunota((BigDecimal) notaReg.getCampo("NUNOTA"));
        nota.setCodtipoper((BigDecimal) notaReg.getCampo("CODTIPOPER"));
        nota.setPoints(getPoints());
        nota.setItemsQty(getItemsQty());

        return nota;
    }

    /**
     * @return
     */
    @Override
    public BigDecimal getTotalValue() {
        return queryRepository.getTotalValue();
    }

    /**
     * @return
     */
    @Override
    public int getItemsQty() {
        return queryRepository.getItemsQty();
    }

    /**
     * @return
     */
    @Override
    public BigDecimal getPoints() {
        return pointsRepository.getPoints();
    }

    /**
     * @return
     */
    @Override
    public BigDecimal getCredito() {
        return pointsRepository.getCredito();
    }

    @Override
    public BigDecimal getManualDiscount() {
        return (BigDecimal) (notaReg.getCampo("AD_VLRDESC") != null
                ? notaReg.getCampo("AD_VLRDESC")
                : BigDecimal.ZERO);
    }

    @Override
    public Registro getRegistro() {
        return notaReg;
    }

    /**
     * @param nota
     */
    @Override
    public void updatePoints(Nota nota) {
        persistenceRepository.updatePoints(nota.getPoints());
    }

    /**
     * @param nota
     */
    @Override
    public void updateProperties(Nota nota) {
        persistenceRepository.updateProperties(nota);
    }
}
