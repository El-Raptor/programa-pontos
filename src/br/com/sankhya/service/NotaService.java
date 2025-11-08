package br.com.sankhya.service;

import br.com.sankhya.model.Nota;
import br.com.sankhya.repository.NotaRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Realize as regras de negócio para a entidade Nota
 */
public class NotaService {
    private final NotaRepository notaRepo;
    private final Nota nota;
    private final BigDecimal VALID_OPERATION_TYPE = new BigDecimal("2");
    private final BigDecimal MIN_POINTS_REQUIRED = new BigDecimal("5");

    /**
     * Constrói um objeto NotaService com injeção de um objeto NotaRepository e obtém os dados necessários
     * para a entidade Nota.
     *
     * @param notaRepo
     */
    public NotaService(NotaRepository notaRepo) {
        this.notaRepo = notaRepo;
        this.nota = notaRepo.getNota();
    }

    /**
     * Valida de acordo com as regras de negócios definidas para o Tipo de Operação e validação de pontos.
     *
     * @return <code>boolean</code>: <code>true</code> se passar nas validações, <code>false</code> se falhar em qualquer
     * uma das validações.
     */
    public boolean validate() {
        return checkTOP(nota.getCodtipoper()) && checkPoints(nota.getPoints());
    }

    /**
     * Verifica se existe itens na nota.
     *
     * @return <code>boolean</code>: <code>true</code> se conter pelo menos um item, <code>false</code> o contrário.
     */
    public boolean isThereItem() {
        return nota.getItemsQty() > 0;
    }

    /**
     * Aplica o desconto após o cálculo do mesmo.
     */
    public void applyDiscount() {
        nota.setDescontoPts(calculateDiscount());
    }

    /**
     * Define os totais da nota
     */
    public void updateTotals() {
        nota.setAdVlrdesc(notaRepo.getManualDiscount());
        nota.setVlrtot(notaRepo.getTotalValue());
        applyDiscount();
        nota.setVlrdesctot(calculateTotalDiscount());
        nota.setPercdesc(nota.getVlrdesctot().divide(nota.getVlrtot(), 4, RoundingMode.HALF_UP).multiply(new BigDecimal(100)));
    }

    /**
     * Calcula o desconto a ser aplicado na nota verificando se o valor dos pontos não é maior que o total da nota.
     * </br>Se o valor dos pontos for maior ou igual que o valor da nota,
     * o desconto aplicado será o total da nota, senão o próprio valor em pontos é aplicado.
     *
     * @return <code>BigDecimal</code>: os pontos a serem aplicados.
     */
    private BigDecimal calculateDiscount() {
        return nota.getPoints().compareTo(nota.getVlrtot()) > 0
                ? nota.getVlrtot()
                : nota.getPoints();
    }

    /**
     * Verifica se o cliente possui a quantidade de pontos mínima necessária.
     *
     * @param points os pontos a serem verificados.
     * @return <code>boolean</code>: <code>true</code> se possui o mínimo necessário de pontos,
     * <code>false</code> se não.
     */
    private boolean checkPoints(BigDecimal points) {
        return points.compareTo(MIN_POINTS_REQUIRED) >= 0;
    }

    /**
     * Verifica se a nota é de um dos tipos de operação válidos.
     *
     * @param codtipoper Código do tipo de operação.
     * @return <code>boolean</code>: <code>true</code> se o tipo de operação for válido, <code>false</code> o contrário.
     */
    private boolean checkTOP(BigDecimal codtipoper) {
        return codtipoper.equals(VALID_OPERATION_TYPE);
    }

    /**
     * Usa a instância do NotaRepository para atualizar e persistir no banco de dados as propriedades alteredas
     * e os pontos resgatados.
     */
    public void persistNota() {
        notaRepo.updateClaimedPoints(nota.getPoints());
        notaRepo.updateProperties(nota);
    }

    /**
     * Calcula o desconto total a ser aplicado, somando à outros descontos da nota e subtraindo de um
     * possível crédito que um cliente possa ter.
     *
     * @return <code>BigDecimal</code>: o valor calculado do desconto total.
     */
    public BigDecimal calculateTotalDiscount() {

        if (nota.getVlrtot().equals(nota.getDescontoPts())) {
            if (notaRepo.getCredito().equals(BigDecimal.ZERO))
                return nota.getVlrtot();
            return nota.getVlrtot().subtract(notaRepo.getCredito());
        }
        return nota.getDescontoPts().add(nota.getAdVlrdesc());
    }
}


