package com.yzan.yzanaiagent.demo.invoke;

import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.model.chat.ChatLanguageModel;

public class LangChainAiInvoke {
    public static void main(String[] args) {
        ChatLanguageModel chatLanguageModel = QwenChatModel.builder()
            .apiKey(TestApiKey.API_KEY)
            .modelName("qwen-max")
            .build();
        String answer = chatLanguageModel.chat("我是LangChainAiInvoke!!");

        System.out.println(answer);
    }
}

