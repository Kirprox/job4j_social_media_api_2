package ru.job4j.socialmediaapi.advice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.job4j.socialmedia.controller.dto.ApiErrorCode;
import ru.job4j.socialmediaapi.controller.PostController;
import ru.job4j.socialmediaapi.service.PostService.PostNotFoundException;

@RestControllerAdvice(assignableTypes = PostController.class)
public class PostExceptionHandler {
    @ExceptionHandler(PostNotFoundException.class)
    ProblemDetail handlePostNotFound() {
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, "Опубликованная запись не найдена");
        problem.setProperty("code", ApiErrorCode.POST_NOT_FOUND.getValue());
        return problem;
    }
}
