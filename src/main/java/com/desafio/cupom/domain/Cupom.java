package com.desafio.cupom.domain;

import com.desafio.cupom.exception.ExcecaoDeNegocio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(
        name = "cupons",
        indexes = {
                @Index(name = "idx_cupons_codigo", columnList = "codigo")
        }
)
@SQLDelete(sql = "UPDATE cupons SET excluido = true, atualizado_em = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("excluido = false")
public class Cupom {

    private static final int TAMANHO_CODIGO = 6;
    private static final BigDecimal DESCONTO_MINIMO = new BigDecimal("0.01");
    private static final BigDecimal DESCONTO_MAXIMO = new BigDecimal("100.00");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = TAMANHO_CODIGO)
    private String codigo;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal valorDesconto;

    @Column(nullable = false)
    private LocalDate dataExpiracao;

    @Column(nullable = false)
    private boolean excluido;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(nullable = false)
    private LocalDateTime atualizadoEm;

    protected Cupom() {
    }

    private Cupom(String codigo, BigDecimal valorDesconto, LocalDate dataExpiracao) {
        this.codigo = codigo;
        this.valorDesconto = normalizarDesconto(valorDesconto);
        this.dataExpiracao = dataExpiracao;
        this.excluido = false;
    }

    public static Cupom criar(String codigo, BigDecimal valorDesconto, LocalDate dataExpiracao) {
        String codigoSanitizado = sanitizarCodigo(codigo);
        validarValorDesconto(valorDesconto);
        validarDataExpiracao(dataExpiracao);
        return new Cupom(codigoSanitizado, valorDesconto, dataExpiracao);
    }

    public void atualizar(String codigo, BigDecimal valorDesconto, LocalDate dataExpiracao) {
        garantirNaoExcluido();
        this.codigo = sanitizarCodigo(codigo);
        validarValorDesconto(valorDesconto);
        validarDataExpiracao(dataExpiracao);
        this.valorDesconto = normalizarDesconto(valorDesconto);
        this.dataExpiracao = dataExpiracao;
    }

    public void excluir() {
        if (this.excluido) {
            throw new ExcecaoDeNegocio("Cupom ja excluido");
        }
        this.excluido = true;
    }

    private static String sanitizarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ExcecaoDeNegocio("Codigo do cupom e obrigatorio");
        }

        String codigoSanitizado = codigo
                .replaceAll("[^a-zA-Z0-9]", "")
                .toUpperCase(Locale.ROOT);

        if (codigoSanitizado.length() != TAMANHO_CODIGO) {
            throw new ExcecaoDeNegocio("Codigo do cupom deve conter exatamente 6 caracteres alfanumericos");
        }

        return codigoSanitizado;
    }

    private static void validarValorDesconto(BigDecimal valorDesconto) {
        if (valorDesconto == null) {
            throw new ExcecaoDeNegocio("Valor do desconto e obrigatorio");
        }

        if (valorDesconto.compareTo(DESCONTO_MINIMO) < 0 || valorDesconto.compareTo(DESCONTO_MAXIMO) > 0) {
            throw new ExcecaoDeNegocio("Valor do desconto deve estar entre 0.01 e 100.00");
        }
    }

    private static void validarDataExpiracao(LocalDate dataExpiracao) {
        if (dataExpiracao == null) {
            throw new ExcecaoDeNegocio("Data de expiracao e obrigatoria");
        }

        if (dataExpiracao.isBefore(LocalDate.now())) {
            throw new ExcecaoDeNegocio("Data de expiracao nao pode estar no passado");
        }
    }

    private static BigDecimal normalizarDesconto(BigDecimal valorDesconto) {
        return valorDesconto.setScale(2, RoundingMode.HALF_UP);
    }

    private void garantirNaoExcluido() {
        if (this.excluido) {
            throw new ExcecaoDeNegocio("Cupom excluido nao pode ser alterado");
        }
    }

    @PrePersist
    void aoCriar() {
        LocalDateTime agora = LocalDateTime.now();
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    @PreUpdate
    void aoAtualizar() {
        this.atualizadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public BigDecimal getValorDesconto() {
        return valorDesconto;
    }

    public LocalDate getDataExpiracao() {
        return dataExpiracao;
    }

    public boolean isExcluido() {
        return excluido;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
