package com.yzan.yzanaiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ResourceDownloadToolTest {

    @Test
    public void testDownloadResource() {
        ResourceDownloadTool tool = new ResourceDownloadTool();
        String url = "https://github.com/tanfu16/my_logo/blob/main/dlam.jpg";
        String fileName = "logo.jpg";
        String result = tool.downloadResource(url, fileName);
        assertNotNull(result);
    }
}