package com.yzan.yzanaiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class PDFGenerationToolTest {

    @Test
    void generatePDF() {
        PDFGenerationTool tool = new PDFGenerationTool();
        String fileName = "YZan.pdf";
        String content = "YZan 学习 AI agent";
        String result = tool.generatePDF(fileName, content);
        assertNotNull(result);
    }
}