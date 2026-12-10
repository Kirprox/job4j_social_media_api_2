package ru.job4j.socialmediaapi.advice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.job4j.socialmediaapi.controller.OfferFriendshipController;
import ru.job4j.socialmediaapi.service.OfferFriendshipService;

@RestControllerAdvice(assignableTypes = OfferFriendshipController.class)
public class OfferFriendshipExceptionHandler {
    @ExceptionHandler(OfferFriendshipService.SelfFriendRequestException.class)
    ProblemDetail handleSelfRequest() {
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "Нельзя отправить предложение дружбы самому себе."
        );
        problem.setProperty("code", "SELF_FRIEND_REQUEST");
        return problem;
    }

    @ExceptionHandler(OfferFriendshipService.OfferFriendshipAlreadyRejectedException.class)
    ProblemDetail handleRejectedRequest() {
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "Предложение дружбы уже отклонено."
        );
        problem.setProperty("code", "FRIEND_REQUEST_REJECTED");
        return problem;
    }
}
