package br.com.sankhya.repository;

import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.extensions.actionbutton.QueryExecutor;
import br.com.sankhya.extensions.actionbutton.Registro;
import br.com.sankhya.exception.QueryException;

import java.math.BigDecimal;

/**
 * Realiza as consultas personalizadas ao banco de dados.
 */
public class PointsQueryRepository {
    private final ContextoAcao ctx;
    private final Registro notaReg;

    public PointsQueryRepository(ContextoAcao ctx, Registro notaReg) {
        this.ctx = ctx;
        this.notaReg = notaReg;
    }

    /**
     * Obtém os pontos e os converte para reais.
     *
     * @return <code>BigDecimal</code>: Converted points.
     */
    public BigDecimal getConvertedPoints() {
        // Taxa de conversão definido nos parâmetros do sistema.
        BigDecimal convertionRate = (BigDecimal) ctx.getParametroSistema("PTSTAXACONV");
        BigDecimal codparc = (BigDecimal) notaReg.getCampo("CODPARC");

        QueryExecutor queryExecutor = ctx.getQuery();

        queryExecutor.setParam("CODPARC", codparc);
        String query = "SELECT SUM(PONTOS) " +
                       "FROM AD_TGFPTS " +
                       "WHERE CODPARC = {CODPARC}";

        try {
            queryExecutor.nativeSelect(query);
            if (queryExecutor.next()) {
                int points = queryExecutor.getInt(1);
                return new BigDecimal(points).multiply(convertionRate);
            }
            return BigDecimal.ZERO;
        } catch (Exception e) {
            throw new QueryException("Erro ao obter pontos.");
        } finally {
            queryExecutor.close();
        }
    }

    /**
     * Obtém o valor do crédito aberto do cliente.
     * @return
     */
    public BigDecimal getCredito() {
        BigDecimal codparc = (BigDecimal) notaReg.getCampo("CODPARC");
        QueryExecutor queryExecutor = ctx.getQuery();

        queryExecutor.setParam("CODPARC", codparc);
        String query = "SELECT COALESCE(SUM(VLRDESDOB),0) " +
                       "FROM TGFFIN " +
                       "WHERE CODPARC = {CODPARC} " +
                       "AND RECDESP = -1 " +
                       "AND DHBAIXA IS NULL";

        try {
            queryExecutor.nativeSelect(query);
            if (queryExecutor.next())
                return queryExecutor.getBigDecimal(1);
            return BigDecimal.ZERO;
        } catch (Exception e) {
            throw new QueryException("Erro ao crédito do cliente.");
        } finally {
            queryExecutor.close();
        }
    }
}
