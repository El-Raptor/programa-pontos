package br.com.sankhya.main.factory;

import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.main.repository.NotaRepository;
import br.com.sankhya.main.repository.NotaRepositoryImpl;
import br.com.sankhya.main.service.NotaService;

public class NotaServiceFactory {
    public static NotaService create(ContextoAcao ctx) throws Exception{
        NotaRepository notaRepository = new NotaRepositoryImpl(ctx);
        return new NotaService(notaRepository);
    }
}
