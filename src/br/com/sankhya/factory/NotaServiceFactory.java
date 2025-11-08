package br.com.sankhya.factory;

import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.repository.NotaRepository;
import br.com.sankhya.repository.NotaRepositoryImpl;
import br.com.sankhya.service.NotaService;

/**
 * Cria uma instância de uma NotaService.
 *
 */
public class NotaServiceFactory {
    public static NotaService create(ContextoAcao ctx) throws Exception {
        NotaRepository notaRepository = new NotaRepositoryImpl(ctx);
        return new NotaService(notaRepository);
    }
}
