package test.java.br.com.sankhya.service;

import br.com.sankhya.model.Nota;
import br.com.sankhya.repository.NotaRepository;
import br.com.sankhya.service.NotaService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do NotaService")
public class NotaServiceTest {
    @Mock
    private NotaRepository notaRepo;

    private NotaService notaService;
    private Nota nota;

    @BeforeEach
    public void setUp() {
        nota = createDefaultNota();
        Mockito.when(notaRepo.getNota()).thenReturn(nota);
        notaService = new NotaService(notaRepo);
    }

    private Nota createDefaultNota() {
        Nota nota = new Nota();

        nota.setNunota(BigDecimal.ONE);
        nota.setCodtipoper(new BigDecimal(2));
        nota.setPoints(new BigDecimal(10));
        nota.setItemsQty(2);
        nota.setPoints(new BigDecimal(50));
        nota.setVlrtot(BigDecimal.ZERO);
        nota.setVlrdesctot(BigDecimal.ZERO);
        nota.setAdVlrdesc(BigDecimal.ZERO);

        return nota;
    }

    @Test
    @DisplayName("Deve validar")
    void shouldValidate() {
        Assertions.assertTrue(notaService.validate());
    }

    @Test
    @DisplayName("Deve calcular desconto total quando valor total igual ao desconto de pontos")
    void shouldCalculateDiscountTotalValueEqualPointDiscount() {
        nota.setVlrtot(new BigDecimal(100));
        nota.setDescontoPts(new BigDecimal(100));

        Mockito.when(notaRepo.getCredito()).thenReturn(BigDecimal.ZERO);

        BigDecimal result = notaService.calculateTotalDiscount();

        Assertions.assertEquals(new BigDecimal(100), result);
    }

    @Test
    @DisplayName("Deve calcular desconto total quando valor total igual ao desconto de pontos e cliente tem crédito")
    void shouldCalculateDiscountCreditNotZero() {
        nota.setVlrtot(new BigDecimal(100));
        nota.setDescontoPts(new BigDecimal(100));

        Mockito.when(notaRepo.getCredito()).thenReturn(new BigDecimal(20));
        BigDecimal result = notaService.calculateTotalDiscount();

        Assertions.assertEquals(new BigDecimal(80), result);
    }

    @Test
    @DisplayName("Deve calcular desconto total quando valor total diferente de disconto pontos")
    void shouldCaclculateDiscountTotalDiffThanPointDiscount() {
        nota.setVlrtot(new BigDecimal(100));
        nota.setDescontoPts(new BigDecimal(20));

        BigDecimal result = notaService.calculateTotalDiscount();

        Assertions.assertEquals(new BigDecimal(20), result);
    }
}
