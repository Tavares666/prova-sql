package com.exemplo.model.dto;

import com.exemplo.model.Emprestimo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ResumoEmprestimoUsuario(
        String tituloLivro,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao,
        Emprestimo.StatusEmprestimo status,
        long diasAtraso,
        BigDecimal valorMulta
) {
}




