package br.com.gamagaragem.ordens;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public final class PedidosOs {
    private PedidosOs() {}

    public record Abertura(@NotNull @Positive Integer veiculoId, @NotBlank String queixa,
                           @NotNull @PositiveOrZero Integer quilometragem) {}
    public record Diagnostico(@NotBlank String diagnostico) {}
    public enum Tipo { PECA, SERVICO }
    public enum Resposta { APROVADA, RECUSADA }

    public record Linha(@NotNull Tipo tipo, @NotNull @Positive Integer catalogoId,
                        @NotNull @Positive @Digits(integer=7, fraction=3) BigDecimal quantidade,
                        @NotNull @PositiveOrZero @Digits(integer=10, fraction=2) BigDecimal precoUnitario,
                        @Positive Integer substituiId) {}
    public record Proposta(@NotNull Boolean enviar, List<String> linhasAnteriores, @NotNull List<@NotNull @Valid Linha> linhas) {}
    public record Manual(@NotNull Resposta resposta, @NotBlank String meio, @NotBlank String respondente,
                         @NotNull OffsetDateTime respondidaEm) {}
    public record Externa(@NotNull Resposta resposta, @NotBlank String respondente, @NotBlank String cpf,
                          @NotBlank @Email String email, boolean aceitouTermos) {}
    public record Validade(@NotNull @Positive @Max(value=720,message="A validade máxima é de 720 horas.") Integer validadeHoras) {}
    public record Uso(@NotNull BigDecimal saldoAnterior, boolean confirmarNegativo) {}
}
