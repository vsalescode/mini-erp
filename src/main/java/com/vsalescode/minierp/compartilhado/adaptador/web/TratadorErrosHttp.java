package com.vsalescode.minierp.compartilhado.adaptador.web;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Responde aos erros do próprio Spring MVC (cabeçalho ausente, JSON malformado, validação etc.)
 * no formato Problem Details, igual aos erros de negócio dos módulos.
 */
@RestControllerAdvice
class TratadorErrosHttp extends ResponseEntityExceptionHandler {
}
