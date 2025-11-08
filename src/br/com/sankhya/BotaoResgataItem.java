package br.com.sankhya;

import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.jape.core.JapeSession;
import br.com.sankhya.jape.core.JapeSession.SessionHandle;
import br.com.sankhya.modelcore.MGEModelException;
import br.com.sankhya.factory.NotaServiceFactory;
import br.com.sankhya.service.NotaService;


/**
 * Este programa é um serviço para o módulo personalizado Programa de Pontos.
 * Ele tem como função realizar o resgate do prêmio para uma nota selecionada e
 * aplicar um desconto de acordo com a quantidade de pontos do cliente da nota.
 *
 * @author Felipe S. Lopes (felipe.lopes@sankhya.com.br)
 * @version 2.0.0
 * @since 2022-07-22
 */
public class BotaoResgataItem implements AcaoRotinaJava {

    @Override
    public void doAction(ContextoAcao ctx) throws Exception {

        SessionHandle hnd = null;

        try {
            hnd = JapeSession.open();
            NotaService notaService = NotaServiceFactory.create(ctx);

            if (notaService.validate()) {
                if (!notaService.isThereItem())
                    throw new MGEModelException("Por favor! Selecione pelo menos um item antes de resgatar o prêmio.");

                notaService.updateTotals();
                notaService.persistNota();

            } else {
                throw new MGEModelException("Tipo de operação inválido ou número insuficiente de pontos.");
            }

        } catch (MGEModelException ex) {
            throw ex;
        } catch (Exception ex) {
            ex.printStackTrace();
            MGEModelException.throwMe(ex);
        } finally {
            JapeSession.close(hnd);
        }
    }
}
