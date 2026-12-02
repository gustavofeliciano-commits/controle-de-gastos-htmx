package br.com.curso.gastos.lancamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

public record DadosGasto(
        @NotBlank(message = "Informe a descrição.")
        @Size(max = 120, message = "A descrição deve ter até 120 caracteres.")
        String descricao,

        @NotNull(message = "Informe o valor.")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero.")
        @Digits(integer = 10, fraction = 2, message = "Use um valor com até duas casas decimais.")
        BigDecimal valor,

        @NotNull(message = "Informe a data.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate data
) {
}
