package com.cloudnexustech.ep02;

/**
 * The answer plus what it cost: token counts and the price of this one request in US dollars.
 */
record ChatAnswer(String answer, int inputTokens, int outputTokens, double costUsd) {
}
