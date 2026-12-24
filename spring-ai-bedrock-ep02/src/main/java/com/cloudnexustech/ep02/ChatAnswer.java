package com.cloudnexustech.ep02;

/**
 * The answer plus what it cost: token counts, the price of this one request,
 * and the price of 1,000 such requests, in US dollars.
 *
 * The costs are plain decimal strings (for example "0.00001506"), so they never
 * show up in scientific notation like 1.506E-5.
 */
record ChatAnswer(String answer, int inputTokens, int outputTokens,
                  String costUsd, String costPer1000RequestsUsd) {
}
