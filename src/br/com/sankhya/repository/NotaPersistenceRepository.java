package br.com.sankhya.main.repository;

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
import br.com.sankhya.main.exception.NotaNotFoundException;
import br.com.sankhya.main.exception.RepositoryException;
import br.com.sankhya.main.model.Nota;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NotaPersistenceRepository {
    private final ContextoAcao ctx;
    private final Registro notaReg;

    public NotaPersistenceRepository(ContextoAcao ctx, Registro notaReg) {
        this.ctx = ctx;
        this.notaReg = notaReg;
    }

    public void updatePoints(BigDecimal vlrDescTot) {
        try {
            if (vlrDescTot == null)
                throw new Exception("Valor de desconto total está nulo.");

            BigDecimal ptsTaxaConv = (BigDecimal) ctx.getParametroSistema("PTSTAXACONV");

            if (ptsTaxaConv == null || ptsTaxaConv.compareTo(BigDecimal.ZERO) == 0)
                throw new Exception("Parâmetro PTSTAXACONV não configurado ou inválido.");

            int DECIMAL_POINTS = 5;
            BigDecimal points = vlrDescTot.divide(ptsTaxaConv, DECIMAL_POINTS, RoundingMode.HALF_UP);

            notaReg.setCampo("AD_PTSRESGAT", points);
            notaReg.save();

        } catch (ArithmeticException e) {
            throw new RepositoryException("Erro no cálculo de pontos", e);
        } catch (NullPointerException e) {
            throw new RepositoryException("Valor nulo encontrado", e);
        } catch (Exception ex) {
            throw new RepositoryException("Erro ao atualizar pontos.", ex);
        }
    }

    public void updateProperties(Nota nota) {
        DynamicVO oldVO = null;
        DynamicVO newVO = null;

        try {
            EntityFacade entityFacade = EntityFacadeFactory.getDWFFacade();
            PersistentLocalEntity entity = buildEntity(notaReg, entityFacade);

            oldVO = (DynamicVO) entity.getValueObject();

            if (oldVO == null)
                throw new Exception("Não foi possível obter o ValueObject da entidade.");

            newVO = oldVO.buildClone();

            newVO.setProperty("VLRDESCTOT", nota.getVlrdesctot());
            newVO.setProperty("PERCDESC", nota.getPercdesc());
            newVO.setProperty("AD_DESCPTS", nota.getDescontoPts());

            useCacHelper(entityFacade, oldVO, newVO, entity);

        } catch (RepositoryException e) {
            throw e;
        } catch (ClassCastException e) {
            throw new RepositoryException("Erro ao converter ValueObject: tipo incompatível.", e);
        } catch (Exception e) {
            throw new RepositoryException("Erro ao atualizar propriedades da nota.", e);
        }
    }

    private PersistentLocalEntity buildEntity(Registro linha, EntityFacade entityFacade) {
        try {
            BigDecimal nunota = (BigDecimal) linha.getCampo("NUNOTA");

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

    private void useCacHelper(EntityFacade entityFacade, DynamicVO oldVO, DynamicVO newVO, PersistentLocalEntity entity) {
        try {
            AuthenticationInfo authInfo = AuthenticationInfo.getCurrent();

            if (authInfo == null) {
                throw new Exception(
                        "Informações de autenticação não disponíveis."
                );
            }

            CACHelper cacHelper = new CACHelper();

            PrePersistEntityState cabState = PrePersistEntityState.build(
                    entityFacade,
                    DynamicEntityNames.CABECALHO_NOTA,
                    oldVO,
                    newVO,
                    entity
            );

            JapeSessionContext.putProperty(ListenerParameters.CENTRAIS, Boolean.TRUE);

            cacHelper.incluirAlterarCabecalho(authInfo, cabState);

        } catch (RepositoryException e) {
            throw e;
        } catch (Exception e) {
            throw new RepositoryException("Erro ao processar alteração do cabecalho via CAC.", e);
        }
    }
}
