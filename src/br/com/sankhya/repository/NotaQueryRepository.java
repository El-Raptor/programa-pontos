package br.com.sankhya.repository;

import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.extensions.actionbutton.QueryExecutor;
import br.com.sankhya.extensions.actionbutton.Registro;
import br.com.sankhya.exception.QueryException;

import java.math.BigDecimal;

/**
 * Lida com as consultas ao banco de dados para os dados da Nota.
 */
public class NotaQueryRepository {
    private final ContextoAcao ctx;
    private final Registro notaReg;

    /**
     * Constrói o objeto NotaQueryRepository injetando as dependências ContextoAcao e Registro.
     *
     * @param ctx     Contexto da execução do botão de ação responsável por fornecer informações sobre o ambiente no qual
     *                o botão foi clicado.
     * @param notaReg Representa uma linha na tabela de Cabeçalho de Notas.
     */
    public NotaQueryRepository(ContextoAcao ctx, Registro notaReg) {
        this.ctx = ctx;
        this.notaReg = notaReg;
    }

    /**
     * Obtém o valor total dos itens da nota via consulta ao banco de dados.
     *
     * @return <code>BigDecimal</code>: O valor total dos itens da nota.
     */
    public BigDecimal getTotalValue() {
        BigDecimal nunota = (BigDecimal) this.notaReg.getCampo("NUNOTA");
        QueryExecutor queryExecutor = ctx.getQuery();

        queryExecutor.setParam("NUNOTA", nunota);
        String query = "SELECT SUM(COALESCE(VLRTOT, 0)) " +
                "FROM TGFITE " +
                "WHERE NUNOTA = {NUNOTA}";


        try {
            queryExecutor.nativeSelect(query);
            if (queryExecutor.next())
                return queryExecutor.getBigDecimal(1);

            return BigDecimal.ZERO;
        } catch (Exception e) {
            throw new QueryException("Erro ao obter valor total da nota.");
        } finally {
            queryExecutor.close();
        }

    }

    /**
     * Obtém a quantidade de intens na nota via consulta.
     *
     * @return <code>int</code>: Quantidade de itens na nota.
     */
    public int getItemsQty() {
        BigDecimal nunota = (BigDecimal) notaReg.getCampo("NUNOTA");
        QueryExecutor queryExecutor = ctx.getQuery();

        queryExecutor.setParam("NUNOTA", nunota);
        String query = "SELECT COUNT(ITE.SEQUENCIA) " +
                "FROM TGFITE ITE " +
                "WHERE NUNOTA = {NUNOTA}";

        try {
            queryExecutor.nativeSelect(query);
            if (queryExecutor.next())
                return queryExecutor.getInt(1);
            return 0;
        } catch (Exception e) {
            throw new QueryException("Erro ao obter quantidade de itens na nota.");
        } finally {
            queryExecutor.close();
        }
    }
}
