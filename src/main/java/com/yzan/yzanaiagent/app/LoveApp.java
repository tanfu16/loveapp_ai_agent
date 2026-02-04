package com.yzan.yzanaiagent.app;

import com.yzan.yzanaiagent.advisor.MyLoggerAdvisor;
import com.yzan.yzanaiagent.chatmemory.FileBasedChatMemory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class LoveApp {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT =
            "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
                    "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
                    "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
                    "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";

    /**
     * 初始化 AI 客户端（持久化记忆 + 窗口记忆）
     */
    public LoveApp(@Qualifier("dashScopeChatModel") ChatModel dashscopeChatModel) {

        // ✅ 持久化记忆目录：项目根目录/chat-memory
        String fileDir = System.getProperty("user.dir") + "/chat-memory";

        // ✅ 方案A：ChatMemory.get(conversationId) 只返回最近 N 条（FileBasedChatMemory 内部裁剪）
        ChatMemory chatMemory = new FileBasedChatMemory(fileDir, 20);

        this.chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        // ✅ 记忆 Advisor（会话ID从 advisors param: ChatMemory.CONVERSATION_ID 读取）
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        // ✅ 自定义日志 Advisor（按需开启）
                        new MyLoggerAdvisor()
                )
                .build();
    }

    /**
     * AI 基础对话（支持多轮对话记忆）
     * @param message 用户输入
     * @param chatId  会话ID（同一个 chatId 会共享记忆）
     */
    public String doChat(String message, String chatId) {
        ChatResponse response = chatClient
                .prompt()
                .user(message)
                // ✅ 传会话ID：必须用 ChatMemory.CONVERSATION_ID（不要自己写字符串key）
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .chatResponse();

        String content = response.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    public ChatClient getChatClient() {
        return chatClient;
    }

    public record LoveReport(String title, List<String> suggestions) {}

    /**
     * AI 恋爱报告（结构化输出 + 持久化记忆）
     * @param message 用户输入
     * @param chatId  会话ID
     */
    public LoveReport doChatWithReport(String message, String chatId) {
        LoveReport loveReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成恋爱结果，标题为{用户名}的恋爱报告，内容为建议列表")
                .user(message)
                // ✅ 传会话ID（同一个 chatId 共享历史记忆）
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .entity(LoveReport.class);

        log.info("loveReport: {}", loveReport);
        return loveReport;
    }

//    @Resource
//    private VectorStore loveAppVectorStore;
//
//    public String doChatWithRag(String message, String chatId) {
//        ChatResponse chatResponse = chatClient
//                .prompt()
//                .user(message)
//                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
//                // 开启日志，便于观察效果
//                .advisors(new MyLoggerAdvisor())
//                // 应用知识库问答
//                .advisors(QuestionAnswerAdvisor.builder(loveAppVectorStore).build())
//                .call()
//                .chatResponse();
//        String content = chatResponse.getResult().getOutput().getText();
//        log.info("content: {}", content);
//        return content;
//    }

    @Resource
    private Advisor loveAppRagCloudAdvisor;

    public String doChatWithRag(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                // 应用增强检索服务（云知识库服务）
                .advisors(loveAppRagCloudAdvisor)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }


}
