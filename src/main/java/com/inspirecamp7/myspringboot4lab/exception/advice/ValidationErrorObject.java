package com.inspirecamp7.myspringboot4lab.exception.advice;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

//@Valid 검증 실패 시 필드별 오류 메시지(errors)를 함께 전달하기 위한 객체
@Data
@EqualsAndHashCode(callSuper = true)
public class ValidationErrorObject extends ErrorObject {
    private Map<String, String> errors;
}
