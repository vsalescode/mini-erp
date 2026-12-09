package com.vsalescode.minierp.relatorios.aplicacao.porta.entrada;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import com.vsalescode.minierp.relatorios.aplicacao.ExcecaoPeriodoInvalido;

/**
 * Período com as duas datas incluídas, em UTC.
 */
public record ConsultaProdutosMaisVendidos(LocalDate inicio, LocalDate fim, int limite, CriterioRanking criterio) {

	public static final int LIMITE_MAXIMO = 100;
	public static final int DIAS_MAXIMOS = 366;

	public ConsultaProdutosMaisVendidos {
		if (inicio == null || fim == null) {
			throw new ExcecaoPeriodoInvalido("Informe a data inicial e a data final");
		}
		if (fim.isBefore(inicio)) {
			throw new ExcecaoPeriodoInvalido("A data final não pode ser anterior à inicial");
		}
		if (ChronoUnit.DAYS.between(inicio, fim) >= DIAS_MAXIMOS) {
			throw new ExcecaoPeriodoInvalido("O período pode ter no máximo 366 dias");
		}
		if (limite < 1 || limite > LIMITE_MAXIMO) {
			throw new ExcecaoPeriodoInvalido("O limite deve estar entre 1 e 100");
		}
		criterio = criterio == null ? CriterioRanking.FATURAMENTO : criterio;
	}

}
