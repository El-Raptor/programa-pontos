package br.com.sankhya.repository;

import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.extensions.actionbutton.Registro;
import br.com.sankhya.jape.EntityFacade;
import br.com.sankhya.jape.bmp.PersistentLocalEntity;
import br.com.sankhya.jape.util.JapeSessionContext;
import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.jape.vo.PrePersistEntityState;
import br.com.sankhya.modelcore.auth.AuthenticationInfo;
import br.com.sankhya.modelcore.comercial.centrais.CACHelper;
import br.com.sankhya.modelcore.util.DynamicEntityNames;
import br.com.sankhya.modelcore.util.EntityFacadeFactory;
import br.com.sankhya.modelcore.util.ListenerParameters;
import br.com.sankhya.exception.NotaNotFoundException;
import br.com.sankhya.exception.RepositoryException;
import br.com.sankhya.model.Nota;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Camada de persistência no banco de dados para a entidade Nota.
 */
public class NotaPersistenceRepository {
    private final ContextoAcao ctx;
    private final Registro notaReg;

    /**
     * Constrói um novo objeto NotaPersistenceRepository com o contexto e registro da nota especificados.
     *
     * @param ctx     Contexto da execução do botão de ação responsável por fornecer informações sobre o ambiente no qual
     *                o botão foi clicado.
     * @param notaReg Representa uma linha na tabela de Cabeçalho de Notas.
     */
    public NotaPersistenceRepository(ContextoAcao ctx, Registro notaReg) {
        this.ctx = ctx;
        this.notaReg = notaReg;
    }

    /**
     * Calcula e atualiza a quantidade de pontos resgatados. O cálculo é realizado pela divisão dos pontos pela
     * taxa de conversão.
     *
     * @param pontosEmReais Pontos convertidos em reais para a aplicação do desconto.
     */
    public void updateClaimedPoints(BigDecimal pontosEmReais) {
        try {
            if (pontosEmReais == null)
                throw new Exception("Valor de desconto total está nulo.");

            BigDecimal taxaConversaoPts = (BigDecimal) ctx.getParametroSistema("PTSTAXACONV");

            if (taxaConversaoPts == null || taxaConversaoPts.compareTo(BigDecimal.ZERO) == 0)
                throw new Exception("Parâmetro PTSTAXACONV não configurado ou inválido.");

            int DECIMAL_POINTS = 5;
            // Cálculo pela divisão dos pontos pela taxa de conversão
            BigDecimal points = pontosEmReais.divide(taxaConversaoPts, DECIMAL_POINTS, RoundingMode.HALF_UP);

            notaReg.setCampo("AD_PTSRESGAT", points); // Define o novo valor calculado para o campo AD_PTSRESGAT
            notaReg.save(); // Atualiza e persiste na tabela.

        } catch (ArithmeticException e) {
            throw new RepositoryException("Erro no cálculo de pontos", e);
        } catch (NullPointerException e) {
            throw new RepositoryException("Valor nulo encontrado", e);
        } catch (Exception ex) {
            throw new RepositoryException("Erro ao atualizar pontos.", ex);
        }
    }

    /**
     * Atualiza e persiste os campos alterados no Cabeçalho da Nota.
     *
     * @param nota Entidade nota.
     */
    public void updateProperties(Nota nota) {
        DynamicVO oldVO = null;
        DynamicVO newVO = null;

        try {
            // Construindo um objeto Value Object da entidade Cabeçalho Nota.
            EntityFacade entityFacade = EntityFacadeFactory.getDWFFacade();
            PersistentLocalEntity entity = buildEntity(notaReg, entityFacade);

            oldVO = (DynamicVO) entity.getValueObject();

            if (oldVO == null)
                throw new Exception("Não foi possível obter o ValueObject da entidade.");

            newVO = oldVO.buildClone();

            // Altera as propriedades do Cabeçalho Nota
            newVO.setProperty("VLRDESCTOT", nota.getVlrdesctot());
            newVO.setProperty("PERCDESC", nota.getPercdesc());
            newVO.setProperty("AD_DESCPTS", nota.getDescontoPts());

            // Persiste a alteração das propriedades do Cabeçalho Nota
            useCacHelper(entityFacade, oldVO, newVO, entity);

        } catch (RepositoryException e) {
            throw e;
        } catch (ClassCastException e) {
            throw new RepositoryException("Erro ao converter ValueObject: tipo incompatível.", e);
        } catch (Exception e) {
            throw new RepositoryException("Erro ao atualizar propriedades da nota.", e);
        }
    }

    /**
     * Constrói uma entidade de persistência local.
     *
     * @param notaReg      representa uma linha na tabela de Cabeçalho de Notas
     * @param entityFacade mecanismo de persistência da entidade.
     * @return <code>PersistentLocalEntity</code> a entidade de persistência local construida.
     */
    private PersistentLocalEntity buildEntity(Registro notaReg, EntityFacade entityFacade) {
        try {
            BigDecimal nunota = (BigDecimal) notaReg.getCampo("NUNOTA");

            if (nunota == null)
                throw new NotaNotFoundException("Nenhuma nota encontrada para este contexto.");

            PersistentLocalEntity entity = entityFacade.findEntityByPrimaryKey(
                    DynamicEntityNames.CABECALHO_NOTA
                    , nunota
            );

            if (entity == null)
                throw new NotaNotFoundException(
                        String.format("Cabecalho de nota não encontrado para NUNOTA: %s", nunota)
                );

            return entity;
        } catch (RepositoryException e) {
            throw e;
        } catch (Exception e) {
            throw new RepositoryException("Erro ao buscar entidade", e);
        }
    }

    /**
     * Usa o helper de contexto da aplicação do cliente para persistir a alteração dos dados do Cabeçalho da nota.
     *
     * @param entityFacade mecanismo de persistência da entidade.
     * @param oldVO        o Value Object antes da alteração
     * @param newVO        o Value Object após a alteração
     * @param entity       entidade de persistência a ser utilizada.
     */
    private void useCacHelper(EntityFacade entityFacade, DynamicVO oldVO, DynamicVO newVO, PersistentLocalEntity entity) {
        try {
            AuthenticationInfo authInfo = AuthenticationInfo.getCurrent(); // Obtém as informações de autenticação

            if (authInfo == null)
                throw new Exception("Informações de autenticação não disponíveis.");

            CACHelper cacHelper = new CACHelper();

            PrePersistEntityState cabState = PrePersistEntityState.build(
                    entityFacade,
                    DynamicEntityNames.CABECALHO_NOTA,
                    oldVO,
                    newVO,
                    entity
            );

            JapeSessionContext.putProperty(ListenerParameters.CENTRAIS, Boolean.TRUE);

            cacHelper.incluirAlterarCabecalho(authInfo, cabState); // Persiste alterações

        } catch (RepositoryException e) {
            throw e;
        } catch (Exception e) {
            throw new RepositoryException("Erro ao processar alteração do cabecalho via CAC.", e);
        }
    }
}
