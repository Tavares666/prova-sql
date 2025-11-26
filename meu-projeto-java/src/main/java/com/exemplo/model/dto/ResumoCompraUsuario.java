package com.exemplo.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ResumoCompraUsuario(
        String tituloLivro,
        LocalDate dataCompra,
        BigDecimal valor,
        String status
) {
}




