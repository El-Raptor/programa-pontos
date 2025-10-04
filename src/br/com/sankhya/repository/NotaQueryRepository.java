package br.com.sankhya.main.repository;

import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.extensions.actionbutton.QueryExecutor;
import br.com.sankhya.extensions.actionbutton.Registro;
import br.com.sankhya.main.exception.QueryException;

import java.math.BigDecimal;

public class NotaQueryRepository {
    private final ContextoAcao ctx;
    private final Registro notaReg;

    public NotaQueryRepository(ContextoAcao ctx, Registro notaReg) {
        this.ctx = ctx;
        this.notaReg = notaReg;
    }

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
        }  finally {
            queryExecutor.close();
        }

    }

    public int getItemsQty()  {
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
