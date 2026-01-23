package com.yzan.yzanaiagent.demo.invoke;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Spring AI 模型调用 AI 大模型
 */
@Component
public class SpringAiAiInvoke implements CommandLineRunner {

    private final ChatModel dashScopeChatModel;

    public SpringAiAiInvoke(@Qualifier("dashScopeChatModel") ChatModel dashScopeChatModel) {
        this.dashScopeChatModel = dashScopeChatModel;
    }

    @Override
    public void run(String... args) throws Exception {
        AssistantMessage assistantMessage = dashScopeChatModel.call(new Prompt("你好！"))
                .getResult()
                .getOutput();
        System.out.println(assistantMessage.getText());
    }
}
