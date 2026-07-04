package com.uti.svcorders.client;

import com.uti.svcorders.dto.DishResponse;
import com.uti.svcorders.exception.MenuServiceException;
import com.uti.svcorders.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@RequiredArgsConstructor
@Slf4j
public class MenuWebClient {
    private final WebClient webClient;

    public DishResponse getDishById(Long dishId){

        log.info("Consultando plato {}", dishId);

        try{

            return webClient
                    .get()
                    .uri("/api/menu/dishes/{id}", dishId)
                    .retrieve()

                    .onStatus(
                            status -> status.value() == 404,
                            response -> response.bodyToMono(String.class)
                                    .map(body ->
                                            new ResourceNotFoundException(
                                                    "No existe el plato con id: " + dishId))
                    )

                    .onStatus(
                            status -> status.is5xxServerError(),
                            response -> response.bodyToMono(String.class)
                                    .map(body ->
                                            new MenuServiceException(
                                                    "Error en svc-menu"))
                    )

                    .bodyToMono(DishResponse.class)
                    .block();

        }
        catch (WebClientResponseException ex){

            log.error(ex.getMessage());

            throw new MenuServiceException(
                    "No fue posible comunicarse con svc-menu", ex);

        }

        catch (Exception ex){

            log.error("ERROR REAL", ex);

            throw new MenuServiceException(
                    ex.getMessage(), ex);

        }

    }
}
