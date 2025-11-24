package com.tax.rakshak.parsing;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * Master test suite for all parsing tests
 * Run this to execute the entire parsing test battery
 */
@Suite
@SelectClasses({
    Form16ParsingIntegrationTest.class,
    PayslipParsingIntegrationTest.class,
    AisParsingIntegrationTest.class,
    ParsingPerformanceTest.class
})
public class ParsingTestSuite {
    // This class remains empty, used only as a holder for the above annotations
}

