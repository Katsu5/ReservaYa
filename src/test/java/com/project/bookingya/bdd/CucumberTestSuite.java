package com.project.bookingya.bdd;

import org.junit.runner.RunWith;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
    plugin = { "pretty" }, 
    features = "src/test/resources/features", 
    glue = "com.project.bookingya.bdd",
    objectFactory = io.cucumber.spring.SpringFactory.class
)
public class CucumberTestSuite {
}
