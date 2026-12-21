package com.codearena.dto;

public record TestCaseResult(String name, String expectedOutput, String actualOutput, boolean passed) { }
