package com.project.bookingya.bdd;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import io.cucumber.spring.CucumberContextConfiguration;

import org.springframework.boot.test.web.server.LocalServerPort;
import io.cucumber.java.Before;
import io.restassured.RestAssured;

/**
 * ┌─────────────────────────────────────────────────────────────────┐
 * │  CONFIGURACIÓN DE CONTEXTO PARA CUCUMBER + SPRING BOOT          │
 * ├─────────────────────────────────────────────────────────────────┤
 * │  ¿Para qué sirve esta clase?                                    │
 * │                                                                 │
 * │  Cucumber y Spring Boot son dos frameworks distintos.           │
 * │  Esta clase actúa como "puente" entre ambos.                    │
 * │                                                                 │
 * │  @CucumberContextConfiguration: Le indica a Cucumber que        │
 * │  debe usar el contexto de Spring para ejecutar los tests.       │
 * │                                                                 │
 * │  @SpringBootTest: Levanta el contexto completo de la app        │
 * │  (controladores, servicios, repositorios, etc.)                 │
 * │                                                                 │
 * │  @ActiveProfiles("test"): Usa application-test.properties       │
 * │  para conectarse a H2 en lugar de PostgreSQL.                   │
 * └─────────────────────────────────────────────────────────────────┘
 */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class CucumberSpringConfiguration {

    @LocalServerPort
    private int port;

    @Before
    public void setupRestAssured() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
    }
}
