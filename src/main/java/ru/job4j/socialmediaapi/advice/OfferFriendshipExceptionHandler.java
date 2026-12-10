package ru.job4j.socialmediaapi.advice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.job4j.socialmedia.controller.dto.ApiErrorCode;
import ru.job4j.socialmediaapi.controller.OfferFriendshipController;
import ru.job4j.socialmediaapi.service.OfferFriendshipService;

import java.util.Map;

@RestControllerAdvice(assignableTypes = OfferFriendshipController.class)
public class OfferFriendshipExceptionHandler {
    @ExceptionHandler(OfferFriendshipService.SelfFriendRequestException.class)
    ProblemDetail handleSelfRequest() {
        return problem(HttpStatus.CONFLICT, "Нельзя отправить предложение дружбы самому себе",
                ApiErrorCode.SELF_FRIEND_REQUEST);
    }

    @ExceptionHandler(OfferFriendshipService.OfferFriendshipAlreadyRejectedException.class)
    ProblemDetail handleRejectedRequest() {
        return problem(HttpStatus.CONFLICT, "Предложение дружбы уже отклонено.",
                ApiErrorCode.FRIEND_REQUEST_REJECTED);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail handleUnreadableJson() {
        return problem(HttpStatus.BAD_REQUEST, "Не удалось прочитать Json запрос",
                ApiErrorCode.MALFORMED_JSON);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleArgumentNotValid(MethodArgumentNotValidException exception) {
        var violations = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", "NotNull".equals(error.getCode())
                                ? "Поле обязательно"
                                : "Некорректное значение"))
                .toList();

        var response = problem(HttpStatus.BAD_REQUEST, "Запрос не прошёл валидацию.",
                ApiErrorCode.VALIDATION_ERROR);
        response.setProperty("violations", violations);
        return response;
    }

    private ProblemDetail problem(HttpStatus status, String detail, ApiErrorCode code) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("code", code.getValue());
        return problem;
    }
}
