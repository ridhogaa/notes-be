package org.ergea.notesbe.common.response;

import org.springframework.core.MethodParameter;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import static org.springframework.http.HttpMethod.POST;

@RestControllerAdvice
public class ResponseEnvelopAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, @NonNull Class<? extends HttpMessageConverter<?>> converterType) {
        return !returnType.getParameterType().equals(BaseResponse.class)
                && !returnType.getParameterType().equals(ResponseEntity.class);
    }

    @Override
    public Object beforeBodyWrite(Object body, @NonNull MethodParameter returnType, @NonNull MediaType selectedContentType,
                                  @NonNull Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  @NonNull ServerHttpRequest request, @NonNull ServerHttpResponse response) {
        if (body == null) {
            if (!Void.TYPE.equals(returnType.getParameterType())) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found");
            }
        }

        HttpStatus status = getSuccessStatusByMethod(request.getMethod());

        response.setStatusCode(status);

        body = BaseResponse.success(body);

        response.getHeaders().set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

        return body;
    }

    private HttpStatus getSuccessStatusByMethod(HttpMethod method) {
        if (method.equals(POST))
            return HttpStatus.CREATED;

        return HttpStatus.OK;
    }
}